package com.maharshi.mannabible.manna

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronLeft
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronRight
import io.github.hlcaptain.symbols.material.rounded.vectors.ContentCopy
import io.github.hlcaptain.symbols.material.rounded.vectors.ExpandMore
import io.github.hlcaptain.symbols.material.rounded.vectors.Flare
import io.github.hlcaptain.symbols.material.rounded.vectors.InkEraser
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReaderScreen(
    reader: ReaderState,
    highlightedReferences: Set<VerseReference>,
    onOpenPicker: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    bottomBar: @Composable () -> Unit,
    onToggleHighlight: (Int) -> Unit,
    onAnchorChanged: suspend (Int) -> Unit,
    verseFontSize: Float,
) {
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val swipeThreshold = with(LocalDensity.current) { 64.dp.toPx() }
    val currentOnPreviousChapter = rememberUpdatedState(onPreviousChapter)
    val currentOnNextChapter = rememberUpdatedState(onNextChapter)
    val canGoPreviousChapter = reader.canGoPreviousChapter
    val canGoNextChapter = reader.canGoNextChapter
    LaunchedEffect(reader.scrollRequestId) {
        val anchorIndex = reader.verses.indexOfFirst { it.number == reader.verseAnchor }.coerceAtLeast(0)
        listState.scrollToItem(anchorIndex)
        var sync: ReaderScrollSync = ReaderScrollSync.AwaitingProgrammaticScroll
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                val emission = sync.onScrollEmission()
                sync = emission.next
                if (emission.reportAnchor) {
                    reader.verses
                        .getOrNull(index)
                        ?.number
                        ?.let { onAnchorChanged(it) }
                }
            }
    }

    Scaffold(
        topBar = {
            MannaTopAppBar(
                title = reader.book.name,
                subtitle = "${reader.chapterNumber}వ అధ్యాయం",
                actions = {
                    MannaTopAppBarButton(
                        icon = Icons.Rounded.ExpandMore,
                        contentDescription = "పుస్తకాలు మరియు అధ్యాయాలను ఎంచుకోవడానికి తెరవండి",
                        onClick = onOpenPicker,
                    )
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .pointerInput(
                        reader.book.id,
                        reader.chapterNumber,
                        canGoPreviousChapter,
                        canGoNextChapter,
                        swipeThreshold,
                    ) {
                        val swipeTracker = ChapterSwipeTracker()
                        detectHorizontalDragGestures(
                            onDragStart = { swipeTracker.start() },
                            onHorizontalDrag = { _, dragAmount -> swipeTracker.drag(dragAmount) },
                            onDragEnd = {
                                when (swipeTracker.end(swipeThreshold)) {
                                    ChapterSwipe.Previous ->
                                        if (canGoPreviousChapter) {
                                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                            currentOnPreviousChapter.value()
                                        }
                                    ChapterSwipe.Next ->
                                        if (canGoNextChapter) {
                                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                            currentOnNextChapter.value()
                                        }
                                    null -> Unit
                                }
                            },
                            onDragCancel = { swipeTracker.cancel() },
                        )
                    },
        ) {
            LazyColumn(
                state = listState,
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                contentPadding =
                    PaddingValues(
                        start = 16.dp,
                        top = 12.dp,
                        end = 16.dp,
                        bottom = 112.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(reader.verses, key = { it.number }) { verse ->
                    val reference = VerseReference(reader.book.id, reader.chapterNumber, verse.number)
                    VerseRow(
                        verse = verse,
                        bookName = reader.book.name,
                        chapterNumber = reader.chapterNumber,
                        highlighted = reference in highlightedReferences,
                        onToggleHighlight = { onToggleHighlight(verse.number) },
                        verseFontSize = verseFontSize,
                    )
                }
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (reader.canGoPreviousChapter) {
                    ChapterFab(
                        icon = Icons.Rounded.Filled.ChevronLeft,
                        label = "మునుపటి అధ్యాయం",
                        onClick = onPreviousChapter,
                    )
                } else {
                    Spacer(Modifier)
                }
                if (reader.canGoNextChapter) {
                    ChapterFab(
                        icon = Icons.Rounded.Filled.ChevronRight,
                        label = "తదుపరి అధ్యాయం",
                        onClick = onNextChapter,
                    )
                } else {
                    Spacer(Modifier)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterFab(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            PlainTooltip {
                Text(label)
            }
        },
        state = rememberTooltipState(),
    ) {
        FloatingActionButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                onClick()
            },
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VerseRow(
    verse: Verse,
    bookName: String,
    chapterNumber: Int,
    highlighted: Boolean,
    onToggleHighlight: () -> Unit,
    verseFontSize: Float,
) {
    val containerColor =
        if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        }
    var menu by remember { mutableStateOf<VerseMenuState>(VerseMenuState.Closed()) }
    val density = LocalDensity.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Box {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            color = containerColor,
            shape = MaterialTheme.shapes.medium,
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "${verse.number} ${verse.text}"
                            stateDescription =
                                if (highlighted) {
                                    "హైలెట్ చేయబడింది"
                                } else {
                                    "హైలెట్ చేయబడలేదు"
                                }
                        }.pointerInput(Unit) {
                            awaitEachGesture {
                                val down =
                                    awaitFirstDown(
                                        requireUnconsumed = false,
                                        pass = PointerEventPass.Initial,
                                    )
                                menu =
                                    menu.press(
                                        with(density) {
                                            DpOffset(down.position.x.toDp(), down.position.y.toDp())
                                        },
                                    )
                            }
                        }.combinedClickable(
                            onClick = { menu = menu.open() },
                            onClickLabel = "వచన ఎంపికలను తెరవండి",
                            onLongClick = { menu = menu.open() },
                            onLongClickLabel = "వచన ఎంపికలను తెరవండి",
                        ).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = verse.number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    modifier =
                        Modifier
                            .widthIn(min = 24.dp)
                            .alignByBaseline(),
                )
                Text(
                    text = verse.text,
                    style = MaterialTheme.typography.bodyLarge.teluguVerse(verseFontSize),
                    modifier =
                        Modifier
                            .weight(1f)
                            .alignByBaseline(),
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .offset(x = menu.anchor.x, y = menu.anchor.y)
                    .size(1.dp),
        ) {
            DropdownMenu(
                expanded = menu is VerseMenuState.Open,
                onDismissRequest = { menu = menu.dismiss() },
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            if (highlighted) {
                                "హైలెట్ తొలగించండి"
                            } else {
                                "హైలెట్ చేయండి"
                            },
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector =
                                if (highlighted) {
                                    Icons.Rounded.InkEraser
                                } else {
                                    Icons.Rounded.Flare
                                },
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menu = menu.dismiss()
                        haptic.performHapticFeedback(
                            if (highlighted) {
                                HapticFeedbackType.ToggleOff
                            } else {
                                HapticFeedbackType.ToggleOn
                            },
                        )
                        onToggleHighlight()
                    },
                )
                DropdownMenuItem(
                    text = { Text("వచనాన్ని కాపీ చేయండి") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menu = menu.dismiss()
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        context
                            .getSystemService(ClipboardManager::class.java)
                            ?.setPrimaryClip(
                                ClipData.newPlainText(
                                    referenceLabel(bookName, chapterNumber, verse.number),
                                    verseShareText(bookName, chapterNumber, verse),
                                ),
                            )
                    },
                )
            }
        }
    }
}
