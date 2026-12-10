package net.sumitm.zotiera.service

import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Stop rejects new work before it waits for the current resource owner. */
internal class ServiceOwnership {
    private val lock = Mutex()
    private val stopping = AtomicBoolean(false)

    val isStopping: Boolean get() = stopping.get()

    fun beginStop(): Boolean = stopping.compareAndSet(false, true)

    suspend fun <T> use(block: suspend () -> T): T? = lock.withLock {
        if (isStopping) null else block()
    }

    suspend fun release(block: suspend () -> Unit) = lock.withLock { block() }
}
