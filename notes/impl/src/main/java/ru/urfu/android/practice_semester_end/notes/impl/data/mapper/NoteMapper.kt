package ru.urfu.android.practice_semester_end.notes.impl.data.mapper

import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note

fun NoteEntity.toNote(): Note = Note(
    id = id,
    text = text,
    photoPath = photoPath,
    event = event,
)
