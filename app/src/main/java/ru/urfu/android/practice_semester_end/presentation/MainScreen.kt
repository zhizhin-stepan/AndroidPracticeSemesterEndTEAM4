package ru.urfu.android.practice_semester_end.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.koinInject
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.core.navigation.Route
import ru.urfu.android.practice_semester_end.events.impl.presentation.EventsScreen
import ru.urfu.android.practice_semester_end.events.impl.presentation.navigation.EventsRoute
import ru.urfu.android.practice_semester_end.notes.api.navigation.AddNoteRoute
import ru.urfu.android.practice_semester_end.notes.api.navigation.NotesRoute
import ru.urfu.android.practice_semester_end.notes.impl.presentation.AddNoteDialog
import ru.urfu.android.practice_semester_end.notes.impl.presentation.NotesScreen
import ru.urfu.android.practice_semester_end.settings.impl.presentation.SettingsRoute
import ru.urfu.android.practice_semester_end.settings.impl.presentation.SettingsScreen
import ru.urfu.android.practice_semester_end.settings.impl.presentation.SettingsViewModel
import ru.urfu.android.practice_semester_end.settings.impl.presentation.SettingsViewState

@Composable
fun MainScreen(
    settingsState: SettingsViewState,
    settingsViewModel: SettingsViewModel,
    navigator: Navigator = koinInject(),
) {
    val dialogSceneStrategy = remember { DialogSceneStrategy<Route>() }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val current = navigator.backStack.lastOrNull()
                NavigationBarItem(
                    selected = current == EventsRoute,
                    onClick = { if (current != EventsRoute) navigator.goTo(EventsRoute) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("События") },
                )
                NavigationBarItem(
                    selected = current == NotesRoute,
                    onClick = { if (current != NotesRoute) navigator.goTo(NotesRoute) },
                    icon = { Icon(Icons.Default.Create, contentDescription = null) },
                    label = { Text("Заметки") },
                )
                NavigationBarItem(
                    selected = current == SettingsRoute,
                    onClick = { if (current != SettingsRoute) navigator.goTo(SettingsRoute) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Настройки") },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavDisplay(
                backStack = navigator.backStack,
                onBack = navigator::goBack,
                sceneStrategy = dialogSceneStrategy,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<SettingsRoute> {
                        SettingsScreen(settingsState, settingsViewModel)
                    }
                    entry<EventsRoute> {
                        EventsScreen()
                    }
                    entry<NotesRoute> {
                        NotesScreen()
                    }
                    entry<AddNoteRoute>(
                        metadata = DialogSceneStrategy.dialog(),
                    ) {
                        AddNoteDialog()
                    }
                },
            )
        }
    }
}
