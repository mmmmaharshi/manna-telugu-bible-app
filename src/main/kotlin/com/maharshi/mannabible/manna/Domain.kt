package com.maharshi.mannabible.manna

import kotlin.math.roundToInt

data class Book(
    val id: Int,
    val name: String,
)

data class Verse(
    val number: Int,
    val text: String,
)

data class VerseReference(
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
)

data class ReadingPosition(
    val bookId: Int,
    val chapter: Int,
    val verseAnchor: Int,
)

fun referenceLabel(
    bookName: String,
    chapter: Int,
    verse: Int,
): String = "$bookName $chapter:$verse"

enum class ThemeMode { Light, Dark }

const val MIN_VERSE_FONT_SIZE = 12f
const val MAX_VERSE_FONT_SIZE = 28f
const val DEFAULT_VERSE_FONT_SIZE = 18f
const val VERSE_FONT_STEP = 2f
const val OLD_TESTAMENT_LAST_BOOK_ID = 39
val VERSE_FONT_SIZE_STEPS = ((MAX_VERSE_FONT_SIZE - MIN_VERSE_FONT_SIZE) / VERSE_FONT_STEP).toInt() - 1

fun normalizeVerseFontSize(size: Float): Float {
    if (!size.isFinite()) {
        return DEFAULT_VERSE_FONT_SIZE
    }
    val clamped = size.coerceIn(MIN_VERSE_FONT_SIZE, MAX_VERSE_FONT_SIZE)
    val steps = ((clamped - MIN_VERSE_FONT_SIZE) / VERSE_FONT_STEP).roundToInt()
    return (MIN_VERSE_FONT_SIZE + steps * VERSE_FONT_STEP)
        .coerceIn(MIN_VERSE_FONT_SIZE, MAX_VERSE_FONT_SIZE)
}
