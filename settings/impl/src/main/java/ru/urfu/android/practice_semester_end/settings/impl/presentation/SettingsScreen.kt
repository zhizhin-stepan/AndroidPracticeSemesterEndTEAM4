package ru.urfu.android.practice_semester_end.settings.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.urfu.android.practice_semester_end.core.navigation.Route

data object SettingsRoute : Route

@Composable
fun SettingsScreen(state: SettingsViewState, viewModel: SettingsViewModel) {
    Column(
        modifier = Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Настройки", style = MaterialTheme.typography.headlineMedium)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Оформление", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Тёмная тема", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (state.darkTheme == true) "Включена" else "Выбрана светлая тема",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.darkTheme == true,
                        onCheckedChange = viewModel::setDarkTheme,
                        enabled = !state.isSavingTheme && state.darkTheme != null,
                    )
                }
            }
        }
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Данные приложения", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Удаление всех заметок, включая фотографии и связи с событиями. Выбранная тема сохранится.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = viewModel::requestClear,
                    enabled = !state.isClearing,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(if (state.isClearing) "Удаление…" else "Удалить все заметки")
                }
            }
        }
        state.message?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
    if (state.confirmClear) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClear,
            title = { Text("Удалить все заметки?") },
            text = { Text("Заметки и прикреплённые фотографии будут удалены без возможности восстановления.") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmClear) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClear) { Text("Отмена") }
            },
        )
    }
}
