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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.household.tasks.data.models.*
import com.household.tasks.ui.viewmodel.HouseholdViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(
    viewModel: HouseholdViewModel,
    onNavigateBack: () -> Unit
) {
    val allAssignments by viewModel.allAssignments.collectAsState()
    val pendingAssignments by viewModel.pendingAssignments.collectAsState()
    val completedAssignments by viewModel.completedAssignments.collectAsState()
    val allMembers by viewModel.allMembers.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    var showPending by remember { mutableStateOf(true) }
    var showAssignDialog by remember { mutableStateOf(false) }
    var showAutoDistribute by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val displayedAssignments = when (selectedTab) {
        0 -> pendingAssignments
        1 -> completedAssignments
        else -> allAssignments
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Répartition des tâches") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    titleContentColor = MaterialTheme.colorScheme.onTertiary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onTertiary,
                    actionIconContentColor = MaterialTheme.colorScheme.onTertiary
                ),
                actions = {
                    if (allMembers.isNotEmpty() && allTasks.isNotEmpty()) {
                        IconButton(onClick = { showAutoDistribute = true }) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Répartition automatique")
                        }
                    }
                    IconButton(onClick = { showAssignDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Assigner")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("En attente (${pendingAssignments.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Terminées (${completedAssignments.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Tout (${allAssignments.size})") }
                )
            }

            if (displayedAssignments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (selectedTab == 0) "🎉" else "📋",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            when (selectedTab) {
                                0 -> if (allMembers.isEmpty() || allTasks.isEmpty()) "Ajoutez des membres et des tâches d'abord" else "Aucune tâche en attente !"
                                1 -> "Aucune tâche terminée"
                                else -> "Aucune assignation"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (allMembers.isNotEmpty() && allTasks.isNotEmpty() && allAssignments.isEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { showAutoDistribute = true }) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Répartition automatique")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                    }
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Répartir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAutoDistribute = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
fun AssignmentCard(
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
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isCompleted) MaterialTheme.colorScheme.outline else priorityColor)
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Task emoji
            Text(
                assignment.task.category.emoji,
                style = MaterialTheme.typography.headlineSmall,
                color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else LocalContentColor.current
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    assignment.task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.Medium,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                // Member info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(assignment.member.color).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(assignment.member.emoji, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        assignment.member.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Metadata
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        assignment.task.frequency.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${assignment.task.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isCompleted && assignment.assignment.completedDate != null) {
                        Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Fait le ${formatFullDate(assignment.assignment.completedDate)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Actions
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onToggleComplete) {
                    Icon(
                        if (isCompleted) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
                        contentDescription = if (isCompleted) "Marquer en attente" else "Marquer comme fait",
                        tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Supprimer",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTaskDialog(
    members: List<com.household.tasks.data.models.Member>,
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
                // Task selector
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

                // Member selector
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
                enabled = selectedTask != null && selectedMember != null
            ) { Text("Assigner") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

private fun formatFullDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
    return sdf.format(Date(timestamp))
}
