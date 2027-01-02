package com.maharshi.mannabible

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.maharshi.mannabible.manna.AboutScreen
import com.maharshi.mannabible.manna.ActiveScreen
import com.maharshi.mannabible.manna.AppState
import com.maharshi.mannabible.manna.AppStateController
import com.maharshi.mannabible.manna.ErrorScreen
import com.maharshi.mannabible.manna.HighlightsScreen
import com.maharshi.mannabible.manna.LoadingScreen
import com.maharshi.mannabible.manna.MannaBottomBar
import com.maharshi.mannabible.manna.MannaTheme
import com.maharshi.mannabible.manna.PickerSheet
import com.maharshi.mannabible.manna.PickerState
import com.maharshi.mannabible.manna.ReaderScreen
import com.maharshi.mannabible.manna.SettingsScreen
import com.maharshi.mannabible.manna.ThemeMode
import com.maharshi.mannabible.manna.mannaWindowBackground
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MannaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkTheme = viewModel.controller.themeMode.value == ThemeMode.Dark
        window.setBackgroundDrawable(ColorDrawable(mannaWindowBackground(darkTheme)))
        enableEdgeToEdge()
        setContent {
            MannaApp(viewModel)
        }
    }
}

@Composable
fun MannaApp(viewModel: MannaViewModel) {
    val controller = viewModel.controller
    val state by controller.state.collectAsState()
    val themeMode by controller.themeMode.collectAsState()
    val verseFontSize by controller.verseFontSize.collectAsState()
    val scope = rememberCoroutineScope()
    val darkTheme = themeMode == ThemeMode.Dark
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
            AppState.Error ->
                ErrorScreen(
                    onRetry = { scope.launch { controller.retry() } },
                )
            is AppState.Ready ->
                ReadyContent(
                    ready = current,
                    controller = controller,
                    darkTheme = darkTheme,
                    verseFontSize = verseFontSize,
                )
        }
    }
}

@Composable
private fun ReadyContent(
    ready: AppState.Ready,
    controller: AppStateController,
    darkTheme: Boolean,
    verseFontSize: Float,
) {
    val scope = rememberCoroutineScope()
    val screen = ready.activeScreen
    val backAction: (suspend () -> Unit)? =
        when (screen) {
            is ActiveScreen.About -> controller::closeAboutScreen
            is ActiveScreen.Highlights, is ActiveScreen.Settings -> controller::openReaderScreen
            is ActiveScreen.Reader ->
                if (screen.picker is PickerState.Open) {
                    controller::closePicker
                } else {
                    null
                }
        }
    BackHandler(enabled = backAction != null) {
        backAction?.let { action -> scope.launch { action() } }
    }

    val bottomBar: @Composable () -> Unit = {
        MannaBottomBar(
            activeScreen = screen,
            onSelectRead = { scope.launch { controller.openReaderScreen() } },
            onSelectHighlights = { scope.launch { controller.openHighlightsScreen() } },
            onSelectSettings = { scope.launch { controller.openSettingsScreen() } },
        )
    }

    when (screen) {
        is ActiveScreen.Reader -> {
            ReaderScreen(
                reader = ready.reader,
                highlightedReferences = ready.highlightedReferences,
                onOpenPicker = { scope.launch { controller.openPicker() } },
                onPreviousChapter = { scope.launch { controller.previousChapter() } },
                onNextChapter = { scope.launch { controller.nextChapter() } },
                bottomBar = bottomBar,
                onToggleHighlight = { verse -> scope.launch { controller.toggleHighlight(verse) } },
                onAnchorChanged = controller::updateVerseAnchor,
                verseFontSize = verseFontSize,
            )
            val picker = screen.picker
            if (picker is PickerState.Open) {
                PickerSheet(
                    picker = picker,
                    books = ready.books,
                    reader = ready.reader,
                    onSelectBook = { id -> scope.launch { controller.selectBook(id) } },
                    onBrowseChapter = { bookId, chapter ->
                        scope.launch { controller.browseChapter(bookId, chapter) }
                    },
                    onSelectVerse = { bookId, chapter, verse ->
                        scope.launch { controller.selectVerse(bookId, chapter, verse) }
                    },
                    onDismiss = { scope.launch { controller.closePicker() } },
                )
            }
        }
        is ActiveScreen.Highlights ->
            HighlightsScreen(
                highlights = ready.highlights,
                bottomBar = bottomBar,
                onJump = { reference -> scope.launch { controller.jumpToHighlight(reference) } },
                onRemove = { reference -> scope.launch { controller.removeHighlight(reference) } },
                onRestore = { reference -> scope.launch { controller.restoreHighlight(reference) } },
            )
        ActiveScreen.Settings ->
            SettingsScreen(
                darkTheme = darkTheme,
                onDarkThemeChange = controller::setDarkTheme,
                verseFontSize = verseFontSize,
                onVerseFontSizeChange = controller::setVerseFontSize,
                onOpenAbout = { scope.launch { controller.openAboutScreen() } },
                bottomBar = bottomBar,
            )
        ActiveScreen.About ->
            AboutScreen(
                onBack = { scope.launch { controller.closeAboutScreen() } },
            )
    }
}
