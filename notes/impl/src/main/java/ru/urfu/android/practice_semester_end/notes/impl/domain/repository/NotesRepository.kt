package ru.urfu.android.practice_semester_end.notes.impl.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent

interface NotesRepository {
    suspend fun clearNotes()
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(text: String, photoUri: String?, event: NoteEvent? = null)
}
