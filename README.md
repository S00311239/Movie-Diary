# Movie Nights (Movie Diary App)

My app for the Mobile Applications assignment.
By Camila Sivirichi , s00311239

## What the app does
Me and my friends always argue about what movie to watch, so I made an app for our movie nights.
You can:
- Add movies to a watchlist (title, genre, year, who suggested it)
- Plan a movie night with a date, time and a reminder
- Take a photo for a movie with the camera
- Mark a movie as watched so it goes into the diary
- See how many movies we have watched in total
- Shake the phone to pick a random movie
- Turn on cinema mode so the app goes dark when the lights are off

## Links
- Prototype: https://design.penpot.app/?screen=viewer&file-id=6609c272-5279-8153-8009-18603e689cd0&page-id=60a5f560-1dd5-8012-8009-1861be5eed6c&section=interactions&index=0&share-id=535ce022-ef25-471a-bae7-8c0b34a2a11c
- Video: https://atlantictu-my.sharepoint.com/:v:/g/personal/s00311239_atu_ie/IQCM1yUj6ZSeS5xsZVsg6pFTAbUJi1il5J1ZNUyrxdOwrw4?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&email=Stephen.Kohlmann%40atu.ie&e=4YUcln

## Screens
1. Home - next movie night, pick a movie, recently watched, cinema mode
2. Watchlist - list of movies to watch, search, add button
3. Add / Edit Movie - form to add or change a movie
4. Movie Details - see a movie, add photo, mark as watched, edit, delete
5. Camera - take a photo for a movie
6. Movie Night Planner - plan a night and turn the reminder on or off
7. Movie Diary - movies we have watched and the total

## How to run it
1. Clone the repo
2. Open it in Android Studio
3. If it asks, set the Gradle JDK to version 21 (Settings > Build Tools > Gradle)
4. Wait for Gradle to sync
5. Press the green Run button to run it on the emulator

## How to run the tests
- Unit tests: right click `app/src/test` > Run Tests
- Instrumented and UI tests: start the emulator, then right click `app/src/androidTest` > Run Tests

## What I used
- Kotlin and Jetpack Compose
- Material 3 (light and dark mode)
- Navigation Compose
- ViewModel and StateFlow
- Room database
- WorkManager
- CameraX
- Light sensor and accelerometer

## Where things are in the code
- `data/` - Room database, tables, DAOs and repository
- `ui/` - all the screens and their ViewModels
- `ui/navigation/` - NavHost and routes
- `ui/theme/` - colours and theme
- `workers/` - WorkManager reminder and cleanup
- `sensors/` - light sensor and shake detection

## Things that could be better
- The shake works best on a real phone, it's hard to do on the emulator
- Movie posters are photos you take, not real posters from the internet
- Planning feature was part of the original concept that includes multiple users adding to the watchlist + movie nights from different devices
