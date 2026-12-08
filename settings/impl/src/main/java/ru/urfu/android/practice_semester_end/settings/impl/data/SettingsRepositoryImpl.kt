package ru.urfu.android.practice_semester_end.settings.impl.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import ru.urfu.android.practice_semester_end.settings.impl.domain.SettingsRepository

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(context: Context) : SettingsRepository {
    private val store = context.applicationContext.settingsDataStore
    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    override val darkTheme = store.data.map { it[darkThemeKey] ?: false }

    override suspend fun setDarkTheme(enabled: Boolean) {
        store.edit { it[darkThemeKey] = enabled }
    }
}
