package com.maharshi.mannabible.manna

interface BibleTextSource {
    suspend fun books(): List<Book>

    suspend fun chapters(bookId: Int): List<Chapter>

    suspend fun verses(bookId: Int, chapter: Int): List<Verse>

    suspend fun verse(reference: VerseReference): Verse?

    suspend fun verses(references: List<VerseReference>): Map<VerseReference, String> =
        references.mapNotNull { reference ->
            verse(reference)?.let { verse -> reference to verse.text }
        }.toMap()
}
