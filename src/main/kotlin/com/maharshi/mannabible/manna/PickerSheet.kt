package com.maharshi.mannabible.manna

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maharshi.mannabible.teluguBody
import com.maharshi.mannabible.teluguTitle
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ArrowBack
import io.github.hlcaptain.symbols.material.rounded.vectors.Check
import kotlinx.coroutines.launch

private const val WIDE_PICKER_MIN_WIDTH_DP = 600f

internal fun useThreeColumnPicker(widthDp: Float, isLandscape: Boolean): Boolean =
    isLandscape || widthDp >= WIDE_PICKER_MIN_WIDTH_DP

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState,
    books: List<Book>,
    reader: ReaderState,
    onSelectBook: (Int) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onBrowseChapter: (Int, Int) -> Unit,
    onSelectVerse: (Int, Int, Int) -> Unit,
    onBackToBooks: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var testament by rememberSaveable { mutableStateOf(TestamentFilter.All) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        sheetState = sheetState,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
        ) {
            val wide = useThreeColumnPicker(
                widthDp = maxWidth.value,
                isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE,
            )
            if (wide) {
                ThreeColumnPicker(
                    picker = picker,
                    books = books,
                    reader = reader,
                    testament = testament,
                    onTestamentChange = { testament = it },
                    onSelectBook = onSelectBook,
                    onBrowseChapter = onBrowseChapter,
                    onSelectVerse = onSelectVerse,
                )
            } else {
                when (picker) {
                    PickerState.Books -> BookList(
                        entries = books.map { PickerEntry(it.id, it.name) },
                        selectedId = reader.book.id,
                        testament = testament,
                        onTestamentChange = { testament = it },
                        onSelect = onSelectBook,
                    )
                    is PickerState.Chapters -> ChapterGrid(
                        bookName = picker.book.name,
                        chapterNumbers = picker.chapterNumbers,
                        selectedChapter = reader.chapterNumber.takeIf { picker.book.id == reader.book.id },
                        onBack = onBackToBooks,
                        onSelect = onSelectChapter,
                    )
                }
            }
        }
    }
}

