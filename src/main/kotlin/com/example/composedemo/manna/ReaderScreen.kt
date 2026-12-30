package com.example.composedemo.manna

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    reader: ReaderState,
    onOpenPicker: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onOpenHighlights: () -> Unit,
    onToggleHighlight: (Int) -> Unit,
    onAnchorChanged: (Int) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(reader.book.id, reader.chapterNumber) {
        val anchorIndex = reader.verses.indexOfFirst { it.number == reader.verseAnchor }.coerceAtLeast(0)
        listState.scrollToItem(anchorIndex)
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { index ->
                verseNumberAt(reader.verses, index)?.let(onAnchorChanged)
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    ReaderTitle(
                        bookName = reader.book.name,
                        chapterNumber = reader.chapterNumber,
                        onOpenPicker = onOpenPicker,
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = onPreviousChapter,
                        enabled = reader.canGoPreviousChapter,
                    ) {
                        Text("Previous")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onNextChapter,
                        enabled = reader.canGoNextChapter,
                    ) {
                        Text("Next")
                    }
                    TextButton(onClick = onOpenHighlights) {
                        Text("Highlights")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(reader.verses, key = { it.number }) { verse ->
                val reference = VerseReference(reader.book.id, reader.chapterNumber, verse.number)
                VerseRow(
                    verse = verse,
                    highlighted = reference in reader.highlightedReferences,
                    onToggleHighlight = { onToggleHighlight(verse.number) },
                )
            }
        }
    }
}

@Composable
private fun ReaderTitle(
    bookName: String,
    chapterNumber: Int,
    onOpenPicker: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = "Open book and chapter picker",
                onClick = onOpenPicker,
            )
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = bookName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Chapter $chapterNumber",
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VerseRow(
    verse: Verse,
    highlighted: Boolean,
    onToggleHighlight: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics {
                stateDescription = if (highlighted) "Highlighted" else "Not highlighted"
            }
            .combinedClickable(
                onClick = {},
                onLongClick = onToggleHighlight,
                onLongClickLabel = if (highlighted) "Remove highlight" else "Highlight",
            ),
        color = if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            text = "${verse.number}. ${verse.text}",
            style = MaterialTheme.typography.bodyLarge,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
