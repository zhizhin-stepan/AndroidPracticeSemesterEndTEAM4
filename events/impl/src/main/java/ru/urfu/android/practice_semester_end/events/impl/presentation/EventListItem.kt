package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventListItemModel

@Composable
fun EventListItem(
    item: EventListItemModel,
    onReminderClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    onAddNoteClick: () -> Unit = {},
) {
    val event = item.event
    val icon = if (item.isReminderScheduled) {
        Icons.Filled.Notifications
    } else {
        Icons.Outlined.Notifications
    }

    val iconTint = when {
        item.isReminderScheduled -> MaterialTheme.colorScheme.primary
        item.isPast -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val iconDescription = if (item.isReminderScheduled) {
        "Отменить напоминание"
    } else {
        "Напомнить о событии"
    }

    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.details)
                if (item.formattedTime != null) {
                    Text(
                        text = item.formattedTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.isPast) {
                            MaterialTheme.colorScheme.outline
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                }
            }
        },
        trailingContent = {
            Row {
                IconButton(onClick = onReminderClick) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconDescription,
                        tint = iconTint,
                    )
                }
                IconButton(onClick = onAddNoteClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Создать заметку",
                    )
                }
            }
        },
    )
}
