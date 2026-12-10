package net.sumitm.zotiera

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.sumitm.zotiera.service.NativeCallGate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeCallGateTest {
    @Test(timeout = 10000)
    fun closeRejectsNewCallsAndWaitsForAnAdmittedCall() = runBlocking {
        val gate = NativeCallGate()
        val entered = CountDownLatch(1)
        val returnFromNative = CountDownLatch(1)
        val returning = CountDownLatch(1)
        val closing = CountDownLatch(1)
        val closed = CountDownLatch(1)
        val reader = launch(Dispatchers.IO) {
            gate.use {
                entered.countDown()
                check(returnFromNative.await(3, TimeUnit.SECONDS))
                returning.countDown()
            }
        }

        try {
            assertTrue(entered.await(3, TimeUnit.SECONDS))
            gate.stopAccepting()
            val closer = launch(Dispatchers.IO) {
                closing.countDown()
                gate.drainAndClose {
                    assertTrue(returning.count == 0L)
                    closed.countDown()
                }
            }
            assertTrue(closing.await(3, TimeUnit.SECONDS))
            assertNull(gate.use { error("Native work admitted after Stop") })
            assertFalse(closed.await(50, TimeUnit.MILLISECONDS))
            returnFromNative.countDown()
            reader.join()
            closer.join()
            assertTrue(closed.count == 0L)
        } finally {
            returnFromNative.countDown()
        }
    }
}
