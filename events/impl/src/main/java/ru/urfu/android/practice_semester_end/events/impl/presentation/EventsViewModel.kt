package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.model.ReminderScheduleResult
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.CancelEventReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ObserveScheduledEventIdsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ScheduleEventReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventItemUiModel
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsMessageAction
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsUiEffect
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsViewState
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatEventTime
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatReminderTime
import ru.urfu.android.practice_semester_end.notes.api.navigation.AddNoteRoute
import java.time.LocalDateTime

class EventsViewModel(
    private val getEvents: GetEventsUseCase,
    private val scheduleEventReminder: ScheduleEventReminderUseCase,
    private val cancelEventReminder: CancelEventReminderUseCase,
    private val observeScheduledEventIds: ObserveScheduledEventIdsUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val rawEvents = MutableStateFlow<List<Event>>(emptyList())
    private val effectsChannel = Channel<EventsUiEffect>(Channel.BUFFERED)

    val viewState: StateFlow<EventsViewState> = combine(
        rawEvents,
        observeScheduledEventIds(),
    ) { events, scheduledIds ->
        val now = LocalDateTime.now()
        EventsViewState(
            events = events.map { event ->
                EventItemUiModel(
                    event = event,
                    formattedTime = event.time?.let { formatEventTime(it) },
                    isReminderScheduled = event.id in scheduledIds,
                    isPast = event.time?.let { !it.isAfter(now) } == true,
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EventsViewState(),
    )

    val effects: Flow<EventsUiEffect> = effectsChannel.receiveAsFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching { getEvents() }
                .onSuccess { rawEvents.value = it }
        }
    }

    fun scheduleReminder(event: Event) {
        when (val result = scheduleEventReminder(event)) {
            is ReminderScheduleResult.Scheduled -> {
                val formatted = formatReminderTime(result.triggerAt)
                if (result.isExact) {
                    sendMessage("Напоминание установлено на $formatted")
                } else {
                    sendMessage(
                        message = "Напоминание установлено на $formatted (возможна задержка)",
                        action = EventsMessageAction.OPEN_EXACT_ALARM_SETTINGS,
                    )
                }
            }

            ReminderScheduleResult.PastTime -> {
                sendMessage("Время события уже прошло")
            }

            ReminderScheduleResult.MissingTime -> {
                sendMessage("Время события не указано")
            }
        }
    }

    fun cancelReminder(eventId: Long) {
        cancelEventReminder(eventId)
        sendMessage("Напоминание отменено")
    }

    fun onPermissionDenied() {
        sendMessage(
            message = "Разрешение на уведомления не выдано",
            action = EventsMessageAction.OPEN_APP_NOTIFICATION_SETTINGS,
        )
    }

    fun onNotificationsDisabled() {
        sendMessage(
            message = "Уведомления отключены в настройках",
            action = EventsMessageAction.OPEN_APP_NOTIFICATION_SETTINGS,
        )
    }

    fun onCreateNoteClick() {
        navigator.goTo(AddNoteRoute)
    }

    private fun sendMessage(
        message: String,
        action: EventsMessageAction? = null,
    ) {
        effectsChannel.trySend(EventsUiEffect.ShowMessage(message = message, action = action))
    }
}