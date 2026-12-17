package com.example.moviediary.ui.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.ui.AppViewModelProvider
import com.example.moviediary.ui.components.MovieListItem
import com.example.moviediary.util.formatDateTime

/** Movie diary: every watched movie and the total count. */
@Composable
fun DiaryScreen(
    onOpenMovie: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiaryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            text = "Total movies watched: ${uiState.totalWatched}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        if (uiState.movies.isEmpty()) {
            Text("No movies in your diary yet. Open a movie and tap \"Mark as watched\".")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(uiState.movies, key = { it.id }) { movie ->
                    MovieListItem(
                        movie = movie,
                        onClick = { onOpenMovie(movie.id) },
                        extraLine = movie.watchedDate?.let { "Watched on ${formatDateTime(it)}" }
                    )
                }
            }
        }
    }
}
