package net.sumitm.zotiera

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.sumitm.zotiera.service.ServiceOwnership
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceOwnershipTest {
    @Test(timeout = 5000)
    fun stopWaitsForInitializationAndRejectsLateStartup() = runBlocking {
        val ownership = ServiceOwnership()
        val finishInitialization = CompletableDeferred<Unit>()
        var initialized = false
        var closed = false
        val start = launch(start = CoroutineStart.UNDISPATCHED) {
            ownership.use {
                finishInitialization.await()
                initialized = true
            }
        }
        assertTrue(ownership.beginStop())
        assertFalse(ownership.beginStop())
        val stop = launch(start = CoroutineStart.UNDISPATCHED) {
            ownership.release {
                assertTrue(initialized)
                closed = true
            }
        }

        assertFalse(closed)
        finishInitialization.complete(Unit)
        start.join()
        stop.join()

        assertTrue(closed)
        assertNull(ownership.use { error("Startup resumed after Stop") })
    }
}
