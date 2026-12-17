package com.example.moviediary.ui.planner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.ui.AppViewModelProvider
import com.example.moviediary.util.formatDateTime
import com.example.moviediary.util.formatPickedDate

/** Movie night planner: create a night (with reminder) and manage planned nights. */
@OptIn(ExperimentalMaterial3Api::class) // DatePicker and TimeInput are marked experimental
@Composable
fun PlannerScreen(
    onOpenMovie: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlannerViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val form by viewModel.form.collectAsState()
    val context = LocalContext.current

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showMovieMenu by remember { mutableStateOf(false) }

    // Ask for notification permission (Android 13+) the first time this screen opens
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Create a movie night", style = MaterialTheme.typography.titleMedium)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Movie dropdown (from the watchlist)
                val selectedTitle = uiState.watchlist.find { it.id == form.selectedMovieId }?.title
                Box {
                    OutlinedButton(onClick = { showMovieMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedTitle ?: "Choose a movie")
                    }
                    DropdownMenu(expanded = showMovieMenu, onDismissRequest = { showMovieMenu = false }) {
                        if (uiState.watchlist.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Your watchlist is empty") },
                                onClick = { showMovieMenu = false }
                            )
                        }
                        uiState.watchlist.forEach { movie ->
                            DropdownMenuItem(
                                text = { Text(movie.title) },
                                onClick = {
                                    viewModel.selectMovie(movie.id)
                                    showMovieMenu = false
                                }
                            )
                        }
                    }
                }

                val pickedDate = form.dateMillis
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (pickedDate == null) "Pick a date" else "Date: ${formatPickedDate(pickedDate)}")
                }

                val hour = form.hour
                val minute = form.minute
                OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (hour == null || minute == null) "Pick a time" else "Time: %02d:%02d".format(hour, minute))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Reminder 30 min before", modifier = Modifier.weight(1f))
                    Switch(checked = form.reminderOn, onCheckedChange = { viewModel.setReminder(it) })
                }

                val error = form.errorMessage
                if (error != null) {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                }

                Button(onClick = { viewModel.saveMovieNight() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save movie night")
                }
            }
        }

        Text(text = "Planned movie nights", style = MaterialTheme.typography.titleMedium)
        if (uiState.nights.isEmpty()) {
            Text("No movie nights planned yet.")
        }
        uiState.nights.forEach { item ->
            MovieNightRow(
                item = item,
                onClick = { onOpenMovie(item.night.movieId) },
                onToggleReminder = { viewModel.toggleReminder(item.night) },
                onDelete = { viewModel.deleteMovieNight(item.night) }
            )
        }
    }

    // Material 3 date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) viewModel.setDate(selected)
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Material 3 time input inside an AlertDialog (TimeInput is compact, so it fits in landscape)
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick a time") },
            text = { TimeInput(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MovieNightRow(
    item: NightWithMovie,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit,
    onDelete: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.movieTitle, style = MaterialTheme.typography.titleMedium)
                Text(text = formatDateTime(item.night.dateTime), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (item.night.reminderOn) "Reminder on" else "Reminder off",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Switch(checked = item.night.reminderOn, onCheckedChange = { onToggleReminder() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete movie night")
            }
        }
    }
}
