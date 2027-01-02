package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerseReferenceBatchesTest {
    @Test
    fun `batches stay below SQLite bind limit and preserve all references`() {
        val references = (1..1000).map { VerseReference(1, 1, it) }

        val batches = references.batchedForSqlite()

        assertTrue(batches.all { batch -> batch.size * 3 <= SQLITE_MAX_BIND_PARAMETERS })
        assertTrue(batches.dropLast(1).all { batch -> batch.size == VERSE_REFERENCE_BATCH_SIZE })
        assertEquals(
            references.size - VERSE_REFERENCE_BATCH_SIZE * (batches.size - 1),
            batches.last().size,
        )
        assertEquals(references, batches.flatten())

        val exact = (1..(VERSE_REFERENCE_BATCH_SIZE * 3)).map { VerseReference(1, 1, it) }
        val exactBatches = exact.batchedForSqlite()
        assertEquals(3, exactBatches.size)
        assertTrue(exactBatches.all { batch -> batch.size == VERSE_REFERENCE_BATCH_SIZE })
        assertEquals(exact, exactBatches.flatten())
    }
}
