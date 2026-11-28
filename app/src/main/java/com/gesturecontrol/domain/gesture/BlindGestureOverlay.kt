package com.gesturecontrol.domain.gesture

import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import com.gesturecontrol.util.HapticFeedback

/**
 * BlindGestureOverlay — оверлей для режима слепых жестов (раздел 6.2-6.4 ТЗ).
 * Отображает полупрозрачные стрелки-подсказки по краям нижней половины экрана.
 * Показывается при активации режима слепых жестов (двойной тап по кнопке).
 */
class BlindGestureOverlay(
    private val windowManager: WindowManager,
    private val screenWidth: Int,
    private val screenHeight: Int,
    private val onDismiss: () -> Unit,
) {
    // View для стрелок
    private val arrowViews = mutableListOf<View>()

    /**
     * Показать стрелки-подсказки.
     */
    fun show() {
        val arrowSize = 48

        // Определяем позиции стрелок (нижняя половина экрана)
        val positions = listOf(
            // Влево
            ArrowPosition(
                x = screenWidth / 6,
                y = screenHeight * 3 / 4,
                rotation = -90f,
                label = "←",
            ),
            // Вправо
            ArrowPosition(
                x = screenWidth * 5 / 6,
                y = screenHeight * 3 / 4,
                rotation = 90f,
                label = "→",
            ),
            // Вверх
            ArrowPosition(
                x = screenWidth / 2,
                y = screenHeight * 3 / 4 - 60,
                rotation = 0f,
                label = "↑",
            ),
            // Вниз
            ArrowPosition(
                x = screenWidth / 2,
                y = screenHeight * 3 / 4 + 60,
                rotation = 180f,
                label = "↓",
            ),
        )

        positions.forEach { pos ->
            val arrow = ImageView(windowManager.context).apply {
                layoutParams = WindowManager.LayoutParams(
                    arrowSize,
                    arrowSize,
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    } else {
                        WindowManager.LayoutParams.TYPE_PHONE
                    },
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = pos.x
                    y = pos.y
                }

                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 32f)
                alpha = 0.5f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                text = pos.label
                rotation = pos.rotation

                // Fade-in анимация
                animate()
                    .alpha(0.5f)
                    .setDuration(200)
                    .start()
            }

            arrowViews.add(arrow)
            windowManager.addView(arrow, arrow.layoutParams)
        }

        // Автозакрытие через 1 секунду
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            dismiss()
        }, 1000)
    }

    /**
     * Скрыть все стрелки.
     */
    fun dismiss() {
        arrowViews.forEach { view ->
            try {
                windowManager.removeView(view)
            } catch (e: Exception) {
                // Уже удалено
            }
        }
        arrowViews.clear()
        onDismiss()
    }

    private data class ArrowPosition(
        val x: Int,
        val y: Int,
        val rotation: Float,
        val label: String,
    )
}
