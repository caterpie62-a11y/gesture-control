package com.gesturecontrol.presentation.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.presentation.theme.*

/**
 * Экран редактирования профиля (раздел 10.3 ТЗ).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    profile: ProfileEntity?,
    onBack: () -> Unit,
    onSave: (ProfileEntity) -> Unit,
    onDelete: (ProfileEntity) -> Unit,
) {
    var name by remember { mutableStateOf(profile?.name ?: "") }
    var packageName by remember { mutableStateOf(profile?.packageName ?: "") }
    var method by remember { mutableStateOf(profile?.method ?: "MEDIA_SESSION") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(profile?.let { "Edit Profile" } ?: "New Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Название
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            // Целевое приложение
            item {
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Target Package") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("com.example.app") },
                )
            }

            // Метод управления
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Control Method", style = Typography.SectionTitle, color = Colors.Primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        listOf("MEDIA_SESSION", "UI_CLICK", "ACCESSIBILITY").forEach { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m.replace("_", " ")) },
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Жесты
            item {
                SectionTitle("Gestures")
                GestureEditor(method)
            }

            // Круговое меню
            item {
                SectionTitle("Radial Menu")
                MenuSlotEditor(method)
            }

            // Статистика
            profile?.let { p ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                        shape = Shapes.Card,
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Statistics", style = Typography.SectionTitle, color = Colors.Primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Used: ${p.usageCount} times",
                                style = Typography.BodyMedium,
                                color = Colors.TextPrimary,
                            )
                            Text(
                                text = "Last used: ${if (p.lastUsedAt > 0) "Recently" else "Never"}",
                                style = Typography.Caption,
                                color = Colors.TextSecondary,
                            )
                        }
                    }
                }
            }

            // Кнопки действий
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            onSave(
                                ProfileEntity(
                                    id = profile?.id ?: java.util.UUID.randomUUID().toString(),
                                    name = name,
                                    packageName = packageName.ifEmpty { null },
                                    method = method,
                                    iconRes = "default",
                                    isDefault = profile?.isDefault ?: false,
                                    usageCount = profile?.usageCount ?: 0,
                                    lastUsedAt = profile?.lastUsedAt ?: 0,
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Save")
                    }
                    profile?.let { p ->
                        OutlinedButton(
                            onClick = { onDelete(p) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Colors.Error),
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = Typography.SectionTitle,
        color = Colors.Primary,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
private fun GestureEditor(method: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Colors.Surface),
        shape = Shapes.Card,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val gestures = listOf("Up" to "SWIPE_UP", "Down" to "SWIPE_DOWN", "Left" to "SWIPE_LEFT", "Right" to "SWIPE_RIGHT")
            gestures.forEach { (label, type) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("$label:", style = Typography.BodyMedium, color = Colors.TextPrimary, modifier = Modifier.width(60.dp))
                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Select action") },
                        readOnly = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuSlotEditor(method: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Colors.Surface),
        shape = Shapes.Card,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            for (i in 0..4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Slot $i:", style = Typography.BodyMedium, color = Colors.TextPrimary, modifier = Modifier.width(50.dp))
                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Select action") },
                        readOnly = true,
                    )
                }
            }
        }
    }
}
