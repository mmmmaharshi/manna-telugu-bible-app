package com.maharshi.mannabible.manna

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

class SqliteBibleTextSource(
    private val context: Context,
) : BibleTextSource {
    private val database: SQLiteDatabase by lazy { openBibleDatabase(context) }

    override fun books(): List<Book> =
        database.rawQuery("SELECT id, name FROM books ORDER BY id", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(Book(cursor.getInt(0), cursor.getString(1)))
                }
            }
        }

    override fun chapters(bookId: Int): List<Chapter> =
        database.rawQuery(
            "SELECT DISTINCT chapter FROM verses WHERE book_id = ? ORDER BY chapter",
            arrayOf(bookId.toString()),
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(Chapter(bookId, cursor.getInt(0)))
                }
            }
        }

    override fun verses(bookId: Int, chapter: Int): List<Verse> =
        database.rawQuery(
            "SELECT verse, text FROM verses WHERE book_id = ? AND chapter = ? ORDER BY verse",
            arrayOf(bookId.toString(), chapter.toString()),
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(Verse(cursor.getInt(0), cursor.getString(1)))
                }
            }
        }

    override fun verse(reference: VerseReference): Verse? =
        database.rawQuery(
            "SELECT verse, text FROM verses WHERE book_id = ? AND chapter = ? AND verse = ?",
            arrayOf(
                reference.bookId.toString(),
                reference.chapter.toString(),
                reference.verse.toString(),
            ),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                Verse(cursor.getInt(0), cursor.getString(1))
            } else {
                null
            }
        }
}

private fun openBibleDatabase(context: Context): SQLiteDatabase {
    val databaseFile = context.getDatabasePath(BundledBibleDatabase.DATABASE_NAME)
    if (isCurrentDatabase(databaseFile)) {
        return openReadOnly(databaseFile)
    }
    extractDatabase(context, databaseFile)
    val database = openReadOnly(databaseFile)
    check(database.version == BundledBibleDatabase.DATABASE_VERSION) {
        "Unsupported Bible database version: ${database.version}"
    }
    return database
}

private fun isCurrentDatabase(file: File): Boolean {
    if (!file.isFile) return false
    val database = runCatching { openReadOnly(file) }.getOrNull() ?: return false
    return try {
        database.version == BundledBibleDatabase.DATABASE_VERSION
    } finally {
        database.close()
    }
}

private fun extractDatabase(context: Context, databaseFile: File) {
    databaseFile.parentFile?.mkdirs()
    val tempFile = File(databaseFile.parentFile, "${databaseFile.name}.tmp")
    context.assets.open(BundledBibleDatabase.ASSET_PATH).use { input ->
        tempFile.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    databaseFile.delete()
    check(tempFile.renameTo(databaseFile)) {
        "Could not move extracted Bible database into place"
    }
}

private fun openReadOnly(file: File): SQLiteDatabase =
    SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
