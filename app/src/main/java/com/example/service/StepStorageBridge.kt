package com.example.service

import android.content.Context
import com.example.data.CyclingLiveState
import com.example.data.CyclingRide
import com.example.data.RideMode
import com.example.data.SleepLogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HardwareStepSnapshot(
    val dateIso: String = "",
    val todaySteps: Int = 0,
    val usingHardwareHub: Boolean = false,
    val serviceRunning: Boolean = false,
    val pausedInVehicle: Boolean = false,
    val onBicycleDetected: Boolean = false
)

/**
 * Process-wide SharedPreferences + StateFlow bridge coordinating:
 * - FitnessForegroundService (hardware TYPE_STEP_COUNTER baseline & offset)
 * - BootCompletedReceiver (Android 15+ safe reboot carry-forward)
 * - ActivityTransitionReceiver (motorbike IN_VEHICLE vibration filter & ON_BICYCLE detection)
 * - SleepSegmentReceiver (Play Services Sleep API overnight capture)
 * - CyclingTrackerService (live GPS workout telemetry)
 */
object StepStorageBridge {

    private const val PREFS_NAME = "satyadhar_hardware_bridge"
    private const val KEY_DATE = "step_date_iso"
    private const val KEY_BASELINE = "daily_baseline_steps"
    private const val KEY_LAST_HW = "last_saved_hardware_steps"
    private const val KEY_REBOOT_OFFSET = "reboot_carry_offset"
    private const val KEY_TODAY_STEPS = "today_steps"
    private const val KEY_HEIGHT_CM = "user_height_cm"
    private const val KEY_WEIGHT_KG = "user_weight_kg"
    private const val KEY_IN_VEHICLE = "in_vehicle_paused"
    private const val KEY_PENDING_SLEEP_DATE = "pending_sleep_date"
    private const val KEY_PENDING_SLEEP_START = "pending_sleep_start"
    private const val KEY_PENDING_SLEEP_END = "pending_sleep_end"
    private const val KEY_PENDING_SLEEP_MINS = "pending_sleep_mins"

    private val _stepSnapshot = MutableStateFlow(HardwareStepSnapshot(dateIso = todayIso()))
    val stepSnapshot: StateFlow<HardwareStepSnapshot> = _stepSnapshot.asStateFlow()

    private val _cyclingLive = MutableStateFlow(CyclingLiveState())
    val cyclingLive: StateFlow<CyclingLiveState> = _cyclingLive.asStateFlow()

    private val _completedRideEvent = MutableStateFlow<CyclingRide?>(null)
    val completedRideEvent: StateFlow<CyclingRide?> = _completedRideEvent.asStateFlow()

    private val _pendingSleepSegment = MutableStateFlow<SleepLogEntry?>(null)
    val pendingSleepSegment: StateFlow<SleepLogEntry?> = _pendingSleepSegment.asStateFlow()

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun todayDayLabel(): String = SimpleDateFormat("EEE", Locale.US).format(Date())

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayIso()
        val storedDate = prefs.getString(KEY_DATE, today) ?: today
        val steps = if (storedDate == today) prefs.getInt(KEY_TODAY_STEPS, 0) else 0
        if (storedDate != today) {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putInt(KEY_TODAY_STEPS, 0)
                .putInt(KEY_REBOOT_OFFSET, 0)
                .putLong(KEY_BASELINE, -1L)
                .apply()
        }
        val inVehicle = prefs.getBoolean(KEY_IN_VEHICLE, false)
        _stepSnapshot.value = _stepSnapshot.value.copy(
            dateIso = today,
            todaySteps = steps,
            pausedInVehicle = inVehicle
        )

