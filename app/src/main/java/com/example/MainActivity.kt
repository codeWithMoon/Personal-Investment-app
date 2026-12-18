package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.InvestmentRepository
import com.example.ui.AmanahInvestApp
import com.example.ui.MainViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val repository = InvestmentRepository(database)
    val preferencesRepository = UserPreferencesRepository(applicationContext)
    val factory = MainViewModel.Factory(repository, preferencesRepository)

    setContent {
      val mainViewModel: MainViewModel = viewModel(factory = factory)
      AmanahInvestApp(viewModel = mainViewModel)
    }
  }
}
