package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VerseIndexTest {

    @Test
    fun `first visible index maps to the verse number at that index`() {
        val verses = listOf(Verse(1, "one"), Verse(2, "two"), Verse(3, "three"))

        assertEquals(2, verseNumberAtListIndex(verses, 1))
    }

    @Test
    fun `out of range index maps to no verse`() {
        val verses = listOf(Verse(1, "one"))

        assertNull(verseNumberAtListIndex(verses, -1))
        assertNull(verseNumberAtListIndex(verses, 1))
        assertNull(verseNumberAtListIndex(emptyList(), 0))
    }
}
