package com.maharshi.mannabible.manna

import android.content.Context

class RoomBibleTextSource(
    context: Context,
) : BibleTextSource {
    private val dao: BibleDao by lazy { BibleDatabase.create(context).bibleDao() }

    override fun books(): List<Book> =
        dao.books().map { Book(it.id, it.name) }

    override fun chapters(bookId: Int): List<Chapter> =
        dao.chapters(bookId).map { Chapter(bookId, it.chapter) }

    override fun verses(bookId: Int, chapter: Int): List<Verse> =
        dao.verses(bookId, chapter).map { Verse(it.verse, it.text) }

    override fun verse(reference: VerseReference): Verse? =
        dao.verse(reference.bookId, reference.chapter, reference.verse)
            ?.let { Verse(it.verse, it.text) }
}
