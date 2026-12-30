package com.calthing.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.calthing.app.CalthingApplication
import com.calthing.app.data.repository.CalculatorRepository
import com.calthing.app.data.repository.HistoryRecord
import com.calthing.app.domain.CalcOperator
import com.calthing.app.domain.CalculatorAction
import com.calthing.app.domain.CalculatorEngine
import com.calthing.app.domain.CalculatorError
import com.calthing.app.domain.CalculatorState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class CalculatorUiState(
    val calculator: CalculatorState = CalculatorState(),
    val history: List<HistoryRecord> = emptyList(),
    val isDarkMode: Boolean = true,
    val isHistorySheetOpen: Boolean = false
)

sealed interface CalculatorUiEvent {
    data object ShowHistoryClearedUndo : CalculatorUiEvent
}

class CalculatorViewModel(
    private val repository: CalculatorRepository,
    private val savedStateHandle: SavedStateHandle,
    private val engine: CalculatorEngine = CalculatorEngine()
) : ViewModel() {

    private val calculatorState = MutableStateFlow(restoreState(savedStateHandle))
    private val isHistorySheetOpen = MutableStateFlow(
        savedStateHandle[KEY_HISTORY_OPEN] ?: false
    )

    private var lastClearedSnapshot: List<HistoryRecord> = emptyList()

    private val _events = MutableSharedFlow<CalculatorUiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<CalculatorUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<CalculatorUiState> = combine(
        calculatorState,
        repository.historyRecords,
        repository.isDarkMode,
        isHistorySheetOpen
    ) { calc, history, isDark, sheetOpen ->
        CalculatorUiState(
            calculator = calc,
            history = history,
            isDarkMode = isDark,
            isHistorySheetOpen = sheetOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalculatorUiState(
            calculator = calculatorState.value,
            isHistorySheetOpen = isHistorySheetOpen.value
        )
    )

    fun onAction(action: CalculatorAction) {
        val current = calculatorState.value
        val output = engine.reduce(current, action)
        calculatorState.value = output.state
        persistState(savedStateHandle, output.state)

        output.completedCalculation?.let { completed ->
            viewModelScope.launch {
                repository.saveCalculation(completed)
            }
        }

        if (action is CalculatorAction.RestoreFromHistory) {
            setHistorySheetOpen(false)
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.toggleDarkMode()
        }
    }

    fun setHistorySheetOpen(open: Boolean) {
        isHistorySheetOpen.value = open
        savedStateHandle[KEY_HISTORY_OPEN] = open
    }

    fun clearHistory() {
        viewModelScope.launch {
            val snapshot = repository.clearHistoryWithSnapshot()
            if (snapshot.isNotEmpty()) {
                lastClearedSnapshot = snapshot
                _events.emit(CalculatorUiEvent.ShowHistoryClearedUndo)
            }
        }
    }

    fun undoClearHistory() {
        val snapshot = lastClearedSnapshot
        if (snapshot.isEmpty()) return
        lastClearedSnapshot = emptyList()
        viewModelScope.launch {
            repository.restoreHistory(snapshot)
        }
    }

    private fun persistState(handle: SavedStateHandle, state: CalculatorState) {
        handle[KEY_DISPLAY] = state.displayValue
        handle[KEY_EXPRESSION] = state.expressionPreview
        handle[KEY_ACTIVE_OP] = state.activeOperator?.name
        handle[KEY_ERROR] = state.error?.name
        handle[KEY_JUST_EVAL] = state.isJustEvaluated
        handle[KEY_LEFT_OPERAND] = state.leftOperand?.toPlainString()
        handle[KEY_PENDING_OP] = state.pendingOperator?.name
        handle[KEY_CURRENT_INPUT] = state.currentInput
        handle[KEY_ENTERING_RIGHT] = state.isEnteringRightOperand
        handle[KEY_REPEAT_OPERAND] = state.lastRepeatedOperand?.toPlainString()
        handle[KEY_REPEAT_OP] = state.lastRepeatedOperator?.name
    }

    private fun restoreState(handle: SavedStateHandle): CalculatorState {
        val display: String = handle[KEY_DISPLAY] ?: return CalculatorState()
        val expression: String = handle[KEY_EXPRESSION] ?: ""
        val activeOpName: String? = handle[KEY_ACTIVE_OP]
        val errorName: String? = handle[KEY_ERROR]
        val justEval: Boolean = handle[KEY_JUST_EVAL] ?: false
        val leftStr: String? = handle[KEY_LEFT_OPERAND]
        val pendingOpName: String? = handle[KEY_PENDING_OP]
        val currentInput: String = handle[KEY_CURRENT_INPUT] ?: "0"
        val enteringRight: Boolean = handle[KEY_ENTERING_RIGHT] ?: false
        val repeatStr: String? = handle[KEY_REPEAT_OPERAND]
        val repeatOpName: String? = handle[KEY_REPEAT_OP]

        return CalculatorState(
            displayValue = display,
            expressionPreview = expression,
            activeOperator = activeOpName?.let { runCatching { CalcOperator.valueOf(it) }.getOrNull() },
            error = errorName?.let { runCatching { CalculatorError.valueOf(it) }.getOrNull() },
            isJustEvaluated = justEval,
            leftOperand = leftStr?.let { runCatching { BigDecimal(it) }.getOrNull() },
            pendingOperator = pendingOpName?.let { runCatching { CalcOperator.valueOf(it) }.getOrNull() },
            currentInput = currentInput,
            isEnteringRightOperand = enteringRight,
            lastRepeatedOperand = repeatStr?.let { runCatching { BigDecimal(it) }.getOrNull() },
            lastRepeatedOperator = repeatOpName?.let { runCatching { CalcOperator.valueOf(it) }.getOrNull() }
        )
    }

    companion object {
        private const val KEY_DISPLAY = "calc_display"
        private const val KEY_EXPRESSION = "calc_expression"
        private const val KEY_ACTIVE_OP = "calc_active_op"
        private const val KEY_ERROR = "calc_error"
        private const val KEY_JUST_EVAL = "calc_just_eval"
        private const val KEY_LEFT_OPERAND = "calc_left_operand"
        private const val KEY_PENDING_OP = "calc_pending_op"
        private const val KEY_CURRENT_INPUT = "calc_current_input"
        private const val KEY_ENTERING_RIGHT = "calc_entering_right"
        private const val KEY_REPEAT_OPERAND = "calc_repeat_operand"
        private const val KEY_REPEAT_OP = "calc_repeat_op"
        private const val KEY_HISTORY_OPEN = "calc_history_open"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CalthingApplication
                CalculatorViewModel(
                    repository = app.calculatorRepository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
