package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.ui.CleanAppUI
import com.example.ui.CleanerViewModel
import com.example.ui.CleanerViewModelFactory
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup edge-to-edge support for beautiful notch/navigation flow
        enableEdgeToEdge()
        
        // Retrieve global room repository from CleanApplication
        val cleanApp = application as CleanApplication
        val repository = cleanApp.repository
        
        // Instantiate our Cleaner ViewModel
        val viewModel = ViewModelProvider(
            this,
            CleanerViewModelFactory(applicationContext, repository)
        )[CleanerViewModel::class.java]

        // Listen for internal optimization notification system toasts
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.toastMessage.collect { message ->
                    Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        setContent {
            MyApplicationTheme {
                CleanAppUI(viewModel = viewModel)
            }
        }
    }
}
