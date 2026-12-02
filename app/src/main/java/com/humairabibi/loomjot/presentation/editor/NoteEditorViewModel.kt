package com.humairabibi.loomjot.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.humairabibi.loomjot.data.repository.NoteRepository
import com.humairabibi.loomjot.domain.model.ChecklistItem
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.domain.model.NoteColor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class NoteEditorUiState(
    val noteId: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val isPinned: Boolean = false,
    val color: NoteColor = NoteColor.DEFAULT_WHITE,
    val isDirty: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)

class NoteEditorViewModel(
    private val repository: NoteRepository,
    private val initialNoteId: Long,
    private val startAsChecklist: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NoteEditorUiState(
            noteId = if (initialNoteId > 0) initialNoteId else 0L,
            isChecklist = startAsChecklist
        )
    )
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    private var autoSaveJob: Job? = null

    init {
        if (initialNoteId > 0) {
            viewModelScope.launch {
                val existing = repository.getNoteById(initialNoteId)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            noteId = existing.id,
                            title = existing.title,
                            content = existing.content,
                            isChecklist = existing.isChecklist,
                            checklistItems = existing.checklistItems,
                            isPinned = existing.isPinned,
                            color = existing.color,
                            createdAt = existing.createdAt,
                            isDirty = false
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, isDirty = true) }
        scheduleAutoSave()
    }

    fun onContentChange(newContent: String) {
        _uiState.update { it.copy(content = newContent, isDirty = true) }
        scheduleAutoSave()
    }

    fun toggleChecklistMode() {
        val current = _uiState.value
        val nextMode = !current.isChecklist

        var newItems = current.checklistItems
        var newContent = current.content

        if (nextMode && newItems.isEmpty() && newContent.isNotBlank()) {
            val lines = newContent.split("\n")
            newItems = lines.filter { it.isNotBlank() }.map { line ->
                ChecklistItem(
                    id = UUID.randomUUID().toString(),
                    text = line.trim(),
                    isDone = false
                )
            }
            newContent = ""
        }

        _uiState.update {
            it.copy(
                isChecklist = nextMode,
                checklistItems = newItems,
                content = newContent,
                isDirty = true
            )
        }
        scheduleAutoSave()
    }

    fun addChecklistItem(text: String) {
        if (text.isBlank()) return
        val newItem = ChecklistItem(
            id = UUID.randomUUID().toString(),
            text = text.trim(),
            isDone = false
        )
        _uiState.update {
            it.copy(
                checklistItems = it.checklistItems + newItem,
                isDirty = true
            )
        }
        scheduleAutoSave()
    }

    fun updateChecklistItemText(itemId: String, newText: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.map {
                if (it.id == itemId) it.copy(text = newText) else it
            }
            state.copy(checklistItems = updated, isDirty = true)
        }
        scheduleAutoSave()
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.map {
                if (it.id == itemId) it.copy(isDone = !it.isDone) else it
            }
            state.copy(checklistItems = updated, isDirty = true)
        }
        scheduleAutoSave()
    }

    fun deleteChecklistItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.filter { it.id != itemId }
            state.copy(checklistItems = updated, isDirty = true)
        }
        scheduleAutoSave()
    }

    fun setColor(color: NoteColor) {
        _uiState.update { it.copy(color = color, isDirty = true) }
        saveNow()
    }

    fun togglePin() {
        _uiState.update { it.copy(isPinned = !it.isPinned, isDirty = true) }
        saveNow()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(700)
            saveNow()
        }
    }

    fun saveNow() {
        autoSaveJob?.cancel()
        val state = _uiState.value
        if (state.isDeleted) return

        if (state.title.isBlank() && state.content.isBlank() && state.checklistItems.isEmpty()) {
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val note = Note(
                id = state.noteId,
                title = state.title.trim(),
                content = state.content.trim(),
                isChecklist = state.isChecklist,
                checklistItems = state.checklistItems,
                isPinned = state.isPinned,
                color = state.color,
                createdAt = state.createdAt,
                updatedAt = now
            )

            if (state.noteId == 0L) {
                val newId = repository.insertNote(note)
                _uiState.update { it.copy(noteId = newId, isDirty = false) }
            } else {
                repository.updateNote(note)
                _uiState.update { it.copy(isDirty = false) }
            }
        }
    }

    fun duplicateNote(onDone: () -> Unit) {
        viewModelScope.launch {
            saveNow()
            val state = _uiState.value
            if (state.noteId > 0) {
                val note = Note(
                    id = state.noteId,
                    title = state.title,
                    content = state.content,
                    isChecklist = state.isChecklist,
                    checklistItems = state.checklistItems,
                    isPinned = state.isPinned,
                    color = state.color,
                    createdAt = state.createdAt,
                    updatedAt = System.currentTimeMillis()
                )
                repository.duplicateNote(note)
                onDone()
            }
        }
    }

    fun moveToTrash(onDone: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.noteId > 0) {
                repository.moveToTrash(state.noteId)
            }
            _uiState.update { it.copy(isDeleted = true) }
            onDone()
        }
    }

    class Factory(
        private val repository: NoteRepository,
        private val initialNoteId: Long,
        private val startAsChecklist: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NoteEditorViewModel(repository, initialNoteId, startAsChecklist) as T
        }
    }
}
