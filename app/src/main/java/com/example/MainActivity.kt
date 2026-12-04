package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.ShiftLogApp
import com.example.ui.theme.ShiftLogTheme
import com.example.ui.viewmodel.ShiftLogViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ShiftLogViewModel = viewModel(
                factory = ShiftLogViewModel.provideFactory(applicationContext)
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            ShiftLogTheme(
                themeMode = preferences.themeMode,
                doomsdayRealm = preferences.doomsdayRealm,
                krackleIntensity = preferences.krackleIntensity,
            ) {
                ShiftLogApp(viewModel = viewModel)
            }
        }
    }
}
