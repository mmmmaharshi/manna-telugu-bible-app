package com.maharshi.mannabible.manna

import kotlinx.coroutines.CancellationException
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
            if (!ready.reader.canGoPreviousChapter) return@serialized
            val destination = previousDestination(ready) ?: return@serialized
            openChapter(destination, anchor = 1)
        }
    }

    suspend fun nextChapter() {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (!ready.reader.canGoNextChapter) return@serialized
            val destination = nextDestination(ready) ?: return@serialized
            openChapter(destination, anchor = 1)
        }
    }

    suspend fun openPicker() = changeScreen(MannaEvent.PickerOpened)

    suspend fun closePicker() = changeScreen(MannaEvent.PickerClosed)

    suspend fun selectBook(bookId: Int) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (!isPickerActive()) return@serialized
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            val chapterNumbers = bibleTextSource.chapters(book.id).map { it.number }
            if (chapterNumbers.isEmpty()) return@serialized
            val selectedChapter = if (
                book.id == ready.reader.book.id && ready.reader.chapterNumber in chapterNumbers
            ) {
                ready.reader.chapterNumber
            } else {
                chapterNumbers.first()
            }
            val selection = loadPickerSelection(book, chapterNumbers, selectedChapter)
            stateMachine.process(MannaEvent.PickerSelectionChanged(selection))
            publishActiveScreen()
        }
    }

    suspend fun browseChapter(bookId: Int, chapterNumber: Int) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val state = stateMachine.activeState
            if (state !is MannaState.BookPicker && state !is ChapterPickerState) return@serialized
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            val chapterNumbers = if (state is ChapterPickerState && state.data.book.id == book.id) {
                state.data.chapterNumbers
            } else {
                bibleTextSource.chapters(book.id).map { it.number }
            }
            if (chapterNumber !in chapterNumbers) return@serialized
            val selection = loadPickerSelection(book, chapterNumbers, chapterNumber)
            stateMachine.process(MannaEvent.PickerSelectionChanged(selection))
            publishActiveScreen()
        }
    }

    suspend fun selectVerse(bookId: Int, chapterNumber: Int, verseNumber: Int) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (!isPickerActive()) return@serialized
            val book = ready.books.find { it.id == bookId } ?: return@serialized
            openChapter(
                destination = ChapterDestination(book, chapterNumber),
                anchor = verseNumber,
                requireAnchor = true,
            )
        }
    }

    suspend fun openHighlightsScreen() = changeScreen(MannaEvent.HighlightsOpened)

    suspend fun openReaderScreen() = changeScreen(MannaEvent.ReaderOpened)

    suspend fun openSettingsScreen() = changeScreen(MannaEvent.SettingsOpened)

    suspend fun openAboutScreen() = changeScreen(MannaEvent.AboutOpened)

    suspend fun closeAboutScreen() = changeScreen(MannaEvent.AboutClosed)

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
        serialized {
            val ready = currentReady() ?: return@serialized
            if (ready.reader.verses.none { it.number == verseNumber }) return@serialized
            val reference = VerseReference(
                bookId = ready.reader.book.id,
                chapter = ready.reader.chapterNumber,
                verse = verseNumber,
            )
            val refs = ready.reader.highlightedReferences
            val updated = if (reference in refs) refs - reference else refs + reference
            applyHighlights(ready, updated)
        }
    }

    suspend fun removeHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val refs = ready.reader.highlightedReferences
            if (reference !in refs) return@serialized
            applyHighlights(ready, refs - reference)
        }
    }

    suspend fun restoreHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            if (reference in ready.reader.highlightedReferences) return@serialized
            if (!isValidReference(reference, ready.books)) return@serialized
            applyHighlights(ready, ready.reader.highlightedReferences + reference)
        }
    }

    suspend fun jumpToHighlight(reference: VerseReference) {
        serialized {
            val ready = currentReady() ?: return@serialized
            val book = ready.books.find { it.id == reference.bookId } ?: return@serialized
            openChapter(
                destination = ChapterDestination(book, reference.chapter),
                anchor = reference.verse,
                requireAnchor = true,
            )
        }
    }

    suspend fun updateVerseAnchor(verseNumber: Int) {
        serialized {
            val ready = currentReaderReady() ?: return@serialized
            if (ready.reader.verses.none { it.number == verseNumber }) return@serialized
            _state.value = ready.copy(reader = ready.reader.copy(verseAnchor = verseNumber))
            localStorage.saveReadingPosition(
                ReadingPosition(ready.reader.book.id, ready.reader.chapterNumber, verseNumber),
            )
        }
    }

    private suspend fun changeScreen(event: MannaEvent) {
        serialized {
            if (currentReady() == null) return@serialized
            stateMachine.process(event)
            publishActiveScreen()
        }
    }

    private fun publishActiveScreen() {
        val ready = currentReady() ?: return
        _state.value = ready.copy(activeScreen = activeScreen())
    }

    private fun activeScreen(): ActiveScreen {
        val state = stateMachine.activeState
        check(state is MannaScreenState) { "State $state has no active screen" }
        return state.activeScreen()
    }

    private suspend fun applyHighlights(ready: AppState.Ready, updated: Set<VerseReference>) {
        val rows = buildHighlightRows(ready.books, updated)
        val saved = updated.mapTo(mutableSetOf()) { Highlight(it) }
        localStorage.saveHighlights(saved)
        _state.value = ready.copy(
            reader = ready.reader.copy(highlightedReferences = updated),
            highlights = rows,
        )
    }

    private fun currentReady(): AppState.Ready? = when (val state = _state.value) {
        is AppState.Ready -> state
        else -> null
    }

    private fun currentReaderReady(): AppState.Ready? =
        currentReady()?.takeIf { activeScreen() is ActiveScreen.Reader }

    private fun isPickerActive(): Boolean {
        val state = stateMachine.activeState
        return state is MannaState.BookPicker || state is ChapterPickerState
    }

    private suspend fun loadPickerSelection(
        book: Book,
        chapterNumbers: List<Int>,
        selectedChapter: Int,
    ): PickerState.Chapters {
        val verseNumbers = bibleTextSource.verses(book.id, selectedChapter).map { it.number }
        return PickerState.Chapters(book, chapterNumbers, selectedChapter, verseNumbers)
    }

    private suspend fun loadBible() {
        if (stateMachine.activeState !is MannaState.Loading) {
            stateMachine.process(MannaEvent.LoadRequested)
        }
        _state.value = AppState.Loading
        val ready = try {
            withContext(Dispatchers.IO) { loadPreparedBible() }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            stateMachine.process(MannaEvent.LoadFailed)
            _state.value = AppState.Error
            return
        }
        stateMachine.process(MannaEvent.LoadSucceeded)
        _state.value = ready
    }

    private suspend fun loadPreparedBible(): AppState.Ready {
        val loadedBooks = bibleTextSource.books()
        val knownBookIds = loadedBooks.mapTo(mutableSetOf()) { it.id }
        val storedReferences = localStorage.loadHighlights()
            .map { it.reference }
            .filter { it.bookId in knownBookIds }
            .distinct()
        val verseTexts = bibleTextSource.verses(storedReferences)
        val validReferences = storedReferences.filterTo(mutableSetOf()) { it in verseTexts }
        val savedPosition = localStorage.loadReadingPosition()
        val savedBook = savedPosition?.let { position ->
            loadedBooks.find { it.id == position.bookId }
        }
        val book = savedBook ?: loadedBooks.first()
        val chapters = bibleTextSource.chapters(book.id)
        if (chapters.isEmpty()) error("Book ${book.id} has no chapters")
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
        val rows = buildHighlightRows(loadedBooks, validReferences)
        return buildReadyState(
            books = loadedBooks,
            book = book,
            chapterNumber = chapter.number,
            chapters = chapters,
            verses = verses,
            anchor = anchor,
            highlightReferences = validReferences,
            highlightRows = rows,
            activeScreen = ActiveScreen.Reader(),
        )
    }

    private suspend fun isValidReference(
        reference: VerseReference,
        knownBooks: List<Book>,
    ): Boolean {
        if (knownBooks.none { it.id == reference.bookId }) return false
        return bibleTextSource.verse(reference) != null
    }

    private suspend fun buildHighlightRows(
        books: List<Book>,
        references: Set<VerseReference>,
    ): List<HighlightRow> {
        val bookOrder = books.withIndex().associate { (index, book) -> book.id to index }
        val bookNames = books.associate { it.id to it.name }
        val ordered = references.sortedWith(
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
        chapters: List<Chapter>,
        verses: List<Verse>,
        anchor: Int,
        highlightReferences: Set<VerseReference>,
        highlightRows: List<HighlightRow>,
        activeScreen: ActiveScreen,
        scrollRequestId: Long = 0L,
    ): AppState.Ready {
        val bookIndex = books.indexOfFirst { it.id == book.id }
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
                highlightedReferences = highlightReferences,
                canGoPreviousChapter = bookIndex > 0 || chapterIndex > 0,
                canGoNextChapter = bookIndex < books.lastIndex || chapterIndex < chapters.lastIndex,
            ),
            highlights = highlightRows,
            activeScreen = activeScreen,
        )
    }

    private suspend fun openChapter(
        destination: ChapterDestination,
        anchor: Int,
        requireAnchor: Boolean = false,
    ) {
        val ready = currentReady() ?: return
        val verses = bibleTextSource.verses(destination.book.id, destination.chapterNumber)
        if (requireAnchor && verses.none { it.number == anchor }) return
        val chapters = bibleTextSource.chapters(destination.book.id)
        if (chapters.isEmpty()) return
        val next = buildReadyState(
            books = ready.books,
            book = destination.book,
            chapterNumber = destination.chapterNumber,
            chapters = chapters,
            verses = verses,
            anchor = anchor,
            highlightReferences = ready.reader.highlightedReferences,
            highlightRows = ready.highlights,
            activeScreen = ActiveScreen.Reader(),
            scrollRequestId = ready.reader.scrollRequestId + 1,
        )
        stateMachine.process(MannaEvent.ReaderOpened)
        _state.value = next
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
        if (bookIndex <= 0) return null
        val previousBook = ready.books[bookIndex - 1]
        val previousChapters = bibleTextSource.chapters(previousBook.id)
        if (previousChapters.isEmpty()) return null
        return ChapterDestination(previousBook, previousChapters.last().number)
    }

    private suspend fun nextDestination(ready: AppState.Ready): ChapterDestination? {
        val reader = ready.reader
        val chapterIndex = reader.chapterNumbers.indexOf(reader.chapterNumber)
        if (chapterIndex in 0 until reader.chapterNumbers.lastIndex) {
            return ChapterDestination(reader.book, reader.chapterNumbers[chapterIndex + 1])
        }
        val bookIndex = ready.books.indexOfFirst { it.id == reader.book.id }
        if (bookIndex !in 0 until ready.books.lastIndex) return null
        val nextBook = ready.books[bookIndex + 1]
        val nextChapters = bibleTextSource.chapters(nextBook.id)
        if (nextChapters.isEmpty()) return null
        return ChapterDestination(nextBook, nextChapters.first().number)
    }

    private suspend fun serialized(block: suspend () -> Unit) {
        actionMutex.withLock { block() }
    }

    private data class ChapterDestination(val book: Book, val chapterNumber: Int)
}
