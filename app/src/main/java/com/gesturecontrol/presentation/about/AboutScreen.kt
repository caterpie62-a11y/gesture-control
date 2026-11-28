package com.gesturecontrol.presentation.about

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesturecontrol.presentation.theme.*

/**
 * Экран "О приложении" (раздел 10.4 ТЗ).
 * Отображает версию, статус лицензии PRO, ссылки.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Логотип
            Card(
                modifier = Modifier.size(96.dp),
                colors = CardDefaults.cardColors(containerColor = Colors.Primary),
                shape = Shapes.Card,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "GC",
                        style = Typography.ScreenTitle.copy(fontSize = 32.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Название
            Text(
                text = "Gesture Control",
                style = Typography.ScreenTitle,
                color = Colors.TextPrimary,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Версия
            Text(
                text = "Version 1.0.0",
                style = Typography.BodyMedium,
                color = Colors.TextSecondary,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Бейдж PRO
            Card(
                colors = CardDefaults.cardColors(containerColor = Colors.PrimaryContainer),
                shape = Shapes.Button,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Verified,
                        contentDescription = null,
                        tint = Colors.Primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(
                        text = "PRO",
                        style = Typography.BodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = Colors.OnPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Описание
            Text(
                text = "Turn your smartphone into a remote control with floating button, radial menu, customizable gestures and macros.",
                style = Typography.BodyMedium,
                color = Colors.TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Ссылки
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                OutlinedButton(onClick = {}) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Code,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("GitHub")
                }
                OutlinedButton(
                    onClick = {},
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.SupportAgent,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("Support")
                }
            }
        }
    }
}
