package com.example.composedemo.manna

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronLeft
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronRight
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    reader: ReaderState,
    onOpenPicker: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    bottomBar: @Composable () -> Unit,
    onToggleHighlight: (Int) -> Unit,
    onAnchorChanged: (Int) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(reader.scrollRequestId) {
        val anchorIndex = reader.verses.indexOfFirst { it.number == reader.verseAnchor }.coerceAtLeast(0)
        listState.scrollToItem(anchorIndex)
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { index ->
                verseNumberAtListIndex(reader.verses, index)?.let(onAnchorChanged)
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
                // Expressive TopAppBar requires a subtitle slot; ReaderTitle keeps both lines in one tap target.
                subtitle = {},
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp,
                ),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChapterFab(
                    icon = Icons.Rounded.Filled.ChevronLeft,
                    label = "Previous chapter",
                    enabled = reader.canGoPreviousChapter,
                    onClick = onPreviousChapter,
                )
                ChapterFab(
                    icon = Icons.Rounded.Filled.ChevronRight,
                    label = "Next chapter",
                    enabled = reader.canGoNextChapter,
                    onClick = onNextChapter,
                )
            }
        }
    }
}

@Composable
private fun ChapterFab(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (enabled) {
        FloatingActionButtonDefaults.containerColor
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    FloatingActionButton(
        onClick = { if (enabled) onClick() },
        modifier = Modifier.semantics { if (!enabled) disabled() },
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
        )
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
    ) {
        Text(
            text = "${verse.number}. ${verse.text}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
