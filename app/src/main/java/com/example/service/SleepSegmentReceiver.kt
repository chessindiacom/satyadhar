package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.SleepClassifyEvent
import com.google.android.gms.location.SleepSegmentEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val RECEIVER_TAG = "SleepSegmentReceiver"

/**
 * BroadcastReceiver registered in AndroidManifest.xml to capture Google Play Services
 * SleepSegmentEvent and SleepClassifyEvent broadcasts overnight and persist them directly
 * into the daily sleep log via SleepTrackingManager.
 */
class SleepSegmentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val hasSegments = runCatching { SleepSegmentEvent.hasEvents(intent) }.getOrDefault(false)
        val hasClassify = runCatching { SleepClassifyEvent.hasEvents(intent) }.getOrDefault(false)
        if (!hasSegments && !hasClassify) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (hasClassify) {
                    val classifyEvents = SleepClassifyEvent.extractEvents(intent)
                    Log.d(RECEIVER_TAG, "Received ${classifyEvents.size} SleepClassifyEvent(s)")
                    SleepTrackingManager.handleSleepClassifyEvents(appContext, classifyEvents)
                }

                if (hasSegments) {
                    val segmentEvents = SleepSegmentEvent.extractEvents(intent)
                    Log.d(RECEIVER_TAG, "Received ${segmentEvents.size} SleepSegmentEvent(s)")
                    SleepTrackingManager.processSleepSegmentEventsToDailyLog(appContext, segmentEvents)
                }
            } catch (err: Exception) {
                Log.e(RECEIVER_TAG, "Failed to process sleep broadcast event", err)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
