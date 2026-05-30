package com.demo.randommatrix.presentation.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.demo.randommatrix.R
import com.demo.randommatrix.databinding.ActivityMatrixBinding
import com.demo.randommatrix.presentation.adapter.MatrixAdapter
import com.demo.randommatrix.presentation.viewmodel.MatrixEvent
import com.demo.randommatrix.presentation.viewmodel.MatrixUiState
import com.demo.randommatrix.presentation.viewmodel.MatrixViewModel
import kotlinx.coroutines.launch

/**
 * [MatrixActivity] is responsible for displaying and managing the interactive N x N matrix grid.
 * It observes [MatrixViewModel] to render the current game state and handle user interactions.
 */
class MatrixActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatrixBinding
    private lateinit var matrixAdapter: MatrixAdapter

    /**
     * The [MatrixViewModel] instance scoped to this activity.
     * Manages the business logic and state of the matrix game.
     */
    private val viewModel: MatrixViewModel by viewModels()

    /**
     * The dimensions (N) of the N x N grid.
     */
    private var matrixSize: Int = 0

    /**
     * Initializes the activity, sets up the view binding, and triggers initial matrix generation.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatrixBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matrixSize = intent.getIntExtra(EXTRA_MATRIX_SIZE, DEFAULT_SIZE)

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        // Only init on fresh start, not after config change (ViewModel survives rotation)
        if (savedInstanceState == null) {
            viewModel.initMatrix(matrixSize)
        }
    }

    /**
     * Configures the toolbar with a back button and a title.
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.title_random_matrix)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    /**
     * Initializes the [RecyclerView] with a [GridLayoutManager] and [MatrixAdapter].
     * The column count is dynamically set based on the [matrixSize].
     */
    private fun setupRecyclerView() {
        matrixAdapter = MatrixAdapter { boxId ->
            viewModel.onBoxClicked(boxId)
        }

        binding.rvMatrix.apply {
            // GridLayoutManager with dynamic column count from user input
            layoutManager = GridLayoutManager(this@MatrixActivity, matrixSize)
            adapter = matrixAdapter
            // Disable default animations to avoid flicker during rapid updates
            itemAnimator = null
        }
    }

    /**
     * Sets up coroutine collectors for both the UI state and one-shot events from the [MatrixViewModel].
     * Uses [repeatOnLifecycle] for lifecycle-aware collection.
     */
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect UI state updates
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is MatrixUiState.Loading -> { /* optional loading indicator */ }
                            is MatrixUiState.Active -> renderActiveState(state)
                        }
                    }
                }

                // Collect one-shot events (phase complete toasts, etc.)
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is MatrixEvent.PhaseComplete -> {
                                Toast.makeText(
                                    this@MatrixActivity,
                                    "${event.phase.label} Complete! 🎉",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            is MatrixEvent.GameComplete -> {
                                Toast.makeText(
                                    this@MatrixActivity,
                                    "All phases complete! Restarting… 🔄",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Updates the UI components to reflect the active game state.
     *
     * @param state The current active state containing the matrix data and progress info.
     */
    private fun renderActiveState(state: MatrixUiState.Active) {
        // Update phase label
        binding.tvPhase.text = state.phase.label

        // Update adapter phase for highlighted box coloring
        matrixAdapter.currentPhase = state.phase

        // Update progress counter
        binding.tvCompleted.text = getString(
            R.string.completed_format,
            state.completed,
            state.total
        )

        // Update progress bar (0..total)
        binding.progressBar.max = state.total
        binding.progressBar.progress = state.completed

        // Submit the new list — DiffUtil handles minimal updates
        matrixAdapter.submitList(state.boxes)
    }

    companion object {
        /**
         * Key for passing the matrix size through the intent extras.
         */
        const val EXTRA_MATRIX_SIZE = "extra_matrix_size"

        /**
         * The default size of the matrix if none is specified.
         */
        private const val DEFAULT_SIZE = 5
    }
}
