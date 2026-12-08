package ru.urfu.android.practice_semester_end.events.impl.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class EventReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_EVENT_REMINDER) return

        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        if (eventId < 0L) return

        val title = intent.getStringExtra(EXTRA_EVENT_TITLE).orEmpty().ifBlank { "Событие" }
        val details = intent.getStringExtra(EXTRA_EVENT_DETAILS).orEmpty()

        EventReminderStorage(context.applicationContext).remove(eventId)
        EventNotificationHelper.showEventNotification(
            context = context.applicationContext,
            eventId = eventId,
            title = title,
            details = details,
        )
    }

    companion object {
        const val ACTION_EVENT_REMINDER =
            "ru.urfu.android.practice_semester_end.events.ACTION_EVENT_REMINDER"
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_EVENT_DETAILS = "extra_event_details"
    }
}
