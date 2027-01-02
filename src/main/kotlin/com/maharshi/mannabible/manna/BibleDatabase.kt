package com.maharshi.mannabible.manna

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery

@Entity(tableName = "books")
data class BibleBookEntity(
    @PrimaryKey val id: Int,
    val name: String,
)

@Entity(
    tableName = "verses",
    primaryKeys = ["book_id", "chapter", "verse"],
    foreignKeys = [
        ForeignKey(
            entity = BibleBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.NO_ACTION,
        ),
    ],
)
data class BibleVerseEntity(
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

internal const val SQLITE_MAX_BIND_PARAMETERS = 999
private const val BIND_PARAMETERS_PER_VERSE_REFERENCE = 3
internal const val VERSE_REFERENCE_BATCH_SIZE =
    SQLITE_MAX_BIND_PARAMETERS / BIND_PARAMETERS_PER_VERSE_REFERENCE

internal fun List<VerseReference>.batchedForSqlite(): List<List<VerseReference>> = chunked(VERSE_REFERENCE_BATCH_SIZE)

data class BibleVerseReferenceRow(
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

@Dao
interface BibleDao {
    @Query("SELECT id, name FROM books ORDER BY id")
    suspend fun books(): List<Book>

    @Query("SELECT DISTINCT chapter FROM verses WHERE book_id = :bookId ORDER BY chapter")
    suspend fun chapters(bookId: Int): List<Int>

    @Query(
        "SELECT verse AS number, text FROM verses " +
            "WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse",
    )
    suspend fun verses(
        bookId: Int,
        chapter: Int,
    ): List<Verse>

    @Query(
        "SELECT verse AS number, text FROM verses " +
            "WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse",
    )
    suspend fun verse(
        bookId: Int,
        chapter: Int,
        verse: Int,
    ): Verse?

    @RawQuery
    suspend fun versesForReferences(query: SupportSQLiteQuery): List<BibleVerseReferenceRow>

    suspend fun versesForReferences(references: List<VerseReference>): List<BibleVerseReferenceRow> {
        if (references.isEmpty()) {
            return emptyList()
        }
        val placeholders = references.joinToString(",") { "(?,?,?)" }
        val args =
            references
                .flatMap { reference ->
                    listOf(reference.bookId, reference.chapter, reference.verse)
                }.toTypedArray()
        return versesForReferences(
            SimpleSQLiteQuery(
                "SELECT book_id, chapter, verse, text FROM verses " +
                    "WHERE (book_id, chapter, verse) IN (VALUES $placeholders)",
                args,
            ),
        )
    }
}

@Database(
    entities = [BibleBookEntity::class, BibleVerseEntity::class],
    version = BundledBibleDatabase.DATABASE_VERSION,
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        fun create(context: Context): BibleDatabase =
            Room
                .databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    BundledBibleDatabase.DATABASE_NAME,
                ).createFromAsset(BundledBibleDatabase.ASSET_PATH)
                .build()
    }
}
