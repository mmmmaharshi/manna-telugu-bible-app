package com.example.composedemo.manna

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composedemo.telugu
import com.example.composedemo.teluguBody
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.Highlight
import io.github.hlcaptain.symbols.material.rounded.vectors.HighlightOff

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HighlightsScreen(
    highlights: List<HighlightRow>,
    bottomBar: @Composable () -> Unit,
    onJump: (VerseReference) -> Unit,
    onRemove: (VerseReference) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Highlights",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                },
                subtitle = {
                    Text(
                        text = if (highlights.isEmpty()) "Your marked verses" else "${highlights.size} saved",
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
                    HighlightItem(
                        row = row,
                        modifier = Modifier.animateItem(
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                        ),
                        onJump = { onJump(row.reference) },
                        onRemove = { onRemove(row.reference) },
                    )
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
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Icon(
                imageVector = Icons.Rounded.Filled.Highlight,
                contentDescription = null,
                modifier = Modifier
                    .padding(28.dp)
                    .size(56.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "No highlights yet",
            style = MaterialTheme.typography.headlineSmallEmphasized,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Long-press a verse while reading to add one.",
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
    modifier: Modifier = Modifier,
    onJump: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        onClick = onJump,
        modifier = modifier.fillMaxWidth(),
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
                            imageVector = Icons.Rounded.Filled.Highlight,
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
                        imageVector = Icons.Rounded.HighlightOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("Remove", modifier = Modifier.padding(start = 4.dp))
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
