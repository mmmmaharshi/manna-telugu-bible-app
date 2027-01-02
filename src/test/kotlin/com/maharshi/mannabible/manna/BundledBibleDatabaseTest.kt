package com.maharshi.mannabible.manna

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.SQLException

class BundledBibleDatabaseTest {
    private lateinit var databaseFile: File
    private lateinit var connection: Connection

    @Before
    fun setUp() {
        databaseFile = File("src/main/assets", BundledBibleDatabase.ASSET_PATH)
        connection = DriverManager.getConnection("jdbc:sqlite:${databaseFile.absolutePath}")
    }

    @After
    fun tearDown() {
        connection.close()
    }

    @Test
    fun `database version and schema match the Room schema contract`() {
        val schemaFiles =
            File("schemas/com.maharshi.mannabible.manna.BibleDatabase")
                .listFiles { file -> file.extension == "json" }
                .orEmpty()
        val latestSchema = schemaFiles.maxByOrNull { file -> file.nameWithoutExtension.toInt() }
        assertTrue("Expected a Room schema JSON", latestSchema != null)
        val schema = latestSchema!!.readText()
        val schemaVersion =
            Regex(""""version"\s*:\s*(\d+)""")
                .find(schema)
                ?.groupValues
                ?.get(1)
        val schemaHash =
            Regex(""""identityHash"\s*:\s*"([^"]+)"""")
                .find(schema)
                ?.groupValues
                ?.get(1)
        assertEquals(BundledBibleDatabase.DATABASE_VERSION.toString(), schemaVersion)
        assertEquals(
            latestSchema.nameWithoutExtension,
            BundledBibleDatabase.DATABASE_VERSION.toString(),
        )

        connection.createStatement().use { statement ->
            statement.executeQuery("PRAGMA user_version").use { result ->
                assertTrue(result.next())
                assertEquals(BundledBibleDatabase.DATABASE_VERSION, result.getInt(1))
            }
            statement
                .executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name",
                ).use { result ->
                    val tables =
                        buildList {
                            while (result.next()) add(result.getString(1))
                        }
                    assertEquals(listOf("books", "room_master_table", "verses"), tables)
                }
            statement
                .executeQuery(
                    "SELECT identity_hash FROM room_master_table WHERE id = 42",
                ).use { result ->
                    assertTrue(result.next())
                    assertEquals(schemaHash, result.getString(1))
                }
        }
    }

    @Test
    fun `schema enforces foreign key and check constraints and passes integrity checks`() {
        val tableSql =
            query(
                "SELECT sql FROM sqlite_master WHERE type = 'table' AND name IN ('books', 'verses')",
            ) { row -> row.getString(1) }.joinToString("\n")
        assertTrue(tableSql.contains("FOREIGN KEY(book_id) REFERENCES books(id)"))
        assertTrue(tableSql.contains("ON DELETE RESTRICT"))
        assertTrue(tableSql.contains("CHECK (id BETWEEN 1 AND 66)"))
        assertTrue(tableSql.contains("CHECK (chapter >= 1)"))
        assertTrue(tableSql.contains("CHECK (verse >= 1)"))
        assertTrue(tableSql.contains("CHECK (length(trim(text)) > 0)"))

        assertEquals(0, query("PRAGMA foreign_key_check") { 1 }.size)
        assertEquals("ok", query("PRAGMA integrity_check") { row -> row.getString(1) }.single())
    }

    @Test
    fun `schema accepts valid rows and rejects invalid values, duplicates, and parent deletes`() {
        val scratchFile = File.createTempFile("manna-bible-constraints", ".db")
        try {
            File("src/main/assets", BundledBibleDatabase.ASSET_PATH).copyTo(scratchFile, overwrite = true)
            DriverManager.getConnection("jdbc:sqlite:${scratchFile.absolutePath}").use { db ->
                db.createStatement().use { statement ->
                    statement.execute("PRAGMA foreign_keys = ON")
                    statement.executeUpdate(
                        "INSERT INTO verses(book_id, chapter, verse, text) VALUES (66, 22, 22, 'valid')",
                    )
                    statement.executeUpdate(
                        "DELETE FROM verses WHERE book_id = 66 AND chapter = 22 AND verse = 22",
                    )
                }

                assertRejected(db, "INSERT INTO verses(book_id, chapter, verse, text) VALUES (1, 1, 1, 'duplicate')")
                assertRejected(db, "INSERT INTO verses(book_id, chapter, verse, text) VALUES (1, 1, 1, '')")
                assertRejected(db, "INSERT INTO verses(book_id, chapter, verse, text) VALUES (1, 0, 1, 'x')")
                assertRejected(db, "INSERT INTO verses(book_id, chapter, verse, text) VALUES (67, 1, 1, 'x')")
                assertRejected(db, "INSERT INTO books(id, name) VALUES (67, 'x')")
                assertRejected(db, "DELETE FROM books WHERE id = 1")
            }
        } finally {
            scratchFile.delete()
        }
    }

