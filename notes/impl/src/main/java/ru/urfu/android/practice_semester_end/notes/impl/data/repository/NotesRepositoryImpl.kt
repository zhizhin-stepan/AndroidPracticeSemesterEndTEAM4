package ru.urfu.android.practice_semester_end.notes.impl.data.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDao
import ru.urfu.android.practice_semester_end.notes.impl.data.mapper.toNote
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.NoteEvent
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository
import java.io.File
import java.io.IOException

class NotesRepositoryImpl(
    private val dao: NotesDao,
    private val context: Context,
) : NotesRepository {
    private val mutationMutex = Mutex()

    override suspend fun clearNotes() = withContext(Dispatchers.IO) {
        mutationMutex.withLock {
            // Finish cleanup even if the screen is closed after deletion starts.
            withContext(NonCancellable) {
                dao.deleteAll()
                // Include orphaned copies left by an interrupted save or previous cleanup.
                val photos = context.filesDir.listFiles { file ->
                    file.isFile && file.name.startsWith("note-photo-")
                } ?: throw IOException("Could not list note photos")
                photos.forEach { photo ->
                    if (!photo.delete() && photo.exists()) {
                        throw IOException("Could not delete note photo")
                    }
                }
            }
        }
    }

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { notes -> notes.map { it.toNote() } }

    override suspend fun addNote(text: String, photoUri: String?, event: NoteEvent?) = withContext(Dispatchers.IO) {
        mutationMutex.withLock {
            var photo: File? = null
            var saved = false
            try {
                if (photoUri != null) {
                    val file = File.createTempFile("note-photo-", null, context.filesDir)
                    photo = file
                    val input = context.contentResolver.openInputStream(Uri.parse(photoUri))
                        ?: throw IOException("Could not open selected photo")
                    input.use { source -> file.outputStream().use { source.copyTo(it) } }
                }
                ensureActive()
                // Сохраняем строку и отмечаем файл сохранённым до обработки отмены.
                withContext(NonCancellable) {
                    dao.insert(NoteEntity(text = text, photoPath = photo?.absolutePath, event = event))
                    saved = true
                }
            } finally {
                if (!saved) photo?.delete()
            }
        }
    }
}
