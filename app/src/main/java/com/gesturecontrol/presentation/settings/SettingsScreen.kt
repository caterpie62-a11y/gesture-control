package com.gesturecontrol.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesturecontrol.R
import com.gesturecontrol.presentation.theme.*
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * Экран настроек (раздел 10.4 ТЗ).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onExportProfiles: () -> Unit,
    onImportProfiles: () -> Unit,
    onAbout: () -> Unit,
) {
    var floatingButtonSize by remember { mutableIntStateOf(56) }
    var gestureSensitivity by remember { mutableIntStateOf(1) } // 0=low, 1=medium, 2=high
    var hapticMode by remember { mutableIntStateOf(0) } // 0=standard, 1=soft, 2=disabled
    var proximityEnabled by remember { mutableBoolStateOf(true) }
    var language by remember { mutableIntStateOf(0) } // 0=en, 1=ru

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Плавающая кнопка
            item {
                SectionTitle("Floating Button")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Size: ${floatingButtonSize}dp", style = Typography.BodyMedium, color = Colors.TextPrimary)
                        Slider(
                            value = floatingButtonSize.toFloat(),
                            onValueChange = { floatingButtonSize = it.toInt() },
                            valueRange = 40f..80f,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("40dp", style = Typography.Caption, color = Colors.TextSecondary)
                            Text("80dp", style = Typography.Caption, color = Colors.TextSecondary)
                        }
                    }
                }
            }

            // Жесты
            item {
                SectionTitle("Gestures")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Sensitivity", style = Typography.BodyMedium, color = Colors.TextPrimary)
                        ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = {},
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = when (gestureSensitivity) {
                                    0 -> "Low"
                                    1 -> "Medium"
                                    else -> "High"
                                },
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Виброотклик
            item {
                SectionTitle("Haptic Feedback")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Mode", style = Typography.BodyMedium, color = Colors.TextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("Standard", "Soft", "Disabled").forEachIndexed { index, label ->
                                FilterChip(
                                    selected = hapticMode == index,
                                    onClick = { hapticMode = index },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }
            }

            // Датчик приближения
            item {
                SectionTitle("Proximity Sensor")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Enable sensor", style = Typography.BodyMedium, color = Colors.TextPrimary)
                        Switch(
                            checked = proximityEnabled,
                            onCheckedChange = { proximityEnabled = it },
                        )
                    }
                }
            }

            // Язык
            item {
                SectionTitle("Language")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        listOf("English", "Русский").forEachIndexed { index, label ->
                            FilterChip(
                                selected = language == index,
                                onClick = { language = index },
                                label = { Text(label) },
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Экспорт/Импорт
            item {
                SectionTitle("Profiles")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                    shape = Shapes.Card,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        OutlinedButton(
                            onClick = onExportProfiles,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Export All")
                        }
                        OutlinedButton(
                            onClick = onImportProfiles,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        ) {
                            Text("Import from File")
                        }
                    }
                }
            }

            // О приложении
            item {
                OutlinedButton(
                    onClick = onAbout,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("About")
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
