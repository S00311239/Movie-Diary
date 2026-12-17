package com.example.moviediary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.data.Movie
import com.example.moviediary.ui.AppViewModelProvider
import com.example.moviediary.ui.components.MoviePoster
import com.example.moviediary.util.formatDateTime
import kotlinx.coroutines.launch

/**
 * Movie detail. isWideScreen = true in landscape -> two panes side by side.
 */
@Composable
fun MovieDetailScreen(
    isWideScreen: Boolean,
    onEditMovie: (Int) -> Unit,
    onTakePhoto: (Int) -> Unit,
    onMovieDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val movieState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    // rememberSaveable = the dialog stays open after rotation
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    val movie = movieState
    if (movie == null) {
        // Loading state (or the movie was just deleted)
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (isWideScreen) {
        // LANDSCAPE: poster left, details right
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            MoviePoster(
                photoPath = movie.photoPath,
                title = movie.title,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(2f / 3f)
            )
            MovieInfoAndActions(
                movie = movie,
                onToggleWatched = { viewModel.toggleWatched() },
                onEdit = { onEditMovie(movie.id) },
                onTakePhoto = { onTakePhoto(movie.id) },
                onDelete = { showDeleteDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            )
        }
    } else {
        // PORTRAIT: everything in one scrolling column
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MoviePoster(movie.photoPath, movie.title, Modifier.size(200.dp, 300.dp))
            Spacer(modifier = Modifier.height(16.dp))
            MovieInfoAndActions(
                movie = movie,
                onToggleWatched = { viewModel.toggleWatched() },
                onEdit = { onEditMovie(movie.id) },
                onTakePhoto = { onTakePhoto(movie.id) },
                onDelete = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete movie?") },
            text = { Text("This removes \"${movie.title}\" and its planned movie nights.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    coroutineScope.launch {
                        viewModel.deleteMovie()
                        onMovieDeleted()
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/** The text and buttons, reused in both layouts. */
@Composable
private fun MovieInfoAndActions(
    movie: Movie,
    onToggleWatched: () -> Unit,
    onEdit: () -> Unit,
    onTakePhoto: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = movie.title, style = MaterialTheme.typography.headlineSmall)
        if (movie.genre.isNotBlank()) Text("Genre: ${movie.genre}")
        Text("Year: ${movie.year}")
        if (movie.suggestedBy.isNotBlank()) Text("Suggested by: ${movie.suggestedBy}")
        if (movie.watched && movie.watchedDate != null) {
            Text(
                text = "Watched on ${formatDateTime(movie.watchedDate)}",
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(text = "Description", style = MaterialTheme.typography.titleMedium)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = movie.description.ifBlank { "No description yet." },
                modifier = Modifier.padding(12.dp)
            )
        }

        Button(onClick = onTakePhoto, modifier = Modifier.fillMaxWidth()) {
            Text(if (movie.photoPath == null) "Add photo" else "Retake photo")
        }
        Button(onClick = onToggleWatched, modifier = Modifier.fillMaxWidth()) {
            Text(if (movie.watched) "Move back to watchlist" else "Mark as watched")
        }
        OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
            Text("Edit movie")
        }
        Button(
            onClick = onDelete,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete movie")
        }
    }
}
