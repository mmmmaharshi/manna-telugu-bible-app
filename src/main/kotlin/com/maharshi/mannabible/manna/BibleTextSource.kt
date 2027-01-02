package com.maharshi.mannabible.manna

interface BibleTextSource {
    suspend fun books(): List<Book>

    suspend fun chapters(bookId: Int): List<Int>

    suspend fun verses(
        bookId: Int,
        chapter: Int,
    ): List<Verse>

    suspend fun verse(reference: VerseReference): Verse?

    suspend fun verses(references: List<VerseReference>): Map<VerseReference, String>
}
