package com.maharshi.mannabible.manna

sealed interface AppState {
    data object Loading : AppState

    data object Error : AppState

    data class Ready(
        val books: List<Book>,
        val reader: ReaderState,
        val highlights: List<HighlightRow>,
        val activeScreen: ActiveScreen,
    ) : AppState {
        val highlightedReferences: Set<VerseReference>
            get() = highlights.mapTo(mutableSetOf()) { it.reference }
    }
}

data class ReaderState(
    val book: Book,
    val chapterNumber: Int,
    val chapterNumbers: List<Int>,
    val verses: List<Verse>,
    val verseAnchor: Int,
    val scrollRequestId: Long,
    val canGoPreviousChapter: Boolean,
    val canGoNextChapter: Boolean,
)

data class HighlightRow(
    val reference: VerseReference,
    val bookName: String,
    val text: String,
) {
    val referenceLabel: String
        get() = referenceLabel(bookName, reference.chapter, reference.verse)
}

sealed interface ActiveScreen {
    data class Reader(
        val picker: PickerState = PickerState.Closed,
    ) : ActiveScreen

    data object Highlights : ActiveScreen

    data object Settings : ActiveScreen

    data object About : ActiveScreen
}

sealed interface PickerState {
    data object Closed : PickerState

    sealed interface Open : PickerState

    data object Books : Open

    data class Chapters(
        val book: Book,
        val chapterNumbers: List<Int>,
        val selectedChapter: Int,
        val verseNumbers: List<Int>,
    ) : Open
}
