package com.maharshi.mannabible.manna

fun verseNumberAtListIndex(verses: List<Verse>, index: Int): Int? =
    verses.getOrNull(index)?.number
