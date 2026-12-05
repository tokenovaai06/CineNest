package com.example.cinenest.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cinenest.model.Movie
import com.example.cinenest.ui.components.CineNestTopBar
import com.example.cinenest.ui.components.MoviePoster
import com.example.cinenest.ui.components.ShakeListener

@Composable
fun ShakeScreen(
    movie: Movie?,
    isSpinning: Boolean,
    onSpin: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShakeListener(onShake = onSpin)

    // Vibrate once, at the moment the spin stops
    val haptic = LocalHapticFeedback.current
    var wasSpinning by remember { mutableStateOf(false) }
    LaunchedEffect(isSpinning) {
        if (wasSpinning && !isSpinning) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasSpinning = isSpinning
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CineNestTopBar(
                title = "Shake to decide",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when {
                    isSpinning -> "Choosing..."
                    movie == null -> "Shake the phone or tap Spin"
                    else -> "Tonight you watch:"
                },
                style = MaterialTheme.typography.titleMedium
            )
            if (movie != null) {
                MoviePoster(
                    posterUrl = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .aspectRatio(2f / 3f)
                        .clickable(enabled = !isSpinning) { onMovieClick(movie.id) }
                )
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
            Button(
                onClick = onSpin,
                enabled = !isSpinning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "Spin", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
