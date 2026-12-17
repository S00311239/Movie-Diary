package com.example.moviediary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.moviediary.sensors.DARK_ROOM_LUX
import com.example.moviediary.sensors.rememberLightReading
import com.example.moviediary.ui.MovieDiaryApp
import com.example.moviediary.ui.theme.MovieDiaryTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Recalculated on rotation -> tells the app if it is narrow (portrait) or wide (landscape)
            val windowSizeClass = calculateWindowSizeClass(this)

            // Light sensor reading, and whether cinema mode is switched on (survives rotation)
            val lightReading = rememberLightReading()
            var cinemaModeOn by rememberSaveable { mutableStateOf(false) }
            val lux = lightReading.lux
            val roomIsDark = lux != null && lux < DARK_ROOM_LUX

            // Dark theme if the phone is in dark mode OR cinema mode is on and the room is dark
            val useDarkTheme = isSystemInDarkTheme() || (cinemaModeOn && roomIsDark)

            MovieDiaryTheme(darkTheme = useDarkTheme) {
                MovieDiaryApp(
                    windowWidthSizeClass = windowSizeClass.widthSizeClass,
                    cinemaModeOn = cinemaModeOn,
                    onCinemaModeChange = { cinemaModeOn = it },
                    lightReading = lightReading
                )
            }
        }
    }
}
