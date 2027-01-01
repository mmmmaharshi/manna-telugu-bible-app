package com.maharshi.mannabible.manna

data class Book(val id: Int, val name: String)

data class Chapter(val bookId: Int, val number: Int)

data class Verse(val number: Int, val text: String)

data class VerseReference(val bookId: Int, val chapter: Int, val verse: Int)

data class Highlight(val reference: VerseReference)

data class ReadingPosition(val bookId: Int, val chapter: Int, val verseAnchor: Int)

enum class ThemeMode { Light, Dark }

const val MIN_VERSE_FONT_SIZE = 12f
const val MAX_VERSE_FONT_SIZE = 28f
const val DEFAULT_VERSE_FONT_SIZE = 18f
const val VERSE_FONT_STEP = 2f
