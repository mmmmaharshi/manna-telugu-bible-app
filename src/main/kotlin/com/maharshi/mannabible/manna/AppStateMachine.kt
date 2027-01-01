package com.maharshi.mannabible.manna

import ru.nsk.kstatemachine.event.DataEvent
import ru.nsk.kstatemachine.event.Event
import ru.nsk.kstatemachine.event.defaultDataExtractor
import ru.nsk.kstatemachine.state.DefaultDataState
import ru.nsk.kstatemachine.state.DefaultState
import ru.nsk.kstatemachine.state.IState
import ru.nsk.kstatemachine.state.State
import ru.nsk.kstatemachine.state.TransitionStateApi
import ru.nsk.kstatemachine.state.activeStates
import ru.nsk.kstatemachine.state.addInitialState
import ru.nsk.kstatemachine.state.addState
import ru.nsk.kstatemachine.state.dataTransition
import ru.nsk.kstatemachine.state.transition
import ru.nsk.kstatemachine.statemachine.StateMachine
import ru.nsk.kstatemachine.statemachine.createStdLibStateMachine
import ru.nsk.kstatemachine.statemachine.processEventBlocking
import ru.nsk.kstatemachine.transition.TransitionType

internal interface MannaScreenState {
    fun activeScreen(): ActiveScreen
}

internal sealed class MannaState : DefaultState() {
    class Loading : MannaState()

    class Error : MannaState()

    sealed class Screen : MannaState(), MannaScreenState

    class Reader : Screen() {
        override fun activeScreen(): ActiveScreen = ActiveScreen.Reader()
    }

    class BookPicker : Screen() {
        override fun activeScreen(): ActiveScreen = ActiveScreen.Reader(PickerState.Books)
    }

    class Highlights : Screen() {
        override fun activeScreen(): ActiveScreen = ActiveScreen.Highlights
    }

    class Settings : Screen() {
        override fun activeScreen(): ActiveScreen = ActiveScreen.Settings
    }

    class About : Screen() {
        override fun activeScreen(): ActiveScreen = ActiveScreen.About
    }
}

internal class ChapterPickerState :
    DefaultDataState<PickerState.Chapters>(
        name = "ChapterPicker",
        dataExtractor = defaultDataExtractor(),
    ),
    MannaScreenState {
    override fun activeScreen(): ActiveScreen = ActiveScreen.Reader(data)
}

internal sealed interface MannaEvent : Event {
    data object LoadRequested : MannaEvent

    data object LoadSucceeded : MannaEvent

    data object LoadFailed : MannaEvent

    data object PickerOpened : MannaEvent

    data object PickerClosed : MannaEvent

    data class PickerSelectionChanged(
        override val data: PickerState.Chapters,
    ) : MannaEvent, DataEvent<PickerState.Chapters>

    data object HighlightsOpened : MannaEvent

    data object ReaderOpened : MannaEvent

    data object SettingsOpened : MannaEvent

    data object AboutOpened : MannaEvent

    data object AboutClosed : MannaEvent
}

internal class MannaStateMachine {
    private val loading = MannaState.Loading()
    private val error = MannaState.Error()
    private val reader = MannaState.Reader()
    private val bookPicker = MannaState.BookPicker()
    private val chapterPicker = ChapterPickerState()
    private val highlights = MannaState.Highlights()
    private val settings = MannaState.Settings()
    private val about = MannaState.About()

    private val machine: StateMachine = createStdLibStateMachine("Manna") {
        addInitialState(loading) {
            transition<MannaEvent.LoadSucceeded> { targetState = reader }
            transition<MannaEvent.LoadFailed> { targetState = error }
        }
        addState(error) {
            transition<MannaEvent.LoadRequested> { targetState = loading }
        }
        addState(reader) {
            transition<MannaEvent.LoadRequested> { targetState = loading }
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(bookPicker) {
            addPickerTransitions(reader, highlights, settings, loading)
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            dataTransition<MannaEvent.PickerSelectionChanged, PickerState.Chapters> {
                targetState = chapterPicker
            }
        }
        addState(chapterPicker) {
            addPickerTransitions(reader, highlights, settings, loading)
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            dataTransition<MannaEvent.PickerSelectionChanged, PickerState.Chapters> {
                type = TransitionType.EXTERNAL
                targetState = chapterPicker
            }
        }
        addState(highlights) {
            transition<MannaEvent.LoadRequested> { targetState = loading }
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(settings) {
            transition<MannaEvent.LoadRequested> { targetState = loading }
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
            transition<MannaEvent.AboutOpened> { targetState = about }
        }
        addState(about) {
            transition<MannaEvent.LoadRequested> { targetState = loading }
            transition<MannaEvent.AboutClosed> { targetState = settings }
        }
    }

    val activeState: IState
        get() = machine.activeStates().single()

    fun process(event: MannaEvent) {
        machine.processEventBlocking(event)
    }
}

private fun TransitionStateApi.addPickerTransitions(
    reader: State,
    highlights: State,
    settings: State,
    loading: State,
) {
    transition<MannaEvent.LoadRequested> { targetState = loading }
    transition<MannaEvent.PickerClosed> { targetState = reader }
    transition<MannaEvent.HighlightsOpened> { targetState = highlights }
    transition<MannaEvent.ReaderOpened> { targetState = reader }
    transition<MannaEvent.SettingsOpened> { targetState = settings }
}
