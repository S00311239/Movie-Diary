package com.example.moviediary.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MovieNight
import com.example.moviediary.sensors.LightReading
import com.example.moviediary.sensors.ShakeDetector
import com.example.moviediary.ui.AppViewModelProvider
import com.example.moviediary.ui.components.MoviePoster
import com.example.moviediary.util.formatDateTime
import kotlin.math.roundToInt

/** Start destination: dashboard with next movie night, quick actions, recently watched and cinema mode. */
@Composable
fun HomeScreen(
    onOpenMovie: (Int) -> Unit,
    onAddMovie: () -> Unit,
    onOpenPlanner: () -> Unit,
    cinemaModeOn: Boolean,
    onCinemaModeChange: (Boolean) -> Unit,
    lightReading: LightReading,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    // collectAsState() turns the StateFlow into Compose state -> screen recomposes on change
    val uiState by viewModel.uiState.collectAsState()
    val pickResult by viewModel.pickResult.collectAsState()

    // Accelerometer: shaking the phone does the same as pressing "Pick a movie"
    val canShake = ShakeDetector(onShake = { viewModel.pickRandomMovie() })

    // verticalScroll = nothing gets cut off in landscape
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Next movie night", style = MaterialTheme.typography.titleMedium)
        NextMovieNightCard(
            night = uiState.nextNight,
            movie = uiState.nextNightMovie,
            onOpenMovie = onOpenMovie,
            onOpenPlanner = onOpenPlanner
        )

        Text(text = "Quick actions", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { viewModel.pickRandomMovie() }, modifier = Modifier.weight(1f)) {
                Text("Pick a movie")
            }
            Button(onClick = onAddMovie, modifier = Modifier.weight(1f)) {
                Text("Add a movie")
            }
        }
        Text(
            text = if (canShake) "Tip: shake your phone to pick a random movie."
            else "Shake to pick needs an accelerometer. Use the button instead.",
            style = MaterialTheme.typography.bodySmall
        )

        Text(text = "Recently watched", style = MaterialTheme.typography.titleMedium)
        if (uiState.recentlyWatched.isEmpty()) {
            Text("Movies you mark as watched will show up here.")
        } else {
            // Horizontal list of posters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.recentlyWatched, key = { it.id }) { movie ->
                    Column(
                        modifier = Modifier
                            .width(110.dp)
                            .clickable { onOpenMovie(movie.id) }
                    ) {
                        MoviePoster(movie.photoPath, movie.title, Modifier.size(110.dp, 150.dp))
                        Text(text = movie.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        CinemaModeCard(
            cinemaModeOn = cinemaModeOn,
            onCinemaModeChange = onCinemaModeChange,
            lightReading = lightReading
        )
    }

    // Dialog for "Pick a movie" (state lives in the ViewModel, so it survives rotation)
    val result = pickResult
    if (result != null) {
        val pickedMovie = result.movie
        AlertDialog(
            onDismissRequest = { viewModel.dismissPick() },
            title = { Text("Tonight's pick") },
            text = { Text(pickedMovie?.title ?: "Your watchlist is empty. Add a movie first.") },
            confirmButton = {
                if (pickedMovie != null) {
                    TextButton(onClick = {
                        viewModel.dismissPick()
                        onOpenMovie(pickedMovie.id)
                    }) { Text("Open") }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPick() }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun NextMovieNightCard(
    night: MovieNight?,
    movie: Movie?,
    onOpenMovie: (Int) -> Unit,
    onOpenPlanner: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        if (night == null) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("No movie night planned yet.")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onOpenPlanner) { Text("Plan a movie night") }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMovie(night.movieId) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoviePoster(movie?.photoPath, movie?.title ?: "?", Modifier.size(80.dp, 110.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = formatDateTime(night.dateTime),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = movie?.title ?: "Unknown movie", style = MaterialTheme.typography.headlineSmall)
                    Text(text = "Tap to view details", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Light sensor UI: switch for cinema mode + live lux reading. */
@Composable
private fun CinemaModeCard(
    cinemaModeOn: Boolean,
    onCinemaModeChange: (Boolean) -> Unit,
    lightReading: LightReading
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Cinema mode", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Switches to the dark theme when the room lights are low",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = cinemaModeOn,
                    onCheckedChange = onCinemaModeChange,
                    enabled = lightReading.sensorAvailable
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val lux = lightReading.lux
            Text(
                text = when {
                    !lightReading.sensorAvailable -> "This device has no light sensor."
                    lux == null -> "Waiting for the light sensor..."
                    else -> "Light level: ${lux.roundToInt()} lux"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
