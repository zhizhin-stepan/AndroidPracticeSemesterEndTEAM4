package ru.urfu.android.practice_semester_end.di

import retrofit2.Retrofit
import ru.urfu.android.practice_semester_end.events.impl.data.api.EventsApi
import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Suppress("UNUSED_PARAMETER")
internal fun createEventsApi(retrofit: Retrofit): EventsApi = DemoEventsApi()

/** Local fixtures only: neither the events list nor the note picker needs a server. */
private class DemoEventsApi : EventsApi {
    private val start = LocalDateTime.now().withNano(0)
    private val events = listOf(
        event(1, "Открытие недели мобильной разработки", "Доклады и знакомство с программой семестра", 2),
        event(2, "Митап Kotlin-сообщества", "Гость из индустрии рассказывает про серверный Kotlin", 5),
        event(3, "Хакатон Mobile Sprint", "48 часов на мобильный прототип", 10),
        event(4, "Мастер-класс по Compose", "Разбираем декларативный UI на живом примере", 15),
        event(5, "Собеседование с HR", "Разбор типовых вопросов и практика ответов", 20),
        event(6, "Защита проектов семестра", "Итоговые презентации команд", 30),
    )

    override suspend fun getEvents(): List<EventDto> = events

    private fun event(id: Long, title: String, details: String, minutes: Long) =
        EventDto(id, title, details, start.plusMinutes(minutes).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
}
