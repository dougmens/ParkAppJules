package com.parkmind.autofinder.background

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.ActivityTransitionResult
import com.parkmind.autofinder.background.ParkingMonitorService

class ActivityTransitionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (ActivityTransitionResult.hasResult(intent)) {
            val result = ActivityTransitionResult.extractResult(intent) ?: return
            Log.d("ParkMind", "AR Transition Received")

            // Forward the result to the service to handle logic
            ParkingMonitorService.enqueueTransition(context, result)
        }
    }
}
