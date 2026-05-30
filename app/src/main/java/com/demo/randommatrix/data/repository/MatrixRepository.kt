package com.demo.randommatrix.data.repository

import com.demo.randommatrix.data.model.BoxState
import com.demo.randommatrix.data.model.GamePhase
import com.demo.randommatrix.data.model.MatrixBox

/**
 * Repository that manages the matrix grid state and game logic.
 * All game logic lives here, keeping the ViewModel thin and testable.
 */
class MatrixRepository {

    /**
     * Generates a fresh N×N matrix with all boxes in DEFAULT state.
     */
    fun generateMatrix(size: Int): List<MatrixBox> {
        return List(size * size) { index -> MatrixBox(id = index) }
    }

    /**
     * Picks a random box index that hasn't yet been converted for the given phase.
     * Returns null if all boxes are already converted (phase complete).
     *
     * @param boxes  Current list of boxes
     * @param phase  The current game phase determines which state is "pending"
     * @param excludeId The currently highlighted box to avoid re-selecting it immediately
     */
    fun pickRandomPendingBox(
        boxes: List<MatrixBox>,
        phase: GamePhase,
        excludeId: Int = -1
    ): Int? {
        val pendingState = pendingStateForPhase(phase)
        val candidates = boxes
            .filter { it.state == pendingState && it.id != excludeId }
        return if (candidates.isEmpty()) null else candidates.random().id
    }

    /**
     * Applies a click on the highlighted box: transitions its state to the
     * completed state for the current phase. Returns the updated list.
     */
    fun applyClick(boxes: List<MatrixBox>, clickedId: Int, phase: GamePhase): List<MatrixBox> {
        val completedState = completedStateForPhase(phase)
        return boxes.map { box ->
            when {
                box.id == clickedId -> box.copy(
                    state = completedState,
                    isHighlighted = false,
                    isClickable = false
                )
                else -> box.copy(isHighlighted = false, isClickable = false)
            }
        }
    }

    /**
     * Sets the highlighted (next-to-click) box. Only that box is clickable.
     */
    fun highlightBox(boxes: List<MatrixBox>, highlightId: Int): List<MatrixBox> {
        return boxes.map { box ->
            box.copy(
                isHighlighted = box.id == highlightId,
                isClickable = box.id == highlightId
            )
        }
    }

    /**
     * Checks if all boxes have been converted for the given phase.
     */
    fun isPhaseComplete(boxes: List<MatrixBox>, phase: GamePhase): Boolean {
        val completedState = completedStateForPhase(phase)
        return boxes.all { it.state == completedState }
    }

    /**
     * Resets all boxes to DEFAULT state (called after Phase 3 completes).
     */
    fun resetMatrix(boxes: List<MatrixBox>): List<MatrixBox> {
        return boxes.map { it.copy(state = BoxState.DEFAULT, isHighlighted = false, isClickable = false) }
    }

    /** The "not yet converted" state for each phase — i.e., what we're looking for to highlight. */
    private fun pendingStateForPhase(phase: GamePhase): BoxState = when (phase) {
        GamePhase.PHASE_1 -> BoxState.DEFAULT
        GamePhase.PHASE_2 -> BoxState.GREEN
        GamePhase.PHASE_3 -> BoxState.BLUE
    }

    /** The state a box transitions TO when clicked in each phase. */
    private fun completedStateForPhase(phase: GamePhase): BoxState = when (phase) {
        GamePhase.PHASE_1 -> BoxState.GREEN
        GamePhase.PHASE_2 -> BoxState.BLUE
        GamePhase.PHASE_3 -> BoxState.YELLOW
    }
}
