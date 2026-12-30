package com.example.composedemo.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.composedemo.teluguBody
import com.example.composedemo.teluguTitle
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
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        when (picker) {
            PickerState.Books -> PickerList(
                heading = "Books",
                subtitle = "Choose a book",
                headingTelugu = false,
                entriesTelugu = true,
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

@Composable
private fun PickerList(
    heading: String,
    subtitle: String,
    headingTelugu: Boolean,
    entriesTelugu: Boolean,
    entries: List<PickerEntry>,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
) {
    val initialIndex = if (selectedId == null) {
        0
    } else {
        entries.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    }
    val listState = remember(selectedId) { LazyListState(initialIndex, 0) }
    LaunchedEffect(selectedId) {
        if (selectedId != null) {
            val index = entries.indexOfFirst { it.id == selectedId }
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
    val entryStyle = if (entriesTelugu) {
        MaterialTheme.typography.bodyLarge.teluguBody()
    } else {
        MaterialTheme.typography.bodyLarge
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        PickerHeader(heading = heading, subtitle = subtitle, headingTelugu = headingTelugu)
        HorizontalDivider()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height((LocalConfiguration.current.screenHeightDp * 0.36f).dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(entries, key = { it.id }) { entry ->
                val selected = entry.id == selectedId
                ListItem(
                    onClick = { onSelect(entry.id) },
                    modifier = Modifier.fillMaxWidth(),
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
                                contentDescription = "Selected book",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ChapterGrid(
    bookName: String,
    chapterNumbers: List<Int>,
    selectedChapter: Int?,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PickerHeader(
            heading = bookName,
            subtitle = "Choose a chapter",
            headingTelugu = true,
            onBack = onBack,
        )
        HorizontalDivider()
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 64.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height((LocalConfiguration.current.screenHeightDp * 0.36f).dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            gridItems(chapterNumbers, key = { it }) { chapter ->
                val selected = chapter == selectedChapter
                if (selected) {
                    Button(
                        onClick = { onSelect(chapter) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(chapter.toString())
                    }
                } else {
                    FilledTonalButton(
                        onClick = { onSelect(chapter) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(chapter.toString())
                    }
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
                    contentDescription = "Back to books",
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = heading,
                style = headingStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
