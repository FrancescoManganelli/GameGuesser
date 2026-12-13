package com.example.gameguesser

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.gameguesser.domain.model.GameMode
import com.example.gameguesser.ui.blur.BlurModeScreen
import com.example.gameguesser.ui.classic.ClassicModeScreen
import com.example.gameguesser.ui.menu.ModeSelectionScreen
import com.example.gameguesser.ui.higherlower.HigherLowerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MaterialTheme {
                var selectedMode by remember { mutableStateOf<GameMode?>(null) }

                // Permette di tornare al menu premendo il tasto Indietro di Android
                BackHandler(enabled = selectedMode != null) {
                    selectedMode = null
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (selectedMode) {
                        null -> ModeSelectionScreen(onSelectMode = { selectedMode = it })
                        GameMode.CLASSIC_SPECS -> ClassicModeScreen()
                        GameMode.BLUR_IMAGE -> BlurModeScreen()
                        GameMode.HIGHER_LOWER_YEAR,
                        GameMode.HIGHER_LOWER_META -> {
                            HigherLowerScreen(mode = selectedMode!!)
                            // Prossimo step: HigherLowerScreen(mode = selectedMode!!)
                        }
                    }
                }
            }
        }
    }
}