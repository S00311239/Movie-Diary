package com.example.moviediary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.moviediary.data.Movie
import java.io.File

/**
 * Shows the photo saved by CameraX. If there is no photo yet,
 * shows a yellow box with the first letter of the title instead.
 */
@Composable
fun MoviePoster(photoPath: String?, title: String, modifier: Modifier = Modifier) {
    if (photoPath != null) {
        // Coil loads the image file from the phone's storage
        AsyncImage(
            model = File(photoPath),
            contentDescription = "Photo for $title",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(MaterialTheme.shapes.small)
        )
    } else {
        Box(
            modifier = modifier
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.take(1).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/** One row in the Watchlist and Diary lists: poster on the left, details on the right. */
@Composable
fun MovieListItem(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraLine: String? = null
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            MoviePoster(
                photoPath = movie.photoPath,
                title = movie.title,
                modifier = Modifier.size(width = 70.dp, height = 100.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = movie.title, style = MaterialTheme.typography.titleMedium)
                if (movie.genre.isNotBlank()) {
                    Text(text = movie.genre, style = MaterialTheme.typography.bodyMedium)
                }
                Text(text = movie.year.toString(), style = MaterialTheme.typography.bodyMedium)
                if (movie.suggestedBy.isNotBlank()) {
                    Text(text = "Suggested by ${movie.suggestedBy}", style = MaterialTheme.typography.bodySmall)
                }
                if (extraLine != null) {
                    Text(
                        text = extraLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