        val pendingMins = prefs.getInt(KEY_PENDING_SLEEP_MINS, 0)
        val pendingDate = prefs.getString(KEY_PENDING_SLEEP_DATE, "") ?: ""
        if (pendingMins > 0 && pendingDate == today) {
            _pendingSleepSegment.value = SleepLogEntry(
                dateIso = today,
                dayLabel = todayDayLabel(),
                startTimeLabel = prefs.getString(KEY_PENDING_SLEEP_START, "11:00 PM") ?: "11:00 PM",
                endTimeLabel = prefs.getString(KEY_PENDING_SLEEP_END, "6:30 AM") ?: "6:30 AM",
                durationMinutes = pendingMins,
                confirmed = false,
                autoDetected = true
            )
        } else if (pendingMins > 0 && pendingDate.isNotBlank() && pendingDate != today) {
            // Expire stale unconfirmed segment from previous days
            prefs.edit()
                .remove(KEY_PENDING_SLEEP_DATE)
                .remove(KEY_PENDING_SLEEP_MINS)
                .apply()
            _pendingSleepSegment.value = null
        }
    }

    fun updateUserBodyMetrics(context: Context, heightCm: Float, weightKg: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_HEIGHT_CM, heightCm)
            .putFloat(KEY_WEIGHT_KG, weightKg)
            .apply()
    }

    fun getHeightCm(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_HEIGHT_CM, 168f)

    fun getWeightKg(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_WEIGHT_KG, 64f)

    fun setServiceRunning(running: Boolean, usingHardwareHub: Boolean) {
        _stepSnapshot.value = _stepSnapshot.value.copy(
            serviceRunning = running,
            usingHardwareHub = usingHardwareHub
        )
    }

    fun isInVehicle(): Boolean = _stepSnapshot.value.pausedInVehicle
    fun isOnBicycle(): Boolean = _stepSnapshot.value.onBicycleDetected

    fun setActivityState(context: Context, inVehicle: Boolean, onBicycle: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IN_VEHICLE, inVehicle)
            .apply()
        _stepSnapshot.value = _stepSnapshot.value.copy(
            pausedInVehicle = inVehicle,
            onBicycleDetected = onBicycle
        )
        _cyclingLive.value = _cyclingLive.value.copy(
            motorbikeDetected = inVehicle
        )
    }

    /**
     * Hardware TYPE_STEP_COUNTER update:
     * Recovers every step walked while locked/closed via persistent dailyBaselineSteps
     * and handles device reboots cleanly if hardwareSteps drops below saved baseline.
     */
    @Synchronized
    fun onHardwareStepCounterReading(context: Context, cumulativeHardwareSteps: Long): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayIso()
        val storedDate = prefs.getString(KEY_DATE, today) ?: today
        var baseline = prefs.getLong(KEY_BASELINE, -1L)
        var rebootOffset = prefs.getInt(KEY_REBOOT_OFFSET, 0)
        val currentTodaySteps = prefs.getInt(KEY_TODAY_STEPS, 0)

        if (storedDate != today) {
            // New calendar day: reset midnight baseline cleanly
            rebootOffset = 0
            baseline = cumulativeHardwareSteps
        } else if (baseline < 0L || cumulativeHardwareSteps < baseline) {
            // First tick of day or post-reboot hardware counter reset: carry forward previous todaySteps
            rebootOffset = currentTodaySteps
            baseline = cumulativeHardwareSteps
        }

        val deltaSinceBaseline = (cumulativeHardwareSteps - baseline).coerceAtLeast(0L).toInt()
        val computedToday = (rebootOffset + deltaSinceBaseline).coerceAtLeast(0)

        prefs.edit()
            .putString(KEY_DATE, today)
            .putLong(KEY_BASELINE, baseline)
            .putLong(KEY_LAST_HW, cumulativeHardwareSteps)
            .putInt(KEY_REBOOT_OFFSET, rebootOffset)
            .putInt(KEY_TODAY_STEPS, computedToday)
            .apply()

        _stepSnapshot.value = _stepSnapshot.value.copy(
            dateIso = today,
            todaySteps = computedToday,
            usingHardwareHub = true
        )
        return computedToday
    }

    /**
     * Accelerometer fallback or manual +250 Walk Test increment.
     * Skips accelerometer increments while IN_VEHICLE motorbike filter is active.
     */
    @Synchronized
    fun addManualOrAccelerometerSteps(context: Context, delta: Int, isAccelerometer: Boolean): Int {
        if (isAccelerometer && isInVehicle()) {
            return _stepSnapshot.value.todaySteps
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayIso()
        val storedDate = prefs.getString(KEY_DATE, today) ?: today
        val currentSteps = if (storedDate == today) prefs.getInt(KEY_TODAY_STEPS, 0) else 0
        val currentOffset = if (storedDate == today) prefs.getInt(KEY_REBOOT_OFFSET, 0) else 0

        val updatedSteps = (currentSteps + delta).coerceAtLeast(0)
        val updatedOffset = (currentOffset + delta).coerceAtLeast(0)

        prefs.edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_TODAY_STEPS, updatedSteps)
            .putInt(KEY_REBOOT_OFFSET, updatedOffset)
            .apply()

        _stepSnapshot.value = _stepSnapshot.value.copy(
            dateIso = today,
            todaySteps = updatedSteps
        )
        return updatedSteps
    }

    /**
     * Reboot safety called from BootCompletedReceiver without starting a restricted FGS.
     */
    @Synchronized
    fun handleDeviceReboot(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayIso()
        val storedDate = prefs.getString(KEY_DATE, today) ?: today
        val preservedSteps = if (storedDate == today) prefs.getInt(KEY_TODAY_STEPS, 0) else 0

        prefs.edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_REBOOT_OFFSET, preservedSteps)
            .putLong(KEY_BASELINE, -1L)
            .putLong(KEY_LAST_HW, -1L)
            .apply()
    }

    fun recordAutoSleepSegment(
        context: Context,
        startLabel: String,
        endLabel: String,
        durationMinutes: Int
    ) {
        val safeMins = durationMinutes.coerceIn(60, 900)
        val today = todayIso()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_SLEEP_DATE, today)
            .putString(KEY_PENDING_SLEEP_START, startLabel)
            .putString(KEY_PENDING_SLEEP_END, endLabel)
            .putInt(KEY_PENDING_SLEEP_MINS, safeMins)
            .apply()

        _pendingSleepSegment.value = SleepLogEntry(
            dateIso = today,
            dayLabel = todayDayLabel(),
            startTimeLabel = startLabel,
            endTimeLabel = endLabel,
            durationMinutes = safeMins,
            confirmed = false,
            autoDetected = true
        )
    }

    fun clearPendingSleepSegment(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PENDING_SLEEP_DATE)
            .remove(KEY_PENDING_SLEEP_MINS)
            .apply()
        _pendingSleepSegment.value = null
    }

    fun updateCyclingLive(state: CyclingLiveState) {
        _cyclingLive.value = state
    }

    fun publishCompletedRide(ride: CyclingRide) {
        _completedRideEvent.value = ride
    }

    fun consumeCompletedRide() {
        _completedRideEvent.value = null
    }

    fun resetAll(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        _stepSnapshot.value = HardwareStepSnapshot(dateIso = todayIso())
        _cyclingLive.value = CyclingLiveState(mode = RideMode.BICYCLE)
        _pendingSleepSegment.value = null
    }
}
