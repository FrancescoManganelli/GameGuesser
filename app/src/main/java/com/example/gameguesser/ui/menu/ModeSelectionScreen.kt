package com.example.gameguesser.ui.menu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gameguesser.R
import com.example.gameguesser.domain.model.GameMode

@Composable
fun ModeSelectionScreen(
    onSelectMode: (GameMode) -> Unit,
    viewModel: MenuViewModel = viewModel()
) {
    val stats by viewModel.uiState.collectAsState()

    // Aggiorna i record ogni volta che si torna al menu da una partita
    LaunchedEffect(Unit) {
        viewModel.refreshStats()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenHeight = maxHeight
        Image(
            painter = painterResource(id = R.drawable.sfondomenu),
            contentDescription = "Sfondo menu",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = screenHeight * 0.11f)
                .height(screenHeight * 0.08f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "GAMEGUESSER",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(
                    shadow = Shadow(
                        color = Color(0xFF4CC9F0),
                        offset = Offset(0f, 0f),
                        blurRadius = 16f
                    )
                )
            )
        }

        //le 4 modalità con i record
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = screenHeight * 0.30f, start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameMode.entries.forEach { mode ->
                val recordText = when (mode) {
                    GameMode.CLASSIC_SPECS -> " Vittorie: ${stats.classicWins}"
                    GameMode.BLUR_IMAGE -> " Vittorie: ${stats.blurWins}"
                    GameMode.HIGHER_LOWER_YEAR -> " Record Streak: ${stats.bestYearStreak}"
                    GameMode.HIGHER_LOWER_META -> " Record Streak: ${stats.bestMetaStreak}"
                }

                ModeCard(
                    mode = mode,
                    recordLabel = recordText,
                    onClick = { onSelectMode(mode) }
                )
            }
        }
    }
}

@Composable
fun ModeCard(
    mode: GameMode,
    recordLabel: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xD910132A),
        border = BorderStroke(1.5.dp, Color(0xFF4CC9F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = recordLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CC9F0)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB8C0FF)
                )
            }
        }
    }
}