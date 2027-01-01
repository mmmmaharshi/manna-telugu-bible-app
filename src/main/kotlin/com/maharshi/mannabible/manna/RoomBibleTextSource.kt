package com.maharshi.mannabible.manna

import android.content.Context
import android.database.sqlite.SQLiteDatabase

class RoomBibleTextSource(
    context: Context,
) : BibleTextSource {
    private val appContext = context.applicationContext
    private val dao: BibleDao by lazy { openDatabase().bibleDao() }

    override suspend fun books(): List<Book> =
        dao.books().map { Book(it.id, it.name) }

    override suspend fun chapters(bookId: Int): List<Chapter> =
        dao.chapters(bookId).map { Chapter(bookId, it.chapter) }

    override suspend fun verses(bookId: Int, chapter: Int): List<Verse> =
        dao.verses(bookId, chapter).map { Verse(it.verse, it.text) }

    override suspend fun verse(reference: VerseReference): Verse? =
        dao.verse(reference.bookId, reference.chapter, reference.verse)
            ?.let { Verse(it.verse, it.text) }

    override suspend fun verses(references: List<VerseReference>): Map<VerseReference, String> =
        dao.versesForReferences(references).associate { row ->
            VerseReference(row.bookId, row.chapter, row.verse) to row.text
        }

    private fun openDatabase(): BibleDatabase {
        val databaseFile = appContext.getDatabasePath(BundledBibleDatabase.DATABASE_NAME)
        if (databaseFile.exists() && !isValidDatabase(databaseFile)) {
            appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME)
        }
        return try {
            BibleDatabase.create(appContext).also { it.openHelper.writableDatabase }
        } catch (_: Exception) {
            appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME)
            BibleDatabase.create(appContext).also { it.openHelper.writableDatabase }
        }
    }
}

private fun isValidDatabase(file: java.io.File): Boolean =
    runCatching {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.version == BundledBibleDatabase.DATABASE_VERSION &&
                database.rawQuery("SELECT COUNT(*) FROM books", null).use { cursor ->
                    cursor.moveToFirst() && cursor.getInt(0) == 66
                }
        }
    }.getOrDefault(false)
