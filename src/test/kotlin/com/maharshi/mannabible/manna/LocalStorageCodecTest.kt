package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalStorageCodecTest {
    @Test
    fun `highlights survive encode and decode`() {
        val highlights =
            setOf(
                VerseReference(1, 1, 1),
                VerseReference(66, 22, 21),
            )

        val decoded =
            LocalStorageCodec.decodeHighlights(
                LocalStorageCodec.encodeHighlights(highlights),
            )

        assertEquals(highlights, decoded)
    }

    @Test
    fun `reading position survives encode and decode`() {
        val position = ReadingPosition(43, 3, 16)

        val decoded =
            LocalStorageCodec.decodeReadingPosition(
                LocalStorageCodec.encodeReadingPosition(position),
            )

        assertEquals(position, decoded)
    }

    @Test
    fun `empty storage decodes to no highlights and no reading position`() {
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights(null))
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights(""))
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights("   "))
        assertNull(LocalStorageCodec.decodeReadingPosition(null))
        assertNull(LocalStorageCodec.decodeReadingPosition(""))
        assertNull(LocalStorageCodec.decodeReadingPosition("   "))
    }

    @Test
    fun `empty highlights round trip stays empty`() {
        val encoded = LocalStorageCodec.encodeHighlights(emptySet())

        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights(encoded))
    }

    @Test
    fun `corrupt highlights fall back to no highlights`() {
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights("not a highlight"))
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights("1"))
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights(",,,"))
        assertEquals(emptySet<VerseReference>(), LocalStorageCodec.decodeHighlights("1,0,1"))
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
    fun `verse font size decodes finite values and snaps to steps`() {
        assertEquals(18f, LocalStorageCodec.decodeVerseFontSize(null), 0f)
        assertEquals(18f, LocalStorageCodec.decodeVerseFontSize(""), 0f)
        assertEquals(18f, LocalStorageCodec.decodeVerseFontSize("abc"), 0f)
        assertEquals(18f, LocalStorageCodec.decodeVerseFontSize(Float.NaN), 0f)
        assertEquals(18f, LocalStorageCodec.decodeVerseFontSize(Float.POSITIVE_INFINITY), 0f)
        assertEquals(12f, LocalStorageCodec.decodeVerseFontSize(-5f), 0f)
        assertEquals(28f, LocalStorageCodec.decodeVerseFontSize(100f), 0f)
        assertEquals(16f, LocalStorageCodec.decodeVerseFontSize(15.4f), 0f)
        assertEquals(20f, LocalStorageCodec.decodeVerseFontSize("19.6"), 0f)
        assertEquals(24f, LocalStorageCodec.decodeVerseFontSize(23.8f), 0f)
    }

    @Test
    fun `missing or corrupt theme mode falls back to light`() {
        assertEquals(ThemeMode.Light, LocalStorageCodec.decodeThemeMode(null))
        assertEquals(ThemeMode.Light, LocalStorageCodec.decodeThemeMode(""))
        assertEquals(ThemeMode.Light, LocalStorageCodec.decodeThemeMode("neon"))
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
