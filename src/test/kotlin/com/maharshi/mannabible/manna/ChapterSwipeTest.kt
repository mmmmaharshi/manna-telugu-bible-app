package com.maharshi.mannabible.manna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChapterSwipeTest {
    @Test
    fun `swiping left goes to next chapter`() {
        assertEquals(ChapterSwipe.Next, chapterSwipe(dragX = -200f, threshold = 100f))
    }

    @Test
    fun `swiping right goes to previous chapter`() {
        assertEquals(ChapterSwipe.Previous, chapterSwipe(dragX = 200f, threshold = 100f))
    }

    @Test
    fun `short swipes do nothing`() {
        assertNull(chapterSwipe(dragX = -100f, threshold = 100f))
        assertNull(chapterSwipe(dragX = 99f, threshold = 100f))
        assertNull(chapterSwipe(dragX = 0f, threshold = 100f))
    }
}
