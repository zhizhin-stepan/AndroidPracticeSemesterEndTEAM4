package ru.urfu.android.practice_semester_end.events.impl.data.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: Long,
    val title: String,
    val details: String,
    val time: String? = null,
)
