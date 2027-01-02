package com.maharshi.mannabible.manna

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractionStatesTest {
    @Test
    fun `chapter swipe tracker accumulates drags and resolves once`() {
        val tracker = ChapterSwipeTracker()

        tracker.start()
        tracker.drag(-60f)
        tracker.drag(-60f)
        assertEquals(ChapterSwipe.Next, tracker.end(threshold = 100f))

        tracker.drag(-20f)
        assertNull(tracker.end(threshold = 100f))
    }

    @Test
    fun `chapter swipe tracker start and cancel discard partial drags`() {
        val tracker = ChapterSwipeTracker()

        tracker.drag(-200f)
        tracker.start()
        assertNull(tracker.end(threshold = 100f))

        tracker.drag(200f)
        tracker.cancel()
        tracker.drag(50f)
        assertNull(tracker.end(threshold = 100f))
    }

    @Test
    fun `verse menu keeps its anchor across closed and open states`() {
        val anchor = DpOffset(12.dp, 34.dp)
        val closed = VerseMenuState.Closed()

        val pressed = closed.press(anchor)
        assertEquals(VerseMenuState.Closed(anchor), pressed)

        val opened = pressed.open()
        assertEquals(VerseMenuState.Open(anchor), opened)
        assertEquals(anchor, opened.anchor)

        val moved = opened.press(DpOffset(1.dp, 2.dp))
        assertEquals(VerseMenuState.Open(DpOffset(1.dp, 2.dp)), moved)
        assertEquals(VerseMenuState.Closed(DpOffset(1.dp, 2.dp)), moved.dismiss())
    }

    @Test
    fun `reader scroll sync ignores only the first programmatic emission`() {
        val first = ReaderScrollSync.AwaitingProgrammaticScroll.onScrollEmission()
        assertEquals(ReaderScrollSync.TrackingUserScroll, first.next)
        assertFalse(first.reportAnchor)

        val second = first.next.onScrollEmission()
        assertEquals(ReaderScrollSync.TrackingUserScroll, second.next)
        assertTrue(second.reportAnchor)

        val third = second.next.onScrollEmission()
        assertEquals(ReaderScrollSync.TrackingUserScroll, third.next)
        assertTrue(third.reportAnchor)
    }

    @Test
    fun `picker sheet accepts only one close request`() {
        val closing = PickerSheetPhase.AcceptingSelection.beginClose()
        assertEquals(PickerSheetPhase.Closing, closing)
        assertNull(PickerSheetPhase.Closing.beginClose())
    }
}
