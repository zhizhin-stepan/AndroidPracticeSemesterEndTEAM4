package ru.urfu.android.practice_semester_end

import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDatabase
import ru.urfu.android.practice_semester_end.notes.impl.data.repository.NotesRepositoryImpl
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent
import ru.urfu.android.practice_semester_end.settings.impl.data.SettingsRepositoryImpl
import java.io.File

@RunWith(AndroidJUnit4::class)
class SettingsStorageTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun themeIsReadByNewRepositoryInstance() = runBlocking {
        val repository = SettingsRepositoryImpl(context)
        val original = repository.darkTheme.first()
        try {
            repository.setDarkTheme(!original)
            assertEquals(!original, SettingsRepositoryImpl(context).darkTheme.first())
        } finally {
            repository.setDarkTheme(original)
        }
    }

    @Test fun clearRemovesLinkedNotesAndPhotosButKeepsOtherFiles() = runBlocking {
        val directory = File(context.cacheDir, "cleanup-test-" + System.nanoTime()).apply { mkdirs() }
        val isolatedContext = object : ContextWrapper(context) {
            override fun getFilesDir(): File = directory
        }
        val database = Room.inMemoryDatabaseBuilder(context, NotesDatabase::class.java).build()
        try {
            val photo = File(directory, "note-photo-test.tmp").apply { writeText("photo") }
            val orphan = File(directory, "note-photo-orphan.tmp").apply { writeText("orphan") }
            val other = File(directory, "unrelated.txt").apply { writeText("keep") }
            database.notesDao().insert(NoteEntity(text = "Linked", photoPath = photo.path, event = NoteEvent(1, "Event")))
            database.notesDao().insert(NoteEntity(text = "Plain"))
            val repository = NotesRepositoryImpl(database.notesDao(), isolatedContext)
            repository.clearNotes()
            assertTrue(repository.getNotes().first().isEmpty())
            assertFalse(photo.exists())
            assertFalse(orphan.exists())
            assertTrue(other.exists())
            repository.clearNotes()
            assertTrue(repository.getNotes().first().isEmpty())
        } finally {
            database.close()
            directory.listFiles()?.forEach { it.delete() }
            directory.delete()
        }
    }
}
