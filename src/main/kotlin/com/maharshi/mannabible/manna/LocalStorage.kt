package com.maharshi.mannabible.manna

interface LocalStorage {
    fun loadHighlights(): Set<VerseReference>

    fun saveHighlights(highlights: Set<VerseReference>)

    fun loadReadingPosition(): ReadingPosition?

    fun saveReadingPosition(position: ReadingPosition)

    fun loadThemeMode(): ThemeMode

    fun saveThemeMode(mode: ThemeMode)

    fun loadVerseFontSize(): Float

    fun saveVerseFontSize(size: Float)
}
