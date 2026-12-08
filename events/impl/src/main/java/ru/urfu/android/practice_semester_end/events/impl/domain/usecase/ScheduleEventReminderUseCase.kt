package ru.urfu.android.practice_semester_end.events.impl.domain.usecase

import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.model.ReminderScheduleResult
import ru.urfu.android.practice_semester_end.events.impl.domain.scheduler.EventReminderScheduler

class ScheduleEventReminderUseCase(
    private val scheduler: EventReminderScheduler,
) {
    operator fun invoke(event: Event): ReminderScheduleResult = scheduler.schedule(event)
}
