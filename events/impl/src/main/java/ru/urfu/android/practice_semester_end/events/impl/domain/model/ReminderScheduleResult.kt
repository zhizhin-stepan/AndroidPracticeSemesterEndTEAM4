package ru.urfu.android.practice_semester_end.events.impl.domain.model

import java.time.LocalDateTime

sealed interface ReminderScheduleResult {
    data class Scheduled(val triggerAt: LocalDateTime, val isExact: Boolean) : ReminderScheduleResult
    data object PastTime : ReminderScheduleResult
    data object MissingTime : ReminderScheduleResult
}
