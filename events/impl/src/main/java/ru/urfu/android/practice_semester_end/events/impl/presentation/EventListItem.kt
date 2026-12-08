package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

@Composable
fun EventListItem(
    event: Event,
    modifier: Modifier = Modifier,
    onAddNoteClick: () -> Unit = {},
) {
    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = { Text(event.details) },
        trailingContent = {
            IconButton(onClick = onAddNoteClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Создать заметку",
                )
            }
        },
    )
}
