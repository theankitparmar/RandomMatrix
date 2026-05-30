package com.demo.randommatrix.simpleMatrixDemo

/**
 * Represents the current visual state of a box in the grid.
 */
enum class BoxState {
    DEFAULT, // White/Gray
    GREEN,   // Phase 1 result
    BLUE,    // Phase 2 result
    YELLOW   // Phase 3 result
}

/**
 * Represents the current phase of the game.
 */
enum class GamePhase(val label: String) {
    PHASE_1("Phase 1"),
    PHASE_2("Phase 2"),
    PHASE_3("Phase 3")
}

/**
 * Simple data class for each item in the grid.
 */
data class DemoMatrixBox(
    val id: Int,
    var state: BoxState = BoxState.DEFAULT,
    var isHighlighted: Boolean = false
)
