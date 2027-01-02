package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Test

class VerseShareTextTest {
    @Test
    fun shareTextPlacesReferenceBeforeVerseText() {
        val text =
            verseShareText(
                bookName = "ప్రసంగి",
                chapter = 10,
                verse = Verse(4, "ఏలువాడు నీమీద కోపపడినయెడల"),
            )

        assertEquals(
            "ప్రసంగి 10:4\nఏలువాడు నీమీద కోపపడినయెడల",
            text,
        )
    }
}
