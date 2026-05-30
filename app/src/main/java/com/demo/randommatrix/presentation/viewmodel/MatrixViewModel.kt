package com.demo.randommatrix.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demo.randommatrix.data.model.GamePhase
import com.demo.randommatrix.data.model.MatrixBox
import com.demo.randommatrix.data.repository.MatrixRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** All possible UI states for the Matrix screen */
sealed class MatrixUiState {
    object Loading : MatrixUiState()
    data class Active(
        val boxes: List<MatrixBox>,
        val phase: GamePhase,
        val completed: Int,
        val total: Int
    ) : MatrixUiState()
}

/** One-shot events sent to the UI */
sealed class MatrixEvent {
    data class PhaseComplete(val phase: GamePhase) : MatrixEvent()
    object GameComplete : MatrixEvent()      // All 3 phases done → auto restart
}

class MatrixViewModel(
    private val repository: MatrixRepository = MatrixRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<MatrixUiState>(MatrixUiState.Loading)
    val uiState: StateFlow<MatrixUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<MatrixEvent>()
    val events: SharedFlow<MatrixEvent> = _events.asSharedFlow()

    // Internal mutable game state — never exposed directly
    private var currentBoxes: List<MatrixBox> = emptyList()
    private var currentPhase: GamePhase = GamePhase.PHASE_1
    private var matrixSize: Int = 0
    private var isProcessing = false  // Guard against rapid double-clicks

    /** Called once when the screen opens with the chosen matrix size. */
    fun initMatrix(size: Int) {
        matrixSize = size
        currentPhase = GamePhase.PHASE_1
        currentBoxes = repository.generateMatrix(size)
        highlightNextBox()
    }

    /**
     * Called when the user taps the highlighted (red-bordered) box.
     * Only processes if the tapped id matches the highlighted box and we're not mid-transition.
     */
    fun onBoxClicked(boxId: Int) {
        if (isProcessing) return
        val state = _uiState.value as? MatrixUiState.Active ?: return

        // Safety: only allow clicking the actually-highlighted box
        val highlightedBox = state.boxes.find { it.isHighlighted } ?: return
        if (highlightedBox.id != boxId) return

        isProcessing = true

        viewModelScope.launch {
            // 1. Apply the click — transition this box to completed state
            currentBoxes = repository.applyClick(currentBoxes, boxId, currentPhase)
            emitActiveState()

            // Small delay so user sees the color change before next highlight
            delay(HIGHLIGHT_DELAY_MS)

            // 2. Check if this phase is now complete
            if (repository.isPhaseComplete(currentBoxes, currentPhase)) {
                _events.emit(MatrixEvent.PhaseComplete(currentPhase))
                delay(PHASE_TRANSITION_DELAY_MS)

                when (currentPhase) {
                    GamePhase.PHASE_1 -> {
                        currentPhase = GamePhase.PHASE_2
                        highlightNextBox()
                    }
                    GamePhase.PHASE_2 -> {
                        currentPhase = GamePhase.PHASE_3
                        highlightNextBox()
                    }
                    GamePhase.PHASE_3 -> {
                        // All phases complete — reset and restart
                        _events.emit(MatrixEvent.GameComplete)
                        delay(PHASE_TRANSITION_DELAY_MS)
                        restartGame()
                    }
                }
            } else {
                // 3. Phase still in progress — highlight next random pending box
                highlightNextBox()
            }
            isProcessing = false
        }
    }

    /** Picks a random pending box and sets it as highlighted. */
    private fun highlightNextBox() {
        val nextId = repository.pickRandomPendingBox(currentBoxes, currentPhase)
        if (nextId != null) {
            currentBoxes = repository.highlightBox(currentBoxes, nextId)
            emitActiveState()
        }
    }

    /** Resets grid and restarts from Phase 1. */
    private fun restartGame() {
        currentPhase = GamePhase.PHASE_1
        currentBoxes = repository.resetMatrix(currentBoxes)
        highlightNextBox()
    }

    /** Pushes the current game state to the UI. */
    private fun emitActiveState() {
        val completed = currentBoxes.count { box ->
            // Count boxes that have been acted on in the current phase
            when (currentPhase) {
                GamePhase.PHASE_1 -> box.state != com.demo.randommatrix.data.model.BoxState.DEFAULT
                GamePhase.PHASE_2 -> box.state == com.demo.randommatrix.data.model.BoxState.BLUE
                GamePhase.PHASE_3 -> box.state == com.demo.randommatrix.data.model.BoxState.YELLOW
            }
        }
        _uiState.value = MatrixUiState.Active(
            boxes = currentBoxes.toList(), // defensive copy
            phase = currentPhase,
            completed = completed,
            total = matrixSize * matrixSize
        )
    }

    companion object {
        private const val HIGHLIGHT_DELAY_MS = 200L
        private const val PHASE_TRANSITION_DELAY_MS = 600L
    }
}
