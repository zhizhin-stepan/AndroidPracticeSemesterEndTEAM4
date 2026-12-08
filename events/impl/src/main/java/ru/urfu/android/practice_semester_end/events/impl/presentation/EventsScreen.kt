package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventItemUiModel
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsMessageAction
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsUiEffect
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsViewState
import java.time.LocalDateTime

@Composable
fun EventsScreen(
    viewModel: EventsViewModel = koinViewModel(),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingReminderEvent by remember { mutableStateOf<Event?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        val targetEvent = pendingReminderEvent
        pendingReminderEvent = null
        if (isGranted) {
            if (targetEvent != null) {
                if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    viewModel.scheduleReminder(targetEvent)
                } else {
                    viewModel.onNotificationsDisabled()
                }
            }
        } else {
            viewModel.onPermissionDenied()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is EventsUiEffect.ShowMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = effect.message,
                        actionLabel = effect.action?.label,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        when (effect.action) {
                            EventsMessageAction.OPEN_APP_NOTIFICATION_SETTINGS ->
                                openAppNotificationSettings(context)

                            EventsMessageAction.OPEN_EXACT_ALARM_SETTINGS ->
                                openExactAlarmSettings(context)

                            null -> Unit
                        }
                    }
                }
            }
        }
    }

    EventsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onReminderClick = { item ->
            if (item.isReminderScheduled) {
                viewModel.cancelReminder(item.event.id)
            } else {
                val eventTime = item.event.time
                if (eventTime == null || !eventTime.isAfter(LocalDateTime.now())) {
                    viewModel.scheduleReminder(item.event)
                } else {
                    if (!hasNotificationPermission(context)) {
                        pendingReminderEvent = item.event
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                        viewModel.onNotificationsDisabled()
                    } else {
                        viewModel.scheduleReminder(item.event)
                    }
                }
            }
        },
        onCreateNoteClick = viewModel::onCreateNoteClick,
    )
}

@Composable
fun EventsScreen(
    state: EventsViewState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onReminderClick: (EventItemUiModel) -> Unit,
    onCreateNoteClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTitle(title = "События")
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.events, key = { it.event.id }) { item ->
                    EventListItem(
                        item = item,
                        onReminderClick = { onReminderClick(item) },
                        onAddNoteClick = onCreateNoteClick,
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp),
        )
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

private fun hasNotificationPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        runCatching { context.startActivity(fallback) }
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.fromParts("package", context.packageName, null)
    }
    runCatching { context.startActivity(intent) }
}
