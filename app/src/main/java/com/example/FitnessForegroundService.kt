package com.example

import android.Manifest
import android.annotation.SuppressLint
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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.data.CyclingLiveState
import com.example.data.CyclingRide
import com.example.data.RideMode
import com.example.service.ActivityTransitionReceiver
import com.example.service.StepSensorController
import com.example.service.StepStorageBridge
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.ActivityRecognitionClient
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionRequest
import com.google.android.gms.location.DetectedActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "FitnessForegroundSvc"

/**
 * Production Android Foreground Service in the com.example package handling both:
 * 1. Background hardware step counting (Sensor.TYPE_STEP_COUNTER + accelerometer fallback)
 *    with height-calibrated stride length and Activity Recognition IN_VEHICLE vibration filtering.
 * 2. Background cycling & bike activity tracking via FusedLocationProviderClient +
 *    DetectedActivity.ON_BICYCLE transitions, GPS accuracy (< 25m) & speed-spike (> 65 km/h) filters,
 *    and dedicated Android notification channels for Steps and Cycling.
 */
class FitnessForegroundService : Service() {

    private lateinit var stepController: StepSensorController
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var activityRecognitionClient: ActivityRecognitionClient
    private var transitionPendingIntent: PendingIntent? = null
    private var isForegroundPromoted = false

    // Cycling session state when cycling mode is active inside FitnessForegroundService
    private var cyclingActive = false
    private var cyclingPaused = false
    private var rideMode = RideMode.BICYCLE
    private var rideStartEpochMs = 0L
    private var accumulatedPausedMs = 0L
    private var pauseStartEpochMs = 0L
    private var lastValidLocation: Location? = null
    private var totalDistanceMeters = 0.0
    private var maxSpeedKmh = 0f
    private var latestSpeedKmh = 0f
    private var motorbikeDetected = false

    private val timerHandler = Handler(Looper.getMainLooper())
    private val cyclingTicker = object : Runnable {
        override fun run() {
            if (cyclingActive && !cyclingPaused) {
                publishCyclingLiveState(currentSpeedKmh = latestSpeedKmh)
                timerHandler.postDelayed(this, 1000L)
            }
        }
    }

