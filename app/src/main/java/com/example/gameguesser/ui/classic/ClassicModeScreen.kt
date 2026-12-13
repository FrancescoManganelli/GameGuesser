package com.example.gameguesser.ui.classic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gameguesser.R
import com.example.gameguesser.domain.model.GuessComparison
import com.example.gameguesser.domain.model.MatchStatus
import com.example.gameguesser.ui.blur.GameStatus
import com.example.gameguesser.ui.components.OutlinedWhiteText

//funzione che crea la schermata con le informazioni del gioco
@Composable
fun ClassicModeScreen(
    viewModel: ClassicViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.sfondoclassica),
            contentDescription = "Sfondo modalità classica",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Intestazione Vite e Vittorie
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedWhiteText(
                    text = "Vite: ${state.livesLeft} / ${state.maxLives}",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedWhiteText(
                    text = "Vittorie: ${state.totalWins}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            //riga che da i suggerimenti sui colori
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip("Esatto", Color(0xFF16A34A))
                LegendChip("Parziale / Vicino", Color(0xFFCA8A04))
                LegendChip("Errato", Color(0xFFDC2626))
            }

            when (state.status) {
                GameStatus.LOADING -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedWhiteText(text = "Scelta del gioco misterioso...")
                        }
                    }
                }

                GameStatus.ERROR -> {
                    OutlinedWhiteText(text = state.errorMessage ?: "Errore di connessione")
                    Button(
                        onClick = { viewModel.startNewGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        border = BorderStroke(2.dp, Color.Black)
                    ) {
                        Text("Riprova", fontWeight = FontWeight.Bold)
                    }
                }

                GameStatus.PLAYING, GameStatus.WON, GameStatus.LOST -> {
                    val target = state.secretGame ?: return@Column

                    //funzione che dad un indizio nel caso di 4 errori
                    if (state.status == GameStatus.PLAYING && state.wrongAttempts >= 4 && state.livesLeft > 1) {
                        OutlinedButton(
                            onClick = { viewModel.unlockRandomHint() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, Color.Black),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Sblocca indizio casuale (-1 vita)", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    // Indizi sbloccati
                    if (state.unlockedHints.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.94f),
                            border = BorderStroke(2.dp, Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                state.unlockedHints.forEach { hint ->
                                    Text(text = hint, color = Color.Black, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Barra di ricerca o Banner finale
                    if (state.status == GameStatus.PLAYING) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            label = { Text("Scrivi il nome di un gioco...", fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            enabled = !state.isEvaluatingGuess,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color.Black,
                                unfocusedBorderColor = Color.Black,
                                cursorColor = Color.Black
                            ),
                            trailingIcon = {
                                if (state.isSearching || state.isEvaluatingGuess) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.Black)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (state.searchResults.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.96f),
                                border = BorderStroke(2.dp, Color.Black),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    state.searchResults.forEach { item ->
                                        Text(
                                            text = "${item.name} (${item.releaseYear})",
                                            color = Color.Black,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.onGameSelected(item) }
                                                .padding(12.dp)
                                        )
                                        HorizontalDivider(color = Color.Black.copy(alpha = 0.15f))
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.96f),
                            border = BorderStroke(
                                width = 3.dp,
                                color = if (state.status == GameStatus.WON) Color(0xFF16A34A) else Color(0xFFDC2626)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (state.status == GameStatus.WON) "HAI INDOVINATO!" else "VITE ESAURITE!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (state.status == GameStatus.WON) Color(0xFF166534) else Color(0xFF991B1B)
                                )
                                Text(
                                    text = "Il gioco era: ${target.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.startNewGame() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                                ) {
                                    Text("Gioca ancora", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.guesses) { item ->
                            GuessResultCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        OutlinedWhiteText(text = text, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun GuessResultCard(comparison: GuessComparison) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, Color.Black),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = comparison.guessedGameName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )

            // Riga 1: Anno & Metacritic
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AttributeBadge("Anno", comparison.yearText, comparison.yearStatus, Modifier.weight(1f))
                AttributeBadge("Metacritic", comparison.metacriticText, comparison.metacriticStatus, Modifier.weight(1f))
            }

            // Riga 2: Piattaforme & Genere
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AttributeBadge("Piattaforme", comparison.platformsText, comparison.platformsStatus, Modifier.weight(1f))
                AttributeBadge("Genere", comparison.genresText, comparison.genresStatus, Modifier.weight(1f))
            }

            // Riga 3: Modalità di gioco & Temi
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AttributeBadge("Modalità", comparison.gameModesText, comparison.gameModesStatus, Modifier.weight(1f))
                AttributeBadge("Temi", comparison.themesText, comparison.themesStatus, Modifier.weight(1f))
            }

            // Riga 4: Sviluppatori & Franchise/Saga
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AttributeBadge("Sviluppatori", comparison.developersText, comparison.developersStatus, Modifier.weight(1f))
                AttributeBadge("Franchise / Saga", comparison.sagaText, comparison.sagaStatus, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun AttributeBadge(label: String, value: String, status: MatchStatus, modifier: Modifier = Modifier) {
    val bgColor = when (status) {
        MatchStatus.EXACT -> Color(0xFF16A34A)
        MatchStatus.PARTIAL -> Color(0xFFCA8A04)
        MatchStatus.WRONG -> Color(0xFFDC2626)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}