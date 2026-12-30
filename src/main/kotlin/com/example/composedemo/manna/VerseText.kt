package com.example.composedemo.manna

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

internal fun buildVerseText(verse: Verse, numberStyle: SpanStyle): AnnotatedString =
    buildAnnotatedString {
        pushStyle(numberStyle)
        append(verse.number.toString())
        pop()
        append(" ")
        append(verse.text)
    }
