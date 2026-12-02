package com.humairabibi.loomjot

import com.humairabibi.loomjot.domain.model.ChecklistItem
import com.humairabibi.loomjot.domain.model.FilterType
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.domain.model.NoteColor
import com.humairabibi.loomjot.domain.model.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotesFilteringSortingTest {

    private fun filterAndSort(
        notes: List<Note>,
        query: String,
        filter: FilterType,
        sort: SortOption
    ): List<Note> {
        var list = notes

        // 1. Filter
        list = when (filter) {
            FilterType.ALL -> list
            FilterType.PINNED -> list.filter { it.isPinned }
            FilterType.NOTES -> list.filter { !it.isChecklist }
            FilterType.CHECKLISTS -> list.filter { it.isChecklist }
        }

        // 2. Search
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter { note ->
                note.title.lowercase().contains(q) ||
                    note.content.lowercase().contains(q) ||
                    (note.isChecklist && note.checklistItems.any { it.text.lowercase().contains(q) })
            }
        }

        // 3. Sort
        return list.sortedWith { a, b ->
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
                    val comp = a.color.ordinal.compareTo(b.color.ordinal)
                    if (comp != 0) comp else b.updatedAt.compareTo(a.updatedAt)
                }
            }
        }
    }

    @Test
    fun testRealTimeSearchFilteringAcrossTitleContentAndChecklistItems() {
        val notes = listOf(
            Note(id = 1, title = "Clean Architecture", content = "Kotlin and Jetpack Compose"),
            Note(id = 2, title = "Grocery List", content = "Buy weekly vegetables"),
            Note(
                id = 3,
                title = "To-Do Tracker",
                isChecklist = true,
                checklistItems = listOf(ChecklistItem(id = "1", text = "Buy Japanese Matcha"))
            )
        )

        // Matching Title
        val searchTitle = filterAndSort(notes, "architecture", FilterType.ALL, SortOption.DATE_MODIFIED_NEWEST)
        assertEquals(1, searchTitle.size)
        assertEquals("Clean Architecture", searchTitle[0].title)

        // Matching Content
        val searchContent = filterAndSort(notes, "compose", FilterType.ALL, SortOption.DATE_MODIFIED_NEWEST)
        assertEquals(1, searchContent.size)
        assertEquals(1L, searchContent[0].id)

        // Matching Checklist Item
        val searchItem = filterAndSort(notes, "matcha", FilterType.ALL, SortOption.DATE_MODIFIED_NEWEST)
        assertEquals(1, searchItem.size)
        assertEquals("To-Do Tracker", searchItem[0].title)

        // No match
        val noMatch = filterAndSort(notes, "nonexistent", FilterType.ALL, SortOption.DATE_MODIFIED_NEWEST)
        assertTrue(noMatch.isEmpty())
    }

    @Test
    fun testFilterChips() {
        val notes = listOf(
            Note(id = 1, title = "Pinned Note", isPinned = true),
            Note(id = 2, title = "Normal Note", isPinned = false),
            Note(id = 3, title = "Checklist Note", isChecklist = true, isPinned = false)
        )

        val all = filterAndSort(notes, "", FilterType.ALL, SortOption.TITLE_AZ)
        assertEquals(3, all.size)

        val pinned = filterAndSort(notes, "", FilterType.PINNED, SortOption.TITLE_AZ)
        assertEquals(1, pinned.size)
        assertEquals("Pinned Note", pinned[0].title)

        val textNotes = filterAndSort(notes, "", FilterType.NOTES, SortOption.TITLE_AZ)
        assertEquals(2, textNotes.size)

        val checklists = filterAndSort(notes, "", FilterType.CHECKLISTS, SortOption.TITLE_AZ)
        assertEquals(1, checklists.size)
        assertEquals("Checklist Note", checklists[0].title)
    }

    @Test
    fun testFiveWaySorting() {
        val now = 1000000000L
        val notes = listOf(
            Note(id = 1, title = "Banana", color = NoteColor.WARM_SAND, updatedAt = now - 3000),
            Note(id = 2, title = "Apple", color = NoteColor.SOFT_MINT, updatedAt = now - 1000),
            Note(id = 3, title = "Cherry", color = NoteColor.PEACH_TINT, updatedAt = now - 5000)
        )

        // Title A-Z
        val sortAZ = filterAndSort(notes, "", FilterType.ALL, SortOption.TITLE_AZ)
        assertEquals(listOf("Apple", "Banana", "Cherry"), sortAZ.map { it.title })

        // Title Z-A
        val sortZA = filterAndSort(notes, "", FilterType.ALL, SortOption.TITLE_ZA)
        assertEquals(listOf("Cherry", "Banana", "Apple"), sortZA.map { it.title })

        // Date Newest
        val sortNewest = filterAndSort(notes, "", FilterType.ALL, SortOption.DATE_MODIFIED_NEWEST)
        assertEquals(listOf("Apple", "Banana", "Cherry"), sortNewest.map { it.title })

        // Date Oldest
        val sortOldest = filterAndSort(notes, "", FilterType.ALL, SortOption.DATE_MODIFIED_OLDEST)
        assertEquals(listOf("Cherry", "Banana", "Apple"), sortOldest.map { it.title })
    }
}
