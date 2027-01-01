package com.maharshi.mannabible.manna

internal const val SQLITE_MAX_BIND_PARAMETERS = 999

// Each verse reference uses 3 bind parameters.
internal const val VERSE_REFERENCE_BATCH_SIZE = SQLITE_MAX_BIND_PARAMETERS / 3

internal fun List<VerseReference>.batchedForSqlite(): List<List<VerseReference>> =
    chunked(VERSE_REFERENCE_BATCH_SIZE)
