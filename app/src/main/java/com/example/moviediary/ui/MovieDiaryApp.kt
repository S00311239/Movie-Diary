package com.example.moviediary.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.moviediary.sensors.LightReading
import com.example.moviediary.ui.navigation.MovieDiaryNavHost
import com.example.moviediary.ui.navigation.Routes
import com.example.moviediary.ui.navigation.navigateToTopLevel
import com.example.moviediary.ui.navigation.titleForRoute
import com.example.moviediary.ui.navigation.topLevelDestinations

/**
 * App shell: top app bar + bottom bar (portrait) or navigation rail (landscape) + NavHost.
 * Same idea as the Reply app codelab: the layout changes with the window width size class.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDiaryApp(
    windowWidthSizeClass: WindowWidthSizeClass,
    cinemaModeOn: Boolean,
    onCinemaModeChange: (Boolean) -> Unit,
    lightReading: LightReading,
    navController: NavHostController = rememberNavController()
) {
    // Which screen are we on? Used for the title, back arrow and selected tab
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTopLevel = topLevelDestinations.any { it.route == currentRoute }

    // Compact = phone in portrait. Medium/Expanded = landscape or tablet -> navigation rail
    val useNavigationRail = windowWidthSizeClass != WindowWidthSizeClass.Compact

    Row(modifier = Modifier.fillMaxSize()) {
        if (useNavigationRail) {
            NavigationRail {
                topLevelDestinations.forEach { destination ->
                    NavigationRailItem(
                        selected = currentRoute == destination.route,
                        onClick = { navController.navigateToTopLevel(destination.route) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(titleForRoute(currentRoute)) },
                    navigationIcon = {
                        // Back arrow only on screens that are not in the bottom bar
                        if (!isTopLevel) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail && isTopLevel) {
                    NavigationBar {
                        topLevelDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = { navController.navigateToTopLevel(destination.route) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            MovieDiaryNavHost(
                navController = navController,
                windowWidthSizeClass = windowWidthSizeClass,
                cinemaModeOn = cinemaModeOn,
                onCinemaModeChange = onCinemaModeChange,
                lightReading = lightReading,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
