package ru.urfu.android.practice_semester_end.events.impl.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.events.impl.domain.scheduler.EventReminderScheduler

class ObserveScheduledEventIdsUseCase(
    private val scheduler: EventReminderScheduler,
) {
    operator fun invoke(): Flow<Set<Long>> = scheduler.observeScheduledEventIds()
}
