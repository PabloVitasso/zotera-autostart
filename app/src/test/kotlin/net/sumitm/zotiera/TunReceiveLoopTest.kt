package net.sumitm.zotiera

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import net.sumitm.zotiera.service.TunReceiveLoop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TunReceiveLoopTest {
    @Test(timeout = 5000)
    fun rebuildStopsOldReaderAndStartsReplacement() = runBlocking {
        val loop = TunReceiveLoop(CoroutineScope(coroutineContext + SupervisorJob()))
        val firstStarted = CompletableDeferred<Unit>()
        val descriptorClosed = CompletableDeferred<Unit>()
        val replacementStarted = CompletableDeferred<Unit>()
        val events = mutableListOf<String>()

        try {
            loop.start {
                firstStarted.complete(Unit)
                try {
                    awaitCancellation()
                } finally {
                    withContext(NonCancellable) {
                        descriptorClosed.await()
                        events.add("old reader stopped")
                    }
                }
            }
            firstStarted.await()
            loop.stop {
                events.add("old tunnel closed")
                descriptorClosed.complete(Unit)
            }

            loop.start {
                events.add("new reader started")
                replacementStarted.complete(Unit)
                awaitCancellation()
            }
            replacementStarted.await()

            assertEquals(
                listOf("old tunnel closed", "old reader stopped", "new reader started"),
                events,
            )
        } finally {
            loop.close { descriptorClosed.complete(Unit) }
        }

        assertTrue(runCatching { loop.start {} }.isFailure)
    }
}
