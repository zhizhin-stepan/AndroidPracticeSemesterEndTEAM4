package ru.urfu.android.practice_semester_end.notes.impl.presentation.model

data class AddNoteViewState(
    val text: String = "",
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val photoSaveFailed: Boolean = false,
)
