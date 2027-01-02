package com.maharshi.mannabible.manna

internal class DatabaseRecovery<T>(
    private val open: () -> T,
    private val close: (T) -> Unit,
    private val delete: () -> Unit,
) {
    private sealed interface State<out T> {
        data object Unopened : State<Nothing>

        data class Open<T>(
            val connection: T,
        ) : State<T>
    }

    @Volatile
    private var state: State<T> = State.Unopened
    private val lock = Any()

    fun current(): T =
        when (val snapshot = state) {
            is State.Open -> snapshot.connection
            State.Unopened ->
                synchronized(lock) {
                    when (val locked = state) {
                        is State.Open -> locked.connection
                        State.Unopened -> open().also { state = State.Open(it) }
                    }
                }
        }

    fun reset(broken: T) {
        synchronized(lock) {
            val opened = state as? State.Open<T> ?: return
            if (opened.connection !== broken) {
                return
            }
            state = State.Unopened
            try {
                close(broken)
            } finally {
                delete()
            }
        }
    }
}
