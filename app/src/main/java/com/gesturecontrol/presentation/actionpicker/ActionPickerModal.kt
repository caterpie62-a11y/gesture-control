package com.gesturecontrol.presentation.actionpicker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesturecontrol.domain.action.Action
import com.gesturecontrol.domain.action.ActionCategory
import com.gesturecontrol.domain.action.ActionRegistry
import com.gesturecontrol.presentation.theme.Colors
import com.gesturecontrol.presentation.theme.Shapes
import com.gesturecontrol.presentation.theme.Typography

/**
 * Модальный Action Picker — выбор действия (раздел 7.2 ТЗ).
 * Категории: SYSTEM, MEDIA, NAVIGATION, LAUNCH_APP, PROFILES.
 */
@Composable
fun ActionPickerModal(
    onActionSelected: (Action) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xE6000000),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            // Заголовок
            Text(
                text = "Select Action",
                style = Typography.ScreenTitle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = Colors.TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            // Поиск
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                placeholder = { Text("Search actions...") },
            )

            // Категории
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ActionCategory.entries, key = { it.name }) { category ->
                    ActionCategorySection(
                        category = category,
                        searchQuery = searchQuery,
                        onActionSelected = onActionSelected,
                    )
                }
            }

            // Кнопка отмены
            androidx.compose.material3.OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text("Cancel", color = Colors.TextSecondary)
            }
        }
    }
}

@Composable
private fun ActionCategorySection(
    category: ActionCategory,
    searchQuery: String,
    onActionSelected: (Action) -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }

    Column {
        // Заголовок категории
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = category.displayName,
                style = Typography.SectionTitle.copy(fontSize = 16.sp),
                color = Colors.Primary,
            )
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) androidx.compose.material.icons.Icons.Filled.ExpandLess else androidx.compose.material.icons.Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = Colors.TextSecondary,
            )
        }

        AnimatedVisibility(expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ActionRegistry.getActionsByCategory(category)
                    .filter { action ->
                        searchQuery.isBlank() ||
                            action.label.contains(searchQuery, ignoreCase = true)
                    }
                    .forEach { action ->
                        ActionItem(
                            action = action,
                            onClick = { onActionSelected(action) },
                        )
                    }
            }
        }
    }
}

@Composable
private fun ActionItem(
    action: Action,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = Shapes.Card,
        color = Colors.Surface,
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = null,
                tint = Colors.Primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.padding(8.dp))
            Text(
                text = action.label,
                style = Typography.BodyLarge,
                color = Colors.TextPrimary,
            )
        }
    }
}

/**
 * Отображение названия категории.
 */
private val ActionCategory.displayName: String
    get() = when (this) {
        ActionCategory.SYSTEM -> "System"
        ActionCategory.MEDIA -> "Media"
        ActionCategory.NAVIGATION -> "Navigation"
        ActionCategory.LAUNCH_APP -> "Launch App"
        ActionCategory.PROFILES -> "Profiles"
    }
