package com.humairabibi.loomjot

import com.humairabibi.loomjot.data.local.Converters
import com.humairabibi.loomjot.data.local.NoteDao
import com.humairabibi.loomjot.data.local.NoteEntity
import com.humairabibi.loomjot.data.repository.NoteRepositoryImpl
import com.humairabibi.loomjot.domain.model.ChecklistItem
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.domain.model.NoteColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeNoteDao : NoteDao {
    private val notes = mutableListOf<NoteEntity>()
    private val notesFlow = MutableStateFlow<List<NoteEntity>>(emptyList())
    private var nextId = 1L

    private fun updateFlow() {
        notesFlow.value = ArrayList(notes)
    }

    override fun getActiveNotes(): Flow<List<NoteEntity>> {
        return notesFlow.map { list ->
            list.filter { !it.isTrash }
                .sortedWith(
                    compareByDescending<NoteEntity> { it.isPinned }
                        .thenByDescending { it.updatedAt }
                )
        }
    }

    override fun getTrashNotes(): Flow<List<NoteEntity>> {
        return notesFlow.map { list ->
            list.filter { it.isTrash }
                .sortedByDescending { it.deletedAt ?: 0L }
        }
    }

    override suspend fun getNoteById(id: Long): NoteEntity? {
        return notes.find { it.id == id }
    }

    override suspend fun insertNote(note: NoteEntity): Long {
        val id = if (note.id == 0L) nextId++ else note.id
        val entity = note.copy(id = id)
        notes.removeAll { it.id == id }
        notes.add(entity)
        updateFlow()
        return id
    }

    override suspend fun updateNote(note: NoteEntity) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index != -1) {
            notes[index] = note
            updateFlow()
        }
    }

    override suspend fun moveToTrash(id: Long, deletedAt: Long) {
        val index = notes.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = notes[index]
            notes[index] = item.copy(isTrash = true, deletedAt = deletedAt, isPinned = false)
            updateFlow()
        }
    }

    override suspend fun restoreFromTrash(id: Long, updatedAt: Long) {
        val index = notes.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = notes[index]
            notes[index] = item.copy(isTrash = false, deletedAt = null, updatedAt = updatedAt)
            updateFlow()
        }
    }

    override suspend fun deletePermanently(id: Long) {
        notes.removeAll { it.id == id }
        updateFlow()
    }

    override suspend fun emptyTrash() {
        notes.removeAll { it.isTrash }
        updateFlow()
    }

    override fun getActiveCount(): Flow<Int> {
        return notesFlow.map { list -> list.count { !it.isTrash } }
    }

    override fun getTrashCount(): Flow<Int> {
        return notesFlow.map { list -> list.count { it.isTrash } }
    }
}

class NoteRepositoryTest {

    private lateinit var fakeDao: FakeNoteDao
    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeNoteDao()
        repository = NoteRepositoryImpl(fakeDao, Converters())
    }

    @Test
    fun testInsertAndQueryActiveNote() = runBlocking {
        val note = Note(
            title = "Architectural Blueprint",
            content = "100% offline Native Android application",
            color = NoteColor.SOFT_MINT
        )

        val id = repository.insertNote(note)
        assertTrue(id > 0)

        val activeList = repository.getActiveNotes().first()
        assertEquals(1, activeList.size)
        assertEquals("Architectural Blueprint", activeList[0].title)
        assertEquals("100% offline Native Android application", activeList[0].content)
        assertEquals(NoteColor.SOFT_MINT, activeList[0].color)
        assertFalse(activeList[0].isChecklist)
    }

    @Test
    fun testInsertAndQueryChecklistNoteWithItems() = runBlocking {
        val checklist = Note(
            title = "Weekend Shopping",
            isChecklist = true,
            checklistItems = listOf(
                ChecklistItem(id = "1", text = "Avocados", isDone = true),
                ChecklistItem(id = "2", text = "Organic Sourdough", isDone = false)
            ),
            color = NoteColor.WARM_SAND
        )

        val id = repository.insertNote(checklist)
        assertTrue(id > 0)

        val activeList = repository.getActiveNotes().first()
        assertEquals(1, activeList.size)
        assertTrue(activeList[0].isChecklist)
        assertEquals(2, activeList[0].checklistItems.size)
        assertEquals("Avocados", activeList[0].checklistItems[0].text)
        assertTrue(activeList[0].checklistItems[0].isDone)
        assertEquals("Organic Sourdough", activeList[0].checklistItems[1].text)
        assertFalse(activeList[0].checklistItems[1].isDone)
        assertEquals(1, activeList[0].completedChecklistCount)
        assertEquals(2, activeList[0].totalChecklistCount)
    }

    @Test
    fun testUpdateNote() = runBlocking {
        val note = Note(title = "Initial Draft", content = "V1")
        val id = repository.insertNote(note)

        val updated = note.copy(id = id, title = "Final Blueprint", content = "V2", isPinned = true)
        repository.updateNote(updated)

        val fetched = repository.getNoteById(id)
        assertNotNull(fetched)
        assertEquals("Final Blueprint", fetched?.title)
        assertEquals("V2", fetched?.content)
        assertTrue(fetched?.isPinned == true)
    }

    @Test
    fun testSoftDeleteAndRestore() = runBlocking {
        val note = Note(title = "Temporary Jot", content = "Will delete soon")
        val id = repository.insertNote(note)

        // Soft delete
        repository.moveToTrash(id)

        var active = repository.getActiveNotes().first()
        var trash = repository.getTrashNotes().first()
        assertEquals(0, active.size)
        assertEquals(1, trash.size)
        assertEquals("Temporary Jot", trash[0].title)
        assertTrue(trash[0].isTrash)
        assertNotNull(trash[0].deletedAt)

        // Restore
        repository.restoreFromTrash(id)

        active = repository.getActiveNotes().first()
        trash = repository.getTrashNotes().first()
        assertEquals(1, active.size)
        assertEquals(0, trash.size)
        assertFalse(active[0].isTrash)
        assertNull(active[0].deletedAt)
    }

    @Test
    fun testDeletePermanentlyAndEmptyTrash() = runBlocking {
        val id1 = repository.insertNote(Note(title = "Note 1"))
        val id2 = repository.insertNote(Note(title = "Note 2"))

        repository.moveToTrash(id1)
        repository.moveToTrash(id2)

        var trash = repository.getTrashNotes().first()
        assertEquals(2, trash.size)

        repository.deletePermanently(id1)
        trash = repository.getTrashNotes().first()
        assertEquals(1, trash.size)
        assertEquals(id2, trash[0].id)

        repository.emptyTrash()
        trash = repository.getTrashNotes().first()
        assertEquals(0, trash.size)
    }

    @Test
    fun testDuplicateNote() = runBlocking {
        val original = Note(
            title = "Original Sprint Tasks",
            content = "Sprint 42",
            color = NoteColor.SKY_MIST
        )
        val originalId = repository.insertNote(original)
        val fetchedOriginal = repository.getNoteById(originalId)!!

        val duplicateId = repository.duplicateNote(fetchedOriginal)
        assertTrue(duplicateId > 0)
        assertTrue(duplicateId != originalId)

        val duplicated = repository.getNoteById(duplicateId)!!
        assertEquals("Original Sprint Tasks (Copy)", duplicated.title)
        assertEquals("Sprint 42", duplicated.content)
        assertEquals(NoteColor.SKY_MIST, duplicated.color)
    }
}
