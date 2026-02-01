package com.weighttracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.weighttracker.app.ui.theme.WeightTrackerTheme

import com.weighttracker.app.ui.navigation.AppNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as WeightTrackerApp
        setContent {
            WeightTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(weightRepository = app.weightRepository)
                }
            }
        }
    }
}
