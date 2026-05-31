package com.demo.randommatrix.presentation.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.demo.randommatrix.databinding.ActivityHomeBinding
import com.demo.randommatrix.simpleMatrixDemo.DemoInputActivity

/**
 * Main entry point of the app that allows switching between 
 * the Clean Architecture version and the Simple Demo version.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Button 1: Launch Clean Architecture Version
        binding.btnCleanArch.setOnClickListener {
            val intent = Intent(this, InputActivity::class.java)
            startActivity(intent)
        }

        // Button 2: Launch Simple Demo Version
        binding.btnSimpleDemo.setOnClickListener {
            val intent = Intent(this, DemoInputActivity::class.java)
            startActivity(intent)
        }

        // Button 3: Launch API Calling Demo (Interview Assessment)
        binding.btnApiDemo.setOnClickListener {
            val intent = Intent(this, PhotoListActivity::class.java)
            startActivity(intent)
        }
    }
}
