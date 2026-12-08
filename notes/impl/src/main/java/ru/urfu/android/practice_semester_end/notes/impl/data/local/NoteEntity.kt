package ru.urfu.android.practice_semester_end.notes.impl.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val photoPath: String? = null,
    @Embedded(prefix = "event_") val event: NoteEvent? = null,
)
