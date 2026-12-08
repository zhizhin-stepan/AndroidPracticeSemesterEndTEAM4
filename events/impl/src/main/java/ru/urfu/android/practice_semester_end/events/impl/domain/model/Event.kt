package ru.urfu.android.practice_semester_end.events.impl.domain.model

import java.time.LocalDateTime

data class Event(
    val id: Long,
    val title: String,
    val details: String,
    val time: LocalDateTime? = null,
)