    private fun assertRejected(
        db: Connection,
        sql: String,
    ) {
        val failed =
            try {
                db.createStatement().use { it.executeUpdate(sql) }
                false
            } catch (_: SQLException) {
                true
            }
        assertTrue("Expected SQL to be rejected: $sql", failed)
    }

    @Test
    fun `bundled database contains the whole Bible in canonical order`() {
        val books =
            query("SELECT id, name FROM books ORDER BY id") { row ->
                Book(row.getInt(1), row.getString(2))
            }
        assertEquals(66, books.size)
        assertEquals((1..66).toList(), books.map { it.id })

        val chapters =
            query("SELECT COUNT(DISTINCT book_id || ':' || chapter) FROM verses") { row ->
                row.getInt(1)
            }.single()
        assertEquals(1_189, chapters)
        val verses = query("SELECT COUNT(*) FROM verses") { row -> row.getInt(1) }.single()
        assertEquals(31_102, verses)
    }

    @Test
    fun `book names are Telugu with normalized whitespace`() {
        val names = query("SELECT name FROM books ORDER BY id") { row -> row.getString(1) }

        assertEquals("ఆదికాండము", names.first())
        assertEquals("సమూయేలు మొదటి గ్రంథము", names[8])
        assertEquals("యోహాను సువార్త", names[42])
        assertEquals("ప్రకటన గ్రంథము", names.last())
        assertTrue(
            names.all { name ->
                name.isNotBlank() &&
                    name == name.trim() &&
                    "  " !in name &&
                    '\u00A0' !in name &&
                    name.any { it in '\u0C00'..'\u0C7F' }
            },
        )
    }

    @Test
    fun `chapters and verses are one based and include known references`() {
        val genesisChapters =
            query(
                "SELECT DISTINCT chapter FROM verses WHERE book_id = 1 ORDER BY chapter",
            ) { row -> row.getInt(1) }
        assertEquals((1..50).toList(), genesisChapters)

        val revelationChapters =
            query(
                "SELECT DISTINCT chapter FROM verses WHERE book_id = 66 ORDER BY chapter",
            ) { row -> row.getInt(1) }
        assertEquals((1..22).toList(), revelationChapters)

        val genesisOneOne =
            query(
                "SELECT verse, text FROM verses WHERE book_id = 1 AND chapter = 1 AND verse = 1",
            ) { row -> Verse(row.getInt(1), row.getString(2)) }
        assertEquals(
            listOf(Verse(1, "ఆదియందు దేవుడు భూమ్యాకాశములను సృజించెను.")),
            genesisOneOne,
        )

        val johnThreeSixteen =
            query(
                "SELECT text FROM verses WHERE book_id = 43 AND chapter = 3 AND verse = 16",
            ) { row -> row.getString(1) }.single()
        assertEquals(
            "దేవుడు లోకమును ఎంతో ప్రేమించెను. కాగా ఆయన తన అద్వితీయకుమారునిగా3 " +
                "పుట్టిన వానియందు విశ్వాసముంచు ప్రతివాడును నశింపక నిత్యజీవము " +
                "పొందునట్లు ఆయనను అనుగ్రహించెను.",
            johnThreeSixteen,
        )
    }

    @Test
    fun `every verse has text and the repaired 2 Chronicles verse is present`() {
        val blankCount =
            query("SELECT COUNT(*) FROM verses WHERE TRIM(text) = ''") { row ->
                row.getInt(1)
            }.single()
        assertEquals(0, blankCount)

        val verse27 =
            query(
                "SELECT text FROM verses WHERE book_id = 14 AND chapter = 35 AND verse = 27",
            ) { row -> row.getString(1) }
        assertEquals(
            listOf(
                "అతడు చేసిన సమస్త క్రియలను గూర్చియు ఇశ్రాయేలు యూదారాజుల గ్రంథమందు " +
                    "వ్రాయబడి యున్నది.",
            ),
            verse27,
        )
    }

    private fun <T> query(
        sql: String,
        map: (ResultSet) -> T,
    ): List<T> =
        connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { result ->
                buildList {
                    while (result.next()) add(map(result))
                }
            }
        }
}
