package com.maharshi.mannabible.manna

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState.Open,
    books: List<Book>,
    reader: ReaderState,
    onSelectBook: (Int) -> Unit,
    onBrowseChapter: (Int, Int) -> Unit,
    onSelectVerse: (Int, Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
    var testament by rememberSaveable { mutableStateOf(TestamentFilter.All) }
    var phase by remember { mutableStateOf<PickerSheetPhase>(PickerSheetPhase.AcceptingSelection) }
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        sheetState = sheetState,
    ) {
        ThreeColumnPicker(
            picker = picker,
            books = books,
            reader = reader,
            testament = testament,
            onTestamentChange = { testament = it },
            onSelectBook = onSelectBook,
            onBrowseChapter = onBrowseChapter,
            onSelectVerse = { bookId, chapter, verse ->
                val nextPhase = phase.beginClose()
                if (nextPhase != null) {
                    phase = nextPhase
                    scope.launch {
                        sheetState.hide()
                        onSelectVerse(bookId, chapter, verse)
                    }
                }
            },
        )
    }
}

internal sealed interface PickerSheetPhase {
    data object AcceptingSelection : PickerSheetPhase

    data object Closing : PickerSheetPhase

    fun beginClose(): PickerSheetPhase? =
        when (this) {
            AcceptingSelection -> Closing
            Closing -> null
        }
}

private val PickerRowHeight = 56.dp

internal data class PickerColumns(
    val book: Book,
    val chapters: List<Int>,
    val chapter: Int,
    val verses: List<Int>,
    val selectedVerse: Int?,
)

internal fun resolvePickerColumns(
    picker: PickerState.Open,
    reader: ReaderState,
    isBookVisible: (Int) -> Boolean,
): PickerColumns {
    val readerColumns =
        PickerColumns(
            book = reader.book,
            chapters = reader.chapterNumbers,
            chapter = reader.chapterNumber,
            verses = reader.verses.map { it.number },
            selectedVerse = null,
        )
    val browsing =
        when (picker) {
            PickerState.Books -> readerColumns
            is PickerState.Chapters ->
                PickerColumns(
                    book = picker.book,
                    chapters = picker.chapterNumbers,
                    chapter = picker.selectedChapter,
                    verses = picker.verseNumbers,
                    selectedVerse = null,
                )
        }
    // The filter hides the browsed book, so keep the reader's current chapter visible.
    val shown =
        if (isBookVisible(browsing.book.id)) {
            browsing
        } else {
            readerColumns
        }
    val selectedVerse =
        reader.verseAnchor.takeIf {
            shown.book.id == reader.book.id && shown.chapter == reader.chapterNumber
        }
    return shown.copy(selectedVerse = selectedVerse)
}

private enum class TestamentFilter(
    val label: String,
) {
    All("అన్నీ"),
    Old("పాత నిబంధన"),
    New("కొత్త నిబంధన"),
    ;

    fun includes(bookId: Int): Boolean =
        when (this) {
            All -> true
            Old -> bookId <= OLD_TESTAMENT_LAST_BOOK_ID
            New -> bookId > OLD_TESTAMENT_LAST_BOOK_ID
        }
}

