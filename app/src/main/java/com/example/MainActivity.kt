package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FazaaDatabase
import com.example.data.WorkerRepository
import com.example.ui.FazaaApp
import com.example.ui.WorkersViewModel
import com.example.ui.theme.FazaaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = FazaaDatabase.getInstance(applicationContext)
        val repository = WorkerRepository(database.workerDao())

        setContent {
            FazaaTheme {
                val workersViewModel: WorkersViewModel = viewModel(
                    factory = WorkersViewModel.provideFactory(repository)
                )
                FazaaApp(viewModel = workersViewModel)
            }
        }
    }
}
