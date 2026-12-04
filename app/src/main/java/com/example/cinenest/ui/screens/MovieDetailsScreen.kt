package com.example.cinenest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cinenest.model.Movie
import com.example.cinenest.ui.components.CineNestTopBar
import com.example.cinenest.ui.components.MoviePoster
import com.example.cinenest.ui.components.NoteDialog
import com.example.cinenest.ui.components.RatingBadge

@Composable
fun MovieDetailsScreen(
    movie: Movie?,
    onFavoriteClick: () -> Unit,
    onWatchedClick: () -> Unit,
    onNavigateBack: () -> Unit,
    note: String?,
    onSaveNote: (String) -> Unit,
    onDeleteNote: () -> Unit,
    modifier: Modifier = Modifier,
    onTrailerClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showNoteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            CineNestTopBar(
                title = "Movie details",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (movie == null) {
                Text(
                    text = "Movie not found",
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MoviePoster(
                        posterUrl = movie.posterUrl,
                        contentDescription = movie.title,
                        modifier = Modifier
                            .width(120.dp)
                            .height(180.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (movie.year > 0) movie.year.toString() else "Year unknown",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = movie.genre,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        RatingBadge(rating = movie.rating)
                        FilledTonalIconButton(onClick = { showNoteDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "My note"
                            )
                        }
                    }
                }
                // Hidden when the movie has no trailer
                if (onTrailerClick != null) {
                    FilledTonalButton(
                        onClick = onTrailerClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Text(text = "Watch trailer")
                    }
                }
                Text(
                    text = movie.description,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (note != null) {
                    Card(onClick = { showNoteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "My note", style = MaterialTheme.typography.titleSmall)
                            Text(text = note, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Button(
                    onClick = onFavoriteClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (movie.isFavorite) "Remove from favorites" else "Add to favorites")
                }
                OutlinedButton(
                    onClick = onWatchedClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (movie.isWatched) "Watched ✓" else "Mark as watched")
                }
                // Only movies added by the user can be deleted
                if (onDeleteClick != null) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(text = "Delete movie")
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        NoteDialog(
            initialText = note.orEmpty(),
            onSave = { text ->
                showNoteDialog = false
                onSaveNote(text)
            },
            onDismiss = { showNoteDialog = false },
            onDelete = if (note != null) {
                {
                    showNoteDialog = false
                    onDeleteNote()
                }
            } else {
                null
            }
        )
    }

    if (showDeleteDialog && onDeleteClick != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Delete movie?") },
            text = { Text(text = "This movie will be removed from your phone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
