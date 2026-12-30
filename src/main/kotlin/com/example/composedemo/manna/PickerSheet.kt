package com.example.composedemo.manna

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.composedemo.teluguBody
import com.example.composedemo.teluguTitle
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ArrowBack
import io.github.hlcaptain.symbols.material.rounded.vectors.Check
import io.github.hlcaptain.symbols.material.rounded.vectors.Close
import io.github.hlcaptain.symbols.material.rounded.vectors.Search
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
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
    val scope = rememberCoroutineScope()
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
                onSearchFocusChanged = { focused ->
                    if (focused) scope.launch { sheetState.expand() }
                },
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
    onSearchFocusChanged: (Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var testament by remember { mutableStateOf(TestamentFilter.All) }
    var searchFocused by remember { mutableStateOf(false) }
    val filteredEntries = remember(entries, query, testament) {
        val trimmed = query.trim()
        entries.filter { entry ->
            val matchesTestament = when (testament) {
                TestamentFilter.All -> true
                TestamentFilter.Old -> entry.id <= 39
                TestamentFilter.New -> entry.id >= 40
            }
            val matchesQuery = trimmed.isEmpty() ||
                entry.label.contains(trimmed, ignoreCase = true) ||
                entry.id.toString() == trimmed
            matchesTestament && matchesQuery
        }
    }
    val filterKey = "$query|${testament.name}"
    val initialIndex = if (selectedId == null) {
        0
    } else {
        filteredEntries.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    }
    val listState = remember(filterKey) { LazyListState(initialIndex, 0) }
    LaunchedEffect(selectedId, filterKey) {
        if (selectedId != null) {
            val index = filteredEntries.indexOfFirst { it.id == selectedId }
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
    val keyboardController = LocalSoftwareKeyboardController.current
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        PickerHeader(heading = "పుస్తకాలు", subtitle = "పుస్తకాన్ని ఎంచుకోండి", headingTelugu = true)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .onFocusChanged { state ->
                    searchFocused = state.isFocused
                    onSearchFocusChanged(state.isFocused)
                },
            placeholder = { Text("పుస్తకాలను వెతకండి") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "వెతుకుడును తొలగించండి",
                        )
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            singleLine = true,
        )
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
                    onClick = { testament = filter },
                    label = { Text(filter.label) },
                )
            }
        }
        HorizontalDivider()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    (LocalConfiguration.current.screenHeightDp * if (searchFocused) 0.36f else 0.24f).dp,
                ),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            if (filteredEntries.isEmpty()) {
                item {
                    Text(
                        text = "పుస్తకాలు కనుగొనబడలేదు",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    )
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    val selected = entry.id == selectedId
                    ListItem(
                        onClick = {
                            keyboardController?.hide()
                            onSelect(entry.id)
                        },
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
                                    contentDescription = "ఎంచుకున్న పుస్తకం",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        },
                    )
                }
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
    Column(modifier = Modifier.fillMaxWidth()) {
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
                .height((LocalConfiguration.current.screenHeightDp * 0.36f).dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            gridItems(chapterNumbers, key = { it }) { chapter ->
                ToggleButton(
                    checked = chapter == selectedChapter,
                    onCheckedChange = { onSelect(chapter) },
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
                    contentDescription = "పుస్తకాలకు తిరిగి వెళ్లండి",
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
