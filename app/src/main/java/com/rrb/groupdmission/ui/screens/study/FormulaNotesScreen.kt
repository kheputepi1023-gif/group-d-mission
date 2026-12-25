package com.rrb.groupdmission.ui.screens.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.NoteCategory
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.ConfirmDangerDialog
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.viewmodel.StudyUiState

@Composable
fun FormulaNotesScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onSaveNote: (id: Long, category: NoteCategory, title: String, content: String, bookmarked: Boolean) -> Unit,
    onToggleBookmark: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = state.preferences.languageCode == "bn"
    var selectedCategory by remember { mutableStateOf<NoteCategory?>(null) }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<NoteEntity?>(null) }

    val filtered = state.notes.filter { note ->
        (selectedCategory == null || note.category == selectedCategory) &&
            (!bookmarkedOnly || note.isBookmarked) &&
            (search.isBlank() || note.title.contains(search, true) || note.content.contains(search, true))
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.formulaBankTitle, onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = { Text(strings.tr("Search formulas, Bengali notes, keywords...", "সূত্র, বাংলা নোটস বা কীওয়ার্ড খুঁজুন...")) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null && !bookmarkedOnly,
                        onClick = { selectedCategory = null; bookmarkedOnly = false },
                        label = { Text(strings.tr("All", "সব")) }
                    )
                }
                item {
                    FilterChip(
                        selected = bookmarkedOnly,
                        onClick = { bookmarkedOnly = !bookmarkedOnly },
                        label = { Text(strings.tr("Bookmarked", "বুকমার্ক")) }
                    )
                }
                items(NoteCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(if (isBn) cat.labelBn else cat.labelEn) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Search,
                            title = "No Matching Notes",
                            message = "Try another filter or tap + to add your own formula or Bengali note."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { note ->
                        AppCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    StatusPill(
                                        text = if (isBn) note.category.labelBn else note.category.labelEn,
                                        color = EmeraldPrimary
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onToggleBookmark(note) }) {
                                        Icon(
                                            imageVector = if (note.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (note.isBookmarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingNote = note }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { confirmDelete = note }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        NoteEditorDialog(
            initial = null,
            defaultCategory = selectedCategory ?: NoteCategory.MATH_FORMULAS,
            onDismiss = { showCreateDialog = false },
            onSave = { cat, title, content ->
                onSaveNote(0, cat, title, content, false)
                showCreateDialog = false
            }
        )
    }

    editingNote?.let { note ->
        NoteEditorDialog(
            initial = note,
            defaultCategory = note.category,
            onDismiss = { editingNote = null },
            onSave = { cat, title, content ->
                onSaveNote(note.id, cat, title, content, note.isBookmarked)
                editingNote = null
            }
        )
    }

    confirmDelete?.let { note ->
        ConfirmDangerDialog(
            title = "Delete Note?",
            message = "Remove '${note.title}' permanently?",
            confirmText = "Delete",
            cancelText = "Cancel",
            onConfirm = {
                onDeleteNote(note)
                confirmDelete = null
            },
            onDismiss = { confirmDelete = null }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: NoteEntity?,
    defaultCategory: NoteCategory,
    onDismiss: () -> Unit,
    onSave: (NoteCategory, String, String) -> Unit
) {
    var category by remember { mutableStateOf(initial?.category ?: defaultCategory) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Formula / Short Note" else "Edit Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NoteCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.labelEn) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Content (supports √, π, ², Bengali)") },
                    minLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(category, title, content) },
                enabled = title.isNotBlank() && content.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
