package com.humairabibi.loomjot.domain.model

import androidx.compose.ui.graphics.Color

enum class NoteColor(
    val label: String,
    val color: Color,
    val borderColor: Color
) {
    DEFAULT_WHITE("Default White", Color(0xFFFFFFFF), Color(0xFFE5E7EB)),
    SOFT_MINT("Soft Mint", Color(0xFFE8F5E9), Color(0xFFC8E6C9)),
    WARM_SAND("Warm Sand", Color(0xFFFFF8E1), Color(0xFFFFE082)),
    SKY_MIST("Sky Mist", Color(0xFFE3F2FD), Color(0xFFBBDEFB)),
    LAVENDER_HAZE("Lavender Haze", Color(0xFFF3E5F5), Color(0xFFE1BEE7)),
    PEACH_TINT("Peach Tint", Color(0xFFFFE0B2), Color(0xFFFFCC80));

    companion object {
        fun fromOrdinal(ordinal: Int): NoteColor {
            return entries.getOrNull(ordinal) ?: DEFAULT_WHITE
        }
    }
}
