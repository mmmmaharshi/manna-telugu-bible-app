package com.example.composedemo.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightsScreen(
    highlights: List<HighlightRow>,
    onBack: () -> Unit,
    onJump: (VerseReference) -> Unit,
    onRemove: (VerseReference) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Highlights") },
                // Expressive TopAppBar requires a non-null subtitle slot.
                subtitle = {},
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (highlights.isEmpty()) {
            EmptyHighlights(Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(highlights, key = { row -> row.reference.listKey() }) { row ->
                    HighlightItem(
                        row = row,
                        onJump = { onJump(row.reference) },
                        onRemove = { onRemove(row.reference) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHighlights(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No highlights yet",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Long-press a verse in the Reader to add one.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun VerseReference.listKey(): String = "$bookId:$chapter:$verse"

@Composable
private fun HighlightItem(
    row: HighlightRow,
    onJump: () -> Unit,
    onRemove: () -> Unit,
) {
    ListItem(
        onClick = onJump,
        supportingContent = {
            Text(
                text = row.text,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        trailingContent = {
            TextButton(onClick = onRemove) {
                Text("Remove")
            }
        },
        modifier = Modifier.fillMaxWidth(),
        content = {
            Text(
                text = row.referenceLabel,
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
}
