package net.sumitm.zotiera.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** The service serializes calls to this reader owner. */
internal class TunReceiveLoop(private val scope: CoroutineScope) {
    private var reader: Job? = null

    fun start(read: suspend CoroutineScope.() -> Unit) {
        check(scope.isActive)
        check(reader == null)
        reader = scope.launch(block = read)
    }

    suspend fun stop(unblock: () -> Unit) {
        val previous = reader
        previous?.cancel()
        unblock()
        // The next reader must not start until the previous reader returns.
        previous?.join()
        reader = null
    }

    suspend fun close(unblock: () -> Unit) {
        try {
            stop(unblock)
        } finally {
            scope.cancel()
        }
    }
}
