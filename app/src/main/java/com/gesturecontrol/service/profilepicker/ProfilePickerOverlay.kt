package com.gesturecontrol.service.profilepicker

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.gesturecontrol.R

/**
 * ProfilePickerOverlay — оверлей выбора профиля (раздел 10.5 ТЗ).
 * Появляется при нажатии кнопки "Профили" в круговом меню.
 */
@SuppressLint("ViewConstructor")
class ProfilePickerOverlay(
    private val context: Context,
    private val profiles: List<com.gesturecontrol.data.local.entity.ProfileEntity>,
    private val onProfileSelected: (profileId: String) -> Unit,
    private val onDismiss: () -> Unit,
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private val layoutParams = WindowManager.LayoutParams().apply {
        width = WindowManager.LayoutParams.MATCH_PARENT
        height = WindowManager.LayoutParams.MATCH_PARENT
        type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }
        flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        format = PixelFormat.TRANSLUCENT
        gravity = Gravity.CENTER
    }

    private val rootLayout: LinearLayout
    private var isShowing = false

    init {
        rootLayout = LayoutInflater.from(context).inflate(R.layout.overlay_profile_picker, null) as LinearLayout

        // Добавляем кнопки профилей
        val profileContainer = rootLayout.findViewById<LinearLayout>(R.id.profile_container)
        profiles.forEach { profile ->
            val button = createProfileButton(profile)
            profileContainer.addView(button)
        }

        // Клик вне области — закрыть
        rootLayout.setOnTouchListener { _, _ ->
            dismiss()
            true
        }
    }

    /**
     * Показать оверлей.
     */
    fun show() {
        windowManager.addView(rootLayout, layoutParams)
        isShowing = true
    }

    /**
     * Закрыть оверлей.
     */
    fun dismiss() {
        if (isShowing) {
            try {
                windowManager.removeView(rootLayout)
            } catch (e: Exception) {
                // Уже удалено
            }
            isShowing = false
            onDismiss()
        }
    }

    /**
     * Создать кнопку профиля.
     */
    private fun createProfileButton(profile: com.gesturecontrol.data.local.entity.ProfileEntity): View {
        return TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(48),
            ).apply {
                setMargins(dpToPx(32), dpToPx(8), dpToPx(32), dpToPx(8))
            }

            setTextSize(16f)
            setTextColor(android.graphics.Color.WHITE)
            background = android.graphics.drawable.GradientDrawable().apply {
                setShape(android.graphics.drawable.GradientDrawable.RECTANGLE)
                setColor(android.graphics.Color.argb(255, 26, 26, 26))
                cornerRadii = floatArrayOf(16f, 16f, 16f, 16f, 0f, 0f, 0f, 0f)
            }
            gravity = Gravity.CENTER
            padding = dpToPx(16)
            text = profile.name

            setOnClickListener {
                onProfileSelected(profile.id)
                dismiss()
            }
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayDensity + 0.5f).toInt()
    }
}
