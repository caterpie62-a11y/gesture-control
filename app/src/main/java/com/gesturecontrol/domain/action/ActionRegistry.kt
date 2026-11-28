package com.gesturecontrol.domain.action

import android.graphics.Rect
import com.gesturecontrol.domain.model.FloatingButtonConfig

/**
 * Единый реестр действий (раздел 7.2 ТЗ).
 * Все действия централизованно регистрируются здесь.
 */
object ActionRegistry {

    // ---- Системные действия ----
    val BRIGHTNESS_UP = SystemAction(
        id = "brightness_up",
        label = "brightness_up",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val BRIGHTNESS_DOWN = SystemAction(
        id = "brightness_down",
        label = "brightness_down",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val FLASHLIGHT_ON = SystemAction(
        id = "flashlight_on",
        label = "action_flashlight",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val FLASHLIGHT_OFF = SystemAction(
        id = "flashlight_off",
        label = "action_flashlight",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val SCREEN_LOCK = SystemAction(
        id = "screen_lock",
        label = "action_lock",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val SCREENSHOT = SystemAction(
        id = "screenshot",
        label = "action_screenshot",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val NOTIFICATION_PANEL = SystemAction(
        id = "notification_panel",
        label = "action_notification_panel",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val QUICK_SETTINGS = SystemAction(
        id = "quick_settings",
        label = "action_notification_panel",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val DO_NOT_DISTURB = SystemAction(
        id = "do_not_disturb",
        label = "settings_proximity_sensor",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    val ROTATE_SCREEN = SystemAction(
        id = "rotate_screen",
        label = "settings_gestures",
        category = ActionCategory.SYSTEM,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    // ---- Медиа-действия ----
    val MEDIA_PLAY = MediaAction(
        id = "media_play",
        label = "action_play_pause",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.PLAY,
    )

    val MEDIA_PAUSE = MediaAction(
        id = "media_pause",
        label = "action_play_pause",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.PAUSE,
    )

    val MEDIA_NEXT = MediaAction(
        id = "media_next",
        label = "action_volume_up",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.NEXT,
    )

    val MEDIA_PREVIOUS = MediaAction(
        id = "media_previous",
        label = "action_volume_down",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.PREVIOUS,
    )

    val MEDIA_SKIP_FORWARD = MediaAction(
        id = "media_skip_forward",
        label = "action_volume_up",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.SKIP_FORWARD,
    )

    val MEDIA_SKIP_BACKWARD = MediaAction(
        id = "media_skip_backward",
        label = "action_volume_down",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.SKIP_BACKWARD,
    )

    val MEDIA_VOLUME_UP = MediaAction(
        id = "media_volume_up",
        label = "action_volume_up",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.VOLUME_UP,
    )

    val MEDIA_VOLUME_DOWN = MediaAction(
        id = "media_volume_down",
        label = "action_volume_down",
        category = ActionCategory.MEDIA,
        iconRes = android.R.drawable.ic_menu_mylocation,
        mediaCommand = MediaCommand.VOLUME_DOWN,
    )

    // ---- Навигационные действия ----
    val NAV_BACK = NavigationAction(
        id = "nav_back",
        label = "action_back",
        category = ActionCategory.NAVIGATION,
        iconRes = android.R.drawable.ic_menu_revert,
        navCommand = NavCommand.BACK,
    )

    val NAV_HOME = NavigationAction(
        id = "nav_home",
        label = "action_home",
        category = ActionCategory.NAVIGATION,
        iconRes = android.R.drawable.ic_menu_mylocation,
        navCommand = NavCommand.HOME,
    )

    val NAV_RECENT = NavigationAction(
        id = "nav_recent",
        label = "action_home",
        category = ActionCategory.NAVIGATION,
        iconRes = android.R.drawable.ic_menu_mylocation,
        navCommand = NavCommand.RECENT,
    )

    val NAV_SWITCH_APP = NavigationAction(
        id = "nav_switch_app",
        label = "settings_blacklist",
        category = ActionCategory.NAVIGATION,
        iconRes = android.R.drawable.ic_menu_mylocation,
        navCommand = NavCommand.SWITCH_APP,
    )

    // ---- Профили ----
    val SWITCH_PROFILE = ProfileAction(
        id = "switch_profile",
        label = "action_profiles",
        category = ActionCategory.PROFILES,
        iconRes = android.R.drawable.ic_menu_mylocation,
    )

    // ---- Запуск приложения ----
    // (создаётся динамически)

    /**
     * Получить все действия по категории.
     */
    fun getActionsByCategory(category: ActionCategory): List<Action> {
        return allActions.filter { it.category == category }
    }

    /**
     * Получить действие по ID.
     */
    fun getById(id: String): Action? {
        return allActions.find { it.id == id }
    }

    /**
     * Создать действие запуска приложения.
     */
    fun createLaunchAppAction(
        packageName: String,
        appName: String,
        iconRes: Int,
    ): LaunchAppAction {
        return LaunchAppAction(
            id = "launch_$packageName",
            label = appName,
            category = ActionCategory.LAUNCH_APP,
            iconRes = iconRes,
            packageName = packageName,
        )
    }

    private val allActions: List<Action>
        get() = listOf(
            BRIGHTNESS_UP,
            BRIGHTNESS_DOWN,
            FLASHLIGHT_ON,
            FLASHLIGHT_OFF,
            SCREEN_LOCK,
            SCREENSHOT,
            NOTIFICATION_PANEL,
            QUICK_SETTINGS,
            DO_NOT_DISTURB,
            ROTATE_SCREEN,
            MEDIA_PLAY,
            MEDIA_PAUSE,
            MEDIA_NEXT,
            MEDIA_PREVIOUS,
            MEDIA_SKIP_FORWARD,
            MEDIA_SKIP_BACKWARD,
            MEDIA_VOLUME_UP,
            MEDIA_VOLUME_DOWN,
            NAV_BACK,
            NAV_HOME,
            NAV_RECENT,
            NAV_SWITCH_APP,
            SWITCH_PROFILE,
        )
}

/**
 * Базовый класс действия.
 */
sealed class Action(
    val id: String,
    val label: String,
    val category: ActionCategory,
    val iconRes: Int,
)

/**
 * Системное действие.
 */
data class SystemAction(
    override val id: String,
    override val label: String,
    override val category: ActionCategory,
    override val iconRes: Int,
) : Action(id, label, category, iconRes)

/**
 * Медиа-действие.
 */
data class MediaAction(
    override val id: String,
    override val label: String,
    override val category: ActionCategory,
    override val iconRes: Int,
    val mediaCommand: MediaCommand,
) : Action(id, label, category, iconRes)

/**
 * Навигационное действие.
 */
data class NavigationAction(
    override val id: String,
    override val label: String,
    override val category: ActionCategory,
    override val iconRes: Int,
    val navCommand: NavCommand,
) : Action(id, label, category, iconRes)

/**
 * Действие переключения профиля.
 */
data class ProfileAction(
    override val id: String,
    override val label: String,
    override val category: ActionCategory,
    override val iconRes: Int,
) : Action(id, label, category, iconRes)

/**
 * Действие запуска приложения.
 */
data class LaunchAppAction(
    override val id: String,
    override val label: String,
    override val category: ActionCategory,
    override val iconRes: Int,
    val packageName: String,
) : Action(id, label, category, iconRes)

enum class ActionCategory {
    SYSTEM,
    MEDIA,
    NAVIGATION,
    LAUNCH_APP,
    PROFILES,
}

enum class MediaCommand {
    PLAY,
    PAUSE,
    NEXT,
    PREVIOUS,
    SKIP_FORWARD,
    SKIP_BACKWARD,
    VOLUME_UP,
    VOLUME_DOWN,
}

enum class NavCommand {
    BACK,
    HOME,
    RECENT,
    SWITCH_APP,
}
