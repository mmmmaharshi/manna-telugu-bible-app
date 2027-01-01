package com.maharshi.mannabible.manna

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import java.io.File

class RoomBibleTextSource(
    context: Context,
) : BibleTextSource {
    private val appContext = context.applicationContext
    private val databaseLock = Any()
    private var database: BibleDatabase? = null

    override suspend fun books(): List<Book> = query { dao ->
        dao.books().map { Book(it.id, it.name) }
    }

    override suspend fun chapters(bookId: Int): List<Chapter> = query { dao ->
        dao.chapters(bookId).map { Chapter(bookId, it.chapter) }
    }

    override suspend fun verses(bookId: Int, chapter: Int): List<Verse> = query { dao ->
        dao.verses(bookId, chapter).map { Verse(it.verse, it.text) }
    }

    override suspend fun verse(reference: VerseReference): Verse? = query { dao ->
        dao.verse(reference.bookId, reference.chapter, reference.verse)
            ?.let { Verse(it.verse, it.text) }
    }

    override suspend fun verses(references: List<VerseReference>): Map<VerseReference, String> {
        if (references.isEmpty()) return emptyMap()
        return query { dao ->
            references.batchedForSqlite()
                .flatMap { batch -> dao.versesForReferences(batch) }
                .associate { row ->
                    VerseReference(row.bookId, row.chapter, row.verse) to row.text
                }
        }
    }

    private suspend fun <T> query(block: suspend (BibleDao) -> T): T {
        val current = currentDatabase()
        return try {
            block(current.bibleDao())
        } catch (_: SQLiteException) {
            resetDatabase(current)
            block(currentDatabase().bibleDao())
        }
    }

    private fun currentDatabase(): BibleDatabase =
        database ?: synchronized(databaseLock) {
            database ?: openDatabase().also { database = it }
        }

    private fun resetDatabase(broken: BibleDatabase) {
        synchronized(databaseLock) {
            if (database === broken) database = null
            runCatching { broken.close() }
            appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME)
        }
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

private fun isValidDatabase(file: File): Boolean =
    runCatching {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.version == BundledBibleDatabase.DATABASE_VERSION &&
                database.isHealthy() &&
                database.rawQuery("SELECT COUNT(*) FROM books", null).use { cursor ->
                    cursor.moveToFirst() && cursor.getInt(0) == 66
                }
        }
    }.getOrDefault(false)

private fun SQLiteDatabase.isHealthy(): Boolean =
    rawQuery("PRAGMA quick_check", null).use { cursor ->
        cursor.moveToFirst() && cursor.getString(0) == "ok"
    }

