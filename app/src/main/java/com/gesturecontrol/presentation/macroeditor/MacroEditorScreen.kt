package com.gesturecontrol.presentation.macroeditor

import androidx.compose.foundation.clickable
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
import com.gesturecontrol.domain.action.Action
import com.gesturecontrol.domain.action.ActionRegistry
import com.gesturecontrol.domain.action.Macro
import com.gesturecontrol.domain.action.MacroStep
import com.gesturecontrol.presentation.actionpicker.ActionPickerModal
import com.gesturecontrol.presentation.theme.Colors
import com.gesturecontrol.presentation.theme.Shapes
import com.gesturecontrol.presentation.theme.Typography

/**
 * Экран редактирования макроса (раздел 7.3 ТЗ).
 * Добавление шагов, настройка задержки, drag & drop порядок.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacroEditorScreen(
    macro: Macro?,
    onSave: (Macro) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentMacro by remember {
        mutableStateOf(
            macro ?: Macro(name = "New Macro"),
        )
    }
    var showActionPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentMacro.name) },
                actions = {
                    TextButton(onClick = { showActionPicker = true }) {
                        Text("+ Add Step")
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Название макроса
            OutlinedTextField(
                value = currentMacro.name,
                onValueChange = { currentMacro = currentMacro.copy(name = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Macro Name") },
            )

            // Список шагов
            if (currentMacro.steps.isEmpty()) {
                Text(
                    text = "No steps yet. Add actions to create a macro.",
                    style = Typography.BodyMedium,
                    color = Colors.TextSecondary,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                Text(
                    text = "Steps: ${currentMacro.stepCount}/10",
                    style = Typography.Caption,
                    color = if (currentMacro.stepCount >= 10) Colors.Error else Colors.TextSecondary,
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(currentMacro.steps, key = { it.order }) { step ->
                        MacroStepCard(
                            step = step,
                            onDelete = {
                                currentMacro = currentMacro.copy(
                                    steps = currentMacro.steps.filterNot { it.order == step.order },
                                )
                            },
                            onDelayChanged = { delay ->
                                currentMacro = currentMacro.copy(
                                    steps = currentMacro.steps.map {
                                        if (it.order == step.order) it.copy(delayMs = delay) else it
                                    },
                                )
                            },
                        )
                    }
                }
            }

            // Кнопки действий
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val updatedMacro = currentMacro.copy(
                            steps = currentMacro.steps.mapIndexed { index, step ->
                                step.copy(order = index)
                            },
                        )
                        onSave(updatedMacro)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save")
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
            }
        }
    }

    // Action Picker для добавления шага
    if (showActionPicker) {
        ActionPickerModal(
            onActionSelected = { action ->
                val newOrder = currentMacro.steps.size
                val newStep = MacroStep(
                    actionId = action.id,
                    delayMs = 500,
                    order = newOrder,
                )
                currentMacro = currentMacro.copy(steps = currentMacro.steps + newStep)
                showActionPicker = false
            },
            onDismiss = { showActionPicker = false },
        )
    }
}

@Composable
private fun MacroStepCard(
    step: MacroStep,
    onDelete: () -> Unit,
    onDelayChanged: (Int) -> Unit,
) {
    var delayText by remember { mutableStateOf(step.delayMs.toString()) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = Shapes.Card,
        color = Colors.Surface,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            // Номер шага и название действия
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${step.order + 1}.",
                    style = Typography.BodyMedium,
                    color = Colors.Primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.padding(8.dp))
                Text(
                    text = step.action?.label ?: "Unknown",
                    style = Typography.BodyLarge,
                    color = Colors.TextPrimary,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = Colors.Error,
                    )
                }
            }

            // Задержка
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Delay (ms):",
                    style = Typography.Caption,
                    color = Colors.TextSecondary,
                )
                Spacer(Modifier.padding(8.dp))
                OutlinedTextField(
                    value = delayText,
                    onValueChange = {
                        delayText = it
                        it.toIntOrNull()?.let { ms ->
                            if (ms in 0..10000) onDelayChanged(ms)
                        }
                    },
                    modifier = Modifier.width(100.dp),
                    singleLine = true,
                )
            }
        }
    }
}
