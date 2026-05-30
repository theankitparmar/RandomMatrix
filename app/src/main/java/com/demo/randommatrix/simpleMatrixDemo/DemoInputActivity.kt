package com.demo.randommatrix.simpleMatrixDemo

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.demo.randommatrix.databinding.ActivityInputBinding

/**
 * Entry screen for the Simple Demo.
 * Collects the matrix size (N) from the user.
 */
class DemoInputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        binding.btnSubmit.setOnClickListener {
            validateAndStart()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Simple Demo Setup"
    }

    private fun validateAndStart() {
        val input = binding.etMatrixSize.text.toString()
        
        if (input.isEmpty()) {
            showError("Please enter a size")
            return
        }

        val size = input.toIntOrNull()
        
        if (size == null || size < 2 || size > 10) {
            showError("Please enter a number between 2 and 10")
            return
        }

        // Hide error if valid
        binding.tvError.visibility = View.GONE

        // Start the game activity
        val intent = Intent(this, DemoMatrixActivity::class.java).apply {
            putExtra("extra_matrix_size", size)
        }
        startActivity(intent)
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }
}
