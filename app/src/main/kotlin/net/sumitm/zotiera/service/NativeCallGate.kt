package net.sumitm.zotiera.service

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/** Keep the node alive until every admitted native call returns. */
internal class NativeCallGate {
    private val lock = ReentrantReadWriteLock(true)
    private val accepting = AtomicBoolean(true)

    fun <T> use(block: () -> T): T? {
        if (!accepting.get()) return null
        return lock.read { if (accepting.get()) block() else null }
    }

    fun stopAccepting() {
        accepting.set(false)
    }

    fun drainAndClose(close: () -> Unit) {
        check(!accepting.get())
        lock.write { close() }
    }
}
