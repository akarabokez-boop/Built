package com.household.tasks.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.household.tasks.data.models.AssignmentWithDetails
import com.household.tasks.data.models.TaskPriority
import com.household.tasks.ui.viewmodel.HouseholdViewModel
import com.household.tasks.ui.viewmodel.MemberStats
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(viewModel: HouseholdViewModel) {
    val memberStats by viewModel.memberStats.collectAsState()
    val pendingAssignments by viewModel.pendingAssignments.collectAsState()
    val allMembers by viewModel.allMembers.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Green gradient top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF4CAF50), Color(0xFF2E7D32))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Tâches Ménagères",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tableau de bord",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\u2699\uFE0F", fontSize = 18.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            "Bonjour, famille ! \uD83D\uDC4B",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${pendingAssignments.size} tâches en attente aujourd'hui",
                            fontSize = 13.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            // Week calendar card
            item {
                WeekCalendarCard()
            }

            // Today's tasks
            if (pendingAssignments.isNotEmpty()) {
                item {
                    Text(
                        "\uD83D\uDD25 Aujourd'hui",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                }

                items(pendingAssignments.take(5)) { assignment ->
                    TodayTaskCard(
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
                            "Toutes les tâches sont complétées ! \uD83C\uDF89"
                        }
                    )
                }
            }

            // Member workload
            if (memberStats.isNotEmpty()) {
                item {
                    Text(
                        "\uD83D\uDC65 Charge par membre",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(memberStats) { stats ->
                            MemberChipCard(stats = stats)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekCalendarCard() {
    val calendar = Calendar.getInstance()
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val dayLabels = listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")

    val todayIndex = when (dayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "\uD83D\uDCC5 Cette semaine",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLabels.forEachIndexed { index, label ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            label,
                            fontSize = 11.sp,
                            color = Color(0xFF999999),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        index < todayIndex -> Color(0xFFE8F5E9)
                                        index == todayIndex -> Color(0xFF4CAF50)
                                        else -> Color(0xFFF5F5F5)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when {
                                    index < todayIndex -> "\u2705"
                                    index == todayIndex -> label
                                    else -> "\u25CB"
                                },
                                fontSize = if (index == todayIndex) 14.sp else 12.sp,
                                color = when {
                                    index == todayIndex -> Color.White
                                    index > todayIndex -> Color(0xFFCCCCCC)
                                    else -> Color.Unspecified
                                },
                                fontWeight = if (index == todayIndex) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayTaskCard(
    assignment: AssignmentWithDetails,
    onMarkComplete: () -> Unit
) {
    val priorityColor = when (assignment.task.priority) {
        TaskPriority.HAUTE -> Color(0xFFE53935)
        TaskPriority.MOYENNE -> Color(0xFFFB8C00)
        TaskPriority.BASSE -> Color(0xFF43A047)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority bar on left edge
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(70.dp)
                    .background(priorityColor)
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Task emoji
            Text(assignment.task.category.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))

            // Task info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 14.dp)
            ) {
                Text(
                    assignment.task.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(assignment.member.color).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(assignment.member.emoji, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${assignment.member.name} \u2022 ${assignment.task.estimatedMinutes} min",
                        fontSize = 12.sp,
                        color = Color(0xFF888888)
                    )
                }
            }

            // Check button
            OutlinedIconButton(
                onClick = onMarkComplete,
                modifier = Modifier.padding(end = 12.dp).size(36.dp),
                shape = CircleShape,
                border = BorderStroke(2.dp, Color(0xFF4CAF50))
            ) {
                Text("\u25CB", color = Color(0xFF4CAF50), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun MemberChipCard(stats: MemberStats) {
    val total = stats.pendingCount + stats.completedCount
    val progress = if (total > 0) stats.completedCount.toFloat() / total else 0f

    Card(
        modifier = Modifier.width(110.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp, 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(stats.member.color).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(stats.member.emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                stats.member.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Color(stats.member.color),
                trackColor = Color(0xFFEEEEEE)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "${stats.completedCount}/${total} faites",
                fontSize = 10.sp,
                color = Color(0xFF888888)
            )
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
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
            Text("\uD83C\uDFE0", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
