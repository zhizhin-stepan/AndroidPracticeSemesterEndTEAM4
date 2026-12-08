package ru.urfu.android.practice_semester_end.events.impl.domain.scheduler

import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.model.ReminderScheduleResult

interface EventReminderScheduler {
    fun observeScheduledEventIds(): Flow<Set<Long>>
    fun schedule(event: Event): ReminderScheduleResult
    fun cancel(eventId: Long)
}
