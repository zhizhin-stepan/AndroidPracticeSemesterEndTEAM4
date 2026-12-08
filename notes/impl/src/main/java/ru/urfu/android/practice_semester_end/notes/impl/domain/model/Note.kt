package ru.urfu.android.practice_semester_end.notes.impl.domain.model

data class Note(
    val id: Long,
    val text: String,
    val photoPath: String? = null,
    val event: NoteEvent? = null,
)
