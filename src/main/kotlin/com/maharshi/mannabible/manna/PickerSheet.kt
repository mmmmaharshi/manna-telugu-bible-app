package com.maharshi.mannabible.manna

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.maharshi.mannabible.teluguTitle
import com.maharshi.mannabible.teluguVerse
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState,
    books: List<Book>,
    reader: ReaderState,
    onSelectBook: (Int) -> Unit,
    onBrowseChapter: (Int, Int) -> Unit,
    onSelectVerse: (Int, Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var testament by rememberSaveable { mutableStateOf(TestamentFilter.All) }
    var closing by remember { mutableStateOf(false) }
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
                if (!closing) {
                    closing = true
                    scope.launch {
                        sheetState.hide()
                        onSelectVerse(bookId, chapter, verse)
                    }
                }
            },
        )
    }
}

private data class PickerEntry(val id: Int, val label: String)

private val PickerRowHeight = 56.dp
private const val PICKER_ROW_FONT_SIZE = 16f

internal data class PickerColumns(
    val book: Book,
    val chapters: List<Int>,
    val chapter: Int,
    val verses: List<Int>,
    val selectedVerse: Int?,
)

internal fun resolvePickerColumns(
    picker: PickerState,
    reader: ReaderState,
    isBookVisible: (Int) -> Boolean,
): PickerColumns {
    val readerColumns = PickerColumns(
        book = reader.book,
        chapters = reader.chapterNumbers,
        chapter = reader.chapterNumber,
        verses = reader.verses.map { it.number },
        selectedVerse = null,
    )
    val browsing = when (picker) {
        PickerState.Books -> readerColumns
        is PickerState.Chapters -> PickerColumns(
            book = picker.book,
            chapters = picker.chapterNumbers,
            chapter = picker.selectedChapter,
            verses = picker.verseNumbers,
            selectedVerse = null,
        )
    }
    // The filter hides the browsed book, so keep the reader's current chapter visible.
    val shown = if (isBookVisible(browsing.book.id)) browsing else readerColumns
    val selectedVerse = reader.verseAnchor.takeIf {
        shown.book.id == reader.book.id && shown.chapter == reader.chapterNumber
    }
    return shown.copy(selectedVerse = selectedVerse)
}

private enum class TestamentFilter(val label: String) {
    All("అన్నీ"),
    Old("పాత నిబంధన"),
    New("కొత్త నిబంధన");

    fun includes(bookId: Int): Boolean = when (this) {
        All -> true
        Old -> bookId <= 39
        New -> bookId >= 40
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThreeColumnPicker(
    picker: PickerState,
    books: List<Book>,
    reader: ReaderState,
    testament: TestamentFilter,
    onTestamentChange: (TestamentFilter) -> Unit,
    onSelectBook: (Int) -> Unit,
    onBrowseChapter: (Int, Int) -> Unit,
    onSelectVerse: (Int, Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val entries = remember(books) { books.map { PickerEntry(it.id, it.name) } }
    val visibleEntries = remember(entries, testament) {
        entries.filter { testament.includes(it.id) }
    }
    val shown = resolvePickerColumns(picker, reader) { id ->
        visibleEntries.any { it.id == id }
    }
    val initialBookIndex = visibleEntries.indexOfFirst { it.id == shown.book.id }.coerceAtLeast(0)
    val initialChapterIndex = shown.chapters.indexOf(shown.chapter).coerceAtLeast(0)
    val initialVerse = shown.selectedVerse ?: shown.verses.firstOrNull() ?: 1
    val initialVerseIndex = shown.verses.indexOf(initialVerse).coerceAtLeast(0)
    val bookListState = rememberLazyListState(initialFirstVisibleItemIndex = initialBookIndex)
    val chapterListState = rememberLazyListState(initialFirstVisibleItemIndex = initialChapterIndex)
    val verseListState = rememberLazyListState(initialFirstVisibleItemIndex = initialVerseIndex)

    Column(
        modifier = Modifier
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
                val newVisibleEntries = entries.filter { filter.includes(it.id) }
                val newShown = resolvePickerColumns(picker, reader) { id ->
                    newVisibleEntries.any { it.id == id }
                }
                val selectedIndex = newVisibleEntries.indexOfFirst { it.id == newShown.book.id }
                scope.launch { bookListState.scrollToItem(selectedIndex.coerceAtLeast(0)) }
            },
        )
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight(),
            ) {
                ColumnHeader("పుస్తకాలు")
                LazyColumn(
                    state = bookListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(visibleEntries, key = { it.id }) { entry ->
                        BookRow(
                            entry = entry,
                            selected = entry.id == shown.book.id,
                            onClick = {
                                val chapterIndex = if (entry.id == reader.book.id) {
                                    reader.chapterNumbers.indexOf(reader.chapterNumber).coerceAtLeast(0)
                                } else {
                                    0
                                }
                                onSelectBook(entry.id)
                                scope.launch {
                                    chapterListState.scrollToItem(chapterIndex)
                                    verseListState.scrollToItem(0)
                                }
                            },
                        )
                    }
                }
            }
            VerticalDivider()
            Column(
                modifier = Modifier
                    .weight(0.22f)
                    .fillMaxHeight(),
            ) {
                ColumnHeader("అధ్యాయాలు")
                LazyColumn(
                    state = chapterListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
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
            }
            VerticalDivider()
            Column(
                modifier = Modifier
                    .weight(0.16f)
                    .fillMaxHeight(),
            ) {
                ColumnHeader("వచనాలు")
                LazyColumn(
                    state = verseListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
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
}

@Composable
private fun TestamentFilterRow(
    testament: TestamentFilter,
    onTestamentChange: (TestamentFilter) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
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
    entry: PickerEntry,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val entryStyle = MaterialTheme.typography.bodyLarge.teluguVerse(PICKER_ROW_FONT_SIZE)
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val leadingColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    ListItem(
        modifier = Modifier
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
        colors = if (selected) {
            ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        } else {
            ListItemDefaults.colors()
        },
        leadingContent = {
            Text(
                text = entry.id.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = leadingColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 20.dp),
            )
        },
        content = {
            Text(
                text = entry.label,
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
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PickerRowHeight)
            .background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
            )
            .selectable(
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
            style = MaterialTheme.typography.bodyLarge.teluguVerse(PICKER_ROW_FONT_SIZE),
            color = if (selected) {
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
        modifier = Modifier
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
    val headingStyle = MaterialTheme.typography.headlineSmallEmphasized.teluguTitle()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = heading,
                style = headingStyle,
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
}
