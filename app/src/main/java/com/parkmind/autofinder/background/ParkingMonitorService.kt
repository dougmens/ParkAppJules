package com.parkmind.autofinder.background

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.google.android.gms.location.*
import com.parkmind.autofinder.ParkMindApp
import com.parkmind.autofinder.R
import com.parkmind.autofinder.ui.MainActivity
import kotlinx.coroutines.*

class ParkingMonitorService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var activityRecognitionClient: ActivityRecognitionClient

    private val parkingRepo by lazy { (application as ParkMindApp).parkingRepository }

    override fun onCreate() {
        super.onCreate()
        Log.d("ParkMind", "Service Created")
        startForegroundServiceNotification()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        activityRecognitionClient = ActivityRecognition.getClient(this)

        registerActivityTransitions()
    }

    private fun startForegroundServiceNotification() {
        val channelId = "parkmind_bg_channel"
        val channel = NotificationChannel(channelId, "ParkMind Detector", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("ParkMind Active")
            .setContentText("Auto-detecting your trips...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                1,
                notification,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                } else {
                    0
                }
            )
        } else {
            startForeground(1, notification)
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerActivityTransitions() {
        if (!hasPermissions()) return

        val transitions = listOf(
            ActivityTransition.Builder()
                .setActivityType(DetectedActivity.IN_VEHICLE)
                .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_EXIT)
                .build(),
            ActivityTransition.Builder()
                .setActivityType(DetectedActivity.IN_VEHICLE)
                .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER)
                .build()
        )

        val request = ActivityTransitionRequest(transitions)
        val intent = Intent(this, ActivityTransitionReceiver::class.java).apply {
            action = "com.parkmind.autofinder.ACTION_TRANSITION_UPDATE"
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        activityRecognitionClient.requestActivityTransitionUpdates(request, pendingIntent)
            .addOnSuccessListener { Log.d("ParkMind", "AR Registered") }
            .addOnFailureListener { e -> Log.e("ParkMind", "AR Registration Failed", e) }
    }

    private fun handleTransitionResult(result: ActivityTransitionResult) {
        for (event in result.transitionEvents) {
            Log.d("ParkMind", "Event: type=${event.activityType} transition=${event.transitionType}")

            // If user EXITS vehicle, capture location
            if (event.activityType == DetectedActivity.IN_VEHICLE &&
                event.transitionType == ActivityTransition.ACTIVITY_TRANSITION_EXIT) {
                Log.i("ParkMind", "Vehicle EXIT detected -> Possible Parking Event")
                captureLocation()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun captureLocation() {
        if (!hasPermissions()) return

        // Request high accuracy location once
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    serviceScope.launch {
                        parkingRepo.saveParking(location.latitude, location.longitude)
                        Log.i("ParkMind", "Parking Location Saved: ${location.latitude}, ${location.longitude}")
                        notifyUserOfParking()
                    }
                }
            }
    }

    private fun notifyUserOfParking() {
        // Optional: Send a specific notification that parking was saved
        val channelId = "parkmind_events_channel"
        val channel = NotificationChannel(channelId, "ParkMind Events", NotificationManager.IMPORTANCE_DEFAULT)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Parking Location Saved")
            .setContentText("ParkMind remembered where you parked.")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(2, notification)
    }

    private fun hasPermissions(): Boolean {
        // Checking base permissions.
        // Note: For full AR in background, BACKGROUND_LOCATION and ACTIVITY_RECOGNITION are vital.
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
               ActivityCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.hasExtra("KEY_TRANSITION_RESULT") == true) {
            val result = intent.getParcelableExtra<ActivityTransitionResult>("KEY_TRANSITION_RESULT")
            result?.let { handleTransitionResult(it) }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun enqueueTransition(context: Context, result: ActivityTransitionResult) {
            val intent = Intent(context, ParkingMonitorService::class.java).apply {
                putExtra("KEY_TRANSITION_RESULT", result)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
