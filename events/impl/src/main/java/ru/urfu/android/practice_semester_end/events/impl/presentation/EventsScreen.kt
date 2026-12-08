package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

@Composable
fun EventsScreen(
    viewModel: EventsViewModel = koinViewModel(),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()

    EventsScreen(
        events = events,
        onCreateNoteClick = viewModel::onCreateNoteClick,
    )
}

@Composable
fun EventsScreen(
    events: List<Event>,
    onCreateNoteClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(title = "События")
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(events, key = { it.id }) { event ->
                EventListItem(
                    event = event,
                    onAddNoteClick = onCreateNoteClick,
                )
            }
        }
    }
}

@Composable
private fun ScreenTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
    }
}
