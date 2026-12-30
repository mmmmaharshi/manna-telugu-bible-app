package com.maharshi.mannabible.manna

interface BibleTextSource {
    fun books(): List<Book>

    fun chapters(bookId: Int): List<Chapter>

    fun verses(bookId: Int, chapter: Int): List<Verse>

    fun verse(reference: VerseReference): Verse?
}
