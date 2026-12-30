package com.example.composedemo.manna

import java.io.BufferedReader
import java.io.InputStream
import java.util.zip.GZIPInputStream

class BundledBibleTextSource(
    private val openAsset: () -> InputStream,
) : BibleTextSource {
    private val bible: LoadedBible by lazy { loadBible(openAsset) }

    override fun books(): List<Book> = bible.books

    override fun chapters(bookId: Int): List<Chapter> = bible.chapters(bookId)

    override fun verses(bookId: Int, chapter: Int): List<Verse> =
        bible.verses(bookId, chapter)

    override fun verse(reference: VerseReference): Verse? = bible.verse(reference)

    override fun bookCount(): Int = bible.books.size

    override fun chapterCount(): Int = bible.chapterCount

    override fun verseCount(): Int = bible.verseCount

    companion object {
        const val ASSET_PATH = "bible/telugu_bible.bin"
    }
}

private const val ASSET_HEADER = "MANNA-BIBLE-ASSET 1"

private class LoadedBible(private val loadedBooks: List<LoadedBook>) {
    val books: List<Book> = loadedBooks.map { it.book }
    val chapterCount: Int = loadedBooks.sumOf { it.chapters.size }
    val verseCount: Int = loadedBooks.sumOf { book -> book.verses.sumOf { it.size } }

    fun chapters(bookId: Int): List<Chapter> =
        loadedBooks.getOrNull(bookId - 1)?.chapters.orEmpty()

    fun verses(bookId: Int, chapter: Int): List<Verse> =
        loadedBooks.getOrNull(bookId - 1)?.verses?.getOrNull(chapter - 1).orEmpty()

    fun verse(reference: VerseReference): Verse? =
        loadedBooks.getOrNull(reference.bookId - 1)
            ?.verses
            ?.getOrNull(reference.chapter - 1)
            ?.getOrNull(reference.verse - 1)
}

private class LoadedBook(
    val book: Book,
    val chapters: List<Chapter>,
    val verses: List<List<Verse>>,
)

private fun loadBible(openAsset: () -> InputStream): LoadedBible =
    openAsset().use { raw ->
        GZIPInputStream(raw).bufferedReader(Charsets.UTF_8).use(::parseBible)
    }

private fun parseBible(reader: BufferedReader): LoadedBible {
    val header = reader.readLine()
    require(header == ASSET_HEADER) { "Unsupported Bible asset header: $header" }
    val loadedBooks = mutableListOf<LoadedBook>()
    while (true) {
        val bookHeader = reader.readLine() ?: break
        loadedBooks += parseBook(reader, bookHeader, bookId = loadedBooks.size + 1)
    }
    require(loadedBooks.isNotEmpty()) { "Bible asset contains no books" }
    return LoadedBible(loadedBooks)
}

private fun parseBook(reader: BufferedReader, header: String, bookId: Int): LoadedBook {
    val fields = header.split('\t')
    require(fields.size == 2) { "Malformed book header: $header" }
    val name = fields[0]
    val chapterCount = fields[1].toIntOrNull()
    require(chapterCount != null && chapterCount > 0 && name.isNotBlank()) {
        "Malformed book header: $header"
    }
    val chapters = mutableListOf<Chapter>()
    val verses = mutableListOf<List<Verse>>()
    repeat(chapterCount) { index ->
        val chapterNumber = index + 1
        chapters += Chapter(bookId, chapterNumber)
        verses += parseChapter(reader, chapterNumber)
    }
    return LoadedBook(Book(bookId, name), chapters, verses)
}

private fun parseChapter(reader: BufferedReader, chapterNumber: Int): List<Verse> {
    val line = requireNotNull(reader.readLine()) {
        "Bible asset ended before chapter $chapterNumber"
    }
    val fields = line.split('\t')
    val verseCount = fields[0].toIntOrNull()
    require(verseCount != null && verseCount > 0 && fields.size == verseCount + 1) {
        "Malformed chapter $chapterNumber"
    }
    return fields.drop(1).mapIndexed { index, text -> Verse(index + 1, text) }
}
