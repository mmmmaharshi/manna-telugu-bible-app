package com.example.composedemo.manna

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.composedemo.teluguBody
import com.example.composedemo.teluguTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState,
    books: List<Book>,
    onSelectBook: (Int) -> Unit,
    onSelectChapter: (Int) -> Unit,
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
                onSelect = onSelectBook,
            )
            is PickerState.Chapters -> PickerList(
                heading = picker.book.name,
                subtitle = "Choose a chapter",
                headingTelugu = true,
                entriesTelugu = false,
                entries = picker.chapterNumbers.map { PickerEntry(it, "Chapter $it") },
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
    onSelect: (Int) -> Unit,
) {
    val headingStyle = if (headingTelugu) {
        MaterialTheme.typography.headlineSmall.teluguTitle()
    } else {
        MaterialTheme.typography.headlineSmall
    }
    val entryStyle = if (entriesTelugu) {
        MaterialTheme.typography.bodyLarge.teluguBody()
    } else {
        MaterialTheme.typography.bodyLarge
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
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
        HorizontalDivider()
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(entries, key = { it.id }) { entry ->
                ListItem(
                    onClick = { onSelect(entry.id) },
                    modifier = Modifier.fillMaxWidth(),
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
                )
            }
        }
    }
}
