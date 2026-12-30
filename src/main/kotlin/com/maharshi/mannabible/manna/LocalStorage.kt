package com.maharshi.mannabible.manna

interface LocalStorage {
    fun loadHighlights(): Set<Highlight>

    fun saveHighlights(highlights: Set<Highlight>)

    fun loadReadingPosition(): ReadingPosition?

    fun saveReadingPosition(position: ReadingPosition)

    fun loadThemeMode(): ThemeMode

    fun saveThemeMode(mode: ThemeMode)

    fun loadVerseFontSize(): Float

    fun saveVerseFontSize(size: Float)
}
