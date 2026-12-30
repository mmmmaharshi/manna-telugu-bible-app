package com.example.composedemo.manna

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class VerseTextTest {
    @Test
    fun `verse number is inline before the verse text`() {
        val text = buildVerseText(
            verse = Verse(12, "verse text"),
            numberStyle = SpanStyle(color = Color.Red),
        )

        assertEquals("12 verse text", text.text)
        val numberSpan = text.spanStyles.single()
        assertEquals(0, numberSpan.start)
        assertEquals(2, numberSpan.end)
        assertEquals(Color.Red, numberSpan.item.color)
    }
}
