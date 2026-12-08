package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState
import java.io.IOException

class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
    private val getEvents: suspend () -> List<NoteEvent>,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState())
    val viewState = mutableState.asStateFlow()

    fun onTextChange(text: String) {
        mutableState.update { it.copy(text = text) }
    }

    fun onPhotoSelected(uri: String) {
        mutableState.update { it.copy(photoUri = uri, photoSaveFailed = false) }
    }

    fun loadEvents() {
        val state = mutableState.value
        if (state.isLoadingEvents || state.events.isNotEmpty()) return
        mutableState.update { it.copy(isLoadingEvents = true, eventsLoadFailed = false) }
        viewModelScope.launch {
            val events = try {
                getEvents()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            mutableState.update {
                it.copy(events = events.orEmpty(), isLoadingEvents = false, eventsLoadFailed = events == null)
            }
        }
    }

    fun onEventSelected(event: NoteEvent?) {
        mutableState.update { it.copy(selectedEvent = event) }
    }

    fun onBack() {
        if (!mutableState.value.isSaving) navigator.goBack()
    }

    fun onSaveClicked() {
        val state = mutableState.value
        if (state.isSaving || state.text.isBlank()) return
        mutableState.update { it.copy(isSaving = true, photoSaveFailed = false) }
        viewModelScope.launch {
            try {
                addNote(state.text, state.photoUri, state.selectedEvent)
                navigator.goBack()
            } catch (_: IOException) {
                mutableState.update { it.copy(photoSaveFailed = true) }
            } catch (_: SecurityException) {
                mutableState.update { it.copy(photoSaveFailed = true) }
            } finally {
                mutableState.update { it.copy(isSaving = false) }
            }
        }
    }
}
