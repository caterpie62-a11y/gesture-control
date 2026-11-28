package com.gesturecontrol.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit Offset
import com.gesturecontrol.domain.model.RadialMenuItem
import com.gesturecontrol.domain.model.RadialMenuConfig
import com.gesturecontrol.presentation.theme.Colors
import com.gesturecontrol.presentation.theme.Shapes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Круговое меню (Radial Menu) — раздел 5 ТЗ.
 * 6 кнопок по окружности с шагом 60°.
 * Spring-анимация раскрытия.
 */
@Composable
fun RadialMenu(
    items: List< RadialMenuItem>,
    config: RadialMenuConfig = RadialMenuConfig.Default,
    onItemClicked: (RadialMenuItem) -> Unit,
    onBackgroundClicked: () -> Unit,
    onMenuDismissed: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.toFloat()
    val screenHeightDp = configuration.screenHeightDp.toFloat()
    val minDimension = minOf(screenWidthDp, screenHeightDp)

    // Радиус меню
    val menuRadiusPx = with(LocalDensity.current) {
        (minDimension * 0.18f).toPx()
    }

    // Координаты кнопок
    val buttonPositions = remember(items, menuRadiusPx) {
        items.mapIndexed { index, item ->
            val angleRad = Math.toRadians((item.angle * Math.PI / 180.0).toDouble())
            Offset(
                x = menuRadiusPx * cos(angleRad).toFloat(),
                y = menuRadiusPx * sin(angleRad).toFloat(),
            )
        }
    }

    // Анимация появления каждой кнопки
    val animationProgress = items.map { remember { Animatable(0f) } }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(items) {
        items.forEachIndexed { index, _ ->
            delay(config.staggerDelayMs * index)
            animationProgress[index].animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = config.dampingRatio,
                    stiffness = config.stiffness,
                ),
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    onBackgroundClicked()
                    onMenuDismissed()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Затемнённый фон
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Color(0x80000000))
        }

        // Кнопки меню по окружности
        items.forEachIndexed { index, item ->
            RadialMenuButton(
                item = item,
                position = buttonPositions[index],
                progress = animationProgress[index].value,
                onClick = { onItemClicked(item) },
            )
        }

        // Центральная кнопка (заглушка)
        RadialCenterButton(
            progress = 1f,
        )
    }
}

/**
 * Отдельная кнопка кругового меню.
 */
@Composable
private fun RadialMenuButton(
    item: RadialMenuItem,
    position: Offset,
    progress: Float,
    onClick: () -> Unit,
) {
    val buttonSize = 48.dp
    val buttonPx = with(LocalDensity.current) { buttonSize.toPx() }

    val animatedX = remember { Animatable(0f) }
    val animatedY = remember { Animatable(0f) }

    LaunchedEffect(position, progress) {
        animatedX.animateTo(
            targetValue = position.x * progress,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        )
        animatedY.animateTo(
            targetValue = position.y * progress,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        )
    }

    Box(
        modifier = Modifier
            .size(buttonSize)
            .offset {
                android.util.Rect(
                    animatedX.value.toInt(),
                    animatedY.value.toInt(),
                    0,
                    0,
                )
            }
            .composed {
                clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = Shapes.Circular,
            color = Colors.Primary,
            tonalElevation = 4.dp,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                    contentDescription = item.label,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

/**
 * Центральная кнопка (заглушка для RadialMenu).
 */
@Composable
private fun RadialCenterButton(
    progress: Float,
) {
    if (progress > 0.5f) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .offset {
                    android.util.Rect(
                        0,
                        0,
                        0,
                        0,
                    )
                }
                .composed {
                    clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = Shapes.Circular,
                color = Color.Gray,
                tonalElevation = 2.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

/**
 * Modifier для смещения элемента.
 */
private fun Modifier.offset(rect: android.util.Rect) = this
