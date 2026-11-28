package com.gesturecontrol.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.gesturecontrol.R
import com.gesturecontrol.domain.action.Macro
import com.gesturecontrol.domain.action.MacroExecutor
import com.gesturecontrol.domain.action.MacroStep
import com.gesturecontrol.domain.action.RadialMenuSlot
import com.gesturecontrol.domain.action.executor.ActionExecutor
import com.gesturecontrol.domain.gesture.GestureConfig
import com.gesturecontrol.domain.gesture.GestureManager
import com.gesturecontrol.domain.gesture.GestureType
import com.gesturecontrol.domain.gesture.SwipeDetector
import com.gesturecontrol.domain.model.RadialMenuConfig
import com.gesturecontrol.data.local.GestureControlDatabase
import com.gesturecontrol.data.datastore.AppPreferences
import com.gesturecontrol.data.repository.ProfileRepositoryImpl
import com.gesturecontrol.presentation.main.MainActivity
import com.gesturecontrol.service.profile.UsageStatsMonitor
import com.gesturecontrol.service.profilepicker.ProfilePickerOverlay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * OverlayService — Foreground Service для управления плавающей кнопкой (раздел 4 ТЗ).
 * Использует WindowManager.TYPE_APPLICATION_OVERLAY для отображения поверх всех приложений.
 */
class OverlayService : BaseForegroundService(), View.OnTouchListener, View.OnGenericMotionEvent, View.OnSystemUiVisibilityChangeListener {

    companion object {
        private const val TAG = "OverlayService"
        private const val FLOATING_BUTTON_TAG = "floating_button"
    }

    // WindowManager для добавления оверлея
    private lateinit var windowManager: WindowManager
    private var floatingButtonView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    // Состояние
    private var isServiceActive = false
    private var isGesturesModeActive = false
    private var isBlindGesturesModeActive = false

    // Radial Menu
    private var radialMenuOverlay: RadialMenuOverlay? = null
    private var isMenuOpen = false

