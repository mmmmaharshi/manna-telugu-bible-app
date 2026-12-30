package com.example.composedemo.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReaderPositionTest {

    @Test
    fun `first visible index maps to the verse number at that index`() {
        val verses = listOf(Verse(1, "one"), Verse(2, "two"), Verse(3, "three"))

        assertEquals(2, verseNumberAt(verses, 1))
    }

    @Test
    fun `out of range index maps to no verse`() {
        val verses = listOf(Verse(1, "one"))

        assertNull(verseNumberAt(verses, -1))
        assertNull(verseNumberAt(verses, 1))
        assertNull(verseNumberAt(emptyList(), 0))
    }
}
