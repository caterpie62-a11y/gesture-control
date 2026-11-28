package com.gesturecontrol.domain.action

import com.gesturecontrol.domain.action.executor.ActionExecutor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.UUID

/**
 * Модель шага макроса.
 */
data class MacroStep(
    val actionId: String,
    val delayMs: Int,
    val order: Int,
) {
    val action: Action? get() = ActionRegistry.getById(actionId)
}

/**
 * Модель макроса.
 * Максимум 10 шагов.
 */
data class Macro(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New Macro",
    val profileId: String = "default",
    val steps: List<MacroStep> = emptyList(),
) {
    val stepCount: Int get() = steps.size

    /**
     * Валидация макроса (максимум 10 шагов).
     */
    fun isValid(): Boolean {
        return steps.isNotEmpty() && steps.size <= 10
    }
}

/**
 * Макросы (раздел 7.3 ТЗ).
 * Последовательность действий с настраиваемой задержкой.
 */
class MacroExecutor(
    private val executor: ActionExecutor,
) {
    private var currentMacroJob: kotlinx.coroutines.Job? = null

    /**
     * Запустить макрос.
     */
    suspend fun execute(macro: Macro, callback: MacroCallback? = null) {
        if (!macro.isValid()) {
            callback?.onError("Macro has 0 or more than 10 steps")
            return
        }

        callback?.onStarted(macro.id, macro.name)

        try {
            macro.steps.sortedBy { it.order }.forEach { step ->
                // Выполнить действие
                val action = step.action
                if (action != null) {
                    executor.execute(action, object : ActionExecutor.ExecuteCallback {
                        override fun onError(actionId: String, error: String?) {
                            callback?.onStepError(step.order, actionId, error)
                        }

                        override fun onProfileSwitchRequested() {
                            callback?.onProfileSwitchRequested()
                        }
                    })
                }

                // Пауза перед следующим шагом
                if (step.delayMs > 0) {
                    delay(step.delayMs.toLong())
                }
            }

            callback?.onCompleted(macro.id)
        } catch (e: Exception) {
            callback?.onError(e.message)
        }
    }

    /**
     * Остановить выполнение макроса.
     */
    fun cancel() {
        currentMacroJob?.cancel()
    }

    /**
     * Интерфейс callback'ов.
     */
    interface MacroCallback {
        fun onStarted(macroId: String, macroName: String)
        fun onStepError(stepOrder: Int, actionId: String, error: String?)
        fun onProfileSwitchRequested()
        fun onCompleted(macroId: String)
        fun onError(error: String?)
    }
}
