package com.example.gameguesser.ui.higherlower

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gameguesser.domain.model.GameMode
import com.example.gameguesser.domain.model.GameSummary
import com.example.gameguesser.ui.blur.GameStatus
import androidx.compose.ui.res.painterResource
import com.example.gameguesser.R
import com.example.gameguesser.ui.components.OutlinedWhiteText

@Composable
fun HigherLowerScreen(mode: GameMode, viewModel: HigherLowerViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(mode) {
        viewModel.initMode(mode)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0D0F22)
    ) {
        Image(
            painter = painterResource(id = R.drawable.sfondoclassica),
            contentDescription = "Sfondo Higher or Lower",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Barra superiore: Streak attuale e Record
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedWhiteText(
                    text = " Streak: ${state.currentStreak}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = " Record: ${state.bestStreak}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CC9F0)
                )
            }

            when (state.status) {
                GameStatus.LOADING -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF4CC9F0))
                    }
                }

                GameStatus.ERROR -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.errorMessage ?: "Errore", color = Color.White)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.startNewGame() }) {
                                Text("Riprova")
                            }
                        }
                    }
                }

                GameStatus.PLAYING, GameStatus.WON, GameStatus.LOST -> {
                    val topGame = state.upGame ?: return@Column
                    val bottomGame = state.downGame ?: return@Column
                    val metricLabel = if (mode == GameMode.HIGHER_LOWER_META) "METACRITIC" else "ANNO DI USCITA"

                    //gioco di riferimento
                    GameComparisonCard(
                        game = topGame,
                        metricLabel = metricLabel,
                        displayValue = if (mode == GameMode.HIGHER_LOWER_META) "${topGame.metacritic}" else topGame.releaseYear,
                        accentColor = Color(0xFF4CC9F0),
                        modifier = Modifier.weight(1f)
                    )

                    // gioco col valore da indovinare
                    val bottomValueText = if (state.revealRightValue || state.status != GameStatus.PLAYING) {
                        if (mode == GameMode.HIGHER_LOWER_META) "${bottomGame.metacritic}" else bottomGame.releaseYear
                    } else {
                        "?"
                    }

                    GameComparisonCard(
                        game = bottomGame,
                        metricLabel = metricLabel,
                        displayValue = bottomValueText,
                        accentColor = Color(0xFFF72585),
                        modifier = Modifier.weight(1f)
                    )

                    //si impostano i pulsanti e il gameover
                    if (state.status == GameStatus.PLAYING) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.onGuess(isHigherChosen = true) },
                                enabled = !state.revealRightValue,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Text("⬆️ PIÙ ALTO", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                            }

                            Button(
                                onClick = { viewModel.onGuess(isHigherChosen = false) },
                                enabled = !state.revealRightValue,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Text("⬇️ PIÙ BASSO", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1A1D3A),
                            border = BorderStroke(2.dp, Color(0xFFDC2626)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = " PARTITA TERMINATA! Streak: ${state.currentStreak}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.startNewGame() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CC9F0),
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text("Gioca ancora", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameComparisonCard(game: GameSummary, metricLabel: String, displayValue: String, accentColor: Color, modifier: Modifier = Modifier){
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, accentColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = game.imageUrl,
                contentDescription = game.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // separa i due giochi
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x99000000), Color(0xD9000000))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = metricLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = displayValue,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}