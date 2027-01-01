package com.maharshi.mannabible.manna

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "books")
data class BibleBookEntity(
    @PrimaryKey val id: Int,
    val name: String,
)

@Entity(tableName = "verses", primaryKeys = ["book_id", "chapter", "verse"])
data class BibleVerseEntity(
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

data class BibleChapterRow(val chapter: Int)

data class BibleVerseRow(val verse: Int, val text: String)

@Dao
interface BibleDao {
    @Query("SELECT id, name FROM books ORDER BY id")
    fun books(): List<BibleBookEntity>

    @Query("SELECT DISTINCT chapter FROM verses WHERE book_id = :bookId ORDER BY chapter")
    fun chapters(bookId: Int): List<BibleChapterRow>

    @Query(
        "SELECT verse, text FROM verses " +
            "WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse",
    )
    fun verses(bookId: Int, chapter: Int): List<BibleVerseRow>

    @Query(
        "SELECT verse, text FROM verses " +
            "WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse",
    )
    fun verse(bookId: Int, chapter: Int, verse: Int): BibleVerseRow?
}

@Database(
    entities = [BibleBookEntity::class, BibleVerseEntity::class],
    version = BundledBibleDatabase.DATABASE_VERSION,
    exportSchema = false,
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        fun create(context: Context): BibleDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BibleDatabase::class.java,
                BundledBibleDatabase.DATABASE_NAME,
            )
                .createFromAsset(BundledBibleDatabase.ASSET_PATH)
                // Queries are small, synchronous lookups kept compatible with the existing state controller.
                .allowMainThreadQueries()
                .build()
    }
}
