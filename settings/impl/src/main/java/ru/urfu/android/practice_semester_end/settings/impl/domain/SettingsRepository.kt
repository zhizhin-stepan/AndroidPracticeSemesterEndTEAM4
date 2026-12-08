package ru.urfu.android.practice_semester_end.settings.impl.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val darkTheme: Flow<Boolean>
    suspend fun setDarkTheme(enabled: Boolean)
}
