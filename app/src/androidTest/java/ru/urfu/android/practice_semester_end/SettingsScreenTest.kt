package ru.urfu.android.practice_semester_end

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.urfu.android.practice_semester_end.settings.impl.data.SettingsRepositoryImpl

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun themeSwitchSurvivesActivityRecreationAndClearCanBeCancelled() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = SettingsRepositoryImpl(context)
        val original = runBlocking { repository.darkTheme.first() }
        try {
            runBlocking { repository.setDarkTheme(false) }
            compose.onNodeWithText("Настройки").performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText("Выбрана светлая тема").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(isToggleable()).assertIsOff().performClick()
            compose.waitUntil(10_000) {
                runBlocking { repository.darkTheme.first() }
            }
            compose.activityRule.scenario.recreate()
            compose.waitUntil(10_000) {
                compose.onAllNodes(isToggleable()).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(isToggleable()).assertIsOn()
            compose.onNodeWithText("Удалить все заметки").performClick()
            compose.onNodeWithText("Удалить все заметки?").assertIsDisplayed()
            compose.onNodeWithText("Отмена").performClick()
            compose.onNodeWithText("Удалить все заметки?").assertDoesNotExist()
        } finally {
            runBlocking { repository.setDarkTheme(original) }
        }
    }
}
