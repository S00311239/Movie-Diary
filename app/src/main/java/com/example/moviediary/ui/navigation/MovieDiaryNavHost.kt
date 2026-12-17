package com.example.moviediary.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.moviediary.sensors.LightReading
import com.example.moviediary.ui.camera.CameraScreen
import com.example.moviediary.ui.detail.MovieDetailScreen
import com.example.moviediary.ui.diary.DiaryScreen
import com.example.moviediary.ui.home.HomeScreen
import com.example.moviediary.ui.movieform.MovieFormScreen
import com.example.moviediary.ui.planner.PlannerScreen
import com.example.moviediary.ui.watchlist.WatchlistScreen

/**
 * The navigation graph: every screen (destination) and how to get between them.
 * Start destination = HOME.
 */
@Composable
fun MovieDiaryNavHost(
    navController: NavHostController,
    windowWidthSizeClass: WindowWidthSizeClass,
    cinemaModeOn: Boolean,
    onCinemaModeChange: (Boolean) -> Unit,
    lightReading: LightReading,
    modifier: Modifier = Modifier
) {
    // The movieId argument is an Int
    val movieIdArgument = listOf(navArgument(Routes.MOVIE_ID_ARG) { type = NavType.IntType })

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenMovie = { id -> navController.navigate(Routes.movieDetail(id)) },
                onAddMovie = { navController.navigate(Routes.MOVIE_ADD) },
                onOpenPlanner = { navController.navigateToTopLevel(Routes.PLANNER) },
                cinemaModeOn = cinemaModeOn,
                onCinemaModeChange = onCinemaModeChange,
                lightReading = lightReading
            )
        }
        composable(Routes.WATCHLIST) {
            WatchlistScreen(
                onOpenMovie = { id -> navController.navigate(Routes.movieDetail(id)) },
                onAddMovie = { navController.navigate(Routes.MOVIE_ADD) }
            )
        }
        composable(Routes.PLANNER) {
            PlannerScreen(onOpenMovie = { id -> navController.navigate(Routes.movieDetail(id)) })
        }
        composable(Routes.DIARY) {
            DiaryScreen(onOpenMovie = { id -> navController.navigate(Routes.movieDetail(id)) })
        }
        composable(Routes.MOVIE_ADD) {
            // Save and Cancel both go back to the previous screen
            MovieFormScreen(onDone = { navController.popBackStack() })
        }
        composable(Routes.MOVIE_EDIT, arguments = movieIdArgument) {
            MovieFormScreen(onDone = { navController.popBackStack() })
        }
        composable(Routes.MOVIE_DETAIL, arguments = movieIdArgument) {
            MovieDetailScreen(
                isWideScreen = windowWidthSizeClass != WindowWidthSizeClass.Compact,
                onEditMovie = { id -> navController.navigate(Routes.movieEdit(id)) },
                onTakePhoto = { id -> navController.navigate(Routes.camera(id)) },
                onMovieDeleted = { navController.popBackStack() }
            )
        }
        composable(Routes.CAMERA, arguments = movieIdArgument) {
            CameraScreen(onDone = { navController.popBackStack() })
        }
    }
}

/**
 * Navigation for the bottom bar: go to a top-level screen without stacking
 * copies of it on the back stack, and remember each tab's state.
 */
fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
