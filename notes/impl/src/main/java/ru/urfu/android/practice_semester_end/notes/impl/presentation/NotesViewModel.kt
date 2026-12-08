package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.notes.api.navigation.AddNoteRoute
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.GetNotesUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.NotesListViewState

class NotesViewModel(
    private val navigator: Navigator,
    getNotes: GetNotesUseCase,
) : ViewModel() {

    val viewState: StateFlow<NotesListViewState> = getNotes()
        .map { NotesListViewState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotesListViewState(),
        )

    fun onAddClick() {
        navigator.goTo(AddNoteRoute)
    }
}
