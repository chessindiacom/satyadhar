package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.CyclingLiveState
import com.example.data.CyclingRide
import com.example.data.RideMode
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dedicated GPS Foreground Service (foregroundServiceType="location") for Bike Riding & Cycling:
 * - Uses FusedLocationProviderClient with strict GPS Drift Filter (ignores accuracy > 25m
 *   and speed spikes > 65 km/h in Bicycle Workout Mode).
 * - Computes MET-based calories scaled by live cycling speed.
 * - Keeps Motorbike/Scooter Commute mode separate so it never inflates workout calories or steps.
 */
class CyclingTrackerService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    private var rideMode: RideMode = RideMode.BICYCLE
    private var isPaused = false
    private var lastValidLocation: Location? = null
    private var totalDistanceMeters = 0.0
    private var durationSeconds = 0
    private var currentSpeedKmh = 0f
    private var maxSpeedKmh = 0f

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            if (isPaused) return
            for (loc in result.locations) {
                processLocation(loc)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                isPaused = true
                pushLiveState()
                return START_STICKY
            }
            ACTION_RESUME -> {
                isPaused = false
                lastValidLocation = null
                pushLiveState()
                return START_STICKY
            }
            ACTION_FINISH -> {
                finishAndPublishRide()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val modeName = intent.getStringExtra(EXTRA_MODE) ?: RideMode.BICYCLE.name
                rideMode = runCatching { RideMode.valueOf(modeName) }.getOrDefault(RideMode.BICYCLE)
                isPaused = false
                totalDistanceMeters = 0.0
                durationSeconds = 0
                currentSpeedKmh = 0f
                maxSpeedKmh = 0f
                lastValidLocation = null

                val notification = buildNotification()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                startLocationUpdates()
                startDurationTimer()
                pushLiveState()
            }
        }
        return START_STICKY
    }

    private fun startLocationUpdates() {
        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2500L)
            .setMinUpdateIntervalMillis(1500L)
            .setMinUpdateDistanceMeters(3f)
            .build()

        runCatching {
            fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        }
    }

    private fun startDurationTimer() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                if (!isPaused) {
                    durationSeconds += 1
                    pushLiveState()
                    updateNotification()
                }
            }
        }
    }

    private fun processLocation(location: Location) {
        // Strict GPS Drift Filter #1: reject noisy indoor/multipath readings > 25m
        if (!location.hasAccuracy() || location.accuracy > 25f) return

        val prev = lastValidLocation
        if (prev != null) {
            val deltaMeters = prev.distanceTo(location).toDouble()
            val deltaSec = ((location.time - prev.time) / 1000.0).coerceAtLeast(0.5)
            val derivedSpeedKmh = ((deltaMeters / deltaSec) * 3.6).toFloat()
            val reportedSpeedKmh = if (location.hasSpeed()) location.speed * 3.6f else derivedSpeedKmh
            val speedKmh = if (reportedSpeedKmh > 0.5f) reportedSpeedKmh else derivedSpeedKmh

            // Strict GPS Drift Filter #2: reject unrealistic > 65 km/h spikes in Bicycle Workout Mode
            if (rideMode == RideMode.BICYCLE && speedKmh > 65f) {
                return
            }
            // Filter tiny jitter when stopped at a traffic light (< 2.5m movement)
            if (deltaMeters >= 2.5 && deltaMeters < 350.0) {
                totalDistanceMeters += deltaMeters
                currentSpeedKmh = speedKmh.coerceIn(0f, 120f)
                if (currentSpeedKmh > maxSpeedKmh) {
                    maxSpeedKmh = currentSpeedKmh
                }
            } else {
                currentSpeedKmh = 0f
            }
        }
        lastValidLocation = location
        pushLiveState()
    }

    private fun computeCalories(avgSpeedKmh: Float): Int {
        // Motorbike/scooter commutes never inflate workout calories
        if (rideMode == RideMode.MOTORBIKE_COMMUTE) return 0
        val hours = durationSeconds / 3600.0
        if (hours <= 0.0) return 0
        val weightKg = StepStorageBridge.getWeightKg(this).toDouble()
        val met = when {
            avgSpeedKmh < 12f -> 4.5
            avgSpeedKmh < 16f -> 6.0
            avgSpeedKmh < 20f -> 8.0
            avgSpeedKmh < 25f -> 10.0
            else -> 12.0
        }
        return (met * weightKg * hours).toInt()
    }

    private fun pushLiveState() {
        val distKm = (totalDistanceMeters / 1000.0).toFloat()
        val avgSpeed = if (durationSeconds > 3) (distKm / (durationSeconds / 3600f)) else 0f
        StepStorageBridge.updateCyclingLive(
            CyclingLiveState(
                isTracking = true,
                isPaused = isPaused,
                mode = rideMode,
                motorbikeDetected = StepStorageBridge.isInVehicle(),
                distanceKm = distKm,
                currentSpeedKmh = currentSpeedKmh,
                avgSpeedKmh = avgSpeed,
                maxSpeedKmh = maxSpeedKmh,
                durationSec = durationSeconds,
                caloriesBurned = computeCalories(avgSpeed)
            )
        )
    }

    private fun finishAndPublishRide() {
        val distKm = (totalDistanceMeters / 1000.0).toFloat()
        val avgSpeed = if (durationSeconds > 3) (distKm / (durationSeconds / 3600f)) else 0f
        if (durationSeconds >= 5 || distKm >= 0.05f) {
            val ride = CyclingRide(
                id = "ride_${System.currentTimeMillis()}",
                dateIso = StepStorageBridge.todayIso(),
                timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                durationSec = durationSeconds,
                distanceKm = distKm,
                avgSpeedKmh = avgSpeed,
                maxSpeedKmh = maxSpeedKmh,
                caloriesBurned = computeCalories(avgSpeed),
                mode = rideMode
            )
            StepStorageBridge.publishCompletedRide(ride)
        }
        StepStorageBridge.updateCyclingLive(CyclingLiveState(mode = rideMode))
    }

    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        serviceScope.cancel()
        runCatching { fusedClient.removeLocationUpdates(locationCallback) }
        StepStorageBridge.updateCyclingLive(CyclingLiveState(mode = rideMode))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun updateNotification() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mgr.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val distKm = totalDistanceMeters / 1000.0
        val title = if (rideMode == RideMode.BICYCLE) {
            "Satyadhar Bicycle Ride Active"
        } else {
            "Satyadhar Motorbike Commute (Steps Paused)"
        }
        val openIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(
                String.format(
                    Locale.US,
                    "%.2f km • %.1f km/h • %02d:%02d",
                    distKm,
                    currentSpeedKmh,
                    durationSeconds / 60,
                    durationSeconds % 60
                )
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Satyadhar Cycling & GPS Ride Tracker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks live bicycle distance, speed, and MET calories with GPS drift filtering."
            }
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            mgr.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "satyadhar_cycling_gps"
        private const val NOTIFICATION_ID = 2002
        const val ACTION_START = "org.satyadhar.india.CYCLE_START"
        const val ACTION_PAUSE = "org.satyadhar.india.CYCLE_PAUSE"
        const val ACTION_RESUME = "org.satyadhar.india.CYCLE_RESUME"
        const val ACTION_FINISH = "org.satyadhar.india.CYCLE_FINISH"
        const val EXTRA_MODE = "ride_mode"

        fun start(context: Context, mode: RideMode) {
            val intent = Intent(context, CyclingTrackerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MODE, mode.name)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun sendAction(context: Context, action: String) {
            val intent = Intent(context, CyclingTrackerService::class.java).apply {
                this.action = action
            }
            context.startService(intent)
        }
    }
}
