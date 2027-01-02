package com.maharshi.mannabible.manna

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AppStateController(
    private val bibleTextSource: BibleTextSource,
    private val localStorage: LocalStorage,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _state = MutableStateFlow<AppState>(AppState.Loading)
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _themeMode = MutableStateFlow(localStorage.loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _verseFontSize =
        MutableStateFlow(
            normalizeVerseFontSize(localStorage.loadVerseFontSize()),
        )
    val verseFontSize: StateFlow<Float> = _verseFontSize.asStateFlow()

    private val actionMutex = Mutex()

    suspend fun start() {
        serialized { loadBible() }
    }

    suspend fun retry() {
        serialized { loadBible() }
    }

    suspend fun previousChapter() {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (!ready.reader.canGoPreviousChapter) {
                return@serialized
            }
            val destination = previousDestination(ready) ?: return@serialized
            openChapter(destination, anchor = 1)
        }
    }

    suspend fun nextChapter() {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (!ready.reader.canGoNextChapter) {
                return@serialized
            }
            val destination = nextDestination(ready) ?: return@serialized
            openChapter(destination, anchor = 1)
        }
    }

    suspend fun openPicker() =
        navigate { screen ->
            (screen as? ActiveScreen.Reader)?.copy(picker = PickerState.Books)
        }

    suspend fun closePicker() =
        navigate { screen ->
            (screen as? ActiveScreen.Reader)?.copy(picker = PickerState.Closed)
        }

    suspend fun selectBook(bookId: Int) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (currentPicker() == null) {
                return@serialized
            }
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            val chapterNumbers = bibleTextSource.chapters(book.id)
            if (chapterNumbers.isEmpty()) {
                return@serialized
            }
            val selectedChapter =
                if (
                    book.id == ready.reader.book.id && ready.reader.chapterNumber in chapterNumbers
                ) {
                    ready.reader.chapterNumber
                } else {
                    chapterNumbers.first()
                }
            val selection = loadPickerSelection(book, chapterNumbers, selectedChapter)
            _state.value = ready.copy(activeScreen = ActiveScreen.Reader(selection))
        }
    }

    suspend fun browseChapter(
        bookId: Int,
        chapterNumber: Int,
    ) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val picker = currentPicker() ?: return@serialized
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            val chapterNumbers =
                if (picker is PickerState.Chapters && picker.book.id == book.id) {
                    picker.chapterNumbers
                } else {
                    bibleTextSource.chapters(book.id)
                }
            if (chapterNumber !in chapterNumbers) {
                return@serialized
            }
            val selection = loadPickerSelection(book, chapterNumbers, chapterNumber)
            _state.value = ready.copy(activeScreen = ActiveScreen.Reader(selection))
        }
    }

    suspend fun selectVerse(
        bookId: Int,
        chapterNumber: Int,
        verseNumber: Int,
    ) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (currentPicker() == null) {
                return@serialized
            }
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            openChapter(ChapterDestination(book, chapterNumber), anchor = verseNumber)
        }
    }

    suspend fun openHighlightsScreen() =
        navigate { screen ->
            when (screen) {
                is ActiveScreen.Reader, is ActiveScreen.Settings -> ActiveScreen.Highlights
                is ActiveScreen.Highlights, ActiveScreen.About -> null
            }
        }

    suspend fun openReaderScreen() =
        navigate { screen ->
            if (screen is ActiveScreen.About) {
                null
            } else {
                ActiveScreen.Reader()
            }
        }

    suspend fun openSettingsScreen() =
        navigate { screen ->
            when (screen) {
                is ActiveScreen.Reader, is ActiveScreen.Highlights -> ActiveScreen.Settings
                is ActiveScreen.Settings, ActiveScreen.About -> null
            }
        }

    suspend fun openAboutScreen() =
        navigate { screen ->
            if (screen is ActiveScreen.Settings) {
                ActiveScreen.About
            } else {
                null
            }
        }

    suspend fun closeAboutScreen() =
        navigate { screen ->
            if (screen is ActiveScreen.About) {
                ActiveScreen.Settings
            } else {
                null
            }
        }

    fun setDarkTheme(enabled: Boolean) {
        val mode =
            if (enabled) {
                ThemeMode.Dark
            } else {
                ThemeMode.Light
            }
        _themeMode.value = mode
        localStorage.saveThemeMode(mode)
    }

    fun setVerseFontSize(size: Float) {
        val snapped = normalizeVerseFontSize(size)
        _verseFontSize.value = snapped
        localStorage.saveVerseFontSize(snapped)
    }

    suspend fun toggleHighlight(verseNumber: Int) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (ready.reader.verses.none { it.number == verseNumber }) {
                return@serialized
            }
            val reference =
                VerseReference(
                    bookId = ready.reader.book.id,
                    chapter = ready.reader.chapterNumber,
                    verse = verseNumber,
                )
            val references = ready.highlightedReferences
            val updated =
                if (reference in references) {
                    references - reference
                } else {
                    references + reference
                }
            applyHighlights(ready, updated)
        }
    }

    suspend fun removeHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val references = ready.highlightedReferences
            if (reference !in references) {
                return@serialized
            }
            applyHighlights(ready, references - reference)
        }
    }

    suspend fun restoreHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (reference in ready.highlightedReferences) {
                return@serialized
            }
            if (!isValidReference(reference, ready.books)) {
                return@serialized
            }
            applyHighlights(ready, ready.highlightedReferences + reference)
        }
    }

    suspend fun jumpToHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val book = ready.books.find { it.id == reference.bookId } ?: return@serialized
            openChapter(ChapterDestination(book, reference.chapter), anchor = reference.verse)
        }
    }

    suspend fun updateVerseAnchor(verseNumber: Int) {
        serialized {
            val ready = currentReaderReady() ?: return@serialized
            if (ready.reader.verses.none { it.number == verseNumber }) {
                return@serialized
            }
            _state.value = ready.copy(reader = ready.reader.copy(verseAnchor = verseNumber))
            localStorage.saveReadingPosition(
                ReadingPosition(ready.reader.book.id, ready.reader.chapterNumber, verseNumber),
            )
        }
    }

    private suspend fun navigate(transform: (ActiveScreen) -> ActiveScreen?) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val nextScreen = transform(ready.activeScreen) ?: return@serialized
            _state.value = ready.copy(activeScreen = nextScreen)
        }
    }

    private suspend fun applyHighlights(
        ready: AppState.Ready,
        updated: Set<VerseReference>,
    ) {
        val rows = buildHighlightRows(ready.books, updated)
        localStorage.saveHighlights(updated)
        _state.value = ready.copy(highlights = rows)
    }

    private fun currentReady(): AppState.Ready? = _state.value as? AppState.Ready

    private fun currentReaderReady(): AppState.Ready? = currentReady()?.takeIf { it.activeScreen is ActiveScreen.Reader }

    private fun currentPicker(): PickerState.Open? = ((currentReady()?.activeScreen as? ActiveScreen.Reader)?.picker as? PickerState.Open)

    private suspend fun loadPickerSelection(
        book: Book,
        chapterNumbers: List<Int>,
        selectedChapter: Int,
    ): PickerState.Chapters {
        val verseNumbers = bibleTextSource.verses(book.id, selectedChapter).map { it.number }
        return PickerState.Chapters(book, chapterNumbers, selectedChapter, verseNumbers)
    }

    private suspend fun loadBible() {
        _state.value = AppState.Loading
        val ready =
            try {
                withContext(ioDispatcher) { loadPreparedBible() }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _state.value = AppState.Error
                return
            }
        _state.value = ready
    }

    private suspend fun loadPreparedBible(): AppState.Ready {
        val loadedBooks = bibleTextSource.books()
        val knownBookIds = loadedBooks.mapTo(mutableSetOf()) { it.id }
        val storedReferences =
            localStorage
                .loadHighlights()
                .filter { it.bookId in knownBookIds }
                .distinct()
        val verseTexts = bibleTextSource.verses(storedReferences)
        val validReferences = storedReferences.filterTo(mutableSetOf()) { it in verseTexts }
        val savedPosition = localStorage.loadReadingPosition()
        val savedBook =
            savedPosition?.let { position ->
                loadedBooks.find { it.id == position.bookId }
            }
        val book = savedBook ?: loadedBooks.first()
        val chapterNumbers = bibleTextSource.chapters(book.id)
        if (chapterNumbers.isEmpty()) {
            error("Book ${book.id} has no chapters")
        }
        val savedChapter =
            savedPosition
                ?.takeIf { savedBook != null }
                ?.chapter
                ?.takeIf { it in chapterNumbers }
        val chapterNumber = savedChapter ?: chapterNumbers.first()
        val verses = bibleTextSource.verses(book.id, chapterNumber)
        val anchor =
            savedPosition
                ?.takeIf { position ->
                    savedChapter != null && verses.any { verse -> verse.number == position.verseAnchor }
                }?.verseAnchor
                ?: 1
        val rows = buildHighlightRows(loadedBooks, validReferences)
        return buildReadyState(
            books = loadedBooks,
            book = book,
            chapterNumber = chapterNumber,
            chapterNumbers = chapterNumbers,
            verses = verses,
            anchor = anchor,
            highlightRows = rows,
            activeScreen = ActiveScreen.Reader(),
        )
    }

    private suspend fun isValidReference(
        reference: VerseReference,
        knownBooks: List<Book>,
    ): Boolean {
        if (knownBooks.none { it.id == reference.bookId }) {
            return false
        }
        return bibleTextSource.verse(reference) != null
    }

    private suspend fun buildHighlightRows(
        books: List<Book>,
        references: Set<VerseReference>,
    ): List<HighlightRow> {
        val bookOrder = books.withIndex().associate { (index, book) -> book.id to index }
        val bookNames = books.associate { it.id to it.name }
        val ordered =
            references.sortedWith(
                compareBy<VerseReference> { bookOrder[it.bookId] ?: Int.MAX_VALUE }
                    .thenBy { it.chapter }
                    .thenBy { it.verse },
            )
        val verseTexts = bibleTextSource.verses(ordered)
        return ordered.mapNotNull { reference ->
            val bookName = bookNames[reference.bookId] ?: return@mapNotNull null
            val text = verseTexts[reference] ?: return@mapNotNull null
            HighlightRow(reference, bookName, text)
        }
    }

    private fun buildReadyState(
        books: List<Book>,
        book: Book,
        chapterNumber: Int,
        chapterNumbers: List<Int>,
        verses: List<Verse>,
        anchor: Int,
        highlightRows: List<HighlightRow>,
        activeScreen: ActiveScreen,
        scrollRequestId: Long = 0L,
    ): AppState.Ready {
        val bookIndex = books.indexOfFirst { it.id == book.id }
        val chapterIndex = chapterNumbers.indexOf(chapterNumber)
        return AppState.Ready(
            books = books,
            reader =
                ReaderState(
                    book = book,
                    chapterNumber = chapterNumber,
                    chapterNumbers = chapterNumbers,
                    verses = verses,
                    verseAnchor = anchor,
                    scrollRequestId = scrollRequestId,
                    canGoPreviousChapter = bookIndex > 0 || chapterIndex > 0,
                    canGoNextChapter = bookIndex < books.lastIndex || chapterIndex < chapterNumbers.lastIndex,
                ),
            highlights = highlightRows,
            activeScreen = activeScreen,
        )
    }

    private suspend fun openChapter(
        destination: ChapterDestination,
        anchor: Int,
    ) {
        val ready = currentReady() ?: return
        val verses = bibleTextSource.verses(destination.book.id, destination.chapterNumber)
        if (verses.none { it.number == anchor }) {
            return
        }
        val chapterNumbers = bibleTextSource.chapters(destination.book.id)
        if (chapterNumbers.isEmpty()) {
            return
        }
        _state.value =
            buildReadyState(
                books = ready.books,
                book = destination.book,
                chapterNumber = destination.chapterNumber,
                chapterNumbers = chapterNumbers,
                verses = verses,
                anchor = anchor,
                highlightRows = ready.highlights,
                activeScreen = ActiveScreen.Reader(),
                scrollRequestId = ready.reader.scrollRequestId + 1,
            )
        localStorage.saveReadingPosition(
            ReadingPosition(destination.book.id, destination.chapterNumber, anchor),
        )
    }

    private suspend fun previousDestination(ready: AppState.Ready): ChapterDestination? {
        val reader = ready.reader
        val chapterIndex = reader.chapterNumbers.indexOf(reader.chapterNumber)
        if (chapterIndex > 0) {
            return ChapterDestination(reader.book, reader.chapterNumbers[chapterIndex - 1])
        }
        val bookIndex = ready.books.indexOfFirst { it.id == reader.book.id }
        if (bookIndex <= 0) {
            return null
        }
        val previousBook = ready.books[bookIndex - 1]
        val previousChapters = bibleTextSource.chapters(previousBook.id)
        if (previousChapters.isEmpty()) {
            return null
        }
        return ChapterDestination(previousBook, previousChapters.last())
    }

    private suspend fun nextDestination(ready: AppState.Ready): ChapterDestination? {
        val reader = ready.reader
        val chapterIndex = reader.chapterNumbers.indexOf(reader.chapterNumber)
        if (chapterIndex in 0 until reader.chapterNumbers.lastIndex) {
            return ChapterDestination(reader.book, reader.chapterNumbers[chapterIndex + 1])
        }
        val bookIndex = ready.books.indexOfFirst { it.id == reader.book.id }
        if (bookIndex !in 0 until ready.books.lastIndex) {
            return null
        }
        val nextBook = ready.books[bookIndex + 1]
        val nextChapters = bibleTextSource.chapters(nextBook.id)
        if (nextChapters.isEmpty()) {
            return null
        }
        return ChapterDestination(nextBook, nextChapters.first())
    }

    private suspend fun serialized(block: suspend () -> Unit) {
        actionMutex.withLock { block() }
    }

    private data class ChapterDestination(
        val book: Book,
        val chapterNumber: Int,
    )
}
