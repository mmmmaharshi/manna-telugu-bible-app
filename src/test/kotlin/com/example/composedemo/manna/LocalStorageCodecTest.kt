package com.example.composedemo.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalStorageCodecTest {

    @Test
    fun `highlights survive encode and decode`() {
        val highlights = setOf(
            Highlight(VerseReference(1, 1, 1)),
            Highlight(VerseReference(66, 22, 21)),
        )

        val decoded = LocalStorageCodec.decodeHighlights(
            LocalStorageCodec.encodeHighlights(highlights),
        )

        assertEquals(highlights, decoded)
    }

    @Test
    fun `reading position survives encode and decode`() {
        val position = ReadingPosition(43, 3, 16)

        val decoded = LocalStorageCodec.decodeReadingPosition(
            LocalStorageCodec.encodeReadingPosition(position),
        )

        assertEquals(position, decoded)
    }

    @Test
    fun `empty storage decodes to no highlights and no reading position`() {
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights(null))
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights(""))
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights("   "))
        assertNull(LocalStorageCodec.decodeReadingPosition(null))
        assertNull(LocalStorageCodec.decodeReadingPosition(""))
        assertNull(LocalStorageCodec.decodeReadingPosition("   "))
    }

    @Test
    fun `empty highlights round trip stays empty`() {
        val encoded = LocalStorageCodec.encodeHighlights(emptySet())

        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights(encoded))
    }

    @Test
    fun `corrupt highlights fall back to no highlights`() {
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights("not a highlight"))
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights("1"))
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights(",,,"))
        assertEquals(emptySet<Highlight>(), LocalStorageCodec.decodeHighlights("1,0,1"))
    }

    @Test
    fun `theme mode survives encode and decode`() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(
                mode,
                LocalStorageCodec.decodeThemeMode(LocalStorageCodec.encodeThemeMode(mode)),
            )
        }
    }

    @Test
    fun `missing or corrupt theme mode falls back to system`() {
        assertEquals(ThemeMode.System, LocalStorageCodec.decodeThemeMode(null))
        assertEquals(ThemeMode.System, LocalStorageCodec.decodeThemeMode(""))
        assertEquals(ThemeMode.System, LocalStorageCodec.decodeThemeMode("neon"))
    }

    @Test
    fun `corrupt reading positions fall back to null`() {
        assertNull(LocalStorageCodec.decodeReadingPosition("not a position"))
        assertNull(LocalStorageCodec.decodeReadingPosition("1,2"))
        assertNull(LocalStorageCodec.decodeReadingPosition("1,2,3,4"))
        assertNull(LocalStorageCodec.decodeReadingPosition("1,0,1"))
        assertNull(LocalStorageCodec.decodeReadingPosition("1,x,1"))
    }
}
