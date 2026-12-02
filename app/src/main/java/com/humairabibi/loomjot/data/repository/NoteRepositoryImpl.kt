package com.humairabibi.loomjot.data.repository

import com.humairabibi.loomjot.data.local.Converters
import com.humairabibi.loomjot.data.local.NoteDao
import com.humairabibi.loomjot.data.local.NoteEntity
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.domain.model.NoteColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val converters: Converters = Converters()
) : NoteRepository {

    override fun getActiveNotes(): Flow<List<Note>> {
        return noteDao.getActiveNotes().map { list ->
            list.map { it.toDomain(converters) }
        }
    }

    override fun getTrashNotes(): Flow<List<Note>> {
        return noteDao.getTrashNotes().map { list ->
            list.map { it.toDomain(converters) }
        }
    }

    override suspend fun getNoteById(id: Long): Note? {
        return noteDao.getNoteById(id)?.toDomain(converters)
    }

    override suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note.toEntity(converters))
    }

    override suspend fun updateNote(note: Note) {
        noteDao.updateNote(note.toEntity(converters))
    }

    override suspend fun moveToTrash(id: Long) {
        noteDao.moveToTrash(id, System.currentTimeMillis())
    }

    override suspend fun restoreFromTrash(id: Long) {
        noteDao.restoreFromTrash(id, System.currentTimeMillis())
    }

    override suspend fun deletePermanently(id: Long) {
        noteDao.deletePermanently(id)
    }

    override suspend fun emptyTrash() {
        noteDao.emptyTrash()
    }

    override suspend fun duplicateNote(note: Note): Long {
        val now = System.currentTimeMillis()
        val copyTitle = if (note.title.isBlank()) "Untitled Copy" else "${note.title} (Copy)"
        val duplicated = note.copy(
            id = 0L,
            title = copyTitle,
            createdAt = now,
            updatedAt = now,
            isTrash = false,
            deletedAt = null
        )
        return insertNote(duplicated)
    }

    override fun getActiveCount(): Flow<Int> = noteDao.getActiveCount()

    override fun getTrashCount(): Flow<Int> = noteDao.getTrashCount()
}

fun NoteEntity.toDomain(converters: Converters): Note {
    return Note(
        id = id,
        title = title,
        content = content,
        isChecklist = isChecklist,
        checklistItems = converters.toChecklistItems(checklistData),
        isPinned = isPinned,
        color = NoteColor.fromOrdinal(colorOrdinal),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isTrash = isTrash,
        deletedAt = deletedAt
    )
}

fun Note.toEntity(converters: Converters): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        isChecklist = isChecklist,
        checklistData = converters.fromChecklistItems(checklistItems),
        isPinned = isPinned,
        colorOrdinal = color.ordinal,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isTrash = isTrash,
        deletedAt = deletedAt
    )
}