    private val cyclingLocationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            if (!cyclingActive || cyclingPaused) return
            for (loc in result.locations) {
                processCyclingLocation(loc)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        StepStorageBridge.initialize(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        activityRecognitionClient = ActivityRecognition.getClient(this)
        createNotificationChannels()
        stepController = StepSensorController(this) { todaySteps ->
            updateLiveNotification(todaySteps)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                if (cyclingActive) finalizeCyclingRide()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_CYCLING -> {
                val modeName = intent.getStringExtra(EXTRA_RIDE_MODE) ?: RideMode.BICYCLE.name
                rideMode = runCatching { RideMode.valueOf(modeName) }.getOrDefault(RideMode.BICYCLE)
                startCyclingSession()
            }
            ACTION_PAUSE_CYCLING -> {
                if (cyclingActive && !cyclingPaused) {
                    cyclingPaused = true
                    pauseStartEpochMs = System.currentTimeMillis()
                    latestSpeedKmh = 0f
                    timerHandler.removeCallbacks(cyclingTicker)
                    publishCyclingLiveState(currentSpeedKmh = 0f)
                }
            }
            ACTION_RESUME_CYCLING -> {
                if (cyclingActive && cyclingPaused) {
                    accumulatedPausedMs += (System.currentTimeMillis() - pauseStartEpochMs)
                    cyclingPaused = false
                    lastValidLocation = null
                    publishCyclingLiveState(currentSpeedKmh = 0f)
                    timerHandler.removeCallbacks(cyclingTicker)
                    timerHandler.postDelayed(cyclingTicker, 1000L)
                }
            }
            ACTION_STOP_CYCLING -> {
                if (cyclingActive) {
                    finalizeCyclingRide()
                }
            }
        }

        val initialSteps = StepStorageBridge.stepSnapshot.value.todaySteps
        if (!promoteForegroundWithCorrectType(initialSteps)) {
            Log.e(TAG, "Unable to promote foreground service due to missing runtime permissions; stopping cleanly.")
            stopSelf()
            return START_NOT_STICKY
        }

        val hasActivityPerm = hasActivityRecognitionPermission(this)
        val started = stepController.start(allowHardwareStepSensor = hasActivityPerm)
        StepStorageBridge.setServiceRunning(
            running = started,
            usingHardwareHub = stepController.usingHardwareHub
        )

        if (hasActivityPerm) {
            if (transitionPendingIntent == null) {
                registerActivityTransitions()
            }
        } else {
            Log.w(TAG, "ACTIVITY_RECOGNITION not granted; running accelerometer fallback only.")
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCyclingLocationUpdates()
        stepController.stop()
        unregisterActivityTransitions()
        StepStorageBridge.setServiceRunning(running = false, usingHardwareHub = false)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun promoteForegroundWithCorrectType(steps: Int): Boolean {
        val notification = buildNotification(steps)
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val hasHealthPerm = hasActivityRecognitionPermission(this)
                val hasLocPerm = hasLocationPermission(this)
                val serviceTypes = when {
                    cyclingActive && hasLocPerm && hasHealthPerm ->
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH or ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                    cyclingActive && hasLocPerm ->
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                    hasHealthPerm ->
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
                    else ->
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
                }
                startForeground(NOTIFICATION_ID, notification, serviceTypes)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            isForegroundPromoted = true
            true
        }.getOrElse { err ->
            Log.e(TAG, "startForeground failed: ${err.message}", err)
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun startCyclingSession() {
        if (!hasLocationPermission(this)) {
            Log.w(TAG, "Location permission missing; cannot start GPS cycling tracking.")
            return
        }
        cyclingActive = true
        cyclingPaused = false
        rideStartEpochMs = System.currentTimeMillis()
        accumulatedPausedMs = 0L
        lastValidLocation = null
        totalDistanceMeters = 0.0
        maxSpeedKmh = 0f
        latestSpeedKmh = 0f
        motorbikeDetected = rideMode == RideMode.MOTORBIKE_COMMUTE

        if (rideMode == RideMode.MOTORBIKE_COMMUTE) {
            StepStorageBridge.setActivityState(this, inVehicle = true, onBicycle = false)
        } else {
            StepStorageBridge.setActivityState(this, inVehicle = false, onBicycle = true)
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(1500L)
            .setMinUpdateDistanceMeters(4f)
            .build()

        runCatching {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                cyclingLocationCallback,
                Looper.getMainLooper()
            )
        }.onFailure { err ->
            Log.e(TAG, "Failed to request cycling location updates", err)
        }

        publishCyclingLiveState(currentSpeedKmh = 0f)
        timerHandler.removeCallbacks(cyclingTicker)
        timerHandler.postDelayed(cyclingTicker, 1000L)
    }

    private fun stopCyclingLocationUpdates() {
        timerHandler.removeCallbacks(cyclingTicker)
        runCatching { fusedLocationClient.removeLocationUpdates(cyclingLocationCallback) }
    }

    private fun processCyclingLocation(location: Location) {
        // Reject inaccurate GPS drift points (> 25m)
        if (location.accuracy > 25f) return

        val prev = lastValidLocation
        if (prev != null) {
            val deltaMeters = prev.distanceTo(location)
            val deltaSec = ((location.time - prev.time) / 1000.0).coerceAtLeast(0.5)
            val speedKmh = ((deltaMeters / deltaSec) * 3.6).toFloat()

            // Reject impossible bicycle GPS spikes (> 65 km/h)
            if (rideMode == RideMode.BICYCLE && speedKmh > 65f) {
                lastValidLocation = location
                return
            }

            if (rideMode == RideMode.BICYCLE && speedKmh > 45f) {
                motorbikeDetected = true
                StepStorageBridge.setActivityState(this, inVehicle = true, onBicycle = false)
            }

            if (deltaMeters >= 3f) {
                totalDistanceMeters += deltaMeters
                latestSpeedKmh = speedKmh
                if (speedKmh > maxSpeedKmh) maxSpeedKmh = speedKmh
                publishCyclingLiveState(currentSpeedKmh = speedKmh)
            }
        }
        lastValidLocation = location
    }

    private fun publishCyclingLiveState(currentSpeedKmh: Float) {
        val elapsedSec = (((System.currentTimeMillis() - rideStartEpochMs) - accumulatedPausedMs) / 1000L)
            .coerceAtLeast(1L)
            .toInt()
        val distanceKm = (totalDistanceMeters / 1000.0).toFloat()
        val avgSpeedKmh = if (elapsedSec > 0) (distanceKm / (elapsedSec / 3600f)) else 0f
        val weightKg = StepStorageBridge.getWeightKg(this)
        val effectiveMode = if (motorbikeDetected) RideMode.MOTORBIKE_COMMUTE else rideMode
        val calories = if (effectiveMode == RideMode.BICYCLE) {
            val met = when {
                avgSpeedKmh < 12f -> 4.0
                avgSpeedKmh < 18f -> 6.0
                else -> 8.0
            }
            (met * weightKg * (elapsedSec / 3600.0)).toInt()
        } else 0

        StepStorageBridge.updateCyclingLive(
            CyclingLiveState(
                isTracking = cyclingActive,
                isPaused = cyclingPaused,
                mode = effectiveMode,
                motorbikeDetected = motorbikeDetected,
                distanceKm = distanceKm,
                currentSpeedKmh = currentSpeedKmh,
                avgSpeedKmh = avgSpeedKmh,
                maxSpeedKmh = maxSpeedKmh,
                durationSec = elapsedSec,
                caloriesBurned = calories
            )
        )
        updateLiveNotification(StepStorageBridge.stepSnapshot.value.todaySteps)
    }

    private fun finalizeCyclingRide() {
        stopCyclingLocationUpdates()
        val live = StepStorageBridge.cyclingLive.value
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        if (live.durationSec >= 10 || live.distanceKm >= 0.05f) {
            StepStorageBridge.publishCompletedRide(
                CyclingRide(
                    id = "ride_${System.currentTimeMillis()}",
                    dateIso = today,
                    timeLabel = timeLabel,
                    durationSec = live.durationSec,
                    distanceKm = live.distanceKm,
                    avgSpeedKmh = live.avgSpeedKmh,
                    maxSpeedKmh = live.maxSpeedKmh,
                    caloriesBurned = live.caloriesBurned,
                    mode = live.mode
                )
            )
        }
        cyclingActive = false
        cyclingPaused = false
        StepStorageBridge.setActivityState(this, inVehicle = false, onBicycle = false)
        StepStorageBridge.updateCyclingLive(CyclingLiveState(mode = rideMode))
        updateLiveNotification(StepStorageBridge.stepSnapshot.value.todaySteps)
    }

    @SuppressLint("MissingPermission")
    private fun registerActivityTransitions() {
        val trackedActivities = listOf(
            DetectedActivity.WALKING,
            DetectedActivity.RUNNING,
            DetectedActivity.ON_BICYCLE,
            DetectedActivity.IN_VEHICLE,
            DetectedActivity.STILL
        )
        val transitions = trackedActivities.flatMap { activityType ->
            listOf(
                ActivityTransition.Builder()
                    .setActivityType(activityType)
                    .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_ENTER)
                    .build(),
                ActivityTransition.Builder()
                    .setActivityType(activityType)
                    .setActivityTransition(ActivityTransition.ACTIVITY_TRANSITION_EXIT)
                    .build()
            )
        }
        val request = ActivityTransitionRequest(transitions)
        val intent = Intent(this, ActivityTransitionReceiver::class.java).apply {
            action = ACTION_ACTIVITY_TRANSITION
            setPackage(packageName)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val pi = PendingIntent.getBroadcast(this, REQUEST_CODE_TRANSITIONS, intent, flags)
        transitionPendingIntent = pi

        runCatching {
            activityRecognitionClient.requestActivityTransitionUpdates(request, pi)
                .addOnSuccessListener {
                    Log.d(TAG, "ActivityTransitionUpdates registered for walking, cycling & vehicle filtering.")
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "ActivityTransitionUpdates registration failed: ${err.message}")
                }
        }.onFailure { err ->
            Log.w(TAG, "ActivityTransitionUpdates registration unavailable: ${err.message}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun unregisterActivityTransitions() {
        val pi = transitionPendingIntent ?: return
        runCatching {
            activityRecognitionClient.removeActivityTransitionUpdates(pi)
        }
        transitionPendingIntent = null
    }

    private fun updateLiveNotification(steps: Int) {
        if (!isForegroundPromoted || !hasNotificationPermission(this)) return
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mgr.notify(NOTIFICATION_ID, buildNotification(steps))
    }

    private fun buildNotification(steps: Int): Notification {
        val heightCm = StepStorageBridge.getHeightCm(this)
        val strideMeters = (heightCm * 0.415) / 100.0
        val stepKm = (steps * strideMeters) / 1000.0

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FitnessForegroundService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = if (cyclingActive) CHANNEL_CYCLING_ID else CHANNEL_STEPS_ID
        val title = if (cyclingActive) {
            if (rideMode == RideMode.BICYCLE) "Satyadhar Cycling & Steps" else "Satyadhar Commute Shield"
        } else {
            "Satyadhar Step & Health Tracker"
        }

        val liveRide = StepStorageBridge.cyclingLive.value
        val contentText = if (cyclingActive) {
            String.format(
                Locale.US,
                "Ride: %.2f km (%.1f km/h) • Steps: %d",
                liveRide.distanceKm,
                liveRide.currentSpeedKmh,
                steps
            )
        } else {
            val statusSuffix = when {
                StepStorageBridge.isInVehicle() -> " • Vehicle filter ON"
                StepStorageBridge.isOnBicycle() -> " • Cycling detected"
                else -> ""
            }
            String.format(Locale.US, "%d steps • %.2f km today%s", steps, stepKm, statusSuffix)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openIntent)

        if (cyclingActive) {
            val toggleAction = if (cyclingPaused) ACTION_RESUME_CYCLING else ACTION_PAUSE_CYCLING
            val toggleLabel = if (cyclingPaused) "Resume" else "Pause"
            val toggleIntent = PendingIntent.getService(
                this,
                2,
                Intent(this, FitnessForegroundService::class.java).apply { action = toggleAction },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(0, toggleLabel, toggleIntent)
        }

        return builder
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val stepsChannel = NotificationChannel(
                CHANNEL_STEPS_ID,
                "Step Counter & Health Activity",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps hardware step counting and vehicle vibration filtering active in the background."
                setShowBadge(false)
            }

            val cyclingChannel = NotificationChannel(
                CHANNEL_CYCLING_ID,
                "Cycling & Bike Activity Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays real-time GPS distance, speed, and calories during cycling rides."
                setShowBadge(false)
            }

            mgr.createNotificationChannel(stepsChannel)
            mgr.createNotificationChannel(cyclingChannel)
        }
    }

    companion object {
        const val CHANNEL_STEPS_ID = "satyadhar_health_steps"
        const val CHANNEL_CYCLING_ID = "satyadhar_cycling_activity"
        private const val NOTIFICATION_ID = 2001
        private const val REQUEST_CODE_TRANSITIONS = 4102

        const val ACTION_START = "org.satyadhar.india.START_STEPS"
        const val ACTION_STOP = "org.satyadhar.india.STOP_STEPS"
        const val ACTION_START_CYCLING = "org.satyadhar.india.START_CYCLING"
        const val ACTION_PAUSE_CYCLING = "org.satyadhar.india.PAUSE_CYCLING"
        const val ACTION_RESUME_CYCLING = "org.satyadhar.india.RESUME_CYCLING"
        const val ACTION_STOP_CYCLING = "org.satyadhar.india.STOP_CYCLING"
        const val ACTION_ACTIVITY_TRANSITION = "org.satyadhar.india.ACTION_ACTIVITY_TRANSITION"
        const val EXTRA_RIDE_MODE = "extra_ride_mode"

        fun hasActivityRecognitionPermission(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED

        fun hasLocationPermission(context: Context): Boolean =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

        fun hasNotificationPermission(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        fun requiredFitnessPermissions(includeLocation: Boolean = false): Array<String> {
            val perms = mutableListOf<String>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                perms.add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (includeLocation) {
                perms.add(Manifest.permission.ACCESS_FINE_LOCATION)
                perms.add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            return perms.toTypedArray()
        }

        fun start(context: Context) {
            val intent = Intent(context, FitnessForegroundService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun startCycling(context: Context, mode: RideMode) {
            val intent = Intent(context, FitnessForegroundService::class.java).apply {
                action = ACTION_START_CYCLING
                putExtra(EXTRA_RIDE_MODE, mode.name)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun sendCyclingAction(context: Context, action: String) {
            val intent = Intent(context, FitnessForegroundService::class.java).apply {
                this.action = action
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FitnessForegroundService::class.java))
        }
    }
}
