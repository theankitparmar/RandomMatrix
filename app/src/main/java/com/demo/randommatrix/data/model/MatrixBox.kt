package com.demo.randommatrix.data.model

/**
 * Represents a single cell in the matrix grid.
 * @param id Unique index (0 to N*N - 1)
 * @param state Current visual state of the box
 * @param isHighlighted True when this box has the red border (next to be clicked)
 * @param isClickable True only for the currently highlighted box
 */
data class MatrixBox(
    val id: Int,
    val state: BoxState = BoxState.DEFAULT,
    val isHighlighted: Boolean = false,
    val isClickable: Boolean = false
)

/**
 * Sealed class representing every visual state a box can be in.
 * Phase transitions: DEFAULT → GREEN → BLUE → YELLOW → reset to DEFAULT
 */
sealed class BoxState {
    object DEFAULT : BoxState()   // White bg, gray border
    object GREEN : BoxState()     // Completed in Phase 1
    object BLUE : BoxState()      // Completed in Phase 2
    object PURPLE : BoxState()    // Mid-phase Purple (shown in design for partial phase 1)
    object YELLOW : BoxState()    // Completed in Phase 3
}

/**
 * Represents which phase of the game we're in.
 */
enum class GamePhase(val phaseNumber: Int, val label: String) {
    PHASE_1(1, "Phase 1"),  // WHITE → GREEN
    PHASE_2(2, "Phase 2"),  // GREEN → BLUE
    PHASE_3(3, "Phase 3")   // BLUE → YELLOW
}
