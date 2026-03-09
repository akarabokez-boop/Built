package com.household.tasks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.household.tasks.data.models.*
import com.household.tasks.ui.viewmodel.HouseholdViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: HouseholdViewModel) {
    val tasks by viewModel.allTasks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    var selectedCategory by remember { mutableStateOf<TaskCategory?>(null) }

    val filteredTasks = if (selectedCategory != null) {
        tasks.filter { it.category == selectedCategory }
    } else tasks

    val tasksByCategory = filteredTasks.groupBy { it.category }

    Column(modifier = Modifier.fillMaxSize()) {
        // Blue gradient top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF2196F3), Color(0xFF1565C0))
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
                    "\uD83D\uDCCB Tâches ménagères",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\uD83D\uDD0D", fontSize = 18.sp)
                }
            }
        }

        // Filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = {
                    Text(
                        "Tout (${tasks.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF2196F3),
                    selectedLabelColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            )
            TaskCategory.entries.forEach { category ->
                val count = tasks.count { it.category == category }
                if (count > 0) {
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                "${category.emoji} $count",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2196F3),
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {
            if (filteredTasks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("\uD83D\uDCCB", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Aucune tâche dans cette catégorie",
                        fontSize = 16.sp,
                        color = Color(0xFF999999)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+ Ajouter une tâche")
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    tasksByCategory.forEach { (category, categoryTasks) ->
                        // Category header
                        item(key = "header_${category.name}") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Text(category.emoji, fontSize = 20.sp)
                                Text(
                                    category.label.uppercase(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF555555),
                                    letterSpacing = 0.5.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFE0E0E0))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "${categoryTasks.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF666666)
                                    )
                                }
                            }
                        }

                        // Task list card
                        item(key = "tasks_${category.name}") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column {
                                    categoryTasks.forEachIndexed { index, task ->
                                        TaskItemRow(
                                            task = task,
                                            onEdit = { taskToEdit = task },
                                            onDelete = { taskToDelete = task }
                                        )
                                        if (index < categoryTasks.size - 1) {
                                            HorizontalDivider(
                                                color = Color(0xFFF5F5F5),
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // FAB
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = Color(0xFF2196F3),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Text("\uFF0B", fontSize = 28.sp, fontWeight = FontWeight.Light)
            }
        }
    }

    if (showAddDialog) {
        AddEditTaskDialog(
            task = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, desc, cat, freq, prio, mins ->
                viewModel.addTask(title, desc, cat, freq, prio, mins)
                showAddDialog = false
            }
        )
    }

    taskToEdit?.let { task ->
        AddEditTaskDialog(
            task = task,
            onDismiss = { taskToEdit = null },
            onConfirm = { title, desc, cat, freq, prio, mins ->
                viewModel.updateTask(task.copy(title = title, description = desc, category = cat, frequency = freq, priority = prio, estimatedMinutes = mins))
                taskToEdit = null
            }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Supprimer la tâche") },
            text = { Text("Supprimer \"${task.title}\" ? Toutes les assignations associées seront supprimées.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(task)
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun TaskItemRow(task: Task, onEdit: () -> Unit, onDelete: () -> Unit) {
    val priorityColor = when (task.priority) {
        TaskPriority.HAUTE -> Color(0xFFC62828)
        TaskPriority.MOYENNE -> Color(0xFFF57F17)
        TaskPriority.BASSE -> Color(0xFF2E7D32)
    }
    val priorityBg = when (task.priority) {
        TaskPriority.HAUTE -> Color(0xFFFFEBEE)
        TaskPriority.MOYENNE -> Color(0xFFFFF8E1)
        TaskPriority.BASSE -> Color(0xFFE8F5E9)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp, 14.dp, 8.dp, 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333)
            )
            if (task.description.isNotBlank()) {
                Text(
                    task.description,
                    fontSize = 12.sp,
                    color = Color(0xFF999999),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Frequency tag
                TagChip(
                    text = task.frequency.label,
                    bgColor = Color(0xFFE3F2FD),
                    textColor = Color(0xFF1565C0)
                )
                // Duration tag
                TagChip(
                    text = "${task.estimatedMinutes} min",
                    bgColor = Color(0xFFFFF3E0),
                    textColor = Color(0xFFE65100)
                )
                // Priority tag
                TagChip(
                    text = task.priority.label,
                    bgColor = priorityBg,
                    textColor = priorityColor
                )
            }
        }

        Column {
            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                Text("\u270F\uFE0F", fontSize = 14.sp)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Text("\uD83D\uDDD1\uFE0F", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun TagChip(text: String, bgColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, TaskCategory, TaskFrequency, TaskPriority, Int) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var category by remember { mutableStateOf(task?.category ?: TaskCategory.AUTRE) }
    var frequency by remember { mutableStateOf(task?.frequency ?: TaskFrequency.HEBDOMADAIRE) }
    var priority by remember { mutableStateOf(task?.priority ?: TaskPriority.MOYENNE) }
    var estimatedMinutes by remember { mutableStateOf(task?.estimatedMinutes?.toString() ?: "30") }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Nouvelle tâche" else "Modifier la tâche") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; titleError = false },
                        label = { Text("Titre de la tâche") },
                        isError = titleError,
                        supportingText = if (titleError) {{ Text("Le titre est requis") }} else null,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optionnel)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
                item {
                    Text("Catégorie", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TaskCategory.entries.chunked(4).forEach { row ->
                            Column {
                                row.forEach { cat ->
                                    FilterChip(
                                        selected = category == cat,
                                        onClick = { category = cat },
                                        label = { Text("${cat.emoji} ${cat.label}", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text("Fréquence", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskFrequency.entries.forEach { freq ->
                            FilterChip(
                                selected = frequency == freq,
                                onClick = { frequency = freq },
                                label = { Text(freq.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                item {
                    Text("Priorité", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskPriority.entries.forEach { prio ->
                            FilterChip(
                                selected = priority == prio,
                                onClick = { priority = prio },
                                label = { Text(prio.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = estimatedMinutes,
                        onValueChange = { estimatedMinutes = it.filter { c -> c.isDigit() } },
                        label = { Text("Durée estimée (minutes)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                    } else {
                        onConfirm(
                            title.trim(),
                            description.trim(),
                            category,
                            frequency,
                            priority,
                            estimatedMinutes.toIntOrNull() ?: 30
                        )
                    }
                }
            ) { Text(if (task == null) "Ajouter" else "Modifier") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
