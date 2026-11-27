package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity

/**
 * Receives Play Services Activity Transition events:
 * - IN_VEHICLE ENTER -> Pauses accelerometer step counting on bumpy Indian roads / motorbikes.
 * - IN_VEHICLE EXIT  -> Resumes step counting automatically.
 * - ON_BICYCLE       -> Separates bicycle rides from motorbike commutes.
 */
class ActivityTransitionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null || !ActivityTransitionResult.hasResult(intent)) return
        val result = runCatching { ActivityTransitionResult.extractResult(intent) }.getOrNull() ?: return

        var inVehicle = StepStorageBridge.stepSnapshot.value.pausedInVehicle
        var onBicycle = StepStorageBridge.stepSnapshot.value.onBicycleDetected

        for (event in result.transitionEvents) {
            val entered = event.transitionType == ActivityTransition.ACTIVITY_TRANSITION_ENTER
            when (event.activityType) {
                DetectedActivity.IN_VEHICLE -> {
                    inVehicle = entered
                    if (entered) onBicycle = false
                }
                DetectedActivity.ON_BICYCLE -> {
                    onBicycle = entered
                    if (entered) inVehicle = false
                }
                DetectedActivity.WALKING, DetectedActivity.RUNNING -> {
                    if (entered) {
                        inVehicle = false
                        onBicycle = false
                    }
                }
            }
        }
        StepStorageBridge.setActivityState(context, inVehicle = inVehicle, onBicycle = onBicycle)
    }
}
