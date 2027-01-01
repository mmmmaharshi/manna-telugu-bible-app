package com.maharshi.mannabible.manna

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStateControllerTest {

    @Test
    fun `first launch opens Genesis 1`() = runBlocking {
        val controller = AppStateController(sampleSource(), FakeLocalStorage())

        assertEquals(AppState.Loading, controller.state.value)
        controller.start()

        val ready = controller.ready()
        assertEquals("ఆదికాండము", ready.reader.book.name)
        assertEquals(1, ready.reader.chapterNumber)
        assertEquals(1, ready.reader.verseAnchor)
        assertEquals(listOf(1, 2), ready.reader.verses.map { it.number })
        assertTrue(ready.reader.canGoNextChapter)
        assertFalse(ready.reader.canGoPreviousChapter)
        assertEquals(listOf(1, 2, 66), ready.books.map { it.id })
        assertEquals(ActiveScreen.Reader(), ready.activeScreen)
    }

    @Test
    fun `load error shows error state and retry loads Bible`() = runBlocking {
        val source = sampleSource()
        source.failNextBooks = IllegalStateException("dataset missing")
        val controller = AppStateController(source, FakeLocalStorage())

        controller.start()

        assertEquals(AppState.Error, controller.state.value)
        var stateDuringRetry: AppState? = null
        source.onBooks = { stateDuringRetry = controller.state.value }
        controller.retry()
        assertEquals(AppState.Loading, stateDuringRetry)
        assertEquals("ఆదికాండము", controller.ready().reader.book.name)
    }

    @Test
    fun `later launch restores saved book chapter and verse anchor`() = runBlocking {
        val storage = FakeLocalStorage().apply {
            readingPosition = ReadingPosition(66, 22, 2)
        }
        val controller = AppStateController(sampleSource(), storage)

        controller.start()

        val reader = controller.ready().reader
        assertEquals("ప్రకటన", reader.book.name)
        assertEquals(22, reader.chapterNumber)
        assertEquals(2, reader.verseAnchor)
        assertEquals(listOf(1, 2), reader.verses.map { it.number })
        assertTrue(reader.canGoPreviousChapter)
        assertFalse(reader.canGoNextChapter)
    }

    @Test
    fun `previous and next chapter move across books and stop at Bible boundaries`() = runBlocking {
        val storage = FakeLocalStorage().apply {
            readingPosition = ReadingPosition(1, 1, 2)
        }
        val controller = startedController(storage = storage)

        controller.previousChapter()
        assertEquals(1 to 1, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)

        controller.nextChapter()
        assertEquals(1 to 2, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        assertEquals(1, controller.ready().reader.verseAnchor)

        controller.nextChapter()
        assertEquals(2 to 1, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        assertTrue(controller.ready().reader.canGoPreviousChapter)
        assertTrue(controller.ready().reader.canGoNextChapter)

        controller.nextChapter()
        assertEquals(66 to 21, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        controller.nextChapter()
        assertEquals(66 to 22, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        assertFalse(controller.ready().reader.canGoNextChapter)

        controller.nextChapter()
        assertEquals(66 to 22, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)

        controller.previousChapter()
        assertEquals(66 to 21, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        controller.previousChapter()
        assertEquals(2 to 1, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        controller.previousChapter()
        assertEquals(1 to 2, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        controller.previousChapter()
        assertEquals(1 to 1, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
        assertFalse(controller.ready().reader.canGoPreviousChapter)

        controller.previousChapter()
        assertEquals(1 to 1, controller.ready().reader.book.id to controller.ready().reader.chapterNumber)
    }

    @Test
    fun `picker opens browses chapter and closes`() = runBlocking {
        val controller = startedController()

        controller.openPicker()
        assertEquals(ActiveScreen.Reader(PickerState.Books), controller.ready().activeScreen)

        controller.selectBook(1)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[0], listOf(1, 2), 1, listOf(1, 2))),
            controller.ready().activeScreen,
        )

        controller.browseChapter(1, 2)
        controller.selectVerse(1, 2, 1)
        val ready = controller.ready()
        assertEquals(1, ready.reader.book.id)
        assertEquals(2, ready.reader.chapterNumber)
        assertEquals(listOf(1), ready.reader.verses.map { it.number })
        assertEquals(ActiveScreen.Reader(), ready.activeScreen)

        controller.openPicker()
        controller.closePicker()
        assertEquals(ActiveScreen.Reader(), controller.ready().activeScreen)
    }

    @Test
    fun `three column picker browses without moving reader until verse is chosen`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        controller.openPicker()

        controller.selectBook(66)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[2], listOf(21, 22), 21, listOf(1))),
            controller.ready().activeScreen,
        )
        controller.browseChapter(66, 22)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[2], listOf(21, 22), 22, listOf(1, 2))),
            controller.ready().activeScreen,
        )
        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(1, controller.ready().reader.chapterNumber)
        assertEquals(null, storage.readingPosition)

        controller.selectVerse(66, 22, 2)
        val ready = controller.ready()
        assertEquals(ActiveScreen.Reader(), ready.activeScreen)
        assertEquals(66, ready.reader.book.id)
        assertEquals(22, ready.reader.chapterNumber)
        assertEquals(2, ready.reader.verseAnchor)
        assertEquals(listOf(1, 2), ready.reader.verses.map { it.number })
        assertEquals(ReadingPosition(66, 22, 2), storage.readingPosition)
    }

    @Test
    fun `picker book selection keeps the reader chapter only for the current book`() = runBlocking {
        val storage = FakeLocalStorage().apply {
            readingPosition = ReadingPosition(1, 2, 1)
        }
        val controller = startedController(storage = storage)
        controller.openPicker()

        controller.selectBook(1)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[0], listOf(1, 2), 2, listOf(1))),
            controller.ready().activeScreen,
        )

        controller.selectBook(2)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[1], listOf(1), 1, listOf(1))),
            controller.ready().activeScreen,
        )
    }

    @Test
    fun `invalid picker chapter and verse choices are ignored`() = runBlocking {
        val controller = startedController()
        controller.openPicker()
        controller.selectBook(66)
        val expected = ActiveScreen.Reader(
            PickerState.Chapters(testBooks()[2], listOf(21, 22), 21, listOf(1)),
        )

        controller.browseChapter(66, 99)
        controller.selectVerse(66, 22, 99)
        controller.selectVerse(999, 1, 1)

        assertEquals(expected, controller.ready().activeScreen)
        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(1, controller.ready().reader.chapterNumber)
    }

    @Test
    fun `closing and reopening picker resets browsing selection`() = runBlocking {
        val controller = startedController()
        controller.openPicker()
        controller.selectBook(66)
        controller.browseChapter(66, 22)
        controller.closePicker()

        controller.openPicker()

        assertEquals(ActiveScreen.Reader(PickerState.Books), controller.ready().activeScreen)
        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(1, controller.ready().reader.chapterNumber)
    }

    @Test
    fun `reselecting the current chapter requests a scroll to top`() = runBlocking {
        val controller = startedController()
        controller.updateVerseAnchor(2)
        val beforeNavigation = controller.ready().reader.scrollRequestId

        controller.updateVerseAnchor(1)
        assertEquals(
            "scrolling within a chapter must not request a programmatic scroll",
            beforeNavigation,
            controller.ready().reader.scrollRequestId,
        )

        controller.updateVerseAnchor(2)
        controller.openPicker()
        controller.selectBook(1)
        controller.browseChapter(1, 1)
        controller.selectVerse(1, 1, 1)

        val reader = controller.ready().reader
        assertEquals(1, reader.verseAnchor)
        assertTrue(reader.scrollRequestId > beforeNavigation)
    }

    @Test
    fun `long press toggles highlight and persists across relaunch`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        val genesisOneTwo = VerseReference(1, 1, 2)
        val genesisOneOne = VerseReference(1, 1, 1)

        assertTrue(controller.ready().reader.highlightedReferences.isEmpty())

        controller.toggleHighlight(2)
        val afterToggleOn = controller.ready()
        assertEquals(setOf(genesisOneTwo), afterToggleOn.reader.highlightedReferences)
        assertEquals(listOf(genesisOneTwo), afterToggleOn.highlights.map { it.reference })
        val row = afterToggleOn.highlights.single()
        assertEquals("ఆదికాండము", row.bookName)
        assertEquals("ఆదికాండము 1:2", row.referenceLabel)
        assertEquals("ఆదికాండము 1:2 వచనం", row.text)

        controller.toggleHighlight(1)
        assertEquals(setOf(genesisOneOne, genesisOneTwo), controller.ready().reader.highlightedReferences)

        val relaunched = startedController(storage = storage)
        assertEquals(
            setOf(genesisOneOne, genesisOneTwo),
            relaunched.ready().reader.highlightedReferences,
        )

        relaunched.toggleHighlight(1)
        assertFalse(genesisOneOne in relaunched.ready().reader.highlightedReferences)
        assertEquals(listOf(genesisOneTwo), relaunched.ready().highlights.map { it.reference })
        assertEquals(listOf(genesisOneTwo), storage.highlights.map { it.reference })
    }

    @Test
    fun `highlights screen opens empty and closing keeps reader state`() = runBlocking {
        val controller = startedController()
        controller.openChapterAt(66, 22)
        controller.updateVerseAnchor(2)

        controller.openHighlightsScreen()

        val open = controller.ready()
        assertEquals(ActiveScreen.Highlights, open.activeScreen)
        assertTrue(open.highlights.isEmpty())

        controller.openReaderScreen()

        val closed = controller.ready()
        assertEquals(ActiveScreen.Reader(), closed.activeScreen)
        assertEquals(66, closed.reader.book.id)
        assertEquals(22, closed.reader.chapterNumber)
        assertEquals(2, closed.reader.verseAnchor)
        assertEquals(listOf(1, 2), closed.reader.verses.map { it.number })
    }

    @Test
    fun `highlights screen lists rows in canonical Bible order`() = runBlocking {
        val controller = startedController()

        controller.toggleHighlight(2)
        controller.openChapterAt(66, 22)
        controller.toggleHighlight(1)
        controller.openChapterAt(2, 1)
        controller.toggleHighlight(1)

        controller.openHighlightsScreen()

        val rows = controller.ready().highlights
        assertEquals(
            listOf(VerseReference(1, 1, 2), VerseReference(2, 1, 1), VerseReference(66, 22, 1)),
            rows.map { it.reference },
        )
        assertEquals(
            listOf("ఆదికాండము", "నిర్గమకాండము", "ప్రకటన"),
            rows.map { it.bookName },
        )
        assertEquals(
            listOf(
                "ఆదికాండము 1:2 వచనం",
                "నిర్గమకాండము 1:1 వచనం",
                "ప్రకటన 22:1 వచనం",
            ),
            rows.map { it.text },
        )
        assertEquals(
            listOf("ఆదికాండము 1:2", "నిర్గమకాండము 1:1", "ప్రకటన 22:1"),
            rows.map { it.referenceLabel },
        )
    }

    @Test
    fun `removing a highlight from the highlights screen updates both screens and storage`() =
        runBlocking {
            val storage = FakeLocalStorage()
            val controller = startedController(storage = storage)
            val genesisOneOne = VerseReference(1, 1, 1)
            val genesisOneTwo = VerseReference(1, 1, 2)
            controller.toggleHighlight(1)
            controller.toggleHighlight(2)
            controller.openHighlightsScreen()

            controller.removeHighlight(genesisOneOne)

            val ready = controller.ready()
            assertEquals(ActiveScreen.Highlights, ready.activeScreen)
            assertEquals(setOf(genesisOneTwo), ready.reader.highlightedReferences)
            assertEquals(listOf(genesisOneTwo), ready.highlights.map { it.reference })
            assertEquals(listOf(genesisOneTwo), storage.highlights.map { it.reference })
        }

    @Test
    fun `restoring a removed highlight adds it back and persists`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        val genesisOneOne = VerseReference(1, 1, 1)
        controller.toggleHighlight(1)
        controller.removeHighlight(genesisOneOne)

        controller.restoreHighlight(genesisOneOne)

        assertEquals(setOf(genesisOneOne), controller.ready().reader.highlightedReferences)
        assertEquals(listOf(genesisOneOne), storage.highlights.map { it.reference })
    }

    @Test
    fun `jumping from a listed highlight opens its chapter at the verse anchor`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        controller.openChapterAt(66, 22)
        controller.toggleHighlight(2)
        controller.openChapterAt(1, 1)
        controller.openHighlightsScreen()
        val row = controller.ready().highlights.single()

        controller.jumpToHighlight(row.reference)

        val ready = controller.ready()
        assertEquals(ActiveScreen.Reader(), ready.activeScreen)
        assertEquals("ప్రకటన", ready.reader.book.name)
        assertEquals(22, ready.reader.chapterNumber)
        assertEquals(2, ready.reader.verseAnchor)
        assertEquals(listOf(1, 2), ready.reader.verses.map { it.number })
        assertEquals(ReadingPosition(66, 22, 2), storage.readingPosition)

        val relaunched = startedController(storage = storage)
        assertEquals(66, relaunched.ready().reader.book.id)
        assertEquals(22, relaunched.ready().reader.chapterNumber)
        assertEquals(2, relaunched.ready().reader.verseAnchor)
    }

    @Test
    fun `updating the verse anchor persists and restores`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)

        controller.updateVerseAnchor(2)

        assertEquals(2, controller.ready().reader.verseAnchor)
        assertEquals(ReadingPosition(1, 1, 2), storage.readingPosition)
        val relaunched = startedController(storage = storage)
        assertEquals(2, relaunched.ready().reader.verseAnchor)
    }

    @Test
    fun `invalid saved position and unknown highlights fall back safely`() = runBlocking {
        val storage = FakeLocalStorage().apply {
            readingPosition = ReadingPosition(999, 1, 1)
            highlights = setOf(
                Highlight(VerseReference(999, 1, 1)),
                Highlight(VerseReference(1, 1, 1)),
            )
        }

        val controller = startedController(storage = storage)

        val ready = controller.ready()
        assertEquals(1, ready.reader.book.id)
        assertEquals(1, ready.reader.chapterNumber)
        assertEquals(1, ready.reader.verseAnchor)
        assertEquals(listOf(VerseReference(1, 1, 1)), ready.highlights.map { it.reference })
    }

    @Test
    fun `settings tab opens and returns to reader keeping state`() = runBlocking {
        val controller = startedController()
        controller.openChapterAt(66, 22)
        controller.updateVerseAnchor(2)
        controller.toggleHighlight(1)

        controller.openSettingsScreen()
        assertEquals(ActiveScreen.Settings, controller.ready().activeScreen)

        controller.openReaderScreen()
        val ready = controller.ready()
        assertEquals(ActiveScreen.Reader(), ready.activeScreen)
        assertEquals(66, ready.reader.book.id)
        assertEquals(22, ready.reader.chapterNumber)
        assertEquals(2, ready.reader.verseAnchor)
        assertEquals(setOf(VerseReference(66, 22, 1)), ready.reader.highlightedReferences)
    }

    @Test
    fun `about opens from settings and closes back to settings`() = runBlocking {
        val controller = startedController()
        controller.openSettingsScreen()

        controller.openAboutScreen()
        assertEquals(ActiveScreen.About, controller.ready().activeScreen)

        controller.closeAboutScreen()
        assertEquals(ActiveScreen.Settings, controller.ready().activeScreen)
    }

    @Test
    fun `dark theme setting persists and restores`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        assertEquals(ThemeMode.Light, controller.themeMode.value)

        controller.setDarkTheme(true)
        assertEquals(ThemeMode.Dark, controller.themeMode.value)
        assertEquals(ThemeMode.Dark, storage.themeMode)

        controller.setDarkTheme(false)
        assertEquals(ThemeMode.Light, controller.themeMode.value)
        assertEquals(ThemeMode.Light, storage.themeMode)

        val relaunched = startedController(storage = storage)
        assertEquals(ThemeMode.Light, relaunched.themeMode.value)
    }

    @Test
    fun `verse font size setting persists clamps and restores`() = runBlocking {
        val storage = FakeLocalStorage()
        val controller = startedController(storage = storage)
        assertEquals(18f, DEFAULT_VERSE_FONT_SIZE, 0f)
        assertEquals(DEFAULT_VERSE_FONT_SIZE, controller.verseFontSize.value, 0f)

        controller.setVerseFontSize(20f)
        assertEquals(20f, controller.verseFontSize.value, 0f)
        assertEquals(20f, storage.verseFontSize, 0f)

        controller.setVerseFontSize(100f)
        assertEquals(MAX_VERSE_FONT_SIZE, controller.verseFontSize.value, 0f)
        controller.setVerseFontSize(1f)
        assertEquals(MIN_VERSE_FONT_SIZE, controller.verseFontSize.value, 0f)

        controller.setVerseFontSize(24f)
        val relaunched = startedController(storage = storage)
        assertEquals(24f, relaunched.verseFontSize.value, 0f)

        storage.verseFontSize = Float.NaN
        val repaired = startedController(storage = storage)
        assertEquals(DEFAULT_VERSE_FONT_SIZE, repaired.verseFontSize.value, 0f)
    }

    @Test
    fun `saved dark theme applies while loading and on load error`() = runBlocking {
        val storage = FakeLocalStorage().apply { themeMode = ThemeMode.Dark }
        val source = sampleSource().apply {
            failNextBooks = IllegalStateException("dataset missing")
        }
        val controller = AppStateController(source, storage)

        assertEquals(ThemeMode.Dark, controller.themeMode.value)
        assertEquals(AppState.Loading, controller.state.value)

        controller.start()

        assertEquals(AppState.Error, controller.state.value)
        assertEquals(ThemeMode.Dark, controller.themeMode.value)
    }

    @Test
    fun `navigation events are ignored while loading or in error`() = runBlocking {
        val source = sampleSource().apply {
            failNextBooks = IllegalStateException("dataset missing")
        }
        val controller = AppStateController(source, FakeLocalStorage())

        controller.openPicker()
        controller.openHighlightsScreen()
        controller.openSettingsScreen()
        controller.openReaderScreen()
        assertEquals(AppState.Loading, controller.state.value)

        controller.start()
        assertEquals(AppState.Error, controller.state.value)

        controller.openPicker()
        controller.openReaderScreen()
        controller.nextChapter()
        controller.toggleHighlight(1)
        assertEquals(AppState.Error, controller.state.value)
    }

    @Test
    fun `screen events that do not apply to the active screen are ignored`() = runBlocking {
        val controller = startedController()

        controller.closePicker()
        controller.selectBook(66)
        assertEquals(ActiveScreen.Reader(), controller.ready().activeScreen)

        controller.openPicker()
        controller.browseChapter(1, 99)
        assertEquals(ActiveScreen.Reader(PickerState.Books), controller.ready().activeScreen)

        controller.openHighlightsScreen()
        controller.openPicker()
        controller.closePicker()
        controller.selectBook(66)
        controller.browseChapter(1, 1)
        controller.selectVerse(1, 1, 1)
        assertEquals(ActiveScreen.Highlights, controller.ready().activeScreen)

        controller.openSettingsScreen()
        controller.openPicker()
        controller.closePicker()
        controller.selectBook(66)
        controller.browseChapter(1, 1)
        controller.selectVerse(1, 1, 1)
        assertEquals(ActiveScreen.Settings, controller.ready().activeScreen)
    }

    @Test
    fun `opening picker from chapter picker returns to books`() = runBlocking {
        val controller = startedController()
        controller.openPicker()
        controller.selectBook(1)
        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[0], listOf(1, 2), 1, listOf(1, 2))),
            controller.ready().activeScreen,
        )

        controller.openPicker()

        assertEquals(
            ActiveScreen.Reader(PickerState.Books),
            controller.ready().activeScreen,
        )
    }

    @Test
    fun `selecting another book in chapter picker switches chapter list`() = runBlocking {
        val controller = startedController()
        controller.openPicker()
        controller.selectBook(1)

        controller.selectBook(66)

        assertEquals(
            ActiveScreen.Reader(PickerState.Chapters(testBooks()[2], listOf(21, 22), 21, listOf(1))),
            controller.ready().activeScreen,
        )
    }

    @Test
    fun `reloading from ready resets to reader`() = runBlocking {
        val controller = startedController()
        controller.openSettingsScreen()

        controller.start()

        assertEquals(ActiveScreen.Reader(), controller.ready().activeScreen)
    }

    @Test
    fun `concurrent chapter actions are serialized so no tap is lost`() = runBlocking {
        val source = sampleSource()
        source.onVerses = { yield() }
        val controller = startedController(source)

        val first = launch { controller.nextChapter() }
        val second = launch { controller.nextChapter() }
        first.join()
        second.join()

        val reader = controller.ready().reader
        assertEquals(2, reader.book.id)
        assertEquals(1, reader.chapterNumber)
    }

    @Test
    fun `cancelled chapter action leaves no partial state and later actions work`() = runBlocking {
        val source = sampleSource()
        val controller = startedController(source)
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        source.onVerses = {
            entered.complete(Unit)
            release.await()
        }

        val job = launch { controller.nextChapter() }
        entered.await()
        job.cancelAndJoin()
        release.complete(Unit)

        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(1, controller.ready().reader.chapterNumber)
        source.onVerses = null
        controller.nextChapter()
        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(2, controller.ready().reader.chapterNumber)
    }

    @Test
    fun `restore failure moves to error and retry loads cleanly`() = runBlocking {
        val source = sampleSource()
        source.failNextChapters = IllegalStateException("cannot read chapters")
        val controller = AppStateController(source, FakeLocalStorage())

        controller.start()

        assertEquals(AppState.Error, controller.state.value)
        controller.retry()
        assertEquals("ఆదికాండము", controller.ready().reader.book.name)
    }

    @Test
    fun `chapter navigation reuses loaded highlights and current chapter list`() = runBlocking {
        val source = sampleSource()
        val controller = startedController(source)
        controller.toggleHighlight(2)
        source.resetCounters()

        controller.nextChapter()

        assertEquals(0, source.batchQueries)
        assertEquals(1, source.chaptersQueries)
        assertEquals(listOf(1), source.chapterBookQueries)
        assertEquals(1, controller.ready().reader.book.id)
        assertEquals(2, controller.ready().reader.chapterNumber)
    }

    @Test
    fun `loading and error states are not screen states`() {
        assertFalse(isScreenState(MannaState.Loading()))
        assertFalse(isScreenState(MannaState.Error()))
        assertTrue(isScreenState(MannaState.Reader()))
    }

    private fun isScreenState(state: MannaState): Boolean = state is MannaScreenState

    private suspend fun startedController(
        source: FakeBibleTextSource = sampleSource(),
        storage: FakeLocalStorage = FakeLocalStorage(),
    ): AppStateController = AppStateController(source, storage).also { it.start() }

    private fun AppStateController.ready(): AppState.Ready = state.value as AppState.Ready
}

