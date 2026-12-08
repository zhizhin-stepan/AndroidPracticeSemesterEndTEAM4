package ru.urfu.android.practice_semester_end.events.impl.presentation.model

import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

data class EventsViewState(
    val events: List<EventItemUiModel> = emptyList(),
)

data class EventItemUiModel(
    val event: Event,
    val formattedTime: String?,
    val isReminderScheduled: Boolean,
    val isPast: Boolean,
)

enum class EventsMessageAction(val label: String) {
    OPEN_APP_NOTIFICATION_SETTINGS("Настройки"),
    OPEN_EXACT_ALARM_SETTINGS("Точнее"),
}

sealed interface EventsUiEffect {
    data class ShowMessage(
        val message: String,
        val action: EventsMessageAction? = null,
    ) : EventsUiEffect
}
