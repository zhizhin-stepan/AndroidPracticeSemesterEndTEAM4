package ru.urfu.android.practice_semester_end.events.impl.data.mapper

import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

fun EventDto.toEvent(): Event = Event(
    id = id,
    title = title,
    details = details,
    time = parseEventTime(time),
)

private fun parseEventTime(rawTime: String?): LocalDateTime? {
    if (rawTime.isNullOrBlank()) return null
    return runCatching { LocalDateTime.parse(rawTime) }
        .recoverCatching {
            OffsetDateTime.parse(rawTime)
                .atZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime()
        }
        .getOrNull()
}
