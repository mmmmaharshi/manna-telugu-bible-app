package com.maharshi.mannabible.manna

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

    private val _verseFontSize = MutableStateFlow(
        LocalStorageCodec.decodeVerseFontSize(localStorage.loadVerseFontSize()),
    )
    val verseFontSize: StateFlow<Float> = _verseFontSize.asStateFlow()

    private val stateMachine = MannaStateMachine()
    private var books: List<Book> = emptyList()
    private var highlights: Set<Highlight> = emptySet()

    suspend fun start() {
        loadBible()
    }

    suspend fun retry() {
        loadBible()
    }

    suspend fun previousChapter() {
        val ready = currentReady() ?: return
        if (!ready.reader.canGoPreviousChapter) return
        val destination = previousDestination(ready.reader) ?: return
        openChapter(destination, anchor = 1)
    }

    suspend fun nextChapter() {
        val ready = currentReady() ?: return
        if (!ready.reader.canGoNextChapter) return
        val destination = nextDestination(ready.reader) ?: return
        openChapter(destination, anchor = 1)
    }

    fun openPicker() {
        val ready = currentReady() ?: return
        stateMachine.process(MannaEvent.PickerOpened)
        publishScreen(ready)
    }

    fun closePicker() {
        val ready = currentReady() ?: return
        stateMachine.process(MannaEvent.PickerClosed)
        publishScreen(ready)
    }

    suspend fun selectBook(bookId: Int) {
        val ready = currentReady() ?: return
        val book = books.find { it.id == bookId } ?: return
        val chapterNumbers = bibleTextSource.chapters(book.id).map { it.number }
        if (chapterNumbers.isEmpty()) return
        val selectedChapter = if (book.id == ready.reader.book.id && ready.reader.chapterNumber in chapterNumbers) {
            ready.reader.chapterNumber
        } else {
            chapterNumbers.first()
        }
        val verseNumbers = bibleTextSource.verses(book.id, selectedChapter).map { it.number }
        stateMachine.process(
            MannaEvent.BookSelected(
                ChapterPickerSelection(book, chapterNumbers, selectedChapter, verseNumbers),
            ),
        )
        publishScreen(ready)
    }

    suspend fun selectChapter(chapterNumber: Int) {
        currentReady() ?: return
        val state = stateMachine.activeState
        if (state !is ChapterPickerState) return
        val selection = state.data
        if (chapterNumber !in selection.chapterNumbers) return
        openChapter(ChapterDestination(selection.book, chapterNumber), anchor = 1)
    }

    suspend fun browseChapter(bookId: Int, chapterNumber: Int) {
        val ready = currentReady() ?: return
        val state = stateMachine.activeState
        if (state !is MannaState.BookPicker && state !is ChapterPickerState) return
        val book = books.find { it.id == bookId } ?: return
        val chapterNumbers = if (state is ChapterPickerState && state.data.book.id == book.id) {
            state.data.chapterNumbers
        } else {
            bibleTextSource.chapters(book.id).map { it.number }
        }
        if (chapterNumber !in chapterNumbers) return
        val verseNumbers = bibleTextSource.verses(book.id, chapterNumber).map { it.number }
        stateMachine.process(
            MannaEvent.ChapterBrowsed(
                ChapterPickerSelection(book, chapterNumbers, chapterNumber, verseNumbers),
            ),
        )
        publishScreen(ready)
    }

    suspend fun selectVerse(bookId: Int, chapterNumber: Int, verseNumber: Int) {
        currentReady() ?: return
        val state = stateMachine.activeState
        if (state !is MannaState.BookPicker && state !is ChapterPickerState) return
        val book = books.find { it.id == bookId } ?: return
        val reference = VerseReference(bookId, chapterNumber, verseNumber)
        if (bibleTextSource.verse(reference) == null) return
        openChapter(ChapterDestination(book, chapterNumber), anchor = verseNumber)
    }

    fun openHighlightsScreen() {
        val ready = currentReady() ?: return
        stateMachine.process(MannaEvent.HighlightsOpened)
        publishScreen(ready)
    }

    fun openReaderScreen() {
        val ready = currentReady() ?: return
        stateMachine.process(MannaEvent.ReaderOpened)
        publishScreen(ready)
    }

    fun openSettingsScreen() {
        val ready = currentReady() ?: return
        stateMachine.process(MannaEvent.SettingsOpened)
        publishScreen(ready)
    }

    fun setDarkTheme(enabled: Boolean) {
        val mode = if (enabled) ThemeMode.Dark else ThemeMode.Light
        _themeMode.value = mode
        localStorage.saveThemeMode(mode)
    }

    fun setVerseFontSize(size: Float) {
        val snapped = LocalStorageCodec.decodeVerseFontSize(size)
        _verseFontSize.value = snapped
        localStorage.saveVerseFontSize(snapped)
    }

    suspend fun toggleHighlight(verseNumber: Int) {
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

    suspend fun removeHighlight(reference: VerseReference) {
        val ready = currentReady() ?: return
        if (highlights.none { it.reference == reference }) return
        applyHighlights(ready, highlights.filterNot { it.reference == reference }.toSet())
    }

    suspend fun restoreHighlight(reference: VerseReference) {
        val ready = currentReady() ?: return
        if (!isValidReference(reference)) return
        if (highlights.any { it.reference == reference }) return
        applyHighlights(ready, highlights + Highlight(reference))
    }

    suspend fun jumpToHighlight(reference: VerseReference) {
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

    private fun activeScreen(): ActiveScreen {
        val state = stateMachine.activeState
        check(state is MannaScreenState) { "State $state has no active screen" }
        return state.activeScreen()
    }

    private suspend fun applyHighlights(ready: AppState.Ready, updated: Set<Highlight>) {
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
        currentReady()?.takeIf { activeScreen() is ActiveScreen.Reader }

    private suspend fun loadBible() {
        if (stateMachine.activeState !is MannaState.Loading) {
            stateMachine.process(MannaEvent.LoadRequested)
        }
        _state.value = AppState.Loading
        val loaded = try {
            withContext(Dispatchers.IO) { loadBibleData() }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            stateMachine.process(MannaEvent.LoadFailed)
            _state.value = AppState.Error
            return
        }
        books = loaded.books
        highlights = loaded.highlights
        stateMachine.process(MannaEvent.LoadSucceeded)
        _state.value = restorePosition(loaded.savedPosition)
    }

    private suspend fun loadBibleData(): LoadedBible {
        val loadedBooks = bibleTextSource.books()
        val validHighlights = localStorage.loadHighlights()
            .filter { isValidReference(it.reference, loadedBooks) }
            .toSet()
        return LoadedBible(
            books = loadedBooks,
            highlights = validHighlights,
            savedPosition = localStorage.loadReadingPosition(),
        )
    }

    private suspend fun isValidReference(
        reference: VerseReference,
        knownBooks: List<Book> = books,
    ): Boolean {
        if (knownBooks.none { it.id == reference.bookId }) return false
        if (bibleTextSource.chapters(reference.bookId).none { it.number == reference.chapter }) return false
        return bibleTextSource.verse(reference) != null
    }

    private suspend fun buildHighlightRows(): List<HighlightRow> {
        val bookOrder = books.withIndex().associate { (index, book) -> book.id to index }
        val bookNames = books.associate { it.id to it.name }
        val ordered = highlights.sortedWith(
            compareBy<Highlight> { bookOrder[it.reference.bookId] ?: Int.MAX_VALUE }
                .thenBy { it.reference.chapter }
                .thenBy { it.reference.verse },
        )
        val verseTexts = bibleTextSource.verses(ordered.map { it.reference })
        return ordered.mapNotNull { highlight ->
            val reference = highlight.reference
            val bookName = bookNames[reference.bookId] ?: return@mapNotNull null
            val text = verseTexts[reference] ?: return@mapNotNull null
            HighlightRow(reference, bookName, text)
        }
    }

    private suspend fun restorePosition(savedPosition: ReadingPosition?): AppState.Ready {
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

    private suspend fun readyState(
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
                chapterNumbers = chapters.map { it.number },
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

    private suspend fun openChapter(destination: ChapterDestination, anchor: Int) {
        val verses = bibleTextSource.verses(destination.book.id, destination.chapterNumber)
        val scrollRequestId = (currentReady()?.reader?.scrollRequestId ?: 0L) + 1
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

    private suspend fun previousDestination(reader: ReaderState): ChapterDestination? {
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

    private suspend fun nextDestination(reader: ReaderState): ChapterDestination? {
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

    private data class LoadedBible(
        val books: List<Book>,
        val highlights: Set<Highlight>,
        val savedPosition: ReadingPosition?,
    )

    private data class ChapterDestination(val book: Book, val chapterNumber: Int)
}
