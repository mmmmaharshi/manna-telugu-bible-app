package com.maharshi.mannabible.manna

import android.content.Context
import android.database.sqlite.SQLiteCantOpenDatabaseException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import java.io.File

class RoomBibleTextSource(
    context: Context,
) : BibleTextSource {
    private val appContext = context.applicationContext
    private val database = DatabaseRecovery(
        open = ::openDatabase,
        close = { runCatching { it.close() } },
        delete = { appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME) },
    )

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
        val current = database.current()
        return try {
            block(current.bibleDao())
        } catch (error: SQLiteException) {
            if (!error.isRecoverableCorruption()) throw error
            database.reset(current)
            block(database.current().bibleDao())
        }
    }

    private fun openDatabase(): BibleDatabase {
        val databaseFile = appContext.getDatabasePath(BundledBibleDatabase.DATABASE_NAME)
        if (databaseFile.exists() && !isUsableCopiedDatabase(databaseFile)) {
            appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME)
        }
        var attempted: BibleDatabase? = null
        return try {
            BibleDatabase.create(appContext).also { database ->
                attempted = database
                database.openHelper.writableDatabase
            }
        } catch (_: Exception) {
            runCatching { attempted?.close() }
            appContext.deleteDatabase(BundledBibleDatabase.DATABASE_NAME)
            BibleDatabase.create(appContext).also { it.openHelper.writableDatabase }
        }
    }
}

private fun isUsableCopiedDatabase(file: File): Boolean = runCatching {
    SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
        database.version == BundledBibleDatabase.DATABASE_VERSION &&
            database.hasRow("SELECT 1 FROM books LIMIT 1") &&
            database.hasRow("SELECT 1 FROM verses LIMIT 1")
    }
}.getOrDefault(false)

private fun SQLiteDatabase.hasRow(sql: String): Boolean =
    rawQuery(sql, null).use { it.moveToFirst() }

private fun SQLiteException.isRecoverableCorruption(): Boolean =
    this is SQLiteDatabaseCorruptException || this is SQLiteCantOpenDatabaseException
