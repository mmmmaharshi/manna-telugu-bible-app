package com.example.composedemo.manna

import ru.nsk.kstatemachine.event.Event
import ru.nsk.kstatemachine.state.DefaultState
import ru.nsk.kstatemachine.state.addInitialState
import ru.nsk.kstatemachine.state.addState
import ru.nsk.kstatemachine.state.transition
import ru.nsk.kstatemachine.statemachine.StateMachine
import ru.nsk.kstatemachine.statemachine.createStdLibStateMachine
import ru.nsk.kstatemachine.statemachine.processEventBlocking

internal sealed class MannaState : DefaultState() {
    class Loading : MannaState()

    class Error : MannaState()

    class Reader : MannaState()

    class BookPicker : MannaState()

    class ChapterPicker : MannaState()

    class Highlights : MannaState()

    class Settings : MannaState()
}

internal sealed interface MannaEvent : Event {
    data object LoadSucceeded : MannaEvent

    data object LoadFailed : MannaEvent

    data object RetryRequested : MannaEvent

    data object PickerOpened : MannaEvent

    data object PickerClosed : MannaEvent

    data object BookSelected : MannaEvent

    data object ChapterSelected : MannaEvent

    data object HighlightsOpened : MannaEvent

    data object ReaderOpened : MannaEvent

    data object SettingsOpened : MannaEvent
}

internal class MannaStateMachine {
    private val loading = MannaState.Loading()
    private val error = MannaState.Error()
    private val reader = MannaState.Reader()
    private val bookPicker = MannaState.BookPicker()
    private val chapterPicker = MannaState.ChapterPicker()
    private val highlights = MannaState.Highlights()
    private val settings = MannaState.Settings()

    private val machine: StateMachine = createStdLibStateMachine("Manna") {
        addInitialState(loading) {
            transition<MannaEvent.LoadSucceeded> { targetState = reader }
            transition<MannaEvent.LoadFailed> { targetState = error }
        }
        addState(error) {
            transition<MannaEvent.RetryRequested> { targetState = loading }
        }
        addState(reader) {
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(bookPicker) {
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            transition<MannaEvent.PickerClosed> { targetState = reader }
            transition<MannaEvent.BookSelected> { targetState = chapterPicker }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(chapterPicker) {
            transition<MannaEvent.PickerOpened> { targetState = bookPicker }
            transition<MannaEvent.PickerClosed> { targetState = reader }
            transition<MannaEvent.BookSelected> { targetState = chapterPicker }
            transition<MannaEvent.ChapterSelected> { targetState = reader }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(highlights) {
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.SettingsOpened> { targetState = settings }
        }
        addState(settings) {
            transition<MannaEvent.ReaderOpened> { targetState = reader }
            transition<MannaEvent.HighlightsOpened> { targetState = highlights }
        }
    }

    val activeState: MannaState
        get() = listOf(loading, error, reader, bookPicker, chapterPicker, highlights, settings)
            .first { it.isActive }

    fun process(event: MannaEvent) {
        machine.processEventBlocking(event)
    }
}
