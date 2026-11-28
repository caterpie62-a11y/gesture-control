package com.gesturecontrol.presentation.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.gesturecontrol.R
import com.gesturecontrol.presentation.about.AboutScreen
import com.gesturecontrol.presentation.profile.ProfileEditScreen
import com.gesturecontrol.presentation.settings.SettingsScreen
import com.gesturecontrol.service.OverlayService
import com.gesturecontrol.presentation.theme.*

/**
 * Главный экран (MainActivity) — раздел 10.1 ТЗ.
 * Структура строго по референсу 2.jpg.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestureControlTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Colors.Background,
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
) {
    val profiles by viewModel.profiles.collectAsState(initial = emptyList())
    val isServiceActive by viewModel.isServiceActive.collectAsState(false)
    val activeProfile by viewModel.activeProfile.collectAsState(null)
    val currentScreen by viewModel.currentScreen.collectAsState()

    when (currentScreen) {
        is MainViewModel.Screen.Settings -> SettingsScreen(
            onBack = viewModel::goBack,
            onExportProfiles = { /* TODO: Реализовать экспорт */ },
            onImportProfiles = { /* TODO: Реализовать импорт */ },
            onAbout = viewModel::showAbout,
        )
        is MainViewModel.Screen.About -> AboutScreen(
            onBack = viewModel::goBack,
        )
        is MainViewModel.Screen.ProfileEdit -> ProfileEditScreen(
            profile = (currentScreen as MainViewModel.Screen.ProfileEdit).profile,
            onBack = viewModel::goBack,
            onSave = { profile -> viewModel.updateProfile(profile) },
            onDelete = { profile -> viewModel.deleteProfile(profile) },
        )
        else -> MainContent(
            profiles = profiles,
            isServiceActive = isServiceActive,
            activeProfile = activeProfile,
            onToggleService = viewModel::toggleService,
            onOpenSettings = viewModel::showSettings,
            onOpenAbout = viewModel::showAbout,
            onOpenProfileEdit = { profile -> viewModel.showProfileEdit(profile) },
        )
    }
}

@Composable
private fun MainContent(
    profiles: List<com.gesturecontrol.data.local.entity.ProfileEntity>,
    isServiceActive: Boolean,
    activeProfile: com.gesturecontrol.data.local.entity.ProfileEntity?,
    onToggleService: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenProfileEdit: (profile: com.gesturecontrol.data.local.entity.ProfileEntity?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Шапка
        Text(
            text = "Gesture Control",
            style = Typography.ScreenTitle,
            color = Colors.TextPrimary,
        )

        // 2. Кнопка управления службой
        Button(
            onClick = onToggleService,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isServiceActive) Colors.Primary else Colors.Surface,
                contentColor = Colors.OnPrimary,
            ),
            shape = Shapes.Button,
        ) {
            Text(
                text = if (isServiceActive) "STOP SERVICE" else "START SERVICE",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // 3. Статус
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Colors.Surface),
            shape = Shapes.Card,
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            if (isServiceActive) Colors.Success else Color.Gray,
                            CircleShape,
                        ),
                )
                Column {
                    Text(
                        text = if (isServiceActive) "Service active" else "Service inactive",
                        style = Typography.BodyLarge,
                        color = Colors.TextPrimary,
                    )
                    Text(
                        text = "Long press on button — menu",
                        style = Typography.Caption,
                        color = Colors.TextSecondary,
                    )
                }
            }
        }

        // 4. Быстрые действия
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clickable {},
                colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                shape = Shapes.Card,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Lock,
                        contentDescription = "Permissions",
                        tint = Colors.Primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "Permissions",
                        style = Typography.BodyMedium,
                        color = Colors.TextPrimary,
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clickable {},
                colors = CardDefaults.cardColors(containerColor = Colors.Surface),
                shape = Shapes.Card,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Star,
                        contentDescription = "YouTube",
                        tint = Colors.Primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "YouTube",
                        style = Typography.BodyMedium,
                        color = Colors.TextPrimary,
                    )
                }
            }
        }

        // 5. Список профилей
        Text(
            text = "Profiles",
            style = Typography.SectionTitle,
            color = Colors.TextPrimary,
            modifier = Modifier.padding(top = 8.dp),
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(profiles, key = { it.id }) { profile ->
                ProfileCard(
                    profile = profile,
                    isActive = profile.id == activeProfile?.id,
                    onClick = { onOpenProfileEdit(profile) },
                )
            }
        }

        // 6. Кнопка "Добавить профиль"
        OutlinedButton(
            onClick = { onOpenProfileEdit(null) },
            modifier = Modifier.fillMaxWidth(),
            shape = Shapes.Button,
        ) {
            Text("+ Add Profile")
        }

        // 7. FAB для настроек
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomEnd,
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // FAB настроек
                FloatingActionButton(
                    onClick = onOpenSettings,
                    containerColor = Colors.Surface,
                    contentColor = Colors.TextPrimary,
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Settings,
                        contentDescription = "Settings",
                    )
                }
                // FAB "О приложении"
                FloatingActionButton(
                    onClick = onOpenAbout,
                    containerColor = Colors.Surface,
                    contentColor = Colors.TextPrimary,
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Info,
                        contentDescription = "About",
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(
    profile: com.gesturecontrol.data.local.entity.ProfileEntity,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) Colors.PrimaryContainer else Colors.Surface,
        ),
        shape = Shapes.Card,
        border = if (isActive) {
            BorderStroke(2.dp, Colors.Primary)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = null,
                tint = Colors.Primary,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    style = Typography.BodyLarge,
                    color = Colors.TextPrimary,
                )
                Text(
                    text = profile.method,
                    style = Typography.Caption,
                    color = Colors.TextSecondary,
                )
            }
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Colors.TextSecondary,
            )
        }
    }
}
