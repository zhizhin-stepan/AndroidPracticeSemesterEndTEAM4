package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import java.io.File

@Composable
fun NoteListItem(
    note: Note,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        headlineContent = { Text(note.text) },
        supportingContent = if (note.event != null || note.photoPath != null) {
            {
                Column {
                    note.event?.let { Text("Событие: ${it.title}") }
                    note.photoPath?.let { path ->
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Фото заметки",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(160.dp),
                        )
                    }
                }
            }
        } else null,
    )
}
