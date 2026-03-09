package com.household.tasks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.household.tasks.data.models.AssignmentWithDetails
import com.household.tasks.data.models.TaskPriority
import com.household.tasks.ui.viewmodel.HouseholdViewModel
import com.household.tasks.ui.viewmodel.MemberStats
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HouseholdViewModel,
    onNavigateToMembers: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToAssignments: () -> Unit
) {
    val memberStats by viewModel.memberStats.collectAsState()
    val pendingAssignments by viewModel.pendingAssignments.collectAsState()
    val allMembers by viewModel.allMembers.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Tâches Ménagères",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Tableau de bord",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onNavigateToAssignments) {
                        Icon(
                            Icons.Default.Assignment,
                            contentDescription = "Répartitions",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats overview
            item {
                StatsOverviewCard(
                    membersCount = allMembers.size,
                    tasksCount = allTasks.size,
                    pendingCount = pendingAssignments.size
                )
            }

            // Quick actions
            item {
                Text(
                    "Actions rapides",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.People,
                        label = "Membres",
                        count = allMembers.size,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToMembers
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.CheckCircle,
                        label = "Tâches",
                        count = allTasks.size,
                        color = MaterialTheme.colorScheme.secondary,
                        onClick = onNavigateToTasks
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Assignment,
                        label = "En attente",
                        count = pendingAssignments.size,
                        color = MaterialTheme.colorScheme.tertiary,
                        onClick = onNavigateToAssignments
                    )
                }
            }

            // Member workload
            if (memberStats.isNotEmpty()) {
                item {
                    Text(
                        "Charge de travail",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(memberStats) { stats ->
                            MemberWorkloadCard(stats = stats)
                        }
                    }
                }
            }

            // Pending tasks
            if (pendingAssignments.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Tâches en attente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onNavigateToAssignments) {
                            Text("Voir tout")
                        }
                    }
                }

                items(pendingAssignments.take(5)) { assignment ->
                    PendingAssignmentCard(
                        assignment = assignment,
                        onMarkComplete = { viewModel.markCompleted(assignment.assignment.id) }
                    )
                }
            } else {
                item {
                    EmptyStateCard(
                        message = if (allMembers.isEmpty()) {
                            "Commencez par ajouter des membres de la famille"
                        } else if (allTasks.isEmpty()) {
                            "Ajoutez des tâches ménagères à répartir"
                        } else {
                            "Toutes les tâches sont complétées ! 🎉"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatsOverviewCard(membersCount: Int, tasksCount: Int, pendingCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(label = "Membres", value = membersCount.toString(), emoji = "👥")
            VerticalDivider(modifier = Modifier.height(50.dp))
            StatItem(label = "Tâches", value = tasksCount.toString(), emoji = "📋")
            VerticalDivider(modifier = Modifier.height(50.dp))
            StatItem(label = "En attente", value = pendingCount.toString(), emoji = "⏳")
        }
    }
}

@Composable
fun StatItem(label: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, style = MaterialTheme.typography.headlineMedium)
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
fun MemberWorkloadCard(stats: MemberStats) {
    val total = stats.pendingCount + stats.completedCount
    val progress = if (total > 0) stats.completedCount.toFloat() / total else 0f

    Card(
        modifier = Modifier.width(140.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(stats.member.color).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(stats.member.emoji, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stats.member.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = Color(stats.member.color)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "${stats.completedCount}/${total} faites",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PendingAssignmentCard(
    assignment: AssignmentWithDetails,
    onMarkComplete: () -> Unit
) {
    val priorityColor = when (assignment.task.priority) {
        TaskPriority.HAUTE -> Color(0xFFE53935)
        TaskPriority.MOYENNE -> Color(0xFFFB8C00)
        TaskPriority.BASSE -> Color(0xFF43A047)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(50.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(priorityColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                assignment.task.category.emoji,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    assignment.task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        assignment.member.emoji,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        assignment.member.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (assignment.assignment.dueDate != null) {
                        Text(
                            " • ${formatDate(assignment.assignment.dueDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(onClick = onMarkComplete) {
                Icon(
                    Icons.Default.CheckCircleOutline,
                    contentDescription = "Marquer comme fait",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🏠", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM", Locale.FRENCH)
    return sdf.format(Date(timestamp))
}
