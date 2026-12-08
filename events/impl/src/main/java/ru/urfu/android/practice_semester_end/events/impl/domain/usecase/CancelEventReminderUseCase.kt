package ru.urfu.android.practice_semester_end.events.impl.domain.usecase

import ru.urfu.android.practice_semester_end.events.impl.domain.scheduler.EventReminderScheduler

class CancelEventReminderUseCase(
    private val scheduler: EventReminderScheduler,
) {
    operator fun invoke(eventId: Long) = scheduler.cancel(eventId)
}
