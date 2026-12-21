package com.colorpour.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.colorpour.app.ads.AdsController
import com.colorpour.app.ui.ColorPourApp
import com.colorpour.app.ui.theme.ColorPourTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdsController.initialize(this)
        setContent {
            ColorPourTheme(viewModel.progress.themeMode, viewModel.progress.largeText) {
                ColorPourApp(viewModel)
            }
        }
    }
}
