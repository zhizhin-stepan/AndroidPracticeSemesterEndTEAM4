package ru.urfu.android.practice_semester_end.notes.impl.presentation.model

import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent

data class AddNoteViewState(
    val text: String = "",
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val photoSaveFailed: Boolean = false,
    val selectedEvent: NoteEvent? = null,
    val events: List<NoteEvent> = emptyList(),
    val isLoadingEvents: Boolean = false,
    val eventsLoadFailed: Boolean = false,
)
