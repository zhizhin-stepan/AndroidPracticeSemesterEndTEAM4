package ru.urfu.android.practice_semester_end.events.impl.presentation.model

import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

data class EventsListViewState(
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
