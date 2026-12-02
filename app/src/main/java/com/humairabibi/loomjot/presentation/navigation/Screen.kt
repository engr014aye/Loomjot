package com.humairabibi.loomjot.presentation.navigation

sealed class Screen(val route: String) {
    data object Notes : Screen("notes")
    data object Checklists : Screen("checklists")
    data object Trash : Screen("trash")
    data object Settings : Screen("settings")
    data object Editor : Screen("editor?noteId={noteId}&asChecklist={asChecklist}") {
        fun createRoute(noteId: Long? = null, asChecklist: Boolean = false): String {
            val idPart = noteId ?: -1L
            return "editor?noteId=$idPart&asChecklist=$asChecklist"
        }
    }
}
