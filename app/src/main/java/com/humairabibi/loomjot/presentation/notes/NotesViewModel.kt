package com.humairabibi.loomjot.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.humairabibi.loomjot.data.preferences.UserPreferencesRepository
import com.humairabibi.loomjot.data.repository.NoteRepository
import com.humairabibi.loomjot.domain.model.FilterType
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.domain.model.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val checklistsOnly: List<Note> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: FilterType = FilterType.ALL,
    val selectedSort: SortOption = SortOption.DATE_MODIFIED_NEWEST,
    val isGridView: Boolean = true,
    val isLoading: Boolean = false
)

class NotesViewModel(
    private val repository: NoteRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(FilterType.ALL)
    private val _selectedSort = MutableStateFlow<SortOption?>(null)

    private data class FilterParams(
        val isGrid: Boolean,
        val defaultSort: SortOption,
        val query: String,
        val filter: FilterType,
        val customSort: SortOption?
    )

    private val filterParams = combine(
        preferencesRepository.isGridView,
        preferencesRepository.defaultSortOption,
        _searchQuery,
        _selectedFilter,
        _selectedSort
    ) { isGrid, defaultSort, query, filter, customSort ->
        FilterParams(isGrid, defaultSort, query, filter, customSort)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        repository.getActiveNotes(),
        filterParams
    ) { activeNotes, params ->
        val effectiveSort = params.customSort ?: params.defaultSort

        val filtered = filterAndSortNotes(activeNotes, params.query, params.filter, effectiveSort)
        val checklists = filterAndSortNotes(
            activeNotes.filter { it.isChecklist },
            params.query,
            FilterType.CHECKLISTS,
            effectiveSort
        )

        NotesUiState(
            notes = filtered,
            checklistsOnly = checklists,
            searchQuery = params.query,
            selectedFilter = params.filter,
            selectedSort = effectiveSort,
            isGridView = params.isGrid,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesUiState(isLoading = true)
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: FilterType) {
        _selectedFilter.value = filter
    }

    fun setSortOption(sort: SortOption) {
        _selectedSort.value = sort
    }

    fun toggleViewMode() {
        viewModelScope.launch {
            preferencesRepository.toggleViewMode()
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.updateNote(
                note.copy(
                    isPinned = !note.isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun duplicateNote(note: Note) {
        viewModelScope.launch {
            repository.duplicateNote(note)
        }
    }

    fun toggleChecklistItem(note: Note, itemId: String) {
        viewModelScope.launch {
            val updatedItems = note.checklistItems.map { item ->
                if (item.id == itemId) item.copy(isDone = !item.isDone) else item
            }
            repository.updateNote(
                note.copy(
                    checklistItems = updatedItems,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun moveToTrash(note: Note, onUndoReady: (() -> Unit) -> Unit) {
        viewModelScope.launch {
            repository.moveToTrash(note.id)
            onUndoReady {
                viewModelScope.launch {
                    repository.restoreFromTrash(note.id)
                }
            }
        }
    }

    private fun filterAndSortNotes(
        allNotes: List<Note>,
        query: String,
        filter: FilterType,
        sort: SortOption
    ): List<Note> {
        var list = allNotes

        // 1. Filter Chip
        list = when (filter) {
            FilterType.ALL -> list
            FilterType.PINNED -> list.filter { it.isPinned }
            FilterType.NOTES -> list.filter { !it.isChecklist }
            FilterType.CHECKLISTS -> list.filter { it.isChecklist }
        }

        // 2. Search Query (Title, Content, Checklist items)
        if (query.isNotBlank()) {
            val qLower = query.trim().lowercase()
            list = list.filter { note ->
                val titleMatch = note.title.lowercase().contains(qLower)
                val contentMatch = note.content.lowercase().contains(qLower)
                val checklistMatch = note.isChecklist && note.checklistItems.any {
                    it.text.lowercase().contains(qLower)
                }
                titleMatch || contentMatch || checklistMatch
            }
        }

        // 3. Sorting
        val sorted = list.sortedWith { a, b ->
            // Unless sorting by color, pinned notes always stay at top
            if (sort != SortOption.COLOR) {
                if (a.isPinned && !b.isPinned) return@sortedWith -1
                if (!a.isPinned && b.isPinned) return@sortedWith 1
            }

            when (sort) {
                SortOption.DATE_MODIFIED_NEWEST -> b.updatedAt.compareTo(a.updatedAt)
                SortOption.DATE_MODIFIED_OLDEST -> a.updatedAt.compareTo(b.updatedAt)
                SortOption.TITLE_AZ -> a.title.lowercase().compareTo(b.title.lowercase())
                SortOption.TITLE_ZA -> b.title.lowercase().compareTo(a.title.lowercase())
                SortOption.COLOR -> {
                    val colorComp = a.color.ordinal.compareTo(b.color.ordinal)
                    if (colorComp != 0) colorComp else b.updatedAt.compareTo(a.updatedAt)
                }
            }
        }

        return sorted
    }

    class Factory(
        private val repository: NoteRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(repository, preferencesRepository) as T
        }
    }
}
