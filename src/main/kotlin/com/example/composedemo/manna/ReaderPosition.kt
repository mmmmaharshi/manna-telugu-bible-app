package com.example.composedemo.manna

fun verseNumberAt(verses: List<Verse>, index: Int): Int? =
    verses.getOrNull(index)?.number
