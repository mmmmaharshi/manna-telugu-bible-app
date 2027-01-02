package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class DatabaseRecoveryTest {
    @Test
    fun `stale reset after fresh open does not close or delete the fresh database`() {
        var opens = 0
        var deletes = 0
        val closed = mutableListOf<Int>()
        val recovery =
            DatabaseRecovery(
                open = { ++opens },
                close = { closed += it },
                delete = { deletes++ },
            )

        val first = recovery.current()
        recovery.reset(first)
        val fresh = recovery.current()
        recovery.reset(first)

        assertEquals(2, fresh)
        assertEquals(fresh, recovery.current())
        assertEquals(listOf(1), closed)
        assertEquals(1, deletes)
    }

    @Test
    fun `concurrent resets of the same broken database close and delete once`() {
        val opens = AtomicInteger()
        val deletes = AtomicInteger()
        val closes = AtomicInteger()
        val recovery =
            DatabaseRecovery(
                open = { opens.incrementAndGet() },
                close = { closes.incrementAndGet() },
                delete = { deletes.incrementAndGet() },
            )
        val broken = recovery.current()
        val workers = 8
        val start = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(workers)
        try {
            val done = CountDownLatch(workers)
            repeat(workers) {
                executor.execute {
                    start.await()
                    recovery.reset(broken)
                    done.countDown()
                }
            }
            start.countDown()
            assertTrue(done.await(5, TimeUnit.SECONDS))
        } finally {
            executor.shutdownNow()
        }

        assertEquals(1, closes.get())
        assertEquals(1, deletes.get())
        assertEquals(2, recovery.current())
        assertEquals(2, opens.get())
    }
}
