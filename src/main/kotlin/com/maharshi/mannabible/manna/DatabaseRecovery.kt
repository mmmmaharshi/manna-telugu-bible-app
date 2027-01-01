package com.maharshi.mannabible.manna

internal class DatabaseRecovery<T : Any>(
    private val open: () -> T,
    private val close: (T) -> Unit,
    private val delete: () -> Unit,
) {
    @Volatile
    private var current: T? = null
    private val lock = Any()

    fun current(): T = current ?: synchronized(lock) {
        current ?: open().also { current = it }
    }

    fun reset(broken: T) {
        synchronized(lock) {
            if (current !== broken) return
            current = null
            try {
                close(broken)
            } finally {
                delete()
            }
        }
    }
}
