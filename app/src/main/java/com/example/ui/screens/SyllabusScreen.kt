package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.JourneyNode
import com.example.data.NepSyllabusData
import com.example.data.NodeKind
import com.example.data.NodeProgress
import com.example.data.StudyNote
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.OutlineMint
import com.example.ui.theme.SageInk
import com.example.ui.theme.SoftHoneySurface
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.SoftPeachSurface

@Composable
fun SyllabusScreen(
    selectedSemester: Int,
    progressList: List<NodeProgress>,
    notes: List<StudyNote>,
    onSelectSemester: (Int) -> Unit,
    onOpenNode: (JourneyNode) -> Unit,
    onAddNote: (title: String, body: String, subjectCode: String, emoji: String) -> Unit,
    onToggleNote: (StudyNote) -> Unit,
    onDeleteNote: (StudyNote) -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = NEP Syllabus, 1 = Study Notes
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val progressMap = progressList.associateBy { it.nodeId }
    val realm = NepSyllabusData.realmFor(selectedSemester)
    val filteredSubjects = realm.subjects.filter { subj ->
        query.isBlank() ||
            subj.title.contains(query, ignoreCase = true) ||
            subj.code.contains(query, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Text("📚 NEP 2020 Syllabus", style = MaterialTheme.typography.headlineLarge, color = ForestInk)
                Text(
                    text = "Track PCI-aligned credits, labs & personal viva notes",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageInk
                )
            }

            Spacer(Modifier.height(12.dp))

            // Mode toggle pills
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftMintSurface,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    TabPill("📖 Curriculum", modeTab == 0, Modifier.weight(1f)) { modeTab = 0 }
                    TabPill("📝 My Notes (${notes.size})", modeTab == 1, Modifier.weight(1f)) { modeTab = 1 }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (modeTab == 0) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search subject or code (e.g. BP103T)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OutlineMint
                    ),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                )

                Spacer(Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(NepSyllabusData.realms, key = { it.semester }) { r ->
                        val active = r.semester == selectedSemester
                        Surface(
                            onClick = { onSelectSemester(r.semester) },
                            shape = RoundedCornerShape(50.dp),
                            color = if (active) Color(r.accentHex) else Color.White,
                            border = BorderStroke(1.dp, Color(r.accentHex).copy(alpha = 0.35f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "${r.emoji} S${r.semester}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else ForestInk
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).weight(1f),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredSubjects, key = { it.code }) { subject ->
                        val subjNodes = subject.units.filter { it.kind != NodeKind.TREASURE }
                        val totalTopics = subjNodes.sumOf { it.topics.size }.coerceAtLeast(1)
                        val doneTopics = subjNodes.sumOf { n -> progressMap[n.id]?.completedTopics?.size ?: 0 }
                        val pct = doneTopics.toFloat() / totalTopics.toFloat()
                        val accent = Color(subject.accentHex)

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(subject.emoji, fontSize = 24.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(subject.code, style = MaterialTheme.typography.labelMedium, color = accent)
                                            Text("• ${subject.credits} Cr", style = MaterialTheme.typography.labelSmall, color = SageInk)
                                            Text("• ${subject.category.emoji} ${subject.category.label}", style = MaterialTheme.typography.labelSmall, color = SageInk)
                                        }
                                        Text(subject.title, style = MaterialTheme.typography.titleMedium, color = ForestInk)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50.dp)),
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.14f)
                                )
                                Spacer(Modifier.height(8.dp))
                                subjNodes.forEach { node ->
                                    val cleared = progressMap[node.id]?.questCleared == true
                                    Surface(
                                        onClick = { onOpenNode(node) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (cleared) SoftMintSurface else CreamBackground,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(if (cleared) "✅" else node.emoji, fontSize = 18.sp)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(node.title, style = MaterialTheme.typography.titleSmall, color = ForestInk)
                                                Text(node.subtitle, style = MaterialTheme.typography.bodySmall, color = SageInk)
                                            }
                                            Text("Open →", style = MaterialTheme.typography.labelLarge, color = accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Personal Study Notes Tab
                if (notes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_quest_1797613752985),
                            contentDescription = "Sparkling empty beaker illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(190.dp)
                                .clip(RoundedCornerShape(26.dp))
                        )
                        Spacer(Modifier.height(14.dp))
                        Text("Your Lab Notebook is Empty!", style = MaterialTheme.typography.headlineMedium, color = ForestInk)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap + to jot viva mnemonics, practical records, or drug mechanisms (+10 XP).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SageInk
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).weight(1f),
                        contentPadding = PaddingValues(bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (note.done) SoftMintSurface else Color.White,
                                border = BorderStroke(1.2.dp, OutlineMint),
                                modifier = Modifier.fillMaxWidth().clickable { onToggleNote(note) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = note.done,
                                        onCheckedChange = { onToggleNote(note) },
                                        colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary)
                                    )
                                    Text(note.emoji, fontSize = 22.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ForestInk,
                                            textDecoration = if (note.done) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        if (note.body.isNotBlank()) {
                                            Text(note.body, style = MaterialTheme.typography.bodySmall, color = SageInk)
                                        }
                                        Text(
                                            text = note.subjectCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldDark
                                        )
                                    }
                                    IconButton(onClick = { onDeleteNote(note) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete note", tint = CoralSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB to add personal note
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = CoralSecondary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_note_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add study note")
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            defaultSubjectCode = realm.subjects.firstOrNull()?.code ?: "GEN",
            onDismiss = { showAddDialog = false },
            onSave = { title, body, code, emoji ->
                onAddNote(title, body, code, emoji)
                showAddDialog = false
                modeTab = 1
            }
        )
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EmeraldPrimary else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else ForestInk
            )
        }
    }
}

@Composable
private fun AddNoteDialog(
    defaultSubjectCode: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var code by remember { mutableStateOf(defaultSubjectCode) }
    val emojis = listOf("💊", "🧪", "🫀", "🧠", "🌿", "📝", "⚡")
    var emoji by remember { mutableStateOf("💊") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground,
        shape = RoundedCornerShape(26.dp),
        title = { Text("New Lab Note ✨", style = MaterialTheme.typography.headlineMedium, color = ForestInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(emojis) { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape = CircleShape,
                            color = if (emoji == e) SoftHoneySurface else Color.White,
                            border = BorderStroke(1.5.dp, if (emoji == e) CoralSecondary else OutlineMint),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(e, fontSize = 20.sp) }
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("Title / Topic") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 500) body = it },
                    label = { Text("Mnemonic / Viva tip") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { if (it.length <= 16) code = it.uppercase() },
                    label = { Text("Course Code (e.g. BP103T)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, body, code, emoji) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("Save (+10 XP)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SageInk) }
        }
    )
}
