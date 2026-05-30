package com.demo.randommatrix.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.demo.randommatrix.databinding.ActivityInputBinding
import com.demo.randommatrix.presentation.viewmodel.InputUiState
import com.demo.randommatrix.presentation.viewmodel.InputViewModel
import kotlinx.coroutines.launch

class InputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputBinding
    private val viewModel: InputViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        // Submit on button click
        binding.btnSubmit.setOnClickListener {
            viewModel.onSubmit(binding.etMatrixSize.text.toString())
        }

        // Submit on keyboard "Done" action
        binding.etMatrixSize.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                viewModel.onSubmit(binding.etMatrixSize.text.toString())
                true
            } else false
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            // repeatOnLifecycle ensures collection stops when UI is in background
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is InputUiState.Idle -> {
                            binding.tvError.isVisible = false
                        }
                        is InputUiState.Error -> {
                            binding.tvError.isVisible = true
                            binding.tvError.text = state.message
                        }
                        is InputUiState.Valid -> {
                            binding.tvError.isVisible = false
                            navigateToMatrix(state.size)
                            viewModel.resetState() // Prevent re-navigation on config change
                        }
                    }
                }
            }
        }
    }

    private fun navigateToMatrix(size: Int) {
        val intent = Intent(this, MatrixActivity::class.java).apply {
            putExtra(MatrixActivity.EXTRA_MATRIX_SIZE, size)
        }
        startActivity(intent)
    }
}
