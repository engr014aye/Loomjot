package com.humairabibi.loomjot.data.local

import androidx.room.TypeConverter
import com.humairabibi.loomjot.domain.model.ChecklistItem

class Converters {
    @TypeConverter
    fun fromChecklistItems(items: List<ChecklistItem>?): String {
        if (items.isNullOrEmpty()) return ""
        return items.joinToString("|||") { item ->
            val escapedId = item.id.replace("|", "%7C").replace("\n", "%0A")
            val escapedText = item.text.replace("|", "%7C").replace("\n", "%0A")
            "$escapedId:::$escapedText:::${item.isDone}"
        }
    }

    @TypeConverter
    fun toChecklistItems(data: String?): List<ChecklistItem> {
        if (data.isNullOrBlank()) return emptyList()
        return data.split("|||").mapNotNull { entry ->
            val parts = entry.split(":::")
            if (parts.size >= 3) {
                val id = parts[0].replace("%7C", "|").replace("%0A", "\n")
                val text = parts[1].replace("%7C", "|").replace("%0A", "\n")
                val isDone = parts[2].toBooleanStrictOrNull() ?: false
                ChecklistItem(id = id, text = text, isDone = isDone)
            } else null
        }
    }
}
