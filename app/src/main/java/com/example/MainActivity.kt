package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
      navigationBarStyle = SystemBarStyle.light(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
    )
    val repository = CampusFitRepository(applicationContext)
    setContent {
      CampusFitTheme {
        val viewModel: CampusFitViewModel = viewModel(
          factory = CampusFitViewModel.Factory(repository),
        )
        CampusFitApp(viewModel = viewModel)
      }
    }
  }
}
