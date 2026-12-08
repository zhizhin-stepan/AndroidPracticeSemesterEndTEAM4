package ru.urfu.android.practice_semester_end.events.impl.data.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatEventTime
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.formatReminderTime
import java.time.LocalDate
import java.time.LocalDateTime

class EventReminderTimeTest {

    @Test
    fun `returns null when event time is in the past or equal to now`() {
        val now = LocalDateTime.of(2026, 12, 8, 10, 30, 0)

        assertNull(resolveReminderTriggerTime(now.minusMinutes(1), now, useDemoTime = false, demoDelaySeconds = 10L))
        assertNull(resolveReminderTriggerTime(now, now, useDemoTime = false, demoDelaySeconds = 10L))
        assertNull(resolveReminderTriggerTime(now.minusSeconds(5), now, useDemoTime = true, demoDelaySeconds = 10L))
    }

    @Test
    fun `returns exact event time when demo mode is disabled`() {
        val now = LocalDateTime.of(2026, 12, 8, 10, 30, 0)
        val eventTime = LocalDateTime.of(2026, 12, 9, 19, 0, 0)

        val result = resolveReminderTriggerTime(eventTime, now, useDemoTime = false, demoDelaySeconds = 10L)

        assertEquals(eventTime, result)
    }

    @Test
    fun `returns shifted time when demo mode is enabled`() {
        val now = LocalDateTime.of(2026, 12, 8, 10, 30, 0)
        val eventTime = LocalDateTime.of(2026, 12, 9, 19, 0, 0)

        val result = resolveReminderTriggerTime(eventTime, now, useDemoTime = true, demoDelaySeconds = 10L)

        assertEquals(now.plusSeconds(10L), result)
    }

    @Test
    fun `formats event and reminder timestamps`() {
        val today = LocalDate.of(2026, 12, 8)
        val sameDayTrigger = LocalDateTime.of(2026, 12, 8, 10, 30, 15)
        val futureTrigger = LocalDateTime.of(2026, 12, 9, 19, 0, 0)

        assertEquals("09.12.2026, 19:00", formatEventTime(futureTrigger))
        assertEquals("10:30:15", formatReminderTime(sameDayTrigger, today))
        assertEquals("09.12.2026, 19:00", formatReminderTime(futureTrigger, today))
    }
}
