package com.maharshi.mannabible.manna

import android.content.Context

class SharedPreferencesLocalStorage(
    context: Context,
) : LocalStorage {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun loadHighlights(): Set<VerseReference> = LocalStorageCodec.decodeHighlights(preferences.getString(KEY_HIGHLIGHTS, null))

    override fun saveHighlights(highlights: Set<VerseReference>) {
        preferences
            .edit()
            .putString(KEY_HIGHLIGHTS, LocalStorageCodec.encodeHighlights(highlights))
            .apply()
    }

    override fun loadReadingPosition(): ReadingPosition? =
        LocalStorageCodec.decodeReadingPosition(preferences.getString(KEY_READING_POSITION, null))

    override fun saveReadingPosition(position: ReadingPosition) {
        preferences
            .edit()
            .putString(KEY_READING_POSITION, LocalStorageCodec.encodeReadingPosition(position))
            .apply()
    }

    override fun loadThemeMode(): ThemeMode = LocalStorageCodec.decodeThemeMode(preferences.getString(KEY_THEME_MODE, null))

    override fun saveThemeMode(mode: ThemeMode) {
        preferences
            .edit()
            .putString(KEY_THEME_MODE, LocalStorageCodec.encodeThemeMode(mode))
            .apply()
    }

    override fun loadVerseFontSize(): Float {
        val raw = preferences.all[KEY_VERSE_FONT_SIZE]
        return when (raw) {
            is Number -> LocalStorageCodec.decodeVerseFontSize(raw)
            is String -> LocalStorageCodec.decodeVerseFontSize(raw)
            else -> LocalStorageCodec.decodeVerseFontSize(null)
        }
    }

    override fun saveVerseFontSize(size: Float) {
        preferences
            .edit()
            .putFloat(KEY_VERSE_FONT_SIZE, size)
            .apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "manna_local_storage"
        const val KEY_HIGHLIGHTS = "highlights"
        const val KEY_READING_POSITION = "reading_position"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_VERSE_FONT_SIZE = "verse_font_size"
    }
}
