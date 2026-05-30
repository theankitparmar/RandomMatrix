package com.demo.randommatrix.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class InputUiState {
    object Idle : InputUiState()
    data class Error(val message: String) : InputUiState()
    data class Valid(val size: Int) : InputUiState()
}

class InputViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<InputUiState>(InputUiState.Idle)
    val uiState: StateFlow<InputUiState> = _uiState.asStateFlow()

    fun onSubmit(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = InputUiState.Error("Please enter a matrix size")
            return
        }
        val size = trimmed.toIntOrNull()
        when {
            size == null -> _uiState.value = InputUiState.Error("Enter a valid number")
            size < MIN_SIZE -> _uiState.value = InputUiState.Error("Minimum size is $MIN_SIZE")
            size > MAX_SIZE -> _uiState.value = InputUiState.Error("Maximum size is $MAX_SIZE")
            else -> _uiState.value = InputUiState.Valid(size)
        }
    }

    fun resetState() {
        _uiState.value = InputUiState.Idle
    }

    companion object {
        const val MIN_SIZE = 2
        const val MAX_SIZE = 10
    }
}
