package ru.urfu.android.practice_semester_end.settings.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.notes.api.ClearNotes
import ru.urfu.android.practice_semester_end.settings.impl.domain.SettingsRepository

data class SettingsViewState(
    val darkTheme: Boolean? = null,
    val isSavingTheme: Boolean = false,
    val isClearing: Boolean = false,
    val confirmClear: Boolean = false,
    val message: String? = null,
    val themeLoadFailed: Boolean = false,
)

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val clearNotes: ClearNotes,
) : ViewModel() {
    private val mutableState = MutableStateFlow(SettingsViewState())
    val state = mutableState.asStateFlow()

    init { loadTheme() }

    fun loadTheme() {
        mutableState.update { it.copy(themeLoadFailed = false) }
        viewModelScope.launch {
            try {
                repository.darkTheme.collect { dark ->
                    mutableState.update { it.copy(darkTheme = dark) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update { it.copy(themeLoadFailed = true) }
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        if (state.value.isSavingTheme) return
        mutableState.update { it.copy(isSavingTheme = true, message = null) }
        viewModelScope.launch {
            try {
                repository.setDarkTheme(enabled)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update { it.copy(message = "Не удалось сохранить тему. Попробуйте ещё раз.") }
            } finally {
                mutableState.update { it.copy(isSavingTheme = false) }
            }
        }
    }

    fun requestClear() {
        if (!state.value.isClearing) mutableState.update { it.copy(confirmClear = true, message = null) }
    }

    fun dismissClear() {
        mutableState.update { it.copy(confirmClear = false) }
    }

    fun confirmClear() {
        if (state.value.isClearing || !state.value.confirmClear) return
        mutableState.update { it.copy(confirmClear = false, isClearing = true, message = null) }
        viewModelScope.launch {
            try {
                clearNotes()
                mutableState.update { it.copy(message = "Все заметки и их фотографии удалены.") }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update { it.copy(message = "Не удалось полностью очистить заметки. Повторите попытку.") }
            } finally {
                mutableState.update { it.copy(isClearing = false) }
            }
        }
    }
}
