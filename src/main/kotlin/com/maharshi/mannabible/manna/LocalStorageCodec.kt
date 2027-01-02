package com.maharshi.mannabible.manna

object LocalStorageCodec {
    fun encodeHighlights(highlights: Set<VerseReference>): String =
        highlights
            .sortedWith(compareBy({ it.bookId }, { it.chapter }, { it.verse }))
            .joinToString(ENTRY_SEPARATOR) { reference ->
                listOf(reference.bookId, reference.chapter, reference.verse)
                    .joinToString(FIELD_SEPARATOR)
            }

    fun decodeHighlights(raw: String?): Set<VerseReference> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw
            .split(ENTRY_SEPARATOR)
            .mapNotNull(::parseStoredReference)
            .toSet()
    }

    fun encodeReadingPosition(position: ReadingPosition): String =
        listOf(position.bookId, position.chapter, position.verseAnchor)
            .joinToString(FIELD_SEPARATOR)

    fun decodeReadingPosition(raw: String?): ReadingPosition? {
        if (raw.isNullOrBlank()) return null
        val reference = parseStoredReference(raw) ?: return null
        return ReadingPosition(reference.bookId, reference.chapter, reference.verse)
    }

    fun encodeThemeMode(mode: ThemeMode): String = mode.name

    fun decodeThemeMode(raw: String?): ThemeMode = ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.Light

    fun decodeVerseFontSize(raw: Any?): Float {
        val value =
            when (raw) {
                is Number -> raw.toFloat()
                is String -> raw.trim().toFloatOrNull()
                else -> null
            }
        if (value == null) return DEFAULT_VERSE_FONT_SIZE
        return normalizeVerseFontSize(value)
    }

    private fun parseStoredReference(raw: String): VerseReference? {
        val fields = raw.split(FIELD_SEPARATOR)
        if (fields.size != 3) return null
        val bookId = fields[0].toPositiveIntOrNull() ?: return null
        val chapter = fields[1].toPositiveIntOrNull() ?: return null
        val verse = fields[2].toPositiveIntOrNull() ?: return null
        return VerseReference(bookId, chapter, verse)
    }

    private fun String.toPositiveIntOrNull(): Int? = toIntOrNull()?.takeIf { it > 0 }

    private const val FIELD_SEPARATOR = ","
    private const val ENTRY_SEPARATOR = ";"
}
