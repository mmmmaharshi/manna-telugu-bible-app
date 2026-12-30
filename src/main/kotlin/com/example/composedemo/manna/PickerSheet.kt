package com.example.composedemo.manna

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
                entries = books.map { PickerEntry(it.id, it.name) },
                onSelect = onSelectBook,
            )
            is PickerState.Chapters -> PickerList(
                heading = picker.book.name,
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
    entries: List<PickerEntry>,
    onSelect: (Int) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            ListItem(
                content = {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
            )
        }
        items(entries, key = { it.id }) { entry ->
            ListItem(
                onClick = { onSelect(entry.id) },
                modifier = Modifier.fillMaxWidth(),
                content = { Text(entry.label) },
            )
        }
    }
}
