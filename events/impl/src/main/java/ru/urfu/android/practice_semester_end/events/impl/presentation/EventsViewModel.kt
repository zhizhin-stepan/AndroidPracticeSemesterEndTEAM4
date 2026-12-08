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
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.CancelReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ObserveScheduledEventIdsUseCase
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.ScheduleEventReminderUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventListItemModel
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventMessageAction
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventUiEffect
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventViewState
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatEventTime
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatReminderTime
import ru.urfu.android.practice_semester_end.notes.api.navigation.AddNoteRoute
import java.time.LocalTime

class EventsViewModel(
    private val getEvents: GetEventsUseCase,
    private val scheduleEventReminder: ScheduleEventReminderUseCase,
    private val cancelEventReminder: CancelReminderUseCase,
    private val observeScheduledEventIds: ObserveScheduledEventIdsUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val rawEvents = MutableStateFlow<List<Event>>(emptyList())
    private val effectsChannel = Channel<EventUiEffect>(Channel.BUFFERED)

    val viewState: StateFlow<EventViewState> = combine(
        rawEvents,
        observeScheduledEventIds(),
    ) { events, scheduledIds ->
        val now = LocalTime.now()
        EventViewState(
            events = events.map { event ->
                EventListItemModel(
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
        initialValue = EventViewState(),
    )

    val effects: Flow<EventUiEffect> = effectsChannel.receiveAsFlow()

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
                        action = EventMessageAction.OPEN_EXACT_ALARM_SETTINGS,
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
            action = EventMessageAction.OPEN_APP_NOTIFICATION_SETTINGS,
        )
    }

    fun onNotificationsDisabled() {
        sendMessage(
            message = "Уведомления отключены в настройках",
            action = EventMessageAction.OPEN_APP_NOTIFICATION_SETTINGS,
        )
    }

    fun onCreateNoteClick() {
        navigator.goTo(AddNoteRoute)
    }

    private fun sendMessage(
        message: String,
        action: EventMessageAction? = null,
    ) {
        effectsChannel.trySend(EventUiEffect.ShowMessage(message = message, action = action))
    }
}