package com.maharshi.mannabible.manna

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState,
    books: List<Book>,
    selectedBookId: Int,
    selectedChapterNumber: Int,
    onSelectBook: (Int) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onBackToBooks: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        sheetState = sheetState,
    ) {
        when (picker) {
            PickerState.Books -> BookList(
                entries = books.map { PickerEntry(it.id, it.name) },
                selectedId = selectedBookId,
                onSelect = onSelectBook,
            )
            is PickerState.Chapters -> ChapterGrid(
                bookName = picker.book.name,
                chapterNumbers = picker.chapterNumbers,
                selectedChapter = selectedChapterNumber.takeIf { picker.book.id == selectedBookId },
                onBack = onBackToBooks,
                onSelect = onSelectChapter,
            )
        }
    }
}

private data class PickerEntry(val id: Int, val label: String)

private enum class TestamentFilter(val label: String) {
    All("అన్నీ"),
    Old("పాత నిబంధన"),
    New("కొత్త నిబంధన"),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BookList(
    entries: List<PickerEntry>,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
) {
    var testament by remember { mutableStateOf(TestamentFilter.All) }
    val haptic = LocalHapticFeedback.current
    val visibleEntries = remember(entries, testament) {
        entries.filter { entry ->
            when (testament) {
                TestamentFilter.All -> true
                TestamentFilter.Old -> entry.id <= 39
                TestamentFilter.New -> entry.id >= 40
            }
        }
    }
    val filterKey = testament.name
    val initialIndex = if (selectedId == null) {
        0
    } else {
        visibleEntries.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    }
    val listState = remember(filterKey) { LazyListState(initialIndex, 0) }
    LaunchedEffect(selectedId, filterKey) {
        if (selectedId != null) {
            val index = visibleEntries.indexOfFirst { it.id == selectedId }
            if (index >= 0) {
                withTimeoutOrNull(1_500) {
                    snapshotFlow { listState.layoutInfo.viewportSize.height }
                        .filter { it > 0 }
                        .distinctUntilChanged()
                        .collect { listState.scrollToItem(index) }
                }
            }
        }
    }
    val entryStyle = MaterialTheme.typography.bodyLarge.teluguBody()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        PickerHeader(heading = "పుస్తకాలు", subtitle = "పుస్తకాన్ని ఎంచుకోండి", headingTelugu = true)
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
                        testament = filter
                    },
                    label = { Text(filter.label) },
                )
            }
        }
        HorizontalDivider()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(visibleEntries, key = { it.id }) { entry ->
                val selected = entry.id == selectedId
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onSelect(entry.id)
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 32.dp),
                        )
                    },
                    content = {
                        Text(
                            text = entry.label,
                            style = entryStyle,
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
        }
    }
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
