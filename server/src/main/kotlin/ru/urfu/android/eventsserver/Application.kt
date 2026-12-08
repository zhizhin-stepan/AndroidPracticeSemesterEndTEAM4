package ru.urfu.android.eventsserver

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: Long,
    val title: String,
    val details: String,
    val time: String,
)

@Serializable
data class EventData(
    val id: Long,
    val title: String,
    val details: String,
    val time: String,
)

private val events = listOf(
    EventData(1, "Открытие недели мобильной разработки", "Доклады и знакомство с программой семестра", "2026-12-07T18:30:00"),
    EventData(2, "Митап Kotlin-сообщества", "Гость из индустрии рассказывает про серверный Kotlin", "2026-12-09T19:00:00"),
    EventData(3, "Хакатон Mobile Sprint", "48 часов на мобильный прототип, команды до четырёх человек", "2026-12-12T10:00:00"),
    EventData(4, "Мастер-класс по Compose", "Разбираем декларативный UI на живом примере", "2026-12-15T18:00:00"),
    EventData(5, "Собеседование с HR: как готовиться", "Разбор типовых вопросов и практика ответов", "2026-12-18T17:00:00"),
    EventData(6, "Защита проектов семестра", "Итоговые презентации команд", "2026-12-22T14:00:00"),
)

fun main() {
    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) {
            json()
        }
        routing {
            get("/events") {
                call.respond(events.map { event ->
                    EventDto(
                        id = event.id,
                        title = event.title,
                        details = event.details,
                        time = event.time,
                    )
                })
            }
        }
    }.start(wait = true)
}
