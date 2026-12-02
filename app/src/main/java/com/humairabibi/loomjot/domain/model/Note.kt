package com.humairabibi.loomjot.domain.model

data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val isPinned: Boolean = false,
    val color: NoteColor = NoteColor.DEFAULT_WHITE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isTrash: Boolean = false,
    val deletedAt: Long? = null
) {
    val completedChecklistCount: Int
        get() = checklistItems.count { it.isDone }

    val totalChecklistCount: Int
        get() = checklistItems.size

    val checklistProgress: Float
        get() = if (totalChecklistCount == 0) 0f else completedChecklistCount.toFloat() / totalChecklistCount.toFloat()

    fun toPlainText(): String {
        val sb = StringBuilder()
        if (title.isNotBlank()) {
            sb.appendLine(title)
            sb.appendLine("--------------------")
        }
        if (isChecklist) {
            for (item in checklistItems) {
                val mark = if (item.isDone) "[x]" else "[ ]"
                sb.appendLine("$mark ${item.text}")
            }
        } else {
            sb.append(content)
        }
        return sb.toString().trim()
    }
}