    // Action Executor & Macro
    private val actionExecutor = ActionExecutor(this)
    private val macroExecutor = MacroExecutor(actionExecutor)
    private var macroJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())

    // Gesture Manager (Этап 5)
    private var gestureManager: GestureManager? = null
    private var gestureConfig = GestureConfig.Default

    // UsageStats Monitor (Этап 6)
    private lateinit var usageStatsMonitor: UsageStatsMonitor
    private var profilePickerOverlay: ProfilePickerOverlay? = null
    private var currentProfileId: String? = null

    // Proximity Sensor (Этап 7)
    private var proximitySensorManager: ProximitySensorManager? = null

    // Blacklist (Этап 7)
    private lateinit var blacklistManager: BlacklistManager

    // Haptic Feedback (Этап 7)
    private lateinit var hapticFeedbackManager: HapticFeedbackManager

    // Database (Этап 6)
    private lateinit var gestureControlDatabase: GestureControlDatabase

    // Параметры кнопки
    private var buttonSizePx = (56 * resources.displayDensity + 0.5f).toInt()
    private var buttonX = 0f
    private var buttonY = 0f

    // Touch tracking
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var isDragging = false
    private var lastTapTime = 0L
    private var isLongPressTriggered = false

    // GestureDetector для long press
    private val gestureDetector = GestureDetector(
        this,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                handleLongPress()
            }
        },
    )

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()

        // Инициализация системных интеграций (Этап 7)
        hapticFeedbackManager = HapticFeedbackManager(this)
        blacklistManager = BlacklistManager(this, AppPreferences(this))
        gestureControlDatabase = GestureControlDatabase.getInstance(this)

        proximitySensorManager = ProximitySensorManager(
            context = this,
            callback = object : ProximitySensorManager.ProximityCallback {
                override fun onProximityLocked() {
                    Log.d(TAG, "Proximity sensor: locked")
                    isGesturesModeActive = false
                    setGesturesModeActive(false)
                }

                override fun onProximityUnlocked() {
                    Log.d(TAG, "Proximity sensor: unlocked")
                }
            },
        )

        val profileRepository = ProfileRepositoryImpl(
            profileDao = gestureControlDatabase.profileDao(),
            gestureActionDao = gestureControlDatabase.gestureActionDao(),
            menuSlotDao = gestureControlDatabase.menuSlotDao(),
            macroDao = gestureControlDatabase.macroDao(),
        )
        usageStatsMonitor = UsageStatsMonitor(this, profileRepository)
        initGestureManager()
        initUsageStatsMonitoring()
        Log.d(TAG, "Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isServiceActive) {
            startForegroundService()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        removeFloatingButton()
        closeMenu()
        macroJob?.cancel()
        serviceScope.cancel()
        gestureManager?.setGesturesModeActive(false)
        gestureManager = null
        proximitySensorManager?.destroy()
        proximitySensorManager = null
        usageStatsMonitor.stopMonitoring()
        profilePickerOverlay?.dismiss()
        isServiceActive = false
        Log.d(TAG, "Service destroyed")
    }

    // ---- UsageStats Monitor (Этап 6) ----

    private fun initUsageStatsMonitoring() {
        usageStatsMonitor.startMonitoring()
        usageStatsMonitor.activeProfileId.collect { profileId ->
            if (profileId != null) {
                currentProfileId = profileId
                Log.d(TAG, "Active profile changed: $profileId")
                // TODO: [Этап 6] Загрузка действий профиля
            }
        }
    }

    /**
     * Показать ProfilePickerOverlay.
     */
    fun showProfilePicker(profiles: List<com.gesturecontrol.data.local.entity.ProfileEntity>) {
        profilePickerOverlay = ProfilePickerOverlay(
            context = this,
            profiles = profiles,
            onProfileSelected = { profileId ->
                currentProfileId = profileId
                usageStatsMonitor.setActiveProfile(profileId)
                Log.d(TAG, "Profile selected: $profileId")
                // TODO: [Этап 6] Загрузка действий профиля
            },
            onDismiss = { profilePickerOverlay = null },
        )
        profilePickerOverlay?.show()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---- Touch handling ----

    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        event ?: return false

        // Проверка чёрного списка (Этап 7)
        val currentForegroundPackage = usageStatsMonitor.currentForegroundPackage.value
        if (currentForegroundPackage != null && blacklistManager.isBlacklisted(currentForegroundPackage)) {
            return false // Полная блокировка в чёрном списке
        }

        // Проверка датчика приближения (Этап 7)
        if (proximitySensorManager?.isLocked() == true) {
            return false // Блокировка при перекрытии датчика
        }

        // Обновляем позицию кнопки при перетаскивании
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchStartX = event.rawX
                touchStartY = event.rawY
                isDragging = false
                isLongPressTriggered = false
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.rawX - touchStartX
                val deltaY = event.rawY - touchStartY

                if (Math.abs(deltaX) > 10 || Math.abs(deltaY) > 10) {
                    isDragging = true
                    updateButtonPosition(event.rawX, event.rawY)
                    // Отменяем long press если开始了 перетаскивание
                    isLongPressTriggered = false
                }
            }
            MotionEvent.ACTION_UP -> {
                if (!isDragging && !isLongPressTriggered) {
                    handleTap()
                }
                isDragging = false
            }
        }

        // Обрабатываем жесты
        gestureDetector.onTouchEvent(event)

        // Если режим жестов активен — обрабатываем свайпы
        if (isGesturesModeActive || isBlindGesturesModeActive) {
            gestureManager?.onTouchEvent(event)?.let { swiped ->
                if (swiped) {
                    // Показываем ripple в точке жеста
                    showRippleAt(event.rawX, event.rawY)
                    return@onTouch true // Не обрабатываем дальше
                }
            }
        }

        return true
    }

    override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
        // Для future use (stylus, etc.)
        return false
    }

    override fun onSystemUiVisibilityChange(visibility: Int) {
        // Handle UI visibility changes
    }

    // ---- Private methods ----

    private fun startForegroundService() {
        val notification = createNotification()
        startForeground(BaseForegroundService.NOTIFICATION_ID, notification)
        isServiceActive = true

        showFloatingButton()
        Log.d(TAG, "Foreground service started")
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, BaseForegroundService.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Overlay is active")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BaseForegroundService.CHANNEL_ID,
                getString(R.string.app_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Required for overlay button"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    // ---- Gesture Manager (Этап 5) ----

    private fun initGestureManager() {
        gestureManager = GestureManager(this, object : SwipeDetector.SwipeCallback {
            override fun onGestureDetected(gesture: GestureType) {
                serviceScope.launch {
                    executeGesture(gesture)
                }
            }
        })
    }

    /**
     * Выполнить действие жеста в зависимости от активного профиля.
     */
    private suspend fun executeGesture(gesture: GestureType) {
        // Проверка чёрного списка (Этап 7)
        val currentForegroundPackage = usageStatsMonitor.currentForegroundPackage.value
        if (currentForegroundPackage != null && blacklistManager.isBlacklisted(currentForegroundPackage)) {
            Log.d(TAG, "Gesture blocked: app in blacklist")
            return
        }

        // Виброотклик (Этап 7)
        hapticFeedbackManager.vibrateMedium()

        // Определяем текущий активный профиль
        val activeProfileId = "default" // TODO: [Этап 6] Реальная логика определения

        // Выполняем действие из конфига профиля
        // TODO: [Этап 6] Получение gesture_actions из БД и выполнение
        Log.d(TAG, "Gesture detected: $gesture for profile: $activeProfileId")
    }

    /**
     * Обновить конфигурацию жестов.
     */
    fun updateGestureConfig(newConfig: GestureConfig) {
        gestureConfig = newConfig
        gestureManager?.updateConfig(newConfig)
    }

    /**
     * Показать ripple-эффект в точке жеста.
     */
    fun showRippleAt(x: Float, y: Float) {
        gestureManager?.showRippleAt(x, y)
    }

    /**
     * Обновить конфигурацию жестов.
     */
    fun updateGestureConfig(newConfig: GestureConfig) {
        gestureConfig = newConfig
        gestureManager?.updateConfig(newConfig)
    }

    /**
     * Обновить режим виброотклика (Этап 7).
     */
    fun updateHapticMode(mode: HapticFeedbackManager.HapticMode) {
        hapticFeedbackManager = HapticFeedbackManager(this)
        hapticFeedbackManager.setMode(mode)
    }

    /**
     * Обновить состояние датчика приближения (Этап 7).
     */
    fun updateProximityEnabled(enabled: Boolean) {
        proximitySensorManager?.setEnabled(enabled)
    }

    /**
     * Обновить состояние режима жестов.
     */
    fun setGesturesModeActive(active: Boolean) {
        isGesturesModeActive = active
        gestureManager?.setGesturesModeActive(active)
    }

    /**
     * Включить/выключить режим слепых жестов.
     */
    fun setBlindGesturesModeActive(active: Boolean) {
        isBlindGesturesModeActive = active
        gestureManager?.setBlindModeActive(active)
    }

    private fun showFloatingButton() {
        if (floatingButtonView != null) return

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        layoutParams = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            type = windowType
            flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
            invertTouchState = false
        }

        floatingButtonView = createFloatingButtonView()
        floatingButtonView?.setOnTouchListener(this)
        floatingButtonView?.setOnGenericMotionEventListener(this)
        floatingButtonView?.setOnSystemUiVisibilityChangeListener(this)

        windowManager.addView(floatingButtonView, layoutParams)
    }

    private fun removeFloatingButton() {
        floatingButtonView?.let { view ->
            windowManager.removeView(view)
            floatingButtonView = null
        }
        layoutParams = null
    }

    private fun createFloatingButtonView(): View {
        return LayoutInflater.from(this).inflate(R.layout.view_floating_button, null).apply {
            setPadding(0, 0, 0, 0)

            // Находим элементы из layout
            val containerView = findViewById<View>(R.id.container_view)
            val iconView = findViewById<ImageView>(R.id.icon_view)
            val statusIndicator = findViewById<View>(R.id.status_indicator)

            // Настройка фона кнопки
            containerView.background = createButtonBackground()

            // Настройка иконки
            iconView.setImageResource(android.R.drawable.ic_menu_mylocation)
            iconView.setColorFilter(android.graphics.Color.WHITE)

            // Настройка индикатора статуса
            statusIndicator.background = createStatusRing()
            statusIndicator.visibility = View.GONE

            // Размеры
            val sizePx = (56 * resources.displayDensity + 0.5f).toInt()
            containerView.layoutParams = ViewGroup.LayoutParams(sizePx, sizePx)
        }
    }

    private fun updateButtonPosition(rawX: Float, rawY: Float) {
        layoutParams?.let { params ->
            // Учитываем смещение касания
            params.x = (rawX - buttonSizePx / 2).toInt()
            params.y = (rawY - buttonSizePx / 2).toInt()
            windowManager.updateViewLayout(floatingButtonView, params)
        }
    }

    private fun handleTap() {
        val currentTime = System.currentTimeMillis()

        // Двойной тап
        if (currentTime - lastTapTime < 300) {
            handleDoubleClick()
            lastTapTime = 0
            return
        }

        lastTapTime = currentTime

        // Одиночный тап с задержкой
        postDelayed({
            if (lastTapTime == currentTime && currentTime - lastTapTime < 300) {
                handleSingleTap()
            }
        }, 300)
    }

    /**
     * Обработка долгого нажатия — открытие кругового меню.
     */
    private fun handleLongPress() {
        if (isMenuOpen) {
            closeMenu()
        } else {
            openMenu()
        }
    }

    private fun openMenu() {
        if (isMenuOpen) return

        // Создаём слоты меню
        val menuSlots = listOf(
            RadialMenuSlot(id = "back", actionId = "nav_back", order = 0),
            RadialMenuSlot(id = "volume_down", actionId = "media_volume_down", order = 1),
            RadialMenuSlot(id = "volume_up", actionId = "media_volume_up", order = 2),
            RadialMenuSlot(id = "home", actionId = "nav_home", order = 3),
            RadialMenuSlot(id = "play_pause", actionId = "media_play", order = 4),
            RadialMenuSlot.Profiles,
        )

        radialMenuOverlay = RadialMenuOverlay(
            context = this,
            slots = menuSlots,
            config = RadialMenuConfig.Default,
            callbacks = object : RadialMenuOverlay.RadialMenuCallbacks {
                override fun onSlotClicked(slot: RadialMenuSlot) {
                    serviceScope.launch {
                        slot.action?.let { actionExecutor.execute(it) }
                    }
                }

                override fun onMenuDismissed() {
                    isMenuOpen = false
                }
            },
        )

        // Показываем меню в позиции кнопки
        radialMenuOverlay?.show(buttonX + buttonSizePx / 2, buttonY + buttonSizePx / 2)
        isMenuOpen = true
    }

    private fun closeMenu() {
        radialMenuOverlay?.dismiss()
        radialMenuOverlay = null
        isMenuOpen = false
    }

    /**
     * Выполнить макрос.
     */
    private fun executeMacro(macro: Macro) {
        macroJob?.cancel()
        macroJob = serviceScope.launch {
            macroExecutor.execute(macro, object : MacroExecutor.MacroCallback {
                override fun onStarted(macroId: String, macroName: String) {
                    Log.d(TAG, "Macro started: $macroName")
                }

                override fun onStepError(stepOrder: Int, actionId: String, error: String?) {
                    Log.e(TAG, "Macro step error [$stepOrder]: $error")
                }

                override fun onProfileSwitchRequested() {
                    Log.d(TAG, "Macro: profile switch requested")
                }

                override fun onCompleted(macroId: String) {
                    Log.d(TAG, "Macro completed: $macroId")
                }

                override fun onError(error: String?) {
                    Log.e(TAG, "Macro error: $error")
                }
            })
        }
    }

    private fun handleSingleTap() {
        // Виброотклик (Этап 7)
        hapticFeedbackManager.vibrateShort()

        // Переключение режима жестов
        isGesturesModeActive = !isGesturesModeActive
        setGesturesModeActive(isGesturesModeActive)
        updateStatusIndicator()
    }

    private fun handleDoubleClick() {
        // Виброотклик (Этап 7)
        hapticFeedbackManager.vibrateShort()

        // Режим слепых жестов
        isBlindGesturesModeActive = !isBlindGesturesModeActive
        setBlindGesturesModeActive(isBlindGesturesModeActive)
        if (isBlindGesturesModeActive) {
            showGestureHints()
            postDelayed({ isBlindGesturesModeActive = false }, 1000)
        }
    }

    private fun handleLongPress() {
        // Открытие кругового меню
        // TODO: [Этап 3] Открытие RadialMenu
    }

    private fun updateStatusIndicator() {
        floatingButtonView?.findViewById<View>(R.id.status_indicator)?.visibility =
            if (isGesturesModeActive) View.VISIBLE else View.GONE
    }

    private fun showGestureHints() {
        // Показываем стрелки-подсказки на 1 секунду
        // TODO: [Этап 5] Реализация режима слепых жестов
    }

    private fun createButtonBackground(): android.graphics.drawable.Drawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(android.graphics.Color.argb(204, 211, 47, 47)) // 80% alpha, red
            setStroke(4, android.graphics.Color.rgb(211, 47, 47))
        }
    }

    private fun createStatusRing(): android.graphics.drawable.Drawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(android.graphics.Color.TRANSPARENT)
            setStroke(3, android.graphics.Color.YELLOW)
        }
    }

    // Магнитное прилипание к краям
    private fun snapToEdge() {
        val windowMetrics = windowManager.currentWindowMetrics
        val bounds = windowMetrics.bounds
        val overlap = (buttonSizePx * 0.3f).toInt() // 30% overlap

        val buttonCenterX = layoutParams?.x?.plus(buttonSizePx / 2) ?: 0
        val buttonCenterY = layoutParams?.y?.plus(buttonSizePx / 2) ?: 0

        val distLeft = buttonCenterX - bounds.left
        val distRight = bounds.right - buttonCenterX
        val distTop = buttonCenterY - bounds.top
        val distBottom = bounds.bottom - buttonCenterY

        val minDist = listOf(distLeft, distRight, distTop, distBottom).minOrNull() ?: 0f

        var targetX = layoutParams?.x ?: 0
        var targetY = layoutParams?.y ?: 0

        when (minDist) {
            distLeft -> targetX = bounds.left + buttonSizePx / 2 - overlap
            distRight -> targetX = bounds.right - buttonSizePx / 2 + overlap
            distTop -> targetY = bounds.top + buttonSizePx / 2 - overlap
            distBottom -> targetY = bounds.bottom - buttonSizePx / 2 + overlap
        }

        // Анимация
        animateButtonPosition(targetX, targetY)
    }

    private fun animateButtonPosition(targetX: Int, targetY: Int) {
        val startX = layoutParams?.x ?: 0
        val startY = layoutParams?.y ?: 0
        val duration = 200L

        val interpolator = android.view.animation.OvershootInterpolator(0.6f)

        android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration
            interpolator = interpolator
            addUpdateListener { animator ->
                val fraction = animator.animatedValue as Float
                val newX = startX + (targetX - startX) * fraction
                val newY = startY + (targetY - startY) * fraction
                layoutParams?.x = newX.toInt()
                layoutParams?.y = newY.toInt()
                floatingButtonView?.let {
                    windowManager.updateViewLayout(it, layoutParams)
                }
            }
            start()
        }
    }
}
