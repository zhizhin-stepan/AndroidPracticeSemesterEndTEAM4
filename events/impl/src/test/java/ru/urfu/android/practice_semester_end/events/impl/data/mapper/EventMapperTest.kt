package ru.urfu.android.practice_semester_end.events.impl.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import java.time.LocalDateTime

class EventMapperTest {

    @Test
    fun `maps iso local date time`() {
        val dto = EventDto(
            id = 2L,
            title = "Митап",
            details = "Kotlin",
            time = "2026-12-09T19:00:00",
        )

        val event = dto.toEvent()

        assertEquals(2L, event.id)
        assertEquals("Митап", event.title)
        assertEquals("Kotlin", event.details)
        assertEquals(LocalDateTime.of(2026, 12, 9, 19, 0, 0), event.time)
    }

    @Test
    fun `maps offset date time`() {
        val dto = EventDto(
            id = 3L,
            title = "Хакатон",
            details = "48 часов",
            time = "2026-12-12T10:00:00Z",
        )

        val event = dto.toEvent()

        assertNotNull(event.time)
    }

    @Test
    fun `returns null time for blank or invalid value`() {
        val nullTimeDto = EventDto(id = 1L, title = "A", details = "B", time = null)
        val blankTimeDto = EventDto(id = 2L, title = "A", details = "B", time = "  ")
        val invalidTimeDto = EventDto(id = 3L, title = "A", details = "B", time = "invalid")

        assertNull(nullTimeDto.toEvent().time)
        assertNull(blankTimeDto.toEvent().time)
        assertNull(invalidTimeDto.toEvent().time)
    }
}
