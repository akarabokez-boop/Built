package com.household.tasks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.household.tasks.data.models.*
import com.household.tasks.ui.viewmodel.HouseholdViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(viewModel: HouseholdViewModel) {
    val allAssignments by viewModel.allAssignments.collectAsState()
    val pendingAssignments by viewModel.pendingAssignments.collectAsState()
    val completedAssignments by viewModel.completedAssignments.collectAsState()
    val allMembers by viewModel.allMembers.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    var showAssignDialog by remember { mutableStateOf(false) }
    var showAutoDistribute by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val displayedAssignments = when (selectedTab) {
        0 -> pendingAssignments
        1 -> completedAssignments
        else -> allAssignments
    }

    val totalCount = allAssignments.size
    val completedCount = completedAssignments.size
    val pendingCount = pendingAssignments.size
    val progressPercent = if (totalCount > 0) (completedCount * 100 / totalCount) else 0

    Column(modifier = Modifier.fillMaxSize()) {
        // Orange gradient top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFF9800), Color(0xFFE65100))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "\uD83D\uDCCA Répartition",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (allMembers.isNotEmpty() && allTasks.isNotEmpty()) {
                        IconButton(
                            onClick = { showAutoDistribute = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Text("\uD83E\uDE84", fontSize = 18.sp)
                        }
                    }
                    IconButton(
                        onClick = { showAssignDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Text("\uFF0B", fontSize = 18.sp, color = Color.White)
                    }
                }
            }
        }

        // Tab row
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = Color(0xFFFF9800),
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFFFF9800)
                    )
                }
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        "En attente ($pendingCount)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedTab == 0) Color(0xFFFF9800) else Color(0xFF999999)
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        "Terminées ($completedCount)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedTab == 1) Color(0xFFFF9800) else Color(0xFF999999)
                    )
                }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    Text(
                        "Tout ($totalCount)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedTab == 2) Color(0xFFFF9800) else Color(0xFF999999)
                    )
                }
            )
        }

        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {
            if (displayedAssignments.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (selectedTab == 0) "\uD83C\uDF89" else "\uD83D\uDCCB",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        when (selectedTab) {
                            0 -> if (allMembers.isEmpty() || allTasks.isEmpty()) "Ajoutez des membres et des tâches d'abord" else "Aucune tâche en attente !"
                            1 -> "Aucune tâche terminée"
                            else -> "Aucune assignation"
                        },
                        fontSize = 16.sp,
                        color = Color(0xFF999999),
                        textAlign = TextAlign.Center
                    )
                    if (allMembers.isNotEmpty() && allTasks.isNotEmpty() && allAssignments.isEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showAutoDistribute = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("\uD83E\uDE84 Répartition automatique")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stats summary
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatSummaryChip(
                                modifier = Modifier.weight(1f),
                                number = "$pendingCount",
                                label = "EN ATTENTE",
                                color = Color(0xFFFB8C00)
                            )
                            StatSummaryChip(
                                modifier = Modifier.weight(1f),
                                number = "$completedCount",
                                label = "TERMINÉES",
                                color = Color(0xFF4CAF50)
                            )
                            StatSummaryChip(
                                modifier = Modifier.weight(1f),
                                number = "$progressPercent%",
                                label = "PROGRESSION",
                                color = Color(0xFF2196F3)
                            )
                        }
                    }

                    // Swipe hint
                    if (selectedTab == 0) {
                        item {
                            Text(
                                "\u2190 glisser pour compléter / supprimer \u2192",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontSize = 11.sp,
                                color = Color(0xFFBBBBBB)
                            )
                        }
                    }

                    items(displayedAssignments) { assignment ->
                        AssignmentCard(
                            assignment = assignment,
                            onToggleComplete = {
                                if (assignment.assignment.isCompleted) {
                                    viewModel.markPending(assignment.assignment.id)
                                } else {
                                    viewModel.markCompleted(assignment.assignment.id)
                                }
                            },
                            onDelete = { viewModel.deleteAssignment(assignment.assignment) }
                        )
                    }
                }
            }

            // FAB
            FloatingActionButton(
                onClick = { showAssignDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = Color(0xFFFF9800),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Text("\uFF0B", fontSize = 28.sp, fontWeight = FontWeight.Light)
            }
        }
    }

    if (showAssignDialog && allMembers.isNotEmpty() && allTasks.isNotEmpty()) {
        AssignTaskDialog(
            members = allMembers,
            tasks = allTasks,
            onDismiss = { showAssignDialog = false },
            onConfirm = { taskId, memberId, notes ->
                viewModel.assignTask(taskId, memberId, notes = notes)
                showAssignDialog = false
            }
        )
    } else if (showAssignDialog) {
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("Impossible d'assigner") },
            text = { Text("Vous devez d'abord ajouter des membres et des tâches.") },
            confirmButton = {
                TextButton(onClick = { showAssignDialog = false }) { Text("OK") }
            }
        )
    }

    if (showAutoDistribute) {
        AlertDialog(
            onDismissRequest = { showAutoDistribute = false },
            title = { Text("Répartition automatique") },
            text = {
                Text("Les ${allTasks.size} tâches vont être réparties équitablement entre les ${allMembers.size} membres de la famille.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.autoDistributeTasks()
                        showAutoDistribute = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("\uD83E\uDE84 Répartir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAutoDistribute = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun StatSummaryChip(
    modifier: Modifier = Modifier,
    number: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                number,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF999999)
            )
        }
    }
}

