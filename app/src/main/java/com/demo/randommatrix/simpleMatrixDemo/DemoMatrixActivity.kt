package com.demo.randommatrix.simpleMatrixDemo

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.demo.randommatrix.R
import com.demo.randommatrix.databinding.ActivityMatrixBinding
import kotlin.random.Random

/**
 * A simplified "all-in-one" Activity for the demo.
 * Logic is handled directly here to avoid ViewModel/Clean Architecture complexities.
 */
class DemoMatrixActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatrixBinding
    private lateinit var adapter: DemoMatrixAdapter

    private var matrixSize: Int = 5
    private var boxes = mutableListOf<DemoMatrixBox>()
    private var currentPhase = GamePhase.PHASE_1
    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatrixBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matrixSize = intent.getIntExtra("extra_matrix_size", 5)

        setupToolbar()
        setupRecyclerView()
        initGame()
        updateUi()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        supportActionBar?.title = "Simple Matrix Demo"
    }

    private fun initGame() {
        boxes.clear()
        val total = matrixSize * matrixSize
        for (i in 0 until total) {
            boxes.add(DemoMatrixBox(id = i))
        }
        currentPhase = GamePhase.PHASE_1
        highlightRandomBox()
    }

    private fun setupRecyclerView() {
        adapter = DemoMatrixAdapter(boxes) { boxId ->
            onBoxClicked(boxId)
        }
        binding.rvMatrix.layoutManager = GridLayoutManager(this, matrixSize)
        binding.rvMatrix.adapter = adapter
        binding.rvMatrix.itemAnimator = null
    }

    private fun onBoxClicked(boxId: Int) {
        if (isProcessing) return

        val box = boxes.find { it.id == boxId } ?: return
        if (!box.isHighlighted) return

        isProcessing = true
        
        // 1. Update state of clicked box
        box.state = when (currentPhase) {
            GamePhase.PHASE_1 -> BoxState.GREEN
            GamePhase.PHASE_2 -> BoxState.BLUE
            GamePhase.PHASE_3 -> BoxState.YELLOW
        }
        box.isHighlighted = false
        
        adapter.updateData(ArrayList(boxes)) // Simple "copy and notify"
        updateUi()

        // 2. Short delay before next step (mimicking the original flow)
        Handler(Looper.getMainLooper()).postDelayed({
            checkPhaseCompletion()
            isProcessing = false
        }, 200)
    }

    private fun checkPhaseCompletion() {
        val allCompleted = boxes.all { box ->
            when (currentPhase) {
                GamePhase.PHASE_1 -> box.state != BoxState.DEFAULT
                GamePhase.PHASE_2 -> box.state == BoxState.BLUE
                GamePhase.PHASE_3 -> box.state == BoxState.YELLOW
            }
        }

        if (allCompleted) {
            Toast.makeText(this, "${currentPhase.label} Complete!", Toast.LENGTH_SHORT).show()
            
            Handler(Looper.getMainLooper()).postDelayed({
                moveToNextPhase()
            }, 600)
        } else {
            highlightRandomBox()
        }
    }

    private fun moveToNextPhase() {
        when (currentPhase) {
            GamePhase.PHASE_1 -> {
                currentPhase = GamePhase.PHASE_2
                highlightRandomBox()
            }
            GamePhase.PHASE_2 -> {
                currentPhase = GamePhase.PHASE_3
                highlightRandomBox()
            }
            GamePhase.PHASE_3 -> {
                Toast.makeText(this, "Game Over! Restarting...", Toast.LENGTH_SHORT).show()
                resetGame()
            }
        }
        updateUi()
    }

    private fun highlightRandomBox() {
        // Find boxes that haven't reached the current phase's target state yet
        val pendingBoxes = boxes.filter { box ->
            when (currentPhase) {
                GamePhase.PHASE_1 -> box.state == BoxState.DEFAULT
                GamePhase.PHASE_2 -> box.state == BoxState.GREEN
                GamePhase.PHASE_3 -> box.state == BoxState.BLUE
            }
        }

        if (pendingBoxes.isNotEmpty()) {
            val nextBox = pendingBoxes[Random.nextInt(pendingBoxes.size)]
            nextBox.isHighlighted = true
            adapter.updateData(ArrayList(boxes))
        }
    }

    private fun resetGame() {
        for (box in boxes) {
            box.state = BoxState.DEFAULT
            box.isHighlighted = false
        }
        currentPhase = GamePhase.PHASE_1
        highlightRandomBox()
        updateUi()
    }

    private fun updateUi() {
        binding.tvPhase.text = currentPhase.label
        
        val completed = boxes.count { box ->
            when (currentPhase) {
                GamePhase.PHASE_1 -> box.state != BoxState.DEFAULT
                GamePhase.PHASE_2 -> box.state == BoxState.BLUE
                GamePhase.PHASE_3 -> box.state == BoxState.YELLOW
            }
        }
        val total = matrixSize * matrixSize
        
        binding.tvCompleted.text = "Completed: $completed / $total"
        binding.progressBar.max = total
        binding.progressBar.progress = completed
        
        adapter.currentPhase = currentPhase
    }
}
