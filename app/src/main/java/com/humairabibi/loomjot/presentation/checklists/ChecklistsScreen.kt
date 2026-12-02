package com.humairabibi.loomjot.presentation.checklists

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humairabibi.loomjot.presentation.components.EmptyState
import com.humairabibi.loomjot.presentation.components.NoteCard
import com.humairabibi.loomjot.presentation.notes.NotesViewModel
import com.humairabibi.loomjot.presentation.notes.shareNoteText
import com.humairabibi.loomjot.presentation.theme.AccentIndigo
import com.humairabibi.loomjot.presentation.theme.AccentIndigoLight
import com.humairabibi.loomjot.presentation.theme.BorderHairline
import com.humairabibi.loomjot.presentation.theme.CanvasBackground
import com.humairabibi.loomjot.presentation.theme.SurfaceCard
import com.humairabibi.loomjot.presentation.theme.TextPrimary
import com.humairabibi.loomjot.presentation.theme.TextSecondary
import com.humairabibi.loomjot.presentation.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun ChecklistsScreen(
    viewModel: NotesViewModel,
    onNoteClick: (Long) -> Unit,
    onCreateChecklistClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val checklists = uiState.checklistsOnly

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentIndigo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Checklist,
                        contentDescription = null,
                        tint = SurfaceCard,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Checklists",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentIndigoLight)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${checklists.size} lists",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentIndigo
                )
            }
        }

        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            placeholder = {
                Text(
                    text = "Search checklists & items...",
                    color = TextTertiary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                AnimatedVisibility(visible = uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                focusedBorderColor = AccentIndigo,
                unfocusedBorderColor = BorderHairline
            )
        )

        // List
        if (checklists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.searchQuery.isNotBlank()) {
                    EmptyState(
                        icon = Icons.Outlined.SearchOff,
                        title = "No Matching Checklists",
                        message = "No checklists or items match \"${uiState.searchQuery}\"."
                    )
                } else {
                    EmptyState(
                        icon = Icons.Outlined.Checklist,
                        title = "No Active Checklists",
                        message = "Organize groceries, daily routines, or sprint tasks with smart checklists.",
                        actionLabel = "New Checklist",
                        onActionClick = onCreateChecklistClick
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items = checklists, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        searchQuery = uiState.searchQuery,
                        onClick = { onNoteClick(note.id) },
                        onTogglePin = { viewModel.togglePin(note) },
                        onDuplicate = { viewModel.duplicateNote(note) },
                        onShare = { shareNoteText(context, note) },
                        onDelete = {
                            viewModel.moveToTrash(note) { undoAction ->
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Moved checklist to Trash",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        undoAction()
                                    }
                                }
                            }
                        },
                        onToggleChecklistItem = { itemId ->
                            viewModel.toggleChecklistItem(note, itemId)
                        }
                    )
                }
            }
        }
    }
}
