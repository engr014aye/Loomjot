package com.humairabibi.loomjot.data.repository

import com.humairabibi.loomjot.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getActiveNotes(): Flow<List<Note>>
    fun getTrashNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun insertNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun moveToTrash(id: Long)
    suspend fun restoreFromTrash(id: Long)
    suspend fun deletePermanently(id: Long)
    suspend fun emptyTrash()
    suspend fun duplicateNote(note: Note): Long
    fun getActiveCount(): Flow<Int>
    fun getTrashCount(): Flow<Int>
}