private data class PickerEntry(val id: Int, val label: String)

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
    val browsing = when (picker) {
        PickerState.Books -> PickerColumns(
            book = reader.book,
            chapters = reader.chapterNumbers,
            chapter = reader.chapterNumber,
            verses = reader.verses.map { it.number },
            selectedVerse = null,
        )
        is PickerState.Chapters -> PickerColumns(
            book = picker.book,
            chapters = picker.chapterNumbers,
            chapter = picker.selectedChapter,
            verses = picker.verseNumbers,
            selectedVerse = null,
        )
    }
    // The filter hides the browsed book, so keep the reader's current chapter visible.
    val shown = if (isBookVisible(browsing.book.id)) {
        browsing
    } else {
        PickerColumns(
            book = reader.book,
            chapters = reader.chapterNumbers,
            chapter = reader.chapterNumber,
            verses = reader.verses.map { it.number },
            selectedVerse = null,
        )
    }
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
    val browsingBookId = (picker as? PickerState.Chapters)?.book?.id ?: reader.book.id
    val shown = resolvePickerColumns(picker, reader) { id ->
        visibleEntries.any { it.id == id }
    }
    val initialBookIndex = visibleEntries.indexOfFirst { it.id == browsingBookId }.coerceAtLeast(0)
    val initialChapterIndex = shown.chapters.indexOf(shown.chapter).coerceAtLeast(0)
    val initialVerse = shown.selectedVerse ?: shown.verses.firstOrNull() ?: 1
    val initialVerseIndex = shown.verses.indexOf(initialVerse).coerceAtLeast(0)
    val bookListState = rememberLazyListState(initialFirstVisibleItemIndex = initialBookIndex)
    val chapterListState = rememberLazyListState(initialFirstVisibleItemIndex = initialChapterIndex)
    val verseListState = rememberLazyListState(initialFirstVisibleItemIndex = initialVerseIndex)

    var lastFilter by rememberSaveable { mutableStateOf(testament) }
    LaunchedEffect(testament) {
        if (lastFilter != testament) {
            val selectedIndex = visibleEntries.indexOfFirst { it.id == browsingBookId }
            bookListState.scrollToItem(selectedIndex.coerceAtLeast(0))
            lastFilter = testament
        }
    }
    var lastBookId by rememberSaveable { mutableStateOf(shown.book.id) }
    LaunchedEffect(shown.book.id) {
        if (lastBookId != shown.book.id) {
            val chapterIndex = shown.chapters.indexOf(shown.chapter).coerceAtLeast(0)
            chapterListState.scrollToItem(chapterIndex)
            lastBookId = shown.book.id
        }
    }
    var lastChapterBookId by rememberSaveable { mutableStateOf(shown.book.id) }
    var lastChapterNumber by rememberSaveable { mutableStateOf(shown.chapter) }
    LaunchedEffect(shown.book.id, shown.chapter) {
        if (lastChapterBookId != shown.book.id || lastChapterNumber != shown.chapter) {
            verseListState.scrollToItem(0)
            lastChapterBookId = shown.book.id
            lastChapterNumber = shown.chapter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        PickerHeader(
            heading = "బైబిల్ సూచిక",
            subtitle = "పుస్తకం, అధ్యాయం, వచనం ఎంచుకోండి",
            headingTelugu = true,
        )
        TestamentFilterRow(testament = testament, onTestamentChange = onTestamentChange)
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .weight(0.34f)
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
                            selected = entry.id == browsingBookId,
                            onClick = { onSelectBook(entry.id) },
                        )
                    }
                }
            }
            VerticalDivider()
            Column(
                modifier = Modifier
                    .weight(0.20f)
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
                    .weight(0.46f)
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BookList(
    entries: List<PickerEntry>,
    selectedId: Int?,
    testament: TestamentFilter,
    onTestamentChange: (TestamentFilter) -> Unit,
    onSelect: (Int) -> Unit,
) {
    val visibleEntries = remember(entries, testament) {
        entries.filter { testament.includes(it.id) }
    }
    val initialIndex = if (selectedId == null) {
        0
    } else {
        visibleEntries.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    var lastFilter by rememberSaveable { mutableStateOf(testament) }
    LaunchedEffect(testament) {
        if (lastFilter != testament) {
            val selectedIndex = selectedId
                ?.let { id -> visibleEntries.indexOfFirst { it.id == id } }
                ?.coerceAtLeast(0)
            listState.scrollToItem(selectedIndex ?: 0)
            lastFilter = testament
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        PickerHeader(heading = "పుస్తకాలు", subtitle = "పుస్తకాన్ని ఎంచుకోండి", headingTelugu = true)
        TestamentFilterRow(testament = testament, onTestamentChange = onTestamentChange)
        HorizontalDivider()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(visibleEntries, key = { it.id }) { entry ->
                BookRow(
                    entry = entry,
                    selected = entry.id == selectedId,
                    onClick = { onSelect(entry.id) },
                )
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
    val entryStyle = MaterialTheme.typography.bodyLarge.teluguBody()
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
            .selectable(
                selected = selected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onClick()
                },
            ),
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
                modifier = Modifier.widthIn(min = 32.dp),
            )
        },
        content = {
            Text(
                text = entry.label,
                style = entryStyle,
                color = contentColor,
            )
        },
        trailingContent = {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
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
            .heightIn(min = 48.dp)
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
            style = MaterialTheme.typography.bodyLarge,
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChapterGrid(
    bookName: String,
    chapterNumbers: List<Int>,
    selectedChapter: Int?,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        PickerHeader(
            heading = bookName,
            subtitle = "అధ్యాయాన్ని ఎంచుకోండి",
            headingTelugu = true,
            onBack = onBack,
        )
        HorizontalDivider()
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 64.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            gridItems(chapterNumbers, key = { it }) { chapter ->
                ToggleButton(
                    checked = chapter == selectedChapter,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        onSelect(chapter)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(chapter.toString())
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PickerHeader(
    heading: String,
    subtitle: String,
    headingTelugu: Boolean,
    onBack: (() -> Unit)? = null,
) {
    val headingStyle = if (headingTelugu) {
        MaterialTheme.typography.headlineSmallEmphasized.teluguTitle()
    } else {
        MaterialTheme.typography.headlineSmallEmphasized
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (onBack == null) 24.dp else 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "పుస్తకాల జాబితాకు తిరిగి వెళ్లండి",
                )
            }
        }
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
