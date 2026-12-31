package com.maharshi.mannabible.manna

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.maharshi.mannabible.telugu
import com.maharshi.mannabible.teluguBody
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.InkEraser
import io.github.hlcaptain.symbols.material.rounded.vectors.InkMarker

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HighlightsScreen(
    highlights: List<HighlightRow>,
    bottomBar: @Composable () -> Unit,
    onJump: (VerseReference) -> Unit,
    onRemove: (VerseReference) -> Unit,
    onRestore: (VerseReference) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val removeWithUndo: (VerseReference) -> Unit = { reference ->
        haptic.performHapticFeedback(HapticFeedbackType.ToggleOff)
        onRemove(reference)
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "హైలెట్ తొలగించబడింది",
                actionLabel = "వెనక్కి తీసుకోండి",
            )
            if (result == SnackbarResult.ActionPerformed) {
                haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                onRestore(reference)
            }
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "హైలెట్లు",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                subtitle = {
                    Text(
                        text = if (highlights.isEmpty()) {
                            "మీరు గుర్తించిన వచనాలు"
                        } else {
                            "మీరు గుర్తించిన వచనాలు: ${highlights.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        if (highlights.isEmpty()) {
            EmptyHighlights(Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(highlights, key = { row -> row.reference.listKey() }) { row ->
                    val dismissState = rememberSwipeToDismissBoxState()
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = MaterialTheme.shapes.extraLarge,
                                    ),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.InkEraser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(end = 24.dp),
                                )
                            }
                        },
                        enableDismissFromStartToEnd = false,
                        onDismiss = { direction ->
                            if (direction == SwipeToDismissBoxValue.EndToStart) {
                                removeWithUndo(row.reference)
                            }
                        },
                    ) {
                        HighlightItem(
                            row = row,
                            onJump = { onJump(row.reference) },
                            onRemove = { removeWithUndo(row.reference) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyHighlights(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Icon(
                imageVector = Icons.Rounded.Filled.InkMarker,
                contentDescription = null,
                modifier = Modifier
                    .padding(28.dp)
                    .size(56.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "ఇంకా హైలెట్లు లేవు",
            style = MaterialTheme.typography.headlineSmallEmphasized,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "హైలెట్ చేయడానికి లేదా కాపీ చేయడానికి చదువుతున్నప్పుడు వచనాన్ని ఎక్కువసేపు నొక్కండి.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun VerseReference.listKey(): String = "$bookId:$chapter:$verse"

@Composable
private fun HighlightItem(
    row: HighlightRow,
    onJump: () -> Unit,
    onRemove: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Card(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
            onJump()
        },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Filled.InkMarker,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = row.referenceLabel,
                            style = MaterialTheme.typography.titleMedium.telugu(lineHeight = 28.sp),
                        )
                    }
                }
                TextButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.InkEraser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("తొలగించండి", modifier = Modifier.padding(start = 4.dp))
                }
            }
            Text(
                text = row.text,
                style = MaterialTheme.typography.bodyLarge.teluguBody(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
