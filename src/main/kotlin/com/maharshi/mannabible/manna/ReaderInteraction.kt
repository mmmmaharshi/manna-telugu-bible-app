package com.maharshi.mannabible.manna

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

internal enum class ChapterSwipe { Previous, Next }

internal fun chapterSwipe(
    dragX: Float,
    threshold: Float,
): ChapterSwipe? =
    when {
        dragX < -threshold -> ChapterSwipe.Next
        dragX > threshold -> ChapterSwipe.Previous
        else -> null
    }

internal class ChapterSwipeTracker {
    private var dragX = 0f

    fun start() {
        dragX = 0f
    }

    fun drag(amount: Float) {
        dragX += amount
    }

    fun end(threshold: Float): ChapterSwipe? {
        val swipe = chapterSwipe(dragX, threshold)
        dragX = 0f
        return swipe
    }

    fun cancel() {
        dragX = 0f
    }
}

internal val DefaultVerseMenuAnchor = DpOffset(16.dp, 16.dp)

internal sealed interface VerseMenuState {
    val anchor: DpOffset

    data class Closed(
        override val anchor: DpOffset = DefaultVerseMenuAnchor,
    ) : VerseMenuState

    data class Open(
        override val anchor: DpOffset = DefaultVerseMenuAnchor,
    ) : VerseMenuState

    fun press(offset: DpOffset): VerseMenuState =
        when (this) {
            is Closed -> Closed(offset)
            is Open -> Open(offset)
        }

    fun open(): Open = Open(anchor)

    fun dismiss(): Closed = Closed(anchor)
}

internal sealed interface ReaderScrollSync {
    data object AwaitingProgrammaticScroll : ReaderScrollSync

    data object TrackingUserScroll : ReaderScrollSync

    fun onScrollEmission(): ScrollEmission =
        when (this) {
            AwaitingProgrammaticScroll -> ScrollEmission(TrackingUserScroll, reportAnchor = false)
            TrackingUserScroll -> ScrollEmission(TrackingUserScroll, reportAnchor = true)
        }
}

internal data class ScrollEmission(
    val next: ReaderScrollSync,
    val reportAnchor: Boolean,
)

internal fun verseShareText(
    bookName: String,
    chapter: Int,
    verse: Verse,
): String = "${referenceLabel(bookName, chapter, verse.number)}\n${verse.text}"
