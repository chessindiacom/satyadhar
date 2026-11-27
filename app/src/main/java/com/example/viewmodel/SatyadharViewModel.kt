package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgeGroup
import com.example.data.AppLanguage
import com.example.data.AwarenessVideo
import com.example.data.BottomTab
import com.example.data.CyclingLiveState
import com.example.data.CyclingRide
import com.example.data.DailySwasthyaDay
import com.example.data.DesiFoodItem
import com.example.data.FamilyRole
import com.example.data.FoodProductRecord
import com.example.data.FoodScanResult
import com.example.data.FoodSwap
import com.example.data.HealthGoal
import com.example.data.IndianPantryDatabase
import com.example.data.IndianWellnessData
import com.example.data.IngredientAnalyzer
import com.example.data.LabSafetyReport
import com.example.data.LoggedMealEntry
import com.example.data.PranayamaType
import com.example.data.RideMode
import com.example.data.SatyadharApiClient
import com.example.data.SatyadharConfig
import com.example.data.SatyadharRepository
import com.example.data.ScanHistoryEntry
import com.example.data.SleepLogEntry
import com.example.data.StarterData
import com.example.data.StepTrackerState
import com.example.data.UserProfile
import com.example.data.VerdictLevel
import com.example.data.YogaPose
import com.example.data.YogaTrack
import com.example.FitnessForegroundService
import com.example.service.CyclingTrackerService
import com.example.service.IngredientOcrProcessor
import com.example.service.MorningSleepConfirmationCardState
import com.example.service.SleepTrackingManager
import com.example.service.StepSensorController
import com.example.service.StepStorageBridge
import com.example.service.VoiceCoachManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

data class ActiveVideoModal(
    val title: String,
    val youtubeId: String,
    val subtitle: String
)

enum class BreathPhase { INHALE, HOLD, EXHALE }

data class PranayamaState(
    val selectedType: PranayamaType = PranayamaType.ANULOM_VILOM,
    val isRunning: Boolean = false,
    val phase: BreathPhase = BreathPhase.INHALE,
    val phaseSecondsLeft: Int = 4,
    val totalSessionSecondsLeft: Int = 300, // 5 mins
    val completedCycles: Int = 0
)

data class SatyadharUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val activeTab: BottomTab = BottomTab.HOME,
    val showLanguageModal: Boolean = false,
    // Home: Steps, Sleep, Cycling, Thali, Water, Swasthya Score
    val stepState: StepTrackerState = StepTrackerState(),
    val currentSwapIndex: Int = 0,
    val sleepLogs: List<SleepLogEntry> = emptyList(),
    val pendingSleepSegment: SleepLogEntry? = null,
    val morningSleepCard: MorningSleepConfirmationCardState = MorningSleepConfirmationCardState(
        isVisible = false,
        isAutoDetected = false,
        headline = "",
        startTimeLabel = "11:00 PM",
        endTimeLabel = "6:30 AM",
        durationMinutes = 450,
        qualityBadge = "Optimal 7–9h",
        healthTip = ""
    ),
    val bedtimeReminderEnabled: Boolean = true,
    val sleepAutoActive: Boolean = false,
    val cyclingLive: CyclingLiveState = CyclingLiveState(),
    val cyclingRides: List<CyclingRide> = emptyList(),
    val waterGlassesToday: Int = 0,
    val waterDailyGoal: Int = 8,
    val loggedMealsToday: List<LoggedMealEntry> = emptyList(),
    val yogaMinutesToday: Int = 0,
    val weeklySwasthyaDays: List<DailySwasthyaDay> = emptyList(),
    // Scanner: 5-Layer + OCR + Search + History
    val isLiveCameraOpen: Boolean = false,
    val cameraInOcrMode: Boolean = false,
    val manualBarcodeInput: String = "",
    val productNameQuery: String = "",
    val productNameResults: List<FoodProductRecord> = emptyList(),
    val isSearchingByName: Boolean = false,
    val isScanningLookup: Boolean = false,
    val scanResult: FoodScanResult? = null,
    val notFoundBarcode: String? = null,
    val pendingOcrIngredientsForSubmit: String = "",
    val pendingOcrFssaiForSubmit: String? = null,
    val isSpeakingAudio: Boolean = false,
    val submittedProducts: Map<String, FoodProductRecord> = emptyMap(),
    val scanHistory: List<ScanHistoryEntry> = emptyList(),
    val junkAvoidedCount: Int = 0,
    // Reports, Lab & Kitchen Lab
    val reportsSearchQuery: String = "",
    val reportsSubTab: Int = 0, // 0 = Videos, 1 = Lab Reports, 2 = Kitchen Tests
    val labVerdictFilter: VerdictLevel? = null,
    val videos: List<AwarenessVideo> = StarterData.awarenessVideos,
    val labReports: List<LabSafetyReport> = StarterData.labSafetyReports,
    val activeVideoModal: ActiveVideoModal? = null,
    // Yoga + 12-Step Surya + Pranayama Pacer
    val selectedYogaTrack: YogaTrack = YogaTrack.HEIGHT_POSTURE,
    val currentPoseIndex: Int = 0,
    val poseSecondsRemaining: Int = 45,
    val isYogaTimerRunning: Boolean = false,
    val voiceCoachEnabled: Boolean = true,
    val pranayama: PranayamaState = PranayamaState(),
    // Profile / Cloud
    val isSyncingCloud: Boolean = false,
    val toastMessage: String? = null
) {
    val activeFoodSwap: FoodSwap
        get() = StarterData.foodSwaps[currentSwapIndex % StarterData.foodSwaps.size]

    val trackPoses: List<YogaPose>
        get() = when (selectedYogaTrack) {
            YogaTrack.SURYA_12_STEP -> IndianWellnessData.suryaNamaskar12Steps
            YogaTrack.PRANAYAMA -> emptyList()
            else -> StarterData.yogaPoses.filter { it.track == selectedYogaTrack }
        }

    val currentPose: YogaPose
        get() {
            val list = trackPoses
            return list.getOrElse(currentPoseIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))) {
                StarterData.yogaPoses.first()
            }
        }

    val todaySwasthyaScore: Int
        get() = weeklySwasthyaDays.lastOrNull()?.score ?: 0

    val weeklyAverageSwasthyaScore: Int
        get() = if (weeklySwasthyaDays.isEmpty()) 0
        else (weeklySwasthyaDays.sumOf { it.score } / weeklySwasthyaDays.size)

    val sleepConsistencyScore: Int
        get() {
            if (sleepLogs.isEmpty()) return 80
            val idealNights = sleepLogs.count { it.durationMinutes in 420..510 }
            val avgMins = sleepLogs.sumOf { it.durationMinutes } / sleepLogs.size
            val base = ((avgMins / 450f).coerceAtMost(1f) * 70f).toInt()
            val bonus = ((idealNights.toFloat() / sleepLogs.size) * 30f).toInt()
            return (base + bonus).coerceIn(20, 100)
        }

    val todayCaloriesLogged: Int get() = loggedMealsToday.sumOf { it.calories }
    val todayProteinLogged: Float get() = loggedMealsToday.sumOf { it.proteinGrams.toDouble() }.toFloat()

    val bicycleRidesLifetime: Int get() = cyclingRides.count { it.mode == RideMode.BICYCLE }
    val bicycleRidesThisWeek: Int get() = cyclingRides.take(14).count { it.mode == RideMode.BICYCLE }
}

class SatyadharViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SatyadharRepository(application)
    private val apiClient = SatyadharApiClient()
    private val voiceCoach = VoiceCoachManager(application)

    private val _uiState = MutableStateFlow(SatyadharUiState())
    val uiState: StateFlow<SatyadharUiState> = _uiState.asStateFlow()

    private var yogaTimerJob: Job? = null
    private var pranayamaJob: Job? = null
    private var toastJob: Job? = null
    private var initializedTrackFromGoal = false

    private val probeSensorAvailability = StepSensorController(application) {}

    init {
        StepStorageBridge.initialize(application)
        val autoSleepEnabled = SleepTrackingManager.isAutoTrackingEnabled(application)
        _uiState.update {
            it.copy(
                sleepAutoActive = autoSleepEnabled,
                morningSleepCard = SleepTrackingManager.buildMorningConfirmationState(
                    context = application,
                    pendingSegment = StepStorageBridge.pendingSleepSegment.value,
                    confirmedLogs = it.sleepLogs
                )
            )
        }
        viewModelScope.launch {
            IndianPantryDatabase.ensureLoaded(application)
        }
        observePersistedData()
        observeHardwareStepBridge()
        observeCyclingBridge()
        observeSleepBridge()
        observeVoiceState()
        loadLiveContentInBackground()
        startMidnightWatcher()
    }

    private fun observePersistedData() {
        viewModelScope.launch {
            repository.persistedDataFlow.collect { data ->
                StepStorageBridge.updateUserBodyMetrics(
                    getApplication(),
                    data.profile.heightCm,
                    data.profile.weightKg
                )
                val defaultTrack = data.profile.goal.defaultYogaTrack
                _uiState.update { current ->
                    val shouldInitTrack = !initializedTrackFromGoal && data.profile.onboardingCompleted
                    val nextTrack = if (shouldInitTrack) defaultTrack else current.selectedYogaTrack
                    val nextPoses = StarterData.yogaPoses.filter { it.track == nextTrack }
                    val nextDuration = if (shouldInitTrack) {
                        nextPoses.firstOrNull()?.durationSec ?: 45
                    } else {
                        current.poseSecondsRemaining
                    }
                    if (shouldInitTrack) initializedTrackFromGoal = true

                    val mergedSteps = maxOf(
                        data.stepsToday,
                        StepStorageBridge.stepSnapshot.value.todaySteps
                    )

                    current.copy(
                        isLoaded = true,
                        profile = data.profile,
                        stepState = current.stepState.copy(
                            dateIso = data.stepDateIso,
                            steps = mergedSteps,
                            dailyGoal = data.profile.goal.dailyStepGoal,
                            sensorAvailable = probeSensorAvailability.isAnySensorAvailable,
                            heightCm = data.profile.heightCm,
                            weightKg = data.profile.weightKg
                        ),
                        submittedProducts = data.submittedProducts,
                        scanHistory = data.scanHistory,
                        junkAvoidedCount = data.junkAvoidedCount,
                        sleepLogs = data.sleepLogs,
                        morningSleepCard = SleepTrackingManager.buildMorningConfirmationState(
                            context = getApplication(),
                            pendingSegment = current.pendingSleepSegment,
                            confirmedLogs = data.sleepLogs
                        ),
                        bedtimeReminderEnabled = data.bedtimeReminderEnabled,
                        cyclingRides = data.cyclingRides,
                        waterGlassesToday = data.waterGlassesToday,
                        waterDailyGoal = data.waterDailyGoal,
                        loggedMealsToday = data.loggedMealsToday,
                        yogaMinutesToday = data.yogaMinutesToday,
                        weeklySwasthyaDays = data.weeklySwasthyaDays,
                        selectedYogaTrack = nextTrack,
                        poseSecondsRemaining = nextDuration
                    )
                }
            }
        }
    }

    private fun observeHardwareStepBridge() {
        viewModelScope.launch {
            StepStorageBridge.stepSnapshot.collect { snap ->
                _uiState.update { state ->
                    state.copy(
                        stepState = state.stepState.copy(
                            dateIso = snap.dateIso.ifBlank { state.stepState.dateIso },
                            steps = snap.todaySteps,
                            sensorEnabled = snap.serviceRunning,
                            usingHardwareHub = snap.usingHardwareHub,
                            pausedInVehicle = snap.pausedInVehicle
                        )
                    )
                }
                if (snap.todaySteps > 0) {
                    repository.saveSteps(snap.todaySteps, snap.dateIso.ifBlank { repository.todayIso() })
                }
            }
        }
    }

    private fun observeCyclingBridge() {
        viewModelScope.launch {
            StepStorageBridge.cyclingLive.collect { live ->
                _uiState.update { it.copy(cyclingLive = live) }
            }
        }
        viewModelScope.launch {
            StepStorageBridge.completedRideEvent.collect { ride ->
                if (ride != null) {
                    repository.saveCyclingRide(ride)
                    StepStorageBridge.consumeCompletedRide()
                    val label = if (ride.mode == RideMode.BICYCLE) {
                        String.format(Locale.US, "Bicycle ride saved: %.2f km (%d kcal)!", ride.distanceKm, ride.caloriesBurned)
                    } else {
                        String.format(Locale.US, "Motorbike commute logged (%.2f km) — steps kept clean.", ride.distanceKm)
                    }
                    showToast(label)
                }
            }
        }
    }

    private fun observeSleepBridge() {
        viewModelScope.launch {
            StepStorageBridge.pendingSleepSegment.collect { pending ->
                _uiState.update { current ->
                    current.copy(
                        pendingSleepSegment = pending,
                        morningSleepCard = SleepTrackingManager.buildMorningConfirmationState(
                            context = getApplication(),
                            pendingSegment = pending,
                            confirmedLogs = current.sleepLogs
                        )
                    )
                }
            }
        }
    }

    private fun observeVoiceState() {
        viewModelScope.launch {
            voiceCoach.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeakingAudio = speaking) }
            }
        }
    }

    private fun startMidnightWatcher() {
        viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                val today = repository.todayIso()
                val trackedDate = _uiState.value.stepState.dateIso
                if (trackedDate.isNotBlank() && trackedDate != today) {
                    StepStorageBridge.initialize(getApplication())
                    repository.saveSteps(0, today)
                    showToast("New day started — daily counters reset cleanly!")
                }
            }
        }
    }

    private fun loadLiveContentInBackground() {
        if (!SatyadharConfig.isContentApiConfigured) return
        viewModelScope.launch {
            val live = apiClient.fetchLiveContent() ?: return@launch
            val (liveVideos, liveReports) = live
            _uiState.update { state ->
                val mergedVideos = (liveVideos + StarterData.awarenessVideos).distinctBy { it.youtubeId }
                val mergedReports = (liveReports + StarterData.labSafetyReports).distinctBy { it.id }
                state.copy(videos = mergedVideos, labReports = mergedReports)
            }
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    // --- Navigation, Language & Family Role ---

    fun selectTab(tab: BottomTab) {
        if (tab != BottomTab.SCAN && _uiState.value.isLiveCameraOpen) {
            _uiState.update { it.copy(isLiveCameraOpen = false, cameraInOcrMode = false) }
        }
        if (tab != BottomTab.YOGA) {
            if (_uiState.value.isYogaTimerRunning) pauseYogaTimer()
            if (_uiState.value.pranayama.isRunning) pausePranayama()
        }
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setLanguageModalVisible(visible: Boolean) {
        _uiState.update { it.copy(showLanguageModal = visible) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.saveLanguage(language)
            _uiState.update { state ->
                val updatedScan = reanalyzeScanIfPresent(state.scanResult, state.profile.goal, language, state.profile.activeFamilyRole)
                state.copy(
                    profile = state.profile.copy(language = language),
                    scanResult = updatedScan,
                    showLanguageModal = false
                )
            }
            showToast("Language: ${language.nativeName}")
        }
    }

    fun selectFamilyRole(role: FamilyRole) {
        viewModelScope.launch {
            repository.saveFamilyRole(role)
            _uiState.update { state ->
                val updatedScan = reanalyzeScanIfPresent(state.scanResult, state.profile.goal, state.profile.language, role)
                state.copy(
                    profile = state.profile.copy(activeFamilyRole = role),
                    scanResult = updatedScan
                )
            }
            val desc = when (role) {
                FamilyRole.SELF -> "Self profile active"
                FamilyRole.KIDS -> "Kids mode: strict alerts for dyes, sugar, caffeine & palm oil"
                FamilyRole.PARENTS_DIABETES_BP -> "Parents mode: strict alerts for hidden sugars, maida & sodium"
            }
            showToast(desc)
        }
    }

    private fun reanalyzeScanIfPresent(
        existing: FoodScanResult?,
        goal: HealthGoal,
        language: AppLanguage,
        role: FamilyRole
    ): FoodScanResult? {
        existing ?: return null
        return IngredientAnalyzer.analyze(
            product = FoodProductRecord(
                barcode = existing.barcode,
                productName = existing.productName,
                brand = existing.brand,
                ingredientsText = existing.ingredientsText,
                sugarPer100g = existing.sugarPer100g,
                sodiumMgPer100g = existing.sodiumMgPer100g,
                fssaiLicense = existing.fssaiLicense,
                source = existing.source
            ),
            userGoal = goal,
            language = language,
            familyRole = role
        )
    }

    // --- Onboarding & Profile ---

    fun completeOnboarding(
        name: String,
        heightCm: Float,
        weightKg: Float,
        ageGroup: AgeGroup,
        goal: HealthGoal
    ) {
        viewModelScope.launch {
            val current = _uiState.value.profile
            val updated = current.copy(
                name = name.ifBlank { "Bharat Citizen" },
                heightCm = heightCm.coerceIn(90f, 230f),
                weightKg = weightKg.coerceIn(20f, 200f),
                ageGroup = ageGroup,
                goal = goal,
                onboardingCompleted = true
            )
            repository.saveProfile(updated)
            StepStorageBridge.updateUserBodyMetrics(getApplication(), updated.heightCm, updated.weightKg)
            initializedTrackFromGoal = true
            selectYogaTrack(goal.defaultYogaTrack)
            showToast("Welcome to Satyadhar, ${updated.name}!")

            launch {
                val synced = apiClient.syncUserProfile(updated, _uiState.value.stepState.steps, _uiState.value.todaySwasthyaScore)
                if (synced) repository.markSyncedNow()
            }
        }
    }

    fun updateBodyMetrics(heightCm: Float, weightKg: Float) {
        val h = heightCm.coerceIn(90f, 230f)
        val w = weightKg.coerceIn(20f, 200f)
        StepStorageBridge.updateUserBodyMetrics(getApplication(), h, w)
        _uiState.update {
            it.copy(
                profile = it.profile.copy(heightCm = h, weightKg = w),
                stepState = it.stepState.copy(heightCm = h, weightKg = w)
            )
        }
        viewModelScope.launch {
            repository.updateBodyMetrics(h, w)
        }
    }

    fun jumpToRecommendedYogaTrack(track: YogaTrack) {
        selectYogaTrack(track)
        selectTab(BottomTab.YOGA)
    }

    fun openBhramariForSleep() {
        selectYogaTrack(YogaTrack.PRANAYAMA)
        selectPranayamaType(PranayamaType.BHRAMARI)
        selectTab(BottomTab.YOGA)
    }

    fun nextFoodSwap() {
        _uiState.update { it.copy(currentSwapIndex = (it.currentSwapIndex + 1) % StarterData.foodSwaps.size) }
    }

    // --- Pro Hardware Step Counter Foreground Service ---

    fun toggleStepForegroundService() {
        val running = _uiState.value.stepState.sensorEnabled
        if (running) {
            FitnessForegroundService.stop(getApplication())
            showToast("Step Foreground Service paused")
        } else {
            FitnessForegroundService.start(getApplication())
            showToast("Pro Hardware Step Service running in background!")
        }
    }

    fun addWalkTestSteps(delta: Int = 250) {
        val updated = StepStorageBridge.addManualOrAccelerometerSteps(
            context = getApplication(),
            delta = delta,
            isAccelerometer = false
        )
        viewModelScope.launch { repository.saveSteps(updated) }
        showToast("+$delta steps logged (height-calibrated stride)!")
    }

    // --- Sleep Tracker (Play Services Sleep API + Morning Quick-Confirm) ---

    fun toggleAutomaticSleepTracking() {
        val currentlyActive = _uiState.value.sleepAutoActive
        if (currentlyActive) {
            SleepTrackingManager.stopAutomaticSleepUpdates(getApplication())
            _uiState.update { it.copy(sleepAutoActive = false) }
            showToast("Automatic sleep sensing paused")
        } else {
            val started = SleepTrackingManager.startAutomaticSleepUpdates(getApplication()) { subscribed ->
                _uiState.update { it.copy(sleepAutoActive = subscribed) }
                if (!subscribed) {
                    showToast("Sleep API unavailable on this device — Morning Check-In ready.")
                }
            }
            _uiState.update { it.copy(sleepAutoActive = started) }
            showToast(
                if (started) "Automatic overnight Sleep API active!"
                else "Grant Activity Recognition or use Morning Check-In to log sleep."
            )
        }
    }

    fun confirmOrLogSleep(startLabel: String, endLabel: String, durationMinutes: Int) {
        val entry = SleepLogEntry(
            dateIso = repository.todayIso(),
            dayLabel = repository.todayDayLabel(),
            startTimeLabel = startLabel,
            endTimeLabel = endLabel,
            durationMinutes = durationMinutes.coerceIn(120, 780),
            confirmed = true,
            autoDetected = _uiState.value.pendingSleepSegment != null
        )
        viewModelScope.launch {
            repository.saveSleepLog(entry)
            StepStorageBridge.clearPendingSleepSegment(getApplication())
            _uiState.update { current ->
                val updatedLogs = (current.sleepLogs.filterNot { it.dateIso == entry.dateIso } + entry)
                    .sortedBy { it.dateIso }
                current.copy(
                    pendingSleepSegment = null,
                    morningSleepCard = SleepTrackingManager.buildMorningConfirmationState(
                        context = getApplication(),
                        pendingSegment = null,
                        confirmedLogs = updatedLogs
                    )
                )
            }
            val hrs = entry.durationMinutes / 60
            val mins = entry.durationMinutes % 60
            showToast("Sleep confirmed & saved: ${hrs}h ${mins}m")
        }
    }

    fun dismissMorningSleepCard() {
        SleepTrackingManager.dismissMorningConfirmationForToday(getApplication())
        _uiState.update { current ->
            current.copy(
                pendingSleepSegment = null,
                morningSleepCard = SleepTrackingManager.buildMorningConfirmationState(
                    context = getApplication(),
                    pendingSegment = null,
                    confirmedLogs = current.sleepLogs
                )
            )
        }
        showToast("Morning sleep check-in dismissed for today")
    }

    fun toggleBedtimeReminder() {
        val next = !_uiState.value.bedtimeReminderEnabled
        viewModelScope.launch {
            repository.setBedtimeReminder(next)
            showToast(if (next) "Bedtime reminder set for 10:30 PM" else "Bedtime reminder off")
        }
    }

    // --- Bike Riding & Cycling GPS Tracker ---

    fun selectRideMode(mode: RideMode) {
        if (_uiState.value.cyclingLive.isTracking) return
        _uiState.update { it.copy(cyclingLive = it.cyclingLive.copy(mode = mode)) }
    }

    fun startCyclingRide() {
        val mode = _uiState.value.cyclingLive.mode
        FitnessForegroundService.startCycling(getApplication(), mode)
        showToast(
            if (mode == RideMode.BICYCLE) "GPS Bicycle Workout started (drift filter < 25m)"
            else "Motorbike Commute started — step counter shielded"
        )
    }

    fun togglePauseCyclingRide() {
        val paused = _uiState.value.cyclingLive.isPaused
        FitnessForegroundService.sendCyclingAction(
            getApplication(),
            if (paused) FitnessForegroundService.ACTION_RESUME_CYCLING else FitnessForegroundService.ACTION_PAUSE_CYCLING
        )
    }

    fun finishCyclingRide() {
        FitnessForegroundService.sendCyclingAction(getApplication(), FitnessForegroundService.ACTION_STOP_CYCLING)
    }

    fun logDemoBicycleRide() {
        val demoRide = CyclingRide(
            id = "ride_${System.currentTimeMillis()}",
            dateIso = repository.todayIso(),
            timeLabel = "Demo Ride",
            durationSec = 1320,
            distanceKm = 5.4f,
            avgSpeedKmh = 14.7f,
            maxSpeedKmh = 21.2f,
            caloriesBurned = (6.0 * _uiState.value.profile.weightKg * (1320.0 / 3600.0)).toInt(),
            mode = RideMode.BICYCLE
        )
        viewModelScope.launch {
            repository.saveCyclingRide(demoRide)
            showToast("Logged 5.4 km bicycle ride (${demoRide.caloriesBurned} kcal)!")
        }
    }

    // --- Desi Thali Nutrition & Water Tracker ---

    fun incrementWaterGlass(delta: Int) {
        val current = _uiState.value.waterGlassesToday
        val goal = _uiState.value.waterDailyGoal
        val next = (current + delta).coerceIn(0, 16)
        viewModelScope.launch {
            repository.setWaterGlasses(next)
            if (delta > 0 && current < goal && next >= goal) {
                showToast("Hydration Goal Complete! $next/$goal glasses today!")
            }
        }
    }

    fun setWaterGlassesCount(targetCount: Int) {
        val current = _uiState.value.waterGlassesToday
        val goal = _uiState.value.waterDailyGoal
        val next = targetCount.coerceIn(0, 16)
        viewModelScope.launch {
            repository.setWaterGlasses(next)
            if (current < goal && next >= goal) {
                showToast("Hydration Goal Complete! $next/$goal glasses today!")
            }
        }
    }

    fun setWaterDailyGoal(goal: Int) {
        val clamped = goal.coerceIn(8, 10)
        viewModelScope.launch {
            repository.setWaterDailyGoal(clamped)
            showToast("Daily water goal updated to $clamped glasses (${String.format(Locale.US, "%.2f", clamped * 0.25f)} L)")
        }
    }

    fun logDesiFood(item: DesiFoodItem) {
        viewModelScope.launch {
            repository.addMealEntry(item)
            showToast("Added ${item.name} (+${item.proteinGrams}g protein)")
        }
    }

    fun removeMealEntry(id: String) {
        viewModelScope.launch { repository.removeMealEntry(id) }
    }

    // --- 5-Layer Food Truth Scanner ---

    fun setLiveCameraOpen(open: Boolean, ocrMode: Boolean = false) {
        _uiState.update { it.copy(isLiveCameraOpen = open, cameraInOcrMode = ocrMode) }
    }

    fun updateManualBarcode(input: String) {
        _uiState.update { it.copy(manualBarcodeInput = input) }
    }

    fun updateProductNameQuery(query: String) {
        _uiState.update { it.copy(productNameQuery = query) }
        if (query.trim().length >= 2) {
            val instantOffline = IndianPantryDatabase.searchByName(query, limit = 8)
            _uiState.update { it.copy(productNameResults = instantOffline) }
        } else {
            _uiState.update { it.copy(productNameResults = emptyList()) }
        }
    }

    fun searchByProductName() {
        val q = _uiState.value.productNameQuery.trim()
        if (q.length < 2) {
            showToast("Type at least 2 letters (e.g. Dabur Chyawanprash)")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingByName = true) }
            val results = apiClient.searchByProductName(q)
            _uiState.update {
                it.copy(
                    isSearchingByName = false,
                    productNameResults = results
                )
            }
            if (results.isEmpty()) {
                showToast("No products matched \"$q\" — snap the back label with OCR!")
            }
        }
    }

    fun selectSearchedProduct(record: FoodProductRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(productNameResults = emptyList(), productNameQuery = record.productName) }
            presentAnalyzedProduct(record)
        }
    }

    fun onBarcodeDetected(barcode: String) {
        if (_uiState.value.isScanningLookup) return
        val normalized = IndianPantryDatabase.normalizeBarcode(barcode)
        _uiState.update {
            it.copy(
                isLiveCameraOpen = false,
                cameraInOcrMode = false,
                manualBarcodeInput = normalized
            )
        }
        lookupBarcode(normalized)
    }

    fun lookupBarcode(rawBarcode: String) {
        val code = IndianPantryDatabase.normalizeBarcode(rawBarcode)
        if (code.isBlank()) {
            showToast("Enter or scan a barcode number")
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanningLookup = true,
                    notFoundBarcode = null,
                    manualBarcodeInput = code
                )
            }
            val found = apiClient.lookupBarcode(code, _uiState.value.submittedProducts)
            if (found != null) {
                presentAnalyzedProduct(found)
            } else {
                _uiState.update {
                    it.copy(
                        isScanningLookup = false,
                        scanResult = null,
                        notFoundBarcode = code,
                        pendingOcrIngredientsForSubmit = "",
                        pendingOcrFssaiForSubmit = null
                    )
                }
                showToast("Barcode missed all DBs — tap 'Scan Back-Label Ingredients Now'!")
            }
        }
    }

    private suspend fun presentAnalyzedProduct(record: FoodProductRecord) {
        val profile = _uiState.value.profile
        var analyzed = IngredientAnalyzer.analyze(
            product = record,
            userGoal = profile.goal,
            language = profile.language,
            familyRole = profile.activeFamilyRole
        )
        if (profile.language != AppLanguage.EN && SatyadharConfig.activeScannerEndpoints.isNotEmpty()) {
            val cloudTranslation = apiClient.translateVerdictViaPool(
                analyzed.verdictSummary,
                profile.language
            )
            if (!cloudTranslation.isNullOrBlank()) {
                analyzed = analyzed.copy(translatedSummary = cloudTranslation)
            }
        }
        repository.addScanHistoryEntry(
            ScanHistoryEntry(
                barcode = analyzed.barcode,
                productName = analyzed.productName,
                brand = analyzed.brand,
                verdict = analyzed.verdict,
                score = analyzed.score,
                novaLevel = analyzed.novaLevel,
                timestampLabel = analyzed.scannedAtIso
            )
        )
        _uiState.update {
            it.copy(
                isScanningLookup = false,
                scanResult = analyzed,
                notFoundBarcode = null
            )
        }
    }

    fun scanLabelPhotoUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningLookup = true, isLiveCameraOpen = false, cameraInOcrMode = false) }
            val result = IngredientOcrProcessor.extractFromUri(getApplication(), uri)
            handleOcrExtractionResult(result)
        }
    }

    fun scanLabelCameraBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningLookup = true, isLiveCameraOpen = false, cameraInOcrMode = false) }
            val result = IngredientOcrProcessor.extractFromBitmap(bitmap)
            handleOcrExtractionResult(result)
        }
    }

    private suspend fun handleOcrExtractionResult(result: Result<com.example.service.OcrExtractionResult>) {
        result.fold(
            onSuccess = { extraction ->
                if (extraction.cleanedText.length < 6) {
                    _uiState.update { it.copy(isScanningLookup = false) }
                    showToast("Text unclear. Turn on Flashlight & focus on Ingredients list.")
                    return@fold
                }
                val activeMissingCode = _uiState.value.notFoundBarcode
                val ocrRecord = FoodProductRecord(
                    barcode = activeMissingCode ?: "PHOTO-OCR",
                    productName = if (activeMissingCode != null) "Scanned Pack ($activeMissingCode)" else "Scanned Packet Ingredients",
                    brand = "On-Device Label OCR",
                    ingredientsText = extraction.cleanedText,
                    fssaiLicense = extraction.fssaiLicense,
                    source = "ML Kit On-Device OCR"
                )
                presentAnalyzedProduct(ocrRecord)
                if (activeMissingCode != null) {
                    _uiState.update {
                        it.copy(
                            notFoundBarcode = activeMissingCode,
                            pendingOcrIngredientsForSubmit = extraction.cleanedText,
                            pendingOcrFssaiForSubmit = extraction.fssaiLicense
                        )
                    }
                }
                val fssaiNote = extraction.fssaiLicense?.let { " • FSSAI $it found!" } ?: ""
                showToast("Back-label analyzed!$fssaiNote")
            },
            onFailure = {
                _uiState.update { it.copy(isScanningLookup = false) }
                showToast("OCR failed. Try a clearer well-lit photo.")
            }
        )
    }

    fun submitMissingProduct(barcode: String, productName: String, brand: String, ingredients: String) {
        if (productName.isBlank() || ingredients.isBlank()) {
            showToast("Please enter product name and ingredients")
            return
        }
        val fssai = _uiState.value.pendingOcrFssaiForSubmit ?: IngredientAnalyzer.extractFssaiLicense(ingredients)
        val record = FoodProductRecord(
            barcode = IndianPantryDatabase.normalizeBarcode(barcode).ifBlank { barcode.trim() },
            productName = productName.trim(),
            brand = brand.ifBlank { "Indian Local Brand" }.trim(),
            ingredientsText = ingredients.trim(),
            fssaiLicense = fssai,
            source = "Community Verified Entry"
        )
        viewModelScope.launch {
            repository.saveSubmittedProduct(record)
            presentAnalyzedProduct(record)
            _uiState.update {
                it.copy(
                    notFoundBarcode = null,
                    pendingOcrIngredientsForSubmit = "",
                    pendingOcrFssaiForSubmit = null
                )
            }
            val uploaded = apiClient.submitMissingProduct(record)
            showToast(
                if (uploaded) "Saved for India on Satyadhar Community Sheet!"
                else "Saved locally & analyzed — ready for Account 3 Sheet sync!"
            )
        }
    }

    fun markJunkPacketAvoided() {
        viewModelScope.launch {
            repository.incrementJunkAvoided()
            showToast("Awesome! +1 Junk / Palm Oil Packet Avoided!")
        }
    }

    fun toggleSpeakVerdict() {
        if (_uiState.value.isSpeakingAudio) {
            voiceCoach.stop()
            return
        }
        val scan = _uiState.value.scanResult ?: return
        val textToSpeak = "${scan.verdictHeadline}. ${scan.translatedSummary ?: scan.verdictSummary}"
        voiceCoach.speak(textToSpeak, _uiState.value.profile.language)
    }

    // --- Reports, Lab & Kitchen Adulteration Lab ---

    fun updateReportsSearch(query: String) {
        _uiState.update { it.copy(reportsSearchQuery = query) }
    }

    fun selectReportsSubTab(index: Int) {
        _uiState.update { it.copy(reportsSubTab = index) }
    }

    fun setLabVerdictFilter(filter: VerdictLevel?) {
        _uiState.update { it.copy(labVerdictFilter = filter) }
    }

    fun openVideoModal(title: String, youtubeId: String, subtitle: String) {
        _uiState.update { it.copy(activeVideoModal = ActiveVideoModal(title, youtubeId, subtitle)) }
    }

    fun closeVideoModal() {
        _uiState.update { it.copy(activeVideoModal = null) }
    }

    // --- Yoga Studio + 12-Step Surya Namaskar + Visual Pranayama Pacer ---

    fun selectYogaTrack(track: YogaTrack) {
        pauseYogaTimer()
        pausePranayama()
        val firstPose = when (track) {
            YogaTrack.SURYA_12_STEP -> IndianWellnessData.suryaNamaskar12Steps.firstOrNull()
            YogaTrack.PRANAYAMA -> null
            else -> StarterData.yogaPoses.firstOrNull { it.track == track }
        }
        _uiState.update {
            it.copy(
                selectedYogaTrack = track,
                currentPoseIndex = 0,
                poseSecondsRemaining = firstPose?.durationSec ?: 45,
                isYogaTimerRunning = false
            )
        }
    }

    fun selectYogaPose(index: Int) {
        pauseYogaTimer()
        val poses = _uiState.value.trackPoses
        if (index !in poses.indices) return
        _uiState.update {
            it.copy(
                currentPoseIndex = index,
                poseSecondsRemaining = poses[index].durationSec,
                isYogaTimerRunning = false
            )
        }
    }

    fun toggleVoiceCoach() {
        val next = !_uiState.value.voiceCoachEnabled
        if (!next) voiceCoach.stop()
        _uiState.update { it.copy(voiceCoachEnabled = next) }
    }

    fun toggleYogaTimer() {
        if (_uiState.value.isYogaTimerRunning) pauseYogaTimer() else startYogaTimer()
    }

    private fun startYogaTimer() {
        yogaTimerJob?.cancel()
        val pose = _uiState.value.currentPose
        if (_uiState.value.poseSecondsRemaining <= 0) {
            _uiState.update { it.copy(poseSecondsRemaining = pose.durationSec) }
        }
        _uiState.update { it.copy(isYogaTimerRunning = true) }

        if (_uiState.value.voiceCoachEnabled) {
            voiceCoach.speak("Begin ${pose.englishName}. ${pose.breathingCue}", _uiState.value.profile.language)
        }

        yogaTimerJob = viewModelScope.launch {
            var elapsedSec = 0
            while (isActive && _uiState.value.isYogaTimerRunning) {
                delay(1000L)
                elapsedSec += 1
                if (elapsedSec % 60 == 0) {
                    repository.addYogaMinutes(1)
                }
                val remaining = _uiState.value.poseSecondsRemaining - 1
                if (remaining in 1..3 && _uiState.value.voiceCoachEnabled) {
                    voiceCoach.speak(remaining.toString(), _uiState.value.profile.language)
                }
                if (remaining <= 0) {
                    advanceYogaPose(autoContinue = true)
                } else {
                    _uiState.update { it.copy(poseSecondsRemaining = remaining) }
                }
            }
        }
    }

    fun pauseYogaTimer() {
        yogaTimerJob?.cancel()
        _uiState.update { it.copy(isYogaTimerRunning = false) }
    }

    fun nextYogaPose() {
        advanceYogaPose(autoContinue = _uiState.value.isYogaTimerRunning)
    }

    private fun advanceYogaPose(autoContinue: Boolean) {
        val poses = _uiState.value.trackPoses
        if (poses.isEmpty()) return
        val nextIndex = (_uiState.value.currentPoseIndex + 1) % poses.size
        val nextPose = poses[nextIndex]
        _uiState.update {
            it.copy(
                currentPoseIndex = nextIndex,
                poseSecondsRemaining = nextPose.durationSec
            )
        }
        if (autoContinue) {
            if (_uiState.value.voiceCoachEnabled) {
                voiceCoach.speak("Next: ${nextPose.englishName}. ${nextPose.breathingCue}", _uiState.value.profile.language)
            }
        } else {
            pauseYogaTimer()
        }
    }

    fun selectPranayamaType(type: PranayamaType) {
        pausePranayama()
        _uiState.update {
            it.copy(
                pranayama = PranayamaState(
                    selectedType = type,
                    isRunning = false,
                    phase = BreathPhase.INHALE,
                    phaseSecondsLeft = type.inhaleSec,
                    totalSessionSecondsLeft = 300,
                    completedCycles = 0
                )
            )
        }
    }

    fun togglePranayamaTimer() {
        if (_uiState.value.pranayama.isRunning) pausePranayama() else startPranayama()
    }

    private fun startPranayama() {
        pranayamaJob?.cancel()
        val pType = _uiState.value.pranayama.selectedType
        _uiState.update { it.copy(pranayama = it.pranayama.copy(isRunning = true)) }

        if (_uiState.value.voiceCoachEnabled) {
            voiceCoach.speak("Inhale deeply", _uiState.value.profile.language)
        }

        pranayamaJob = viewModelScope.launch {
            var elapsed = 0
            while (isActive && _uiState.value.pranayama.isRunning) {
                delay(1000L)
                elapsed += 1
                if (elapsed % 60 == 0) {
                    repository.addYogaMinutes(1)
                }
                val cur = _uiState.value.pranayama
                val nextTotal = (cur.totalSessionSecondsLeft - 1).coerceAtLeast(0)
                if (nextTotal == 0) {
                    pausePranayama()
                    showToast("${pType.title} 5-min session complete! Shanti!")
                    break
                }
                val nextPhaseLeft = cur.phaseSecondsLeft - 1
                if (nextPhaseLeft > 0) {
                    _uiState.update {
                        it.copy(
                            pranayama = cur.copy(
                                phaseSecondsLeft = nextPhaseLeft,
                                totalSessionSecondsLeft = nextTotal
                            )
                        )
                    }
                } else {
                    val (nextPhase, nextDur, cycleBump, cue) = when (cur.phase) {
                        BreathPhase.INHALE -> if (pType.holdSec > 0) {
                            Quadruple(BreathPhase.HOLD, pType.holdSec, 0, "Hold gently")
                        } else {
                            Quadruple(BreathPhase.EXHALE, pType.exhaleSec, 0, "Exhale smoothly")
                        }
                        BreathPhase.HOLD -> Quadruple(BreathPhase.EXHALE, pType.exhaleSec, 0, "Exhale slowly")
                        BreathPhase.EXHALE -> Quadruple(BreathPhase.INHALE, pType.inhaleSec, 1, "Inhale")
                    }
                    if (_uiState.value.voiceCoachEnabled) {
                        voiceCoach.speak(cue, _uiState.value.profile.language)
                    }
                    _uiState.update {
                        it.copy(
                            pranayama = cur.copy(
                                phase = nextPhase,
                                phaseSecondsLeft = nextDur,
                                totalSessionSecondsLeft = nextTotal,
                                completedCycles = cur.completedCycles + cycleBump
                            )
                        )
                    }
                }
            }
        }
    }

    fun pausePranayama() {
        pranayamaJob?.cancel()
        _uiState.update { it.copy(pranayama = it.pranayama.copy(isRunning = false)) }
    }

    private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    // --- WhatsApp Shareable Weekly Swasthya Report Card Text ---

    fun buildWeeklyShareText(): String {
        val s = _uiState.value
        val name = s.profile.name.ifBlank { "Swasth Bharat Citizen" }
        val avgSleepMins = if (s.sleepLogs.isEmpty()) 450 else s.sleepLogs.sumOf { it.durationMinutes } / s.sleepLogs.size
        val sleepStr = "${avgSleepMins / 60}h ${avgSleepMins % 60}m"
        return buildString {
            appendLine("🇮🇳 SATYADHAR WEEKLY SWASTHYA REPORT CARD 🇮🇳")
            appendLine("Shuddh Aahar • Daily Yoga • Swasth Bharat (100% Free)")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("👤 Member: $name (${s.profile.memberId})")
            appendLine("🏆 7-Day Swasthya Score: ${s.weeklyAverageSwasthyaScore}/100 (Today: ${s.todaySwasthyaScore}/100)")
            appendLine("👟 Steps Today: ${s.stepState.steps} (${String.format(Locale.US, "%.2f", s.stepState.distanceKm)} km)")
            appendLine("🚴 Bicycle Rides: ${s.bicycleRidesThisWeek} this week • ${s.bicycleRidesLifetime} lifetime")
            appendLine("😴 Avg Sleep: $sleepStr (Consistency ${s.sleepConsistencyScore}%)")
            appendLine("💧 Water Today: ${s.waterGlassesToday}/${s.waterDailyGoal} glasses | 🧘 Yoga: ${s.yogaMinutesToday} mins")
            appendLine("🛡️ Junk & Palm Oil Packets Avoided: ${s.junkAvoidedCount}")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            append("Join the 100% Free Swasth Bharat movement with Satyadhar!")
        }
    }

    // --- Profile Sync & Reset ---

    fun syncProgressToCloud() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true) }
            val synced = apiClient.syncUserProfile(
                _uiState.value.profile,
                _uiState.value.stepState.steps,
                _uiState.value.todaySwasthyaScore
            )
            repository.markSyncedNow()
            _uiState.update { it.copy(isSyncingCloud = false) }
            showToast(
                if (synced) "Progress synced to Satyadhar Account 1 Sheet!"
                else "Saved securely offline! Configure USERS_API in SatyadharConfig.kt to enable Sheet sync."
            )
        }
    }

    fun resetProfile() {
        viewModelScope.launch {
            FitnessForegroundService.stop(getApplication())
            SleepTrackingManager.stopAutomaticSleepUpdates(getApplication())
            pauseYogaTimer()
            pausePranayama()
            voiceCoach.stop()
            initializedTrackFromGoal = false
            StepStorageBridge.resetAll(getApplication())
            repository.resetProfile()
            _uiState.update { SatyadharUiState(isLoaded = true) }
            showToast("Profile reset successfully")
        }
    }

    override fun onCleared() {
        super.onCleared()
        yogaTimerJob?.cancel()
        pranayamaJob?.cancel()
        voiceCoach.release()
    }
}
