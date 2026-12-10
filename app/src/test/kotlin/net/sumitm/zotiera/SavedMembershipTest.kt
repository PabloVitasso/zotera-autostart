package net.sumitm.zotiera

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.sumitm.zotiera.service.reconcileSavedMembership
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedMembershipTest {
    @Test(timeout = 5000)
    fun appliesTheSelectionSavedDuringInitialization() = runBlocking {
        val initialized = CompletableDeferred<Unit>()
        var saved = setOf(1L)
        val events = mutableListOf<String>()
        val startup = launch(start = CoroutineStart.UNDISPATCHED) {
            initialized.await()
            assertTrue(reconcileSavedMembership({ saved }, emptySet(), { events.add("join:$it") }, {
                events.add("leave:$it")
            }))
        }

        saved = setOf(2L)
        initialized.complete(Unit)
        startup.join()

        assertEquals(listOf("join:2"), events)
    }

    @Test
    fun replacingTheLastNetworkJoinsBeforeLeaving() = runBlocking {
        val events = mutableListOf<String>()
        assertTrue(reconcileSavedMembership(
            { setOf(2L) },
            setOf(1L),
            { events.add("join:$it") },
            { events.add("leave:$it") },
        ))
        assertEquals(listOf("join:2", "leave:1"), events)
    }

    @Test
    fun emptySelectionLeavesTeardownToTheService() = runBlocking {
        assertFalse(reconcileSavedMembership(
            { emptySet() },
            setOf(1L),
            { error("Unexpected Join") },
            { error("Unexpected Leave before teardown") },
        ))
    }
}
