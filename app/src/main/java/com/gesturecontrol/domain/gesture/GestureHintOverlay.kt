package com.gesturecontrol.domain.gesture

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.widget.ImageView
import com.gesturecontrol.util.HapticFeedback

/**
 * GestureHintOverlay — оверлей стрелок-подсказок для режима слепых жестов (раздел 6.4 ТЗ).
 * Отображает полупрозрачные стрелки по краям нижней половины экрана на 1 секунду.
 */
@SuppressLint("ViewConstructor")
class GestureHintOverlay(
    private val windowManager: WindowManager,
    private val screenWidth: Int,
    private val screenHeight: Int,
    private val onDismiss: () -> Unit,
) {
    // View стрелок
    private val hintViews = mutableListOf<View>()
    private val animators = mutableListOf<android.animation.Animator>()

    /**
     * Показать стрелки-подсказки.
     */
    fun show() {
        // Определяем позиции стрелок (нижняя половина экрана)
        val hintSize = 56
        val centerY = screenHeight * 3 / 4

        // Стрелки по 4 направлениям
        val positions = listOf(
            // Влево
            GestureHintPosition(
                x = screenWidth / 6 - hintSize / 2,
                y = centerY,
                rotation = 90f,
                label = "⬅",
            ),
            // Вправо
            GestureHintPosition(
                x = screenWidth * 5 / 6 - hintSize / 2,
                y = centerY,
                rotation = -90f,
                label = "➡",
            ),
            // Вверх
            GestureHintPosition(
                x = screenWidth / 2 - hintSize / 2,
                y = centerY - 80,
                rotation = 0f,
                label = "⬆",
            ),
            // Вниз
            GestureHintPosition(
                x = screenWidth / 2 - hintSize / 2,
                y = centerY + 80,
                rotation = 180f,
                label = "⬇",
            ),
        )

        positions.forEach { pos ->
            val hint = createHintView(pos, hintSize)
            hintViews.add(hint)
            windowManager.addView(hint, hint.layoutParams)
        }

        // Fade-in анимация
        hintViews.forEachIndexed { index, view ->
            view.alpha = 0f
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                view.animate()
                    .alpha(0.5f)
                    .setDuration(200)
                    .setInterpolator(AccelerateInterpolator())
                    .start()
            }, (index * 50).toLong())
        }

        // Автозакрытие через 1 секунду
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            dismiss()
        }, 1000)
    }

    /**
     * Создать View для стрелки-подсказки.
     */
    private fun createHintView(position: GestureHintPosition, size: Int): View {
        val layoutParams = WindowManager.LayoutParams().apply {
            width = size
            height = size
            type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }
            flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.TOP or Gravity.START
            x = position.x
            y = position.y
        }

        return ImageView(windowManager.context).apply {
            this.layoutParams = layoutParams
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 24f)
            alpha = 0f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = position.label
            rotation = position.rotation
        }
    }

    /**
     * Скрыть все стрелки.
     */
    fun dismiss() {
        hintViews.forEach { view ->
            try {
                view.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction {
                        try {
                            windowManager.removeView(view)
                        } catch (e: Exception) {
                            // Уже удалено
                        }
                    }
                    .start()
                animators.add(view.animation)
            } catch (e: Exception) {
                // Уже удалено
            }
        }

        // Очищаем после завершения анимации
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            hintViews.clear()
            onDismiss()
        }, 250)
    }

    /**
     * Показать ripple-эффект в указанной точке.
     */
    fun showRipple(x: Float, y: Float, size: Int = 64) {
        val ripple = View(windowManager.context).apply {
            layoutParams = WindowManager.LayoutParams().apply {
                width = size
                height = size
                type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                format = PixelFormat.TRANSLUCENT
                gravity = Gravity.TOP or Gravity.START
                x = (x - size / 2f).toInt()
                y = (y - size / 2f).toInt()
            }

            setBackgroundColor(Color.argb(100, 211, 47, 47)) // Красный с прозрачностью
            visibility = View.VISIBLE
        }

        windowManager.addView(ripple, ripple.layoutParams)

        // Анимация исчезновения
        ripple.animate()
            .alpha(0f)
            .scaleX(2f)
            .scaleY(2f)
            .setDuration(300)
            .withEndAction {
                try {
                    windowManager.removeView(ripple)
                } catch (e: Exception) {
                    // Уже удалено
                }
            }
            .start()
    }

    private data class GestureHintPosition(
        val x: Int,
        val y: Int,
        val rotation: Float,
        val label: String,
    )
}
