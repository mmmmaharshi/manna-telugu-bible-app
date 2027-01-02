package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PickerColumnsTest {
    @Test
    fun `visible browsed book keeps its columns without selecting a verse`() {
        val reader = readerAt(book = Book(40, "మత్తయి సువార్త"), chapter = 2, verses = listOf(1, 2, 3))
        val picker =
            PickerState.Chapters(
                book = Book(1, "ఆదికాండము"),
                chapterNumbers = listOf(1, 2),
                selectedChapter = 2,
                verseNumbers = listOf(1),
            )

        val columns = resolvePickerColumns(picker, reader) { true }

        assertEquals(1, columns.book.id)
        assertEquals(2, columns.chapter)
        assertEquals(listOf(1), columns.verses)
        assertNull(columns.selectedVerse)
    }

    @Test
    fun `hidden browsed book shows the reader chapter and selected verse`() {
        val reader = readerAt(book = Book(40, "మత్తయి సువార్త"), chapter = 2, verses = listOf(1, 2, 3))
        val picker =
            PickerState.Chapters(
                book = Book(1, "ఆదికాండము"),
                chapterNumbers = listOf(1, 2),
                selectedChapter = 2,
                verseNumbers = listOf(1),
            )

        val columns = resolvePickerColumns(picker, reader) { bookId -> bookId >= 40 }

        assertEquals(40, columns.book.id)
        assertEquals(2, columns.chapter)
        assertEquals(listOf(1, 2, 3), columns.verses)
        assertEquals(2, columns.selectedVerse)
    }

    private fun readerAt(
        book: Book,
        chapter: Int,
        verses: List<Int>,
    ): ReaderState =
        ReaderState(
            book = book,
            chapterNumber = chapter,
            chapterNumbers = listOf(1, 2),
            verses = verses.map { Verse(it, "text") },
            verseAnchor = 2,
            scrollRequestId = 0L,
            canGoPreviousChapter = true,
            canGoNextChapter = true,
        )
}
