package com.parkmind.autofinder.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.parkmind.autofinder.ParkMindApp
import com.parkmind.autofinder.background.ParkingMonitorService
import com.parkmind.autofinder.domain.model.CarParkEvent
import java.time.format.DateTimeFormatter
import java.time.Instant
import java.time.ZoneId
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as ParkMindApp

        setContent {
            MaterialTheme {
                HomeScreen(app)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(app: ParkMindApp) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(app.parkingRepository))
    val lastParking by viewModel.lastParking.collectAsState()
    val history by viewModel.history.collectAsState()

    // State to track if we should show the background permission rationale/button
    var showBackgroundPermissionButton by remember { mutableStateOf(false) }

    // 1. Initial Permission Request (Foreground + Activity + Notification)
    val initialPermissions = remember {
        val list = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACTIVITY_RECOGNITION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        list
    }

    val backgroundPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startParkingService(context)
        }
    }

    val initialPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false

        if (fineLocationGranted) {
            // If Android 10+ (Q), we need to ask for Background separately
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                showBackgroundPermissionButton = true
            } else {
                startParkingService(context)
            }
        }
    }

    LaunchedEffect(Unit) {
        initialPermissionLauncher.launch(initialPermissions.toTypedArray())
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("ParkMind Auto Finder") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Permission Rationale for Background Location
            if (showBackgroundPermissionButton) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Background Location Needed", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "To detect when you park your car automatically, ParkMind needs 'Allow all the time' location access.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                backgroundPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                             }
                        }) {
                            Text("Grant 'All the time'")
                        }
                    }
                }
            }

            // Main Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                // Performance: Reusing DateTimeFormatter to avoid expensive SimpleDateFormat creation on every composition
                val formatter = remember {
                    DateTimeFormatter.ofPattern("MMM dd, HH:mm", Locale.getDefault())
                        .withZone(ZoneId.systemDefault())
                }

                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Latest Car Location", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (lastParking != null) {
                        Text("Lat: ${lastParking!!.latitude}", style = MaterialTheme.typography.bodyLarge)
                        Text("Lon: ${lastParking!!.longitude}", style = MaterialTheme.typography.bodyLarge)
                        Text("Time: ${formatter.format(Instant.ofEpochMilli(lastParking!!.timestamp))}", style = MaterialTheme.typography.bodySmall)

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            val uri = "google.navigation:q=${lastParking!!.latitude},${lastParking!!.longitude}"
                            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                            mapIntent.setPackage("com.google.android.apps.maps")
                            context.startActivity(mapIntent)
                        }) {
                            Text("Navigate to Car")
                        }
                    } else {
                        Text("No parking detected yet.", style = MaterialTheme.typography.bodyLarge)
                        Text("Drive and park to test detection.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("History", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))

            // Reuse the same formatter for history items
            val historyFormatter = remember {
                DateTimeFormatter.ofPattern("MMM dd, HH:mm", Locale.getDefault())
                    .withZone(ZoneId.systemDefault())
            }

            LazyColumn {
                items(
                    items = history,
                    key = { it.id } // Performance: Stable keys prevent unnecessary recompositions
                ) { event ->
                    HistoryItem(event, historyFormatter)
                }
            }
        }
    }
}

fun startParkingService(context: android.content.Context) {
    val intent = Intent(context, ParkingMonitorService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

@Composable
fun HistoryItem(event: CarParkEvent, formatter: DateTimeFormatter) {
    ListItem(
        headlineContent = { Text("Parked at ${String.format("%.4f", event.latitude)}, ...") },
        supportingContent = { Text(formatter.format(Instant.ofEpochMilli(event.timestamp))) }
    )
    Divider()
}
