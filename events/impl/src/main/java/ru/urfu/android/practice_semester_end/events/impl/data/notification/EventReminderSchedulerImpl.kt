package ru.urfu.android.practice_semester_end.events.impl.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.model.ReminderScheduleResult
import ru.urfu.android.practice_semester_end.events.impl.domain.scheduler.EventReminderScheduler
import java.time.LocalDateTime
import java.time.ZoneId

private const val USE_DEMO_TIME = false
private const val DEMO_DELAY_SECONDS = 10L

class EventReminderSchedulerImpl(
    context: Context,
    private val storage: EventReminderStorage,
) : EventReminderScheduler {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(AlarmManager::class.java)

    override fun observeScheduledEventIds(): Flow<Set<Long>> = storage.observeScheduledEventIds()

    override fun schedule(event: Event): ReminderScheduleResult {
        val eventTime = event.time ?: return ReminderScheduleResult.MissingTime
        val triggerTime = resolveReminderTriggerTime(
            eventTime = eventTime,
            now = LocalDateTime.now(),
            useDemoTime = USE_DEMO_TIME,
            demoDelaySeconds = DEMO_DELAY_SECONDS,
        ) ?: return ReminderScheduleResult.PastTime

        EventNotificationHelper.ensureChannel(appContext)

        val triggerAtMillis = triggerTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            event.id.toNotificationRequestCode(),
            createReminderIntent(event.id, event.title, event.details),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val isExact = canScheduleExactAlarms()
        if (isExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }

        storage.save(event.id, triggerAtMillis)
        return ReminderScheduleResult.Scheduled(triggerAt = triggerTime, isExact = isExact)
    }

    override fun cancel(eventId: Long) {
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            eventId.toNotificationRequestCode(),
            createReminderIntent(eventId = eventId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        storage.remove(eventId)
    }

    private fun canScheduleExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

    private fun createReminderIntent(
        eventId: Long,
        title: String? = null,
        details: String? = null,
    ): Intent = Intent(appContext, EventReminderReceiver::class.java).apply {
        action = EventReminderReceiver.ACTION_EVENT_REMINDER
        data = Uri.fromParts("event", eventId.toString(), null)
        putExtra(EventReminderReceiver.EXTRA_EVENT_ID, eventId)
        if (title != null) putExtra(EventReminderReceiver.EXTRA_EVENT_TITLE, title)
        if (details != null) putExtra(EventReminderReceiver.EXTRA_EVENT_DETAILS, details)
    }
}

internal fun resolveReminderTriggerTime(
    eventTime: LocalDateTime,
    now: LocalDateTime,
    useDemoTime: Boolean,
    demoDelaySeconds: Long,
): LocalDateTime? {
    if (!eventTime.isAfter(now)) return null
    return if (useDemoTime) now.plusSeconds(demoDelaySeconds) else eventTime
}
