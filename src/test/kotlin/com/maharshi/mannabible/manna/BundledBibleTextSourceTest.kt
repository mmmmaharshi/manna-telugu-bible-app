package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.GZIPInputStream

class BundledBibleTextSourceTest {
    private val source = BundledBibleTextSource {
        File("src/main/assets", BundledBibleTextSource.ASSET_PATH).inputStream()
    }

    @Test
    fun `bundled asset contains the whole Bible in canonical order`() {
        val books = source.books()
        assertEquals(66, books.size)
        assertEquals((1..66).toList(), books.map { it.id })
        assertEquals(1_189, books.sumOf { source.chapters(it.id).size })
        assertEquals(
            31_102,
            books.sumOf { book ->
                source.chapters(book.id).sumOf { chapter ->
                    source.verses(book.id, chapter.number).size
                }
            },
        )
    }

    @Test
    fun `asset header matches the generator script contract`() {
        val script = File("tools/generate_bible_asset.py").readText()
        val scriptHeader = Regex("""ASSET_HEADER = "([^"]+)"""").find(script)?.groupValues?.get(1)
        assertEquals(BundledBibleTextSource.ASSET_HEADER, scriptHeader)

        val assetHeader = GZIPInputStream(
            File("src/main/assets", BundledBibleTextSource.ASSET_PATH).inputStream(),
        ).bufferedReader(Charsets.UTF_8).use { it.readLine() }
        assertEquals(BundledBibleTextSource.ASSET_HEADER, assetHeader)
    }

    @Test
    fun `book names are Telugu with normalized whitespace`() {
        val names = source.books().map { it.name }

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
        assertEquals((1..50).toList(), source.chapters(1).map { it.number })
        assertEquals((1..22).toList(), source.chapters(66).map { it.number })

        val genesisOneOne = source.verse(VerseReference(1, 1, 1))
        assertEquals(
            Verse(1, "ఆదియందు దేవుడు భూమ్యాకాశములను సృజించెను."),
            genesisOneOne,
        )

        val johnThreeSixteen = source.verse(VerseReference(43, 3, 16))
        assertEquals(
            Verse(
                16,
                "దేవుడు లోకమును ఎంతో ప్రేమించెను. కాగా ఆయన తన అద్వితీయకుమారునిగా3 " +
                    "పుట్టిన వానియందు విశ్వాసముంచు ప్రతివాడును నశింపక నిత్యజీవము " +
                    "పొందునట్లు ఆయనను అనుగ్రహించెను.",
            ),
            johnThreeSixteen,
        )

        assertEquals(listOf(1, 2), source.verses(1, 1).take(2).map { it.number })
    }

    @Test
    fun `every verse has text and the repaired 2 Chronicles verse is present`() {
        val blankVerses = source.books().flatMap { book ->
            source.chapters(book.id).flatMap { chapter ->
                source.verses(book.id, chapter.number)
                    .filter { it.text.isBlank() }
                    .map { "${book.name} ${chapter.number}:${it.number}" }
            }
        }
        assertTrue("Blank verses: $blankVerses", blankVerses.isEmpty())

        assertEquals(
            "అతడు చేసిన సమస్త క్రియలను గూర్చియు ఇశ్రాయేలు యూదారాజుల గ్రంథమందు " +
                "వ్రాయబడి యున్నది.",
            source.verse(VerseReference(14, 35, 27))?.text,
        )
    }

    @Test
    fun `missing books chapters and verses return empty or null`() {
        assertEquals(emptyList<Chapter>(), source.chapters(0))
        assertEquals(emptyList<Chapter>(), source.chapters(67))
        assertEquals(emptyList<Verse>(), source.verses(1, 0))
        assertEquals(emptyList<Verse>(), source.verses(1, 51))
        assertNull(source.verse(VerseReference(1, 1, 0)))
        assertNull(source.verse(VerseReference(1, 1, 32)))
        assertNull(source.verse(VerseReference(67, 1, 1)))
    }
}
