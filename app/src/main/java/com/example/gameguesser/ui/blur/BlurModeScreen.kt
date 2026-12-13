package com.example.gameguesser.ui.blur

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gameguesser.ui.components.OutlinedWhiteText
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.gameguesser.R
@Composable
fun BlurModeScreen(
    viewModel: BlurViewModel = viewModel()
) {
    //si imposta lo stato delle vittorie e come sfocare l'immagine
    val state by viewModel.uiState.collectAsState()
    val animatedBlur by animateFloatAsState(targetValue = state.blurRadiusDp, label = "blurAnim")
    //immagine di sfondo
    Image(
        painter = painterResource(id = R.drawable.sfondoclassica),
        contentDescription = "Sfondo modalità classica",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )

    //viene ricoperto lo schermo in verticale
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        //barra superiore: vite e vittorie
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

        when (state.status) {
            GameStatus.LOADING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }


            GameStatus.ERROR -> {
                Text(text = state.errorMessage ?: "Errore", color = MaterialTheme.colorScheme.error)
                Button(onClick = { viewModel.startNewGame() }) {
                    Text("Riprova")
                }
            }

            GameStatus.PLAYING, GameStatus.WON, GameStatus.LOST -> {
                val game = state.secretGame ?: return@Column

                //cornice con la copertina sfocata
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, Color.Black),
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = game.imageUrl,
                        contentDescription = "Copertina da indovinare",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .blur(animatedBlur.dp)

                    )
                }

                if (state.status == GameStatus.PLAYING) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        label = { Text("Che gioco è?", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        trailingIcon = {
                            if (state.isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.searchResults.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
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
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                } else {
                    //banner vittoria o sconfitta
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(
                            3.dp,
                            if (state.status == GameStatus.WON) Color(0xFF16A34A) else Color(0xFFDC2626)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (state.status == GameStatus.WON) " ESATTO!" else " VITE ESAURITE!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (state.status == GameStatus.WON) Color(0xFF166534) else Color(0xFF991B1B)
                            )
                            Text(
                                text = "${game.name} (${game.releaseYear})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.startNewGame() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Prossimo Gioco", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Lista dei tentativi sbagliati
                if (state.wrongGuesses.isNotEmpty()) {
                    OutlinedWhiteText(text = "Tentativi errati:")
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(state.wrongGuesses) { wrongName ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFDC2626),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = wrongName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}