package com.example.moviediary.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * All navigation routes in one place.
 * Routes with {movieId} carry ONLY the id - the next screen loads the movie from Room.
 */
object Routes {
    const val HOME = "home"
    const val WATCHLIST = "watchlist"
    const val PLANNER = "planner"
    const val DIARY = "diary"

    const val MOVIE_ID_ARG = "movieId"
    const val MOVIE_ADD = "movie_add"
    const val MOVIE_EDIT = "movie_edit/{$MOVIE_ID_ARG}"
    const val MOVIE_DETAIL = "movie_detail/{$MOVIE_ID_ARG}"
    const val CAMERA = "camera/{$MOVIE_ID_ARG}"

    // Helpers that build the real route with the id filled in
    fun movieEdit(movieId: Int) = "movie_edit/$movieId"
    fun movieDetail(movieId: Int) = "movie_detail/$movieId"
    fun camera(movieId: Int) = "camera/$movieId"
}

/** The 4 top-level screens shown in the bottom bar / navigation rail. */
data class TopLevelDestination(val route: String, val label: String, val icon: ImageVector)

val topLevelDestinations = listOf(
    TopLevelDestination(Routes.HOME, "Home", Icons.Filled.Home),
    TopLevelDestination(Routes.WATCHLIST, "Watchlist", Icons.AutoMirrored.Filled.List),
    TopLevelDestination(Routes.PLANNER, "Planner", Icons.Filled.DateRange),
    TopLevelDestination(Routes.DIARY, "Diary", Icons.Filled.Star)
)

/** Title shown in the top app bar for each route. */
fun titleForRoute(route: String?): String = when (route) {
    Routes.HOME -> "Movie Nights"
    Routes.WATCHLIST -> "Watchlist"
    Routes.PLANNER -> "Movie Night Planner"
    Routes.DIARY -> "Movie Diary"
    Routes.MOVIE_ADD -> "Add Movie"
    Routes.MOVIE_EDIT -> "Edit Movie"
    Routes.MOVIE_DETAIL -> "Movie Details"
    Routes.CAMERA -> "Take a Photo"
    else -> "Movie Nights"
}
