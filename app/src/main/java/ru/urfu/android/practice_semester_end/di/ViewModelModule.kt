package ru.urfu.android.practice_semester_end.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.urfu.android.practice_semester_end.settings.impl.presentation.SettingsViewModel
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.CancelEventReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ObserveScheduledEventIdsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ScheduleEventReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.EventsViewModel
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.GetNotesUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.AddNoteViewModel
import ru.urfu.android.practice_semester_end.notes.impl.presentation.NotesViewModel

val viewModelModule = module {
    viewModelOf(::SettingsViewModel)
    single { GetEventsUseCase(get()) }
    single { ScheduleEventReminderUseCase(get()) }
    single { CancelEventReminderUseCase(get()) }
    single { ObserveScheduledEventIdsUseCase(get()) }
    single { GetNotesUseCase(get()) }
    single { AddNoteUseCase(get()) }
    viewModelOf(::EventsViewModel)
    viewModelOf(::NotesViewModel)
    viewModel {
        val getEvents = get<GetEventsUseCase>()
        AddNoteViewModel(
            navigator = get(),
            addNote = get(),
            getEvents = { getEvents().map { NoteEvent(it.id, it.title) } },
        )
    }
}
