package ru.urfu.android.practice_semester_end.events.impl.data.notification

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class EventReminderStorage(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    fun observeScheduledEventIds(): Flow<Set<Long>> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(readActiveIds())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(readActiveIds())
        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    fun save(eventId: Long, triggerAtMillis: Long) {
        prefs.edit { putLong(eventId.toString(), triggerAtMillis) }
    }

    fun remove(eventId: Long) {
        prefs.edit { remove(eventId.toString()) }
    }

    private fun readActiveIds(nowMillis: Long = System.currentTimeMillis()): Set<Long> {
        val activeIds = mutableSetOf<Long>()
        val expiredKeys = mutableListOf<String>()

        for ((key, value) in prefs.all) {
            val id = key.toLongOrNull()
            val triggerAt = value as? Long
            if (id != null && triggerAt != null && triggerAt > nowMillis) {
                activeIds += id
            } else {
                expiredKeys += key
            }
        }

        if (expiredKeys.isNotEmpty()) {
            prefs.edit {
                expiredKeys.forEach(::remove)
            }
        }

        return activeIds
    }

    private companion object {
        const val PREFS_NAME = "event_reminders"
    }
}
