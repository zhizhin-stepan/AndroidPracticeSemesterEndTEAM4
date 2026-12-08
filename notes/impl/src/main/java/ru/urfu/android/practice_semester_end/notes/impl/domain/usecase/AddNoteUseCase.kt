package ru.urfu.android.practice_semester_end.notes.impl.domain.usecase

import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

class AddNoteUseCase(
    private val repository: NotesRepository,
) {
    suspend operator fun invoke(text: String, photoUri: String?) =
        repository.addNote(text, photoUri)
}
