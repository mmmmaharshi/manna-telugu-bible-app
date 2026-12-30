package com.example.composedemo.manna

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    picker: PickerState,
    books: List<Book>,
    onSelectBook: (Int) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        when (picker) {
            PickerState.Books -> BookList(books = books, onSelectBook = onSelectBook)
            is PickerState.Chapters -> ChapterList(
                bookName = picker.book.name,
                chapterNumbers = picker.chapterNumbers,
                onSelectChapter = onSelectChapter,
            )
        }
    }
}

@Composable
private fun BookList(books: List<Book>, onSelectBook: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp),
    ) {
        item {
            SheetHeading("Books")
        }
        items(books, key = { it.id }) { book ->
            ListItem(
                headlineContent = { Text(book.name) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onSelectBook(book.id) },
            )
        }
    }
}

@Composable
private fun ChapterList(
    bookName: String,
    chapterNumbers: List<Int>,
    onSelectChapter: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp),
    ) {
        item {
            SheetHeading(bookName)
        }
        items(chapterNumbers, key = { it }) { chapterNumber ->
            ListItem(
                headlineContent = { Text("Chapter $chapterNumber") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onSelectChapter(chapterNumber) },
            )
        }
    }
}

@Composable
private fun SheetHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}
