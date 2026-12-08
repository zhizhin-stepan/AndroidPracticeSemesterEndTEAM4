package ru.urfu.android.practice_semester_end.events.impl.presentation.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val russianLocale: Locale = Locale.forLanguageTag("ru")
private val eventDateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm", russianLocale)
private val sameDayTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm:ss", russianLocale)

internal fun formatEventTime(time: LocalDateTime): String =
    time.format(eventDateTimeFormatter)

internal fun formatReminderTime(
    triggerAt: LocalDateTime,
    today: LocalDate = LocalDate.now(),
): String = if (triggerAt.toLocalDate() == today) {
    triggerAt.format(sameDayTimeFormatter)
} else {
    triggerAt.format(eventDateTimeFormatter)
}
