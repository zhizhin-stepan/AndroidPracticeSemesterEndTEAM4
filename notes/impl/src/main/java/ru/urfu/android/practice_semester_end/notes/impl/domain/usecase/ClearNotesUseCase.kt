package ru.urfu.android.practice_semester_end.notes.impl.domain.usecase

import ru.urfu.android.practice_semester_end.notes.api.ClearNotes
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

class ClearNotesUseCase(private val repository: NotesRepository) : ClearNotes {
    override suspend fun invoke() = repository.clearNotes()
}
