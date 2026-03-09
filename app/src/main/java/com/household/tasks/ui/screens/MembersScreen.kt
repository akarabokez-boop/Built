package com.household.tasks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.household.tasks.data.models.Member
import com.household.tasks.ui.viewmodel.HouseholdViewModel
import com.household.tasks.ui.viewmodel.MemberStats

val MEMBER_EMOJIS = listOf("👤", "👨", "👩", "👦", "👧", "👴", "👵", "🧑", "👨‍💼", "👩‍💼", "🧔", "👱")
val MEMBER_COLORS = listOf(
    0xFF4CAF50L, 0xFF2196F3L, 0xFFFF9800L, 0xFFE91E63L,
    0xFF9C27B0L, 0xFF00BCD4L, 0xFFFF5722L, 0xFF607D8BL
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    viewModel: HouseholdViewModel,
    onNavigateBack: () -> Unit
) {
    val memberStats by viewModel.memberStats.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<Member?>(null) }
    var memberToDelete by remember { mutableStateOf<Member?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Membres de la famille") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Ajouter un membre", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { paddingValues ->
        if (memberStats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👨‍👩‍👧‍👦", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Ajoutez les membres\nde votre famille",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(memberStats) { stats ->
                    MemberCard(
                        stats = stats,
                        onEdit = { memberToEdit = stats.member },
                        onDelete = { memberToDelete = stats.member }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditMemberDialog(
            member = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, emoji, color ->
                viewModel.addMember(name, emoji, color)
                showAddDialog = false
            }
        )
    }

    memberToEdit?.let { member ->
        AddEditMemberDialog(
            member = member,
            onDismiss = { memberToEdit = null },
            onConfirm = { name, emoji, color ->
                viewModel.updateMember(member.copy(name = name, emoji = emoji, color = color))
                memberToEdit = null
            }
        )
    }

    memberToDelete?.let { member ->
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            title = { Text("Supprimer le membre") },
            text = { Text("Supprimer ${member.name} ? Toutes ses tâches assignées seront également supprimées.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMember(member)
                        memberToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { memberToDelete = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
fun MemberCard(stats: MemberStats, onEdit: () -> Unit, onDelete: () -> Unit) {
    val total = stats.pendingCount + stats.completedCount
    val progress = if (total > 0) stats.completedCount.toFloat() / total else 0f

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(stats.member.color).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(stats.member.emoji, style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stats.member.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text("${stats.pendingCount} en attente", style = MaterialTheme.typography.labelSmall) }
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text("${stats.completedCount} faites", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                if (total > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(stats.member.color)
                    )
                }
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMemberDialog(
    member: Member?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf(member?.name ?: "") }
    var selectedEmoji by remember { mutableStateOf(member?.emoji ?: MEMBER_EMOJIS[0]) }
    var selectedColor by remember { mutableStateOf(member?.color ?: MEMBER_COLORS[0]) }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (member == null) "Ajouter un membre" else "Modifier le membre") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Prénom") },
                    isError = nameError,
                    supportingText = if (nameError) {{ Text("Le prénom est requis") }} else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Avatar", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MEMBER_EMOJIS.take(6).forEach { emoji ->
                        FilterChip(
                            selected = selectedEmoji == emoji,
                            onClick = { selectedEmoji = emoji },
                            label = { Text(emoji) }
                        )
                    }
                }

                Text("Couleur", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MEMBER_COLORS.take(6).forEach { color ->
                        FilterChip(
                            selected = selectedColor == color,
                            onClick = { selectedColor = color },
                            label = {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(color))
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        onConfirm(name.trim(), selectedEmoji, selectedColor)
                    }
                }
            ) { Text(if (member == null) "Ajouter" else "Modifier") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
