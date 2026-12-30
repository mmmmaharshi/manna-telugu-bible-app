package com.example.composedemo.manna

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class AppStateController(
    private val bibleTextSource: BibleTextSource,
    private val localStorage: LocalStorage,
) {
    private val _state = MutableStateFlow<AppState>(AppState.Loading)
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _themeMode = MutableStateFlow(localStorage.loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val stateMachine = MannaStateMachine()
    private var books: List<Book> = emptyList()
    private var highlights: Set<Highlight> = emptySet()
    private var pickerBook: Book? = null

    suspend fun start() {
        loadBible()
    }

    suspend fun retry() {
        loadBible()
    }

    fun previousChapter() {
        val ready = currentReady() ?: return
        if (!ready.reader.canGoPreviousChapter) return
        val destination = previousDestination(ready.reader) ?: return
        openChapter(destination, anchor = 1)
    }

    fun nextChapter() {
        val ready = currentReady() ?: return
        if (!ready.reader.canGoNextChapter) return
        val destination = nextDestination(ready.reader) ?: return
        openChapter(destination, anchor = 1)
    }

    fun openPicker() {
        val ready = currentReaderReady() ?: return
        pickerBook = null
        stateMachine.process(MannaEvent.PickerOpened)
        publishScreen(ready)
    }

    fun closePicker() {
        val ready = currentReady() ?: return
        if (ready.readerScreenWithPicker() == null) return
        pickerBook = null
        stateMachine.process(MannaEvent.PickerClosed)
        publishScreen(ready)
    }

    fun selectBook(bookId: Int) {
        val ready = currentReady() ?: return
        if (ready.readerScreenWithPicker() == null) return
        val book = books.find { it.id == bookId } ?: return
        pickerBook = book
        stateMachine.process(MannaEvent.BookSelected)
        publishScreen(ready)
    }

    fun selectChapter(chapterNumber: Int) {
        val ready = currentReady() ?: return
        val picker = ready.chapterPicker() ?: return
        if (bibleTextSource.chapters(picker.book.id).none { it.number == chapterNumber }) return
        stateMachine.process(MannaEvent.ChapterSelected)
        openChapter(ChapterDestination(picker.book, chapterNumber), anchor = 1)
    }

    fun openHighlightsScreen() {
        val ready = currentReady() ?: return
        pickerBook = null
        stateMachine.process(MannaEvent.HighlightsOpened)
        publishScreen(ready)
    }

    fun openReaderScreen() {
        val ready = currentReady() ?: return
        pickerBook = null
        stateMachine.process(MannaEvent.ReaderOpened)
        publishScreen(ready)
    }

    fun openSettingsScreen() {
        val ready = currentReady() ?: return
        pickerBook = null
        stateMachine.process(MannaEvent.SettingsOpened)
        publishScreen(ready)
    }

    fun setDarkTheme(enabled: Boolean) {
        val mode = if (enabled) ThemeMode.Dark else ThemeMode.Light
        _themeMode.value = mode
        localStorage.saveThemeMode(mode)
    }

    fun toggleHighlight(verseNumber: Int) {
        val ready = currentReady() ?: return
        if (ready.reader.verses.none { it.number == verseNumber }) return
        val reference = VerseReference(
            bookId = ready.reader.book.id,
            chapter = ready.reader.chapterNumber,
            verse = verseNumber,
        )
        val updated = if (highlights.any { it.reference == reference }) {
            highlights.filterNot { it.reference == reference }.toSet()
        } else {
            highlights + Highlight(reference)
        }
        applyHighlights(ready, updated)
    }

    fun removeHighlight(reference: VerseReference) {
        val ready = currentReady() ?: return
        if (highlights.none { it.reference == reference }) return
        applyHighlights(ready, highlights.filterNot { it.reference == reference }.toSet())
    }

    fun jumpToHighlight(reference: VerseReference) {
        if (currentReady() == null) return
        if (!isValidReference(reference)) return
        val book = books.find { it.id == reference.bookId } ?: return
        openChapter(ChapterDestination(book, reference.chapter), anchor = reference.verse)
    }

    fun updateVerseAnchor(verseNumber: Int) {
        val ready = currentReaderReady() ?: return
        if (ready.reader.verses.none { it.number == verseNumber }) return
        _state.value = ready.copy(reader = ready.reader.copy(verseAnchor = verseNumber))
        localStorage.saveReadingPosition(
            ReadingPosition(ready.reader.book.id, ready.reader.chapterNumber, verseNumber),
        )
    }

    private fun publishScreen(ready: AppState.Ready) {
        _state.value = ready.copy(activeScreen = activeScreen())
    }

    private fun activeScreen(): ActiveScreen = when (stateMachine.activeState) {
        is MannaState.Reader -> ActiveScreen.Reader()
        is MannaState.BookPicker -> ActiveScreen.Reader(PickerState.Books)
        is MannaState.ChapterPicker -> chapterPickerScreen()
        is MannaState.Highlights -> ActiveScreen.Highlights
        is MannaState.Settings -> ActiveScreen.Settings
        is MannaState.Loading, is MannaState.Error -> ActiveScreen.Reader()
    }

    private fun chapterPickerScreen(): ActiveScreen {
        val book = pickerBook ?: return ActiveScreen.Reader()
        val chapterNumbers = bibleTextSource.chapters(book.id).map { it.number }
        return ActiveScreen.Reader(PickerState.Chapters(book, chapterNumbers))
    }

    private fun applyHighlights(ready: AppState.Ready, updated: Set<Highlight>) {
        highlights = updated
        localStorage.saveHighlights(updated)
        _state.value = readyState(
            book = ready.reader.book,
            chapterNumber = ready.reader.chapterNumber,
            verses = ready.reader.verses,
            anchor = ready.reader.verseAnchor,
            scrollRequestId = ready.reader.scrollRequestId,
        )
    }

    private fun currentReady(): AppState.Ready? = when (val state = _state.value) {
        is AppState.Ready -> state
        else -> null
    }

    private fun currentReaderReady(): AppState.Ready? =
        currentReady()?.takeIf { it.readerScreen() != null }

    private fun AppState.Ready.readerScreen(): ActiveScreen.Reader? =
        when (val screen = activeScreen) {
            is ActiveScreen.Reader -> screen
            is ActiveScreen.Highlights, ActiveScreen.Settings -> null
        }

    private fun AppState.Ready.readerScreenWithPicker(): ActiveScreen.Reader? =
        readerScreen()?.takeIf { it.picker != null }

    private fun AppState.Ready.chapterPicker(): PickerState.Chapters? {
        val screen = readerScreen() ?: return null
        return when (val picker = screen.picker) {
            is PickerState.Chapters -> picker
            PickerState.Books, null -> null
        }
    }

    private suspend fun loadBible() {
        if (stateMachine.activeState is MannaState.Error) {
            stateMachine.process(MannaEvent.RetryRequested)
        }
        _state.value = AppState.Loading
        val ready = try {
            withContext(Dispatchers.IO) { loadReadyState() }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            stateMachine.process(MannaEvent.LoadFailed)
            _state.value = AppState.Error
            return
        }
        stateMachine.process(MannaEvent.LoadSucceeded)
        _state.value = ready.copy(activeScreen = activeScreen())
    }

    private fun loadReadyState(): AppState.Ready {
        books = bibleTextSource.books()
        highlights = localStorage.loadHighlights().filter { isValidReference(it.reference) }.toSet()
        val savedPosition = localStorage.loadReadingPosition()
        return restorePosition(savedPosition)
    }

    private fun isValidReference(reference: VerseReference): Boolean {
        if (books.none { it.id == reference.bookId }) return false
        if (bibleTextSource.chapters(reference.bookId).none { it.number == reference.chapter }) return false
        return bibleTextSource.verse(reference) != null
    }

    private fun buildHighlightRows(): List<HighlightRow> {
        val bookOrder = books.withIndex().associate { (index, book) -> book.id to index }
        return highlights
            .sortedWith(
                compareBy<Highlight> { bookOrder[it.reference.bookId] ?: Int.MAX_VALUE }
                    .thenBy { it.reference.chapter }
                    .thenBy { it.reference.verse },
            )
            .mapNotNull { highlight ->
                val reference = highlight.reference
                val book = books.find { it.id == reference.bookId } ?: return@mapNotNull null
                val verse = bibleTextSource.verse(reference) ?: return@mapNotNull null
                HighlightRow(reference, book.name, verse.text)
            }
    }

    private fun restorePosition(savedPosition: ReadingPosition?): AppState.Ready {
        val firstBook = books.first()
        val savedBook = savedPosition?.let { position -> books.find { it.id == position.bookId } }
        val book = savedBook ?: firstBook
        val chapters = bibleTextSource.chapters(book.id)
        val savedChapter = savedPosition
            ?.takeIf { savedBook != null }
            ?.let { position -> chapters.find { it.number == position.chapter } }
        val chapter = savedChapter ?: chapters.first()
        val verses = bibleTextSource.verses(book.id, chapter.number)
        val anchor = savedPosition
            ?.takeIf { position ->
                savedChapter != null && verses.any { verse -> verse.number == position.verseAnchor }
            }
            ?.verseAnchor
            ?: 1
        return readyState(book, chapter.number, verses, anchor)
    }

    private fun readyState(
        book: Book,
        chapterNumber: Int,
        verses: List<Verse>,
        anchor: Int,
        scrollRequestId: Long = 0L,
    ): AppState.Ready {
        val bookIndex = books.indexOfFirst { it.id == book.id }
        val chapters = bibleTextSource.chapters(book.id)
        val chapterIndex = chapters.indexOfFirst { it.number == chapterNumber }
        return AppState.Ready(
            books = books,
            reader = ReaderState(
                book = book,
                chapterNumber = chapterNumber,
                verses = verses,
                verseAnchor = anchor,
                scrollRequestId = scrollRequestId,
                highlightedReferences = highlights.map { it.reference }.toSet(),
                canGoPreviousChapter = bookIndex > 0 || chapterIndex > 0,
                canGoNextChapter = bookIndex < books.lastIndex || chapterIndex < chapters.lastIndex,
            ),
            highlights = buildHighlightRows(),
            activeScreen = activeScreen(),
        )
    }

    private fun openChapter(destination: ChapterDestination, anchor: Int) {
        val verses = bibleTextSource.verses(destination.book.id, destination.chapterNumber)
        val scrollRequestId = (currentReady()?.reader?.scrollRequestId ?: 0L) + 1
        pickerBook = null
        stateMachine.process(MannaEvent.ReaderOpened)
        _state.value = readyState(
            book = destination.book,
            chapterNumber = destination.chapterNumber,
            verses = verses,
            anchor = anchor,
            scrollRequestId = scrollRequestId,
        )
        localStorage.saveReadingPosition(
            ReadingPosition(destination.book.id, destination.chapterNumber, anchor),
        )
    }

    private fun previousDestination(reader: ReaderState): ChapterDestination? {
        val chapters = bibleTextSource.chapters(reader.book.id)
        val chapterIndex = chapters.indexOfFirst { it.number == reader.chapterNumber }
        if (chapterIndex > 0) {
            return ChapterDestination(reader.book, chapters[chapterIndex - 1].number)
        }
        val bookIndex = books.indexOfFirst { it.id == reader.book.id }
        if (bookIndex <= 0) return null
        val previousBook = books[bookIndex - 1]
        val previousChapters = bibleTextSource.chapters(previousBook.id)
        return ChapterDestination(previousBook, previousChapters.last().number)
    }

    private fun nextDestination(reader: ReaderState): ChapterDestination? {
        val chapters = bibleTextSource.chapters(reader.book.id)
        val chapterIndex = chapters.indexOfFirst { it.number == reader.chapterNumber }
        if (chapterIndex in 0 until chapters.lastIndex) {
            return ChapterDestination(reader.book, chapters[chapterIndex + 1].number)
        }
        val bookIndex = books.indexOfFirst { it.id == reader.book.id }
        if (bookIndex !in 0 until books.lastIndex) return null
        val nextBook = books[bookIndex + 1]
        val nextChapters = bibleTextSource.chapters(nextBook.id)
        return ChapterDestination(nextBook, nextChapters.first().number)
    }

    private data class ChapterDestination(val book: Book, val chapterNumber: Int)
}
