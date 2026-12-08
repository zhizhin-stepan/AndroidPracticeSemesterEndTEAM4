package ru.urfu.android.practice_semester_end.notes.api

fun interface ClearNotes {
    suspend operator fun invoke()
}