private fun resolveVisibleColumns(
    picker: PickerState.Open,
    reader: ReaderState,
    books: List<Book>,
    testament: TestamentFilter,
): Pair<List<Book>, PickerColumns> {
    val visibleBooks = books.filter { testament.includes(it.id) }
    val shown =
        resolvePickerColumns(picker, reader) { id ->
            visibleBooks.any { it.id == id }
        }
    return visibleBooks to shown
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThreeColumnPicker(
    picker: PickerState.Open,
    books: List<Book>,
    reader: ReaderState,
    testament: TestamentFilter,
    onTestamentChange: (TestamentFilter) -> Unit,
    onSelectBook: (Int) -> Unit,
    onBrowseChapter: (Int, Int) -> Unit,
    onSelectVerse: (Int, Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val (visibleEntries, shown) =
        remember(books, picker, reader, testament) {
            resolveVisibleColumns(picker, reader, books, testament)
        }
    val initialBookIndex = visibleEntries.indexOfFirst { it.id == shown.book.id }.coerceAtLeast(0)
    val initialChapterIndex = shown.chapters.indexOf(shown.chapter).coerceAtLeast(0)
    val initialVerse = shown.selectedVerse ?: shown.verses.firstOrNull() ?: 1
    val initialVerseIndex = shown.verses.indexOf(initialVerse).coerceAtLeast(0)
    val bookListState = rememberLazyListState(initialFirstVisibleItemIndex = initialBookIndex)
    val chapterListState = rememberLazyListState(initialFirstVisibleItemIndex = initialChapterIndex)
    val verseListState = rememberLazyListState(initialFirstVisibleItemIndex = initialVerseIndex)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
    ) {
        PickerHeader(
            heading = "బైబిల్ సూచిక",
            subtitle = "పుస్తకం, అధ్యాయం, వచనం ఎంచుకోండి",
        )
        TestamentFilterRow(
            testament = testament,
            onTestamentChange = { filter ->
                onTestamentChange(filter)
                val (newVisibleEntries, newShown) =
                    resolveVisibleColumns(picker, reader, books, filter)
                val selectedIndex = newVisibleEntries.indexOfFirst { it.id == newShown.book.id }
                scope.launch { bookListState.scrollToItem(selectedIndex.coerceAtLeast(0)) }
            },
        )
        HorizontalDivider()
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
        ) {
            PickerColumn(
                weight = 0.62f,
                title = "పుస్తకాలు",
                state = bookListState,
            ) {
                items(visibleEntries, key = { it.id }) { book ->
                    BookRow(
                        book = book,
                        selected = book.id == shown.book.id,
                        onClick = {
                            val chapterIndex =
                                if (book.id == reader.book.id) {
                                    reader.chapterNumbers.indexOf(reader.chapterNumber).coerceAtLeast(0)
                                } else {
                                    0
                                }
                            onSelectBook(book.id)
                            scope.launch {
                                chapterListState.scrollToItem(chapterIndex)
                                verseListState.scrollToItem(0)
                            }
                        },
                    )
                }
            }
            VerticalDivider()
            PickerColumn(
                weight = 0.22f,
                title = "అధ్యాయాలు",
                state = chapterListState,
            ) {
                items(shown.chapters, key = { it }) { chapter ->
                    NumberRow(
                        number = chapter,
                        selected = chapter == shown.chapter,
                        onClick = {
                            onBrowseChapter(shown.book.id, chapter)
                            scope.launch { verseListState.scrollToItem(0) }
                        },
                    )
                }
            }
            VerticalDivider()
            PickerColumn(
                weight = 0.16f,
                title = "వచనాలు",
                state = verseListState,
            ) {
                items(shown.verses, key = { it }) { verse ->
                    NumberRow(
                        number = verse,
                        selected = verse == shown.selectedVerse,
                        onClick = { onSelectVerse(shown.book.id, shown.chapter, verse) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.PickerColumn(
    weight: Float,
    title: String,
    state: LazyListState,
    content: LazyListScope.() -> Unit,
) {
    Column(
        modifier =
            Modifier
                .weight(weight)
                .fillMaxHeight(),
    ) {
        ColumnHeader(title)
        LazyColumn(
            state = state,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            content = content,
        )
    }
}

@Composable
private fun TestamentFilterRow(
    testament: TestamentFilter,
    onTestamentChange: (TestamentFilter) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TestamentFilter.entries.forEach { filter ->
            FilterChip(
                selected = testament == filter,
                onClick = {
                    if (testament != filter) {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    }
                    onTestamentChange(filter)
                },
                label = { Text(filter.label) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BookRow(
    book: Book,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val entryStyle = MaterialTheme.typography.bodyLarge
    val contentColor =
        if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    val leadingColor =
        if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ListItem(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = PickerRowHeight)
                .selectable(
                    selected = selected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onClick()
                    },
                ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        colors =
            if (selected) {
                ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                )
            } else {
                ListItemDefaults.colors()
            },
        leadingContent = {
            Text(
                text = book.id.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = leadingColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 20.dp),
            )
        },
        content = {
            Text(
                text = book.name,
                style = entryStyle,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
private fun NumberRow(
    number: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = PickerRowHeight)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    },
                ).selectable(
                    selected = selected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.bodyLarge,
            color =
                if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
        )
    }
}

@Composable
private fun ColumnHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp)
                .semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PickerHeader(
    heading: String,
    subtitle: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text(
            text = heading,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
