package ru.urfu.android.practice_semester_end.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.urfu.android.practice_semester_end.notes.api.ClearNotes
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.ClearNotesUseCase
import ru.urfu.android.practice_semester_end.settings.impl.domain.SettingsRepository
import ru.urfu.android.practice_semester_end.settings.impl.data.SettingsRepositoryImpl
import ru.urfu.android.practice_semester_end.events.impl.data.notification.EventReminderSchedulerImpl
import ru.urfu.android.practice_semester_end.events.impl.data.notification.EventReminderStorage
import ru.urfu.android.practice_semester_end.events.impl.data.repository.EventsRepositoryImpl
import ru.urfu.android.practice_semester_end.events.impl.domain.repository.EventsRepository
import ru.urfu.android.practice_semester_end.events.impl.domain.scheduler.EventReminderScheduler
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDatabase
import ru.urfu.android.practice_semester_end.notes.impl.data.repository.NotesRepositoryImpl
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

val repositoryModule = module {
    single<SettingsRepository> { SettingsRepositoryImpl(androidContext()) }
    single<ClearNotes> { ClearNotesUseCase(get()) }
    single<EventsRepository> { EventsRepositoryImpl(get()) }
    single { EventReminderStorage(androidContext()) }
    single<EventReminderScheduler> { EventReminderSchedulerImpl(androidContext(), get()) }

    single { NotesDatabase.build(androidContext()) }
    single { get<NotesDatabase>().notesDao() }
    single<NotesRepository> { NotesRepositoryImpl(get(), androidContext()) }
}