@Composable
private fun AssignmentCard(
    assignment: AssignmentWithDetails,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = assignment.assignment.isCompleted
    val priorityColor = when (assignment.task.priority) {
        TaskPriority.HAUTE -> Color(0xFFE53935)
        TaskPriority.MOYENNE -> Color(0xFFFB8C00)
        TaskPriority.BASSE -> Color(0xFF43A047)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp, 14.dp, 8.dp, 14.dp)
                .then(if (isCompleted) Modifier.background(Color.Transparent) else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isCompleted) Color(0xFFBDBDBD) else priorityColor)
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Task emoji
            Text(
                assignment.task.category.emoji,
                fontSize = 28.sp,
                color = if (isCompleted) Color(0xFF999999) else Color.Unspecified
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Info
            Column(
                modifier = Modifier.weight(1f).then(
                    if (isCompleted) Modifier else Modifier
                )
            ) {
                Text(
                    assignment.task.title,
                    fontSize = 14.sp,
                    fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (isCompleted) Color(0xFF999999) else Color(0xFF333333),
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )

                // Member row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(assignment.member.color).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(assignment.member.emoji, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        assignment.member.name,
                        fontSize = 12.sp,
                        color = Color(0xFF888888)
                    )
                }

                // Meta row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        assignment.task.frequency.label,
                        fontSize = 11.sp,
                        color = Color(0xFFAAAAAA)
                    )
                    Text("\u2022", fontSize = 11.sp, color = Color(0xFFAAAAAA))
                    Text(
                        "${assignment.task.estimatedMinutes} min",
                        fontSize = 11.sp,
                        color = Color(0xFFAAAAAA)
                    )
                    if (assignment.assignment.dueDate != null) {
                        Text("\u2022", fontSize = 11.sp, color = Color(0xFFAAAAAA))
                        Text(
                            "échéance ${formatFullDate(assignment.assignment.dueDate)}",
                            fontSize = 11.sp,
                            color = Color(0xFFAAAAAA)
                        )
                    }
                    if (isCompleted && assignment.assignment.completedDate != null) {
                        Text("\u2022", fontSize = 11.sp, color = Color(0xFFAAAAAA))
                        Text(
                            "Fait le ${formatFullDate(assignment.assignment.completedDate)}",
                            fontSize = 11.sp,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }

            // Check button
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(40.dp)
            ) {
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4CAF50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("\u2713", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                            .then(
                                Modifier.background(Color.Transparent)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.Transparent)
                        ) {
                            // Outlined circle
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = androidx.compose.foundation.BorderStroke(2.5.dp, Color(0xFF4CAF50))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("\u25CB", color = Color(0xFF4CAF50), fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTaskDialog(
    members: List<Member>,
    tasks: List<Task>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long, String) -> Unit
) {
    var selectedTask by remember { mutableStateOf(tasks.firstOrNull()) }
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var notes by remember { mutableStateOf("") }
    var taskExpanded by remember { mutableStateOf(false) }
    var memberExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assigner une tâche") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = taskExpanded,
                    onExpandedChange = { taskExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedTask?.let { "${it.category.emoji} ${it.title}" } ?: "Choisir une tâche",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tâche") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = taskExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = taskExpanded,
                        onDismissRequest = { taskExpanded = false }
                    ) {
                        tasks.forEach { task ->
                            DropdownMenuItem(
                                text = { Text("${task.category.emoji} ${task.title}") },
                                onClick = {
                                    selectedTask = task
                                    taskExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = memberExpanded,
                    onExpandedChange = { memberExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMember?.let { "${it.emoji} ${it.name}" } ?: "Choisir un membre",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigné à") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = memberExpanded,
                        onDismissRequest = { memberExpanded = false }
                    ) {
                        members.forEach { member ->
                            DropdownMenuItem(
                                text = { Text("${member.emoji} ${member.name}") },
                                onClick = {
                                    selectedMember = member
                                    memberExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optionnel)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val task = selectedTask
                    val member = selectedMember
                    if (task != null && member != null) {
                        onConfirm(task.id, member.id, notes)
                    }
                },
                enabled = selectedTask != null && selectedMember != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) { Text("Assigner") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

private fun formatFullDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM", Locale.FRENCH)
    return sdf.format(Date(timestamp))
}
