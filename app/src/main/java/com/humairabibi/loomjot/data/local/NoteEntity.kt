package com.humairabibi.loomjot.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notes",
    indices = [
        Index("isTrash"),
        Index("isPinned"),
        Index("updatedAt")
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val isChecklist: Boolean,
    val checklistData: String,
    val isPinned: Boolean,
    val colorOrdinal: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val isTrash: Boolean,
    val deletedAt: Long?
)
