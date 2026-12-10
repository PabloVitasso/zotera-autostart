package net.sumitm.zotiera

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.sumitm.zotiera.state.TunnelPhase
import net.sumitm.zotiera.ui.NodeUiState
import net.sumitm.zotiera.util.NetworkInfoUtils.CurrentConnection.CONNECTION_MOBILE
import net.sumitm.zotiera.util.NetworkInfoUtils.CurrentConnection.CONNECTION_NONE
import net.sumitm.zotiera.util.NetworkInfoUtils.CurrentConnection.CONNECTION_OTHER
import net.sumitm.zotiera.util.StartupReadiness
import net.sumitm.zotiera.util.awaitStartupConnection
import net.sumitm.zotiera.util.startupReadiness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupConnectionTest {
    @Test
    fun readyWifiDoesNotRegisterAListener() = runBlocking {
        awaitStartupConnection(flow { error("Unexpected listener") }) {
            startupReadiness(CONNECTION_OTHER, false) == StartupReadiness.READY
        }
    }

    @Test
    fun rechecksTheNetworkBeforeStarting() = runBlocking {
        var connection = CONNECTION_NONE
        var listenerClosed = false
        val checks = mutableListOf<StartupReadiness>()
        val changes = flow {
            try {
                connection = CONNECTION_OTHER
                emit(Unit)
                connection = CONNECTION_OTHER
                emit(Unit)
                error("Listener did not stop when Wi-Fi arrived")
            } finally {
                listenerClosed = true
            }
        }

        awaitStartupConnection(changes) {
            // Wi-Fi can disappear while the service reads the saved membership.
            if (checks.size == 1) connection = CONNECTION_MOBILE
            val readiness = startupReadiness(connection, false)
            checks.add(readiness)
            readiness == StartupReadiness.READY
        }

        assertEquals(
            listOf(StartupReadiness.NO_NETWORK, StartupReadiness.CELLULAR_DISABLED, StartupReadiness.READY),
            checks,
        )
        assertTrue(listenerClosed)
    }

    @Test
    fun allowsCellularWhenEnabled() {
        assertEquals(StartupReadiness.READY, startupReadiness(CONNECTION_MOBILE, true))
    }

    @Test
    fun waitingAllowsStopButDoesNotEnableLiveMembershipCommands() {
        val state = NodeUiState(tunnelPhase = TunnelPhase.WAITING_FOR_NETWORK)
        assertTrue(state.tunnelRequested)
        assertFalse(state.tunnelRunning)
    }

    @Test(timeout = 5000)
    fun cancellationClosesListenerAndDoesNotResumeStartup() = runBlocking {
        var listenerClosed = false
        var started = false
        val wait = launch(start = CoroutineStart.UNDISPATCHED) {
            awaitStartupConnection(flow {
                try {
                    awaitCancellation()
                } finally {
                    listenerClosed = true
                }
            }) { false }
            started = true
        }

        wait.cancelAndJoin()

        assertTrue(listenerClosed)
        assertFalse(started)
    }
}