private suspend fun AppStateController.openChapterAt(bookId: Int, chapter: Int) {
    openPicker()
    selectBook(bookId)
    browseChapter(bookId, chapter)
    selectVerse(bookId, chapter, 1)
}

class FakeLocalStorage : LocalStorage {
    var highlights: Set<Highlight> = emptySet()
    var readingPosition: ReadingPosition? = null
    var themeMode: ThemeMode = ThemeMode.Light
    var verseFontSize: Float = DEFAULT_VERSE_FONT_SIZE

    override fun loadHighlights(): Set<Highlight> = highlights

    override fun saveHighlights(highlights: Set<Highlight>) {
        this.highlights = highlights
    }

    override fun loadReadingPosition(): ReadingPosition? = readingPosition

    override fun saveReadingPosition(position: ReadingPosition) {
        readingPosition = position
    }

    override fun loadThemeMode(): ThemeMode = themeMode

    override fun saveThemeMode(mode: ThemeMode) {
        themeMode = mode
    }

    override fun loadVerseFontSize(): Float = verseFontSize

    override fun saveVerseFontSize(size: Float) {
        verseFontSize = size
    }
}

class FakeBibleTextSource(
    private val books: List<Book> = testBooks(),
    private val chaptersByBook: Map<Int, List<Chapter>> = testChapters(),
    private val versesByChapter: Map<Pair<Int, Int>, List<Verse>> = testVerses(),
) : BibleTextSource {
    var failNextBooks: Exception? = null
    var failNextChapters: Exception? = null
    var onBooks: (() -> Unit)? = null
    var onVerses: (suspend () -> Unit)? = null
    var chaptersQueries = 0
    var versesQueries = 0
    var batchQueries = 0
    var chapterBookQueries: MutableList<Int> = mutableListOf()

    fun resetCounters() {
        chaptersQueries = 0
        versesQueries = 0
        batchQueries = 0
        chapterBookQueries = mutableListOf()
    }

    override suspend fun books(): List<Book> {
        onBooks?.invoke()
        failNextBooks?.let { error ->
            failNextBooks = null
            throw error
        }
        return books
    }

    override suspend fun chapters(bookId: Int): List<Chapter> {
        chaptersQueries++
        chapterBookQueries += bookId
        failNextChapters?.let { error ->
            failNextChapters = null
            throw error
        }
        return chaptersByBook[bookId].orEmpty()
    }

    override suspend fun verses(bookId: Int, chapter: Int): List<Verse> {
        versesQueries++
        onVerses?.invoke()
        return versesByChapter[bookId to chapter].orEmpty()
    }

    override suspend fun verse(reference: VerseReference): Verse? =
        versesByChapter[reference.bookId to reference.chapter]
            .orEmpty()
            .find { it.number == reference.verse }

    override suspend fun verses(references: List<VerseReference>): Map<VerseReference, String> {
        batchQueries++
        return references.mapNotNull { reference ->
            verse(reference)?.let { verse -> reference to verse.text }
        }.toMap()
    }
}

fun sampleSource() = FakeBibleTextSource()

fun testBooks() = listOf(
    Book(1, "ఆదికాండము"),
    Book(2, "నిర్గమకాండము"),
    Book(66, "ప్రకటన"),
)

fun testChapters() = mapOf(
    1 to listOf(Chapter(1, 1), Chapter(1, 2)),
    2 to listOf(Chapter(2, 1)),
    66 to listOf(Chapter(66, 21), Chapter(66, 22)),
)

fun testVerses() = mapOf(
    (1 to 1) to listOf(
        Verse(1, "ఆదికాండము 1:1 వచనం"),
        Verse(2, "ఆదికాండము 1:2 వచనం"),
    ),
    (1 to 2) to listOf(Verse(1, "ఆదికాండము 2:1 వచనం")),
    (2 to 1) to listOf(Verse(1, "నిర్గమకాండము 1:1 వచనం")),
    (66 to 21) to listOf(Verse(1, "ప్రకటన 21:1 వచనం")),
    (66 to 22) to listOf(
        Verse(1, "ప్రకటన 22:1 వచనం"),
        Verse(2, "ప్రకటన 22:2 వచనం"),
    ),
)
