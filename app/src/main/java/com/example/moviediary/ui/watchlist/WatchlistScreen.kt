package com.example.moviediary.ui.watchlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.ui.AppViewModelProvider
import com.example.moviediary.ui.components.MovieListItem

/** Watchlist: movies not watched yet, with search and a + button to add one. */
@Composable
fun WatchlistScreen(
    onOpenMovie: (Int) -> Unit,
    onAddMovie: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WatchlistViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchChange(it) },
                label = { Text("Search movies") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (uiState.movies.isEmpty()) {
                Text(
                    text = if (searchQuery.isBlank()) "Your watchlist is empty. Tap + to add a movie."
                    else "No movies match \"$searchQuery\".",
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                // LazyColumn only draws the rows that are on screen (efficient for long lists)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp) // room so the FAB doesn't cover the last row
                ) {
                    items(uiState.movies, key = { it.id }) { movie ->
                        MovieListItem(movie = movie, onClick = { onOpenMovie(movie.id) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddMovie,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add movie")
        }
    }
}
