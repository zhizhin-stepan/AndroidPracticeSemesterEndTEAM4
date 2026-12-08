package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

@Composable
fun AddNoteDialog(
    viewModel: AddNoteViewModel = koinViewModel(),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val pickPhoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { viewModel.onPhotoSelected(it.toString()) }
    }

    AddNoteDialog(
        state = state,
        onTextChange = viewModel::onTextChange,
        onSaveClick = viewModel::onSaveClicked,
        onDismiss = viewModel::onBack,
        onPickPhoto = { pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
        onLoadEvents = viewModel::loadEvents,
        onEventSelected = viewModel::onEventSelected,
    )
}

@Composable
fun AddNoteDialog(
    state: AddNoteViewState,
    onTextChange: (String) -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onPickPhoto: () -> Unit = {},
    onLoadEvents: () -> Unit = {},
    onEventSelected: (NoteEvent?) -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая заметка") },
        text = {
            Column {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = onTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                    placeholder = { Text("Текст заметки") },
                )
                NoteEventPicker(state, onLoadEvents, onEventSelected)
                TextButton(onClick = onPickPhoto, enabled = !state.isSaving) {
                    Text(if (state.photoUri == null) "Добавить фото" else "Заменить фото")
                }
                if (state.photoSaveFailed) {
                    Text(
                        text = "Не удалось сохранить фото",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveClick,
                enabled = state.text.isNotBlank() && !state.isSaving,
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) {
                Text("Отмена")
            }
        },
    )
}

@Composable
private fun NoteEventPicker(
    state: AddNoteViewState,
    onLoadEvents: () -> Unit,
    onEventSelected: (NoteEvent?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = {
                onLoadEvents()
                expanded = true
            },
            enabled = !state.isSaving,
        ) {
            Text(
                text = state.selectedEvent?.title ?: "Выбрать событие",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Без события") },
                onClick = {
                    onEventSelected(null)
                    expanded = false
                },
            )
            if (state.events.isEmpty()) {
                val message = when {
                    state.isLoadingEvents -> "Загрузка событий…"
                    state.eventsLoadFailed -> "Не удалось загрузить события"
                    else -> "Событий нет"
                }
                DropdownMenuItem(text = { Text(message) }, onClick = {}, enabled = false)
            }
            state.events.forEach { event ->
                DropdownMenuItem(
                    text = { Text(event.title) },
                    onClick = {
                        onEventSelected(event)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddNoteDialogPreview() {
    MaterialTheme {
        AddNoteDialog(state = AddNoteViewState("Пример текста"))
    }
}
