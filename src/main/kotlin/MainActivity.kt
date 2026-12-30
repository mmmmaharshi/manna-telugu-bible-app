package com.example.composedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.composedemo.manna.AppState
import com.example.composedemo.manna.AppStateController
import com.example.composedemo.manna.BundledBibleTextSource
import com.example.composedemo.manna.ErrorScreen
import com.example.composedemo.manna.HighlightsScreen
import com.example.composedemo.manna.LoadingScreen
import com.example.composedemo.manna.PickerSheet
import com.example.composedemo.manna.ReaderScreen
import com.example.composedemo.manna.SharedPreferencesLocalStorage
import androidx.activity.compose.BackHandler
import com.example.composedemo.manna.ActiveScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MannaTheme {
                MannaApp()
            }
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
    val scope = rememberCoroutineScope()

    when (val current = state) {
        AppState.Loading -> LoadingScreen()
        is AppState.Error -> ErrorScreen(
            message = current.message,
            onRetry = { scope.launch { controller.retry() } },
        )
        is AppState.Ready -> ReadyContent(
            ready = current,
            controller = controller,
        )
    }
}

@Composable
private fun ReadyContent(
    ready: AppState.Ready,
    controller: AppStateController,
) {
    val screen = ready.activeScreen
    BackHandler(enabled = screen != ActiveScreen.Reader()) {
        when (screen) {
            is ActiveScreen.Highlights -> controller.closeHighlightsScreen()
            is ActiveScreen.Reader -> controller.closePicker()
        }
    }

    when (screen) {
        is ActiveScreen.Reader -> {
            ReaderScreen(
                reader = ready.reader,
                onOpenPicker = controller::openPicker,
                onPreviousChapter = controller::previousChapter,
                onNextChapter = controller::nextChapter,
                onOpenHighlights = controller::openHighlightsScreen,
                onToggleHighlight = controller::toggleHighlight,
                onAnchorChanged = controller::updateVerseAnchor,
            )
            screen.picker?.let { picker ->
                PickerSheet(
                    picker = picker,
                    books = ready.books,
                    onSelectBook = controller::selectBook,
                    onSelectChapter = controller::selectChapter,
                    onDismiss = controller::closePicker,
                )
            }
        }
        is ActiveScreen.Highlights -> HighlightsScreen(
            highlights = ready.highlights,
            onBack = controller::closeHighlightsScreen,
            onJump = controller::jumpToHighlight,
            onRemove = controller::removeHighlight,
        )
    }
}
