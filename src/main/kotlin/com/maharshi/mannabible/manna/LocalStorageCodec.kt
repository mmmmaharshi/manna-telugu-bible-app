package com.maharshi.mannabible.manna

import kotlin.math.roundToInt

object LocalStorageCodec {
    fun encodeHighlights(highlights: Set<Highlight>): String =
        highlights
            .map { it.reference }
            .sortedWith(compareBy({ it.bookId }, { it.chapter }, { it.verse }))
            .joinToString(ENTRY_SEPARATOR) { reference ->
                listOf(reference.bookId, reference.chapter, reference.verse)
                    .joinToString(FIELD_SEPARATOR)
            }

    fun decodeHighlights(raw: String?): Set<Highlight> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(ENTRY_SEPARATOR)
            .mapNotNull(::decodeReference)
            .map(::Highlight)
            .toSet()
    }

    fun encodeReadingPosition(position: ReadingPosition): String =
        listOf(position.bookId, position.chapter, position.verseAnchor)
            .joinToString(FIELD_SEPARATOR)

    fun decodeReadingPosition(raw: String?): ReadingPosition? {
        if (raw.isNullOrBlank()) return null
        val position = parseStoredReference(raw) ?: return null
        return ReadingPosition(position.bookId, position.chapter, position.verse)
    }

    fun encodeThemeMode(mode: ThemeMode): String = mode.name

    fun decodeThemeMode(raw: String?): ThemeMode =
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.Light

    fun decodeVerseFontSize(raw: Any?): Float {
        val value = when (raw) {
            is Number -> raw.toFloat()
            is String -> raw.trim().toFloatOrNull()
            else -> null
        }
        if (value == null || !value.isFinite()) return DEFAULT_VERSE_FONT_SIZE
        val clamped = value.coerceIn(MIN_VERSE_FONT_SIZE, MAX_VERSE_FONT_SIZE)
        val steps = ((clamped - MIN_VERSE_FONT_SIZE) / VERSE_FONT_STEP).roundToInt()
        return (MIN_VERSE_FONT_SIZE + steps * VERSE_FONT_STEP)
            .coerceIn(MIN_VERSE_FONT_SIZE, MAX_VERSE_FONT_SIZE)
    }

    private fun decodeReference(raw: String): VerseReference? {
        val reference = parseStoredReference(raw) ?: return null
        return VerseReference(reference.bookId, reference.chapter, reference.verse)
    }

    private fun parseStoredReference(raw: String): StoredReference? {
        val fields = raw.split(FIELD_SEPARATOR)
        if (fields.size != 3) return null
        val bookId = fields[0].toPositiveIntOrNull() ?: return null
        val chapter = fields[1].toPositiveIntOrNull() ?: return null
        val verse = fields[2].toPositiveIntOrNull() ?: return null
        return StoredReference(bookId, chapter, verse)
    }

    private fun String.toPositiveIntOrNull(): Int? = toIntOrNull()?.takeIf { it > 0 }

    private data class StoredReference(val bookId: Int, val chapter: Int, val verse: Int)

    private const val FIELD_SEPARATOR = ","
    private const val ENTRY_SEPARATOR = ";"
}
