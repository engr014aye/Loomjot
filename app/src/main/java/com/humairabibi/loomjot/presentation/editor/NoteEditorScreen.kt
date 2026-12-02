package com.humairabibi.loomjot.presentation.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humairabibi.loomjot.domain.model.Note
import com.humairabibi.loomjot.presentation.components.ColorPickerBar
import com.humairabibi.loomjot.presentation.notes.shareNoteText
import com.humairabibi.loomjot.presentation.theme.AccentIndigo
import com.humairabibi.loomjot.presentation.theme.BorderHairline
import com.humairabibi.loomjot.presentation.theme.ErrorRed
import com.humairabibi.loomjot.presentation.theme.SurfaceCard
import com.humairabibi.loomjot.presentation.theme.TextPrimary
import com.humairabibi.loomjot.presentation.theme.TextSecondary
import com.humairabibi.loomjot.presentation.theme.TextTertiary
import com.humairabibi.loomjot.presentation.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteEditorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var newChecklistText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    val colorSheetState = rememberModalBottomSheetState()

    BackHandler {
        viewModel.saveNow()
        onNavigateBack()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = uiState.color.color,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.saveNow()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    // Mode Toggle (Notes vs Checklist)
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleChecklistMode()
                    }) {
                        Icon(
                            imageVector = if (uiState.isChecklist) Icons.Outlined.Description else Icons.Outlined.Checklist,
                            contentDescription = if (uiState.isChecklist) "Switch to text" else "Switch to checklist",
                            tint = TextPrimary
                        )
                    }

                    // Pin Toggle
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.togglePin()
                    }) {
                        Icon(
                            imageVector = if (uiState.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (uiState.isPinned) "Unpin" else "Pin",
                            tint = if (uiState.isPinned) AccentIndigo else TextSecondary
                        )
                    }

                    // Color Picker Trigger
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showColorSheet = true
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "Palette",
                            tint = TextSecondary
                        )
                    }

                    // More Menu (Share, Duplicate, Move to Trash)
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More",
                                tint = TextSecondary
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Share as Plain Text") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    viewModel.saveNow()
                                    val currentNote = Note(
                                        id = uiState.noteId,
                                        title = uiState.title,
                                        content = uiState.content,
                                        isChecklist = uiState.isChecklist,
                                        checklistItems = uiState.checklistItems
                                    )
                                    shareNoteText(context, currentNote)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate Note") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    viewModel.duplicateNote {
                                        onNavigateBack()
                                    }
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Move to Trash", color = ErrorRed) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    viewModel.moveToTrash {
                                        onNavigateBack()
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = uiState.color.color
                )
            )
        },
        bottomBar = {
            // Status bar at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(uiState.color.color)
                    .border(1.dp, BorderHairline.copy(alpha = 0.5f))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.isDirty) "Saving..." else "All changes saved",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (uiState.isDirty) WarningAmber else TextTertiary
                    )

                    if (uiState.isChecklist) {
                        val done = uiState.checklistItems.count { it.isDone }
                        val total = uiState.checklistItems.size
                        Text(
                            text = "$done of $total completed",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Note Title Input
            item {
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = uiState.title,
                    onValueChange = { viewModel.onTitleChange(it) },
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.4).sp
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    cursorBrush = SolidColor(AccentIndigo),
                    decorationBox = { innerTextField ->
                        if (uiState.title.isEmpty()) {
                            Text(
                                text = "Title",
                                style = TextStyle(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextTertiary,
                                    letterSpacing = (-0.4).sp
                                )
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Standard Note Body
            if (!uiState.isChecklist) {
                item {
                    BasicTextField(
                        value = uiState.content,
                        onValueChange = { viewModel.onContentChange(it) },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            color = TextPrimary,
                            lineHeight = 24.sp
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        cursorBrush = SolidColor(AccentIndigo),
                        decorationBox = { innerTextField ->
                            if (uiState.content.isEmpty()) {
                                Text(
                                    text = "Start writing your note...",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        color = TextTertiary,
                                        lineHeight = 24.sp
                                    )
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                    )
                }
            } else {
                // Interactive Checklist Items
                itemsIndexed(items = uiState.checklistItems, key = { _, item -> item.id }) { _, item ->
                    val checkScale by animateFloatAsState(
                        targetValue = if (item.isDone) 1f else 0.95f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "itemCheckScale"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .scale(checkScale)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (item.isDone) AccentIndigo else SurfaceCard)
                                .border(
                                    width = 1.8.dp,
                                    color = if (item.isDone) AccentIndigo else TextTertiary,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleChecklistItem(item.id)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SurfaceCard,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        BasicTextField(
                            value = item.text,
                            onValueChange = { viewModel.updateChecklistItemText(item.id, it) },
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = if (item.isDone) TextTertiary else TextPrimary,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            cursorBrush = SolidColor(AccentIndigo),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.deleteChecklistItem(item.id)
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Delete item",
                                tint = TextTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Add Checklist Item Row
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = AccentIndigo,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        BasicTextField(
                            value = newChecklistText,
                            onValueChange = { newChecklistText = it },
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = TextPrimary
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newChecklistText.isNotBlank()) {
                                        viewModel.addChecklistItem(newChecklistText)
                                        newChecklistText = ""
                                    }
                                }
                            ),
                            cursorBrush = SolidColor(AccentIndigo),
                            decorationBox = { innerTextField ->
                                if (newChecklistText.isEmpty()) {
                                    Text(
                                        text = "Add an item...",
                                        style = TextStyle(
                                            fontSize = 15.sp,
                                            color = TextTertiary
                                        )
                                    )
                                }
                                innerTextField()
                            },
                            modifier = Modifier.weight(1f)
                        )

                        if (newChecklistText.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    viewModel.addChecklistItem(newChecklistText)
                                    newChecklistText = ""
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Confirm",
                                    tint = AccentIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    // Color Picker Sheet
    if (showColorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showColorSheet = false },
            sheetState = colorSheetState,
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Pastel Color Code",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                ColorPickerBar(
                    selectedColor = uiState.color,
                    onColorSelected = {
                        viewModel.setColor(it)
                        showColorSheet = false
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
