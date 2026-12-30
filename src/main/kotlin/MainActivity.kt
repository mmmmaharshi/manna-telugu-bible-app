package com.example.composedemo

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.core.view.WindowCompat
import com.example.composedemo.manna.ActiveScreen
import com.example.composedemo.manna.AppState
import com.example.composedemo.manna.AppStateController
import com.example.composedemo.manna.BundledBibleTextSource
import com.example.composedemo.manna.ErrorScreen
import com.example.composedemo.manna.HighlightsScreen
import com.example.composedemo.manna.LoadingScreen
import com.example.composedemo.manna.MannaBottomBar
import com.example.composedemo.manna.PickerSheet
import com.example.composedemo.manna.ReaderScreen
import com.example.composedemo.manna.SettingsScreen
import com.example.composedemo.manna.SharedPreferencesLocalStorage
import com.example.composedemo.manna.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MannaApp()
        }
    }
}

@Composable
fun MannaApp() {
    val context = LocalContext.current
    val controller = remember {
        AppStateController(
            bibleTextSource = BundledBibleTextSource {
                context.assets.open(BundledBibleTextSource.ASSET_PATH)
            },
            localStorage = SharedPreferencesLocalStorage(context),
        )
    }
    LaunchedEffect(controller) { controller.start() }
    val state by controller.state.collectAsState()
    val themeMode by controller.themeMode.collectAsState()
    val scope = rememberCoroutineScope()
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MannaTheme(darkTheme = darkTheme) {
        when (val current = state) {
            AppState.Loading -> LoadingScreen()
            AppState.Error -> ErrorScreen(
                onRetry = { scope.launch { controller.retry() } },
            )
            is AppState.Ready -> ReadyContent(
                ready = current,
                controller = controller,
                darkTheme = darkTheme,
            )
        }
    }
}

private enum class MainTab { Reader, Highlights, Settings }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ReadyContent(
    ready: AppState.Ready,
    controller: AppStateController,
    darkTheme: Boolean,
) {
    val screen = ready.activeScreen
    val mainTab = when (screen) {
        is ActiveScreen.Reader -> MainTab.Reader
        ActiveScreen.Highlights -> MainTab.Highlights
        ActiveScreen.Settings -> MainTab.Settings
    }
    BackHandler(enabled = screen != ActiveScreen.Reader()) {
        when (screen) {
            is ActiveScreen.Highlights, ActiveScreen.Settings -> controller.openReaderScreen()
            is ActiveScreen.Reader -> controller.closePicker()
        }
    }

    val bottomBar: @Composable () -> Unit = {
        MannaBottomBar(
            activeScreen = screen,
            highlightCount = ready.highlights.size,
            onSelectRead = controller::openReaderScreen,
            onSelectHighlights = controller::openHighlightsScreen,
            onSelectSettings = controller::openSettingsScreen,
        )
    }

    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = mainTab,
        transitionSpec = {
            val forward = targetState.ordinal > initialState.ordinal
            (
                slideInHorizontally(animationSpec = spatialSpec) { width ->
                    if (forward) width / 5 else -width / 5
                } + fadeIn(animationSpec = effectsSpec)
            ) togetherWith (
                slideOutHorizontally(animationSpec = spatialSpec) { width ->
                    if (forward) -width / 5 else width / 5
                } + fadeOut(animationSpec = effectsSpec)
            )
        },
        label = "MainTabTransition",
    ) { activeTab ->
        when (activeTab) {
            MainTab.Reader -> {
                ReaderScreen(
                    reader = ready.reader,
                    onOpenPicker = controller::openPicker,
                    onPreviousChapter = controller::previousChapter,
                    onNextChapter = controller::nextChapter,
                    bottomBar = bottomBar,
                    onToggleHighlight = controller::toggleHighlight,
                    onAnchorChanged = controller::updateVerseAnchor,
                )
                val picker = (screen as? ActiveScreen.Reader)?.picker
                picker?.let {
                    PickerSheet(
                        picker = it,
                        books = ready.books,
                        selectedBookId = ready.reader.book.id,
                        selectedChapterNumber = ready.reader.chapterNumber,
                        onSelectBook = controller::selectBook,
                        onSelectChapter = controller::selectChapter,
                        onBackToBooks = controller::openPicker,
                        onDismiss = controller::closePicker,
                    )
                }
            }
            MainTab.Highlights -> HighlightsScreen(
                highlights = ready.highlights,
                bottomBar = bottomBar,
                onJump = controller::jumpToHighlight,
                onRemove = controller::removeHighlight,
                onRestore = controller::restoreHighlight,
            )
            MainTab.Settings -> SettingsScreen(
                darkTheme = darkTheme,
                onDarkThemeChange = controller::setDarkTheme,
                bottomBar = bottomBar,
            )
        }
    }
}
