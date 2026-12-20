package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.navigation.MedAssetApp
import com.example.ui.state.MedAssetViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.worker.CalibrationWorkScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CalibrationWorkScheduler.schedulePeriodicCheck(applicationContext)
        enableEdgeToEdge()
        setContent {
            val viewModel: MedAssetViewModel = viewModel(
                factory = MedAssetViewModel.factory(applicationContext)
            )
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = prefs.darkMode) {
                MedAssetApp(viewModel = viewModel)
            }
        }
    }
}
