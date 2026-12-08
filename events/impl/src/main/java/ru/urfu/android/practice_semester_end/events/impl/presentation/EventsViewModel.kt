package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsListViewState

class EventsViewModel(
    private val getEvents: GetEventsUseCase,
) : ViewModel() {

    private val mutableState = MutableStateFlow(EventsListViewState())
    val viewState: StateFlow<EventsListViewState> = mutableState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        mutableState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching { getEvents() }
                .onSuccess { events ->
                    mutableState.update {
                        it.copy(events = events, isLoading = false, errorMessage = null)
                    }
                }
                .onFailure { error ->
                    mutableState.update {
                        it.copy(isLoading = false, errorMessage = error.toUserMessage())
                    }
                }
        }
    }
}

private fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Не удалось подключиться к серверу. Проверьте, что он запущен, и повторите попытку."
    is HttpException -> "Сервер вернул ошибку ${code()}. Попробуйте позже."
    else -> "Не удалось загрузить события. Попробуйте позже."
}
