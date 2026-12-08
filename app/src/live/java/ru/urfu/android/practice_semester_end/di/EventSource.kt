package ru.urfu.android.practice_semester_end.di

import retrofit2.Retrofit
import ru.urfu.android.practice_semester_end.events.impl.data.api.EventsApi

internal fun createEventsApi(retrofit: Retrofit): EventsApi =
    retrofit.create(EventsApi::class.java)
