package ru.urfu.android.practice_semester_end.settings.impl.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import ru.urfu.android.practice_semester_end.notes.api.ClearNotes
import ru.urfu.android.practice_semester_end.settings.impl.domain.SettingsRepository
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun savedThemeIsObservedAndFailedWriteDoesNotChangeIt() = runTest(dispatcher) {
        val repository = FakeSettingsRepository(true)
        val viewModel = SettingsViewModel(repository, ClearNotes {})
        assertEquals(true, viewModel.state.value.darkTheme)
        repository.failWrite = true
        viewModel.setDarkTheme(false)
        assertEquals(true, viewModel.state.value.darkTheme)
        assertNotNull(viewModel.state.value.message)
        assertFalse(viewModel.state.value.isSavingTheme)
        repository.failWrite = false
        viewModel.setDarkTheme(false)
        assertEquals(false, viewModel.state.value.darkTheme)
    }

    @Test fun deletionRequiresConfirmationAndCancellationDoesNotDelete() = runTest(dispatcher) {
        var calls = 0
        val viewModel = SettingsViewModel(FakeSettingsRepository(), ClearNotes { calls++ })
        viewModel.confirmClear()
        assertEquals(0, calls)
        viewModel.requestClear()
        assertTrue(viewModel.state.value.confirmClear)
        viewModel.dismissClear()
        viewModel.confirmClear()
        assertEquals(0, calls)
        viewModel.requestClear()
        viewModel.confirmClear()
        assertEquals(1, calls)
        assertFalse(viewModel.state.value.isClearing)
        assertNotNull(viewModel.state.value.message)
    }

    @Test fun failedDeletionAllowsRetryAndKeepsTheme() = runTest(dispatcher) {
        var fail = true
        val viewModel = SettingsViewModel(FakeSettingsRepository(true), ClearNotes {
            if (fail) throw IOException("Disk unavailable")
        })
        viewModel.requestClear()
        viewModel.confirmClear()
        assertFalse(viewModel.state.value.isClearing)
        assertTrue(viewModel.state.value.message!!.contains("Не удалось"))
        fail = false
        viewModel.requestClear()
        viewModel.confirmClear()
        assertTrue(viewModel.state.value.message!!.contains("удалены"))
        assertEquals(true, viewModel.state.value.darkTheme)
    }

    private class FakeSettingsRepository(initial: Boolean = false) : SettingsRepository {
        override val darkTheme = MutableStateFlow(initial)
        var failWrite = false
        override suspend fun setDarkTheme(enabled: Boolean) {
            if (failWrite) throw IOException("Disk unavailable")
            darkTheme.value = enabled
        }
    }
}
