package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgeGroup
import com.example.data.AppLanguage
import com.example.data.AwarenessVideo
import com.example.data.BottomTab
import com.example.data.FoodProductRecord
import com.example.data.FoodScanResult
import com.example.data.FoodSwap
import com.example.data.HealthGoal
import com.example.data.IngredientAnalyzer
import com.example.data.LabSafetyReport
import com.example.data.SatyadharApiClient
import com.example.data.SatyadharConfig
import com.example.data.SatyadharRepository
import com.example.data.StarterData
import com.example.data.StepTrackerState
import com.example.data.UserProfile
import com.example.data.VerdictLevel
import com.example.data.YogaPose
import com.example.data.YogaTrack
import com.example.service.IngredientOcrProcessor
import com.example.service.StepSensorController
import com.example.service.VoiceCoachManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveVideoModal(
    val title: String,
    val youtubeId: String,
    val subtitle: String
)

data class SatyadharUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val activeTab: BottomTab = BottomTab.HOME,
    val showLanguageModal: Boolean = false,
    // Home
    val stepState: StepTrackerState = StepTrackerState(),
    val currentSwapIndex: Int = 0,
    // Scanner
    val isLiveCameraOpen: Boolean = false,
    val manualBarcodeInput: String = "",
    val isScanningLookup: Boolean = false,
    val scanResult: FoodScanResult? = null,
    val notFoundBarcode: String? = null,
    val isSpeakingAudio: Boolean = false,
    val submittedProducts: Map<String, FoodProductRecord> = emptyMap(),
    // Reports & Videos
    val reportsSearchQuery: String = "",
    val reportsSubTab: Int = 0, // 0 = Videos, 1 = Lab Reports
    val labVerdictFilter: VerdictLevel? = null,
    val videos: List<AwarenessVideo> = StarterData.awarenessVideos,
    val labReports: List<LabSafetyReport> = StarterData.labSafetyReports,
    val activeVideoModal: ActiveVideoModal? = null,
    // Yoga
    val selectedYogaTrack: YogaTrack = YogaTrack.HEIGHT_POSTURE,
    val currentPoseIndex: Int = 0,
    val poseSecondsRemaining: Int = 45,
    val isYogaTimerRunning: Boolean = false,
    val voiceCoachEnabled: Boolean = true,
    // Profile / Cloud
    val isSyncingCloud: Boolean = false,
    val toastMessage: String? = null
) {
    val activeFoodSwap: FoodSwap
        get() = StarterData.foodSwaps[currentSwapIndex % StarterData.foodSwaps.size]

    val trackPoses: List<YogaPose>
        get() = StarterData.yogaPoses.filter { it.track == selectedYogaTrack }

    val currentPose: YogaPose
        get() {
            val list = trackPoses
            return list.getOrElse(currentPoseIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))) {
                StarterData.yogaPoses.first()
            }
        }
}

class SatyadharViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SatyadharRepository(application)
    private val apiClient = SatyadharApiClient()
    private val voiceCoach = VoiceCoachManager(application)

    private val _uiState = MutableStateFlow(SatyadharUiState())
    val uiState: StateFlow<SatyadharUiState> = _uiState.asStateFlow()

    private var yogaTimerJob: Job? = null
    private var toastJob: Job? = null
    private var initializedTrackFromGoal = false

    private val stepSensorController = StepSensorController(application) {
        incrementSteps(1)
    }

    init {
        observePersistedData()
        observeVoiceState()
        loadLiveContentInBackground()
        startMidnightWatcher()
    }

    private fun observePersistedData() {
        viewModelScope.launch {
            repository.persistedDataFlow.collect { data ->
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

                    current.copy(
                        isLoaded = true,
                        profile = data.profile,
                        stepState = current.stepState.copy(
                            dateIso = data.stepDateIso,
                            steps = data.stepsToday,
                            dailyGoal = data.profile.goal.dailyStepGoal,
                            sensorAvailable = stepSensorController.isAnySensorAvailable
                        ),
                        submittedProducts = data.submittedProducts,
                        selectedYogaTrack = nextTrack,
                        poseSecondsRemaining = nextDuration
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
                    repository.saveSteps(0, today)
                    showToast("New day started — daily step counter reset to 0!")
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

    // --- Navigation & Language ---

    fun selectTab(tab: BottomTab) {
        // Automatically stop live camera when leaving Scanner tab
        if (tab != BottomTab.SCAN && _uiState.value.isLiveCameraOpen) {
            _uiState.update { it.copy(isLiveCameraOpen = false) }
        }
        // Pause yoga timer if switching away from Yoga tab
        if (tab != BottomTab.YOGA && _uiState.value.isYogaTimerRunning) {
            pauseYogaTimer()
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
                // Re-localize active scan result immediately if present
                val updatedScan = state.scanResult?.let { existing ->
                    IngredientAnalyzer.analyze(
                        product = FoodProductRecord(
                            barcode = existing.barcode,
                            productName = existing.productName,
                            brand = existing.brand,
                            ingredientsText = existing.ingredientsText,
                            sugarPer100g = existing.sugarPer100g,
                            source = existing.source
                        ),
                        userGoal = state.profile.goal,
                        language = language
                    )
                }
                state.copy(
                    profile = state.profile.copy(language = language),
                    scanResult = updatedScan,
                    showLanguageModal = false
                )
            }
            showToast("Language: ${language.nativeName}")
        }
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
            initializedTrackFromGoal = true
            selectYogaTrack(goal.defaultYogaTrack)
            showToast("Welcome to Satyadhar, ${updated.name}!")

            // Silent background registration via Account 1 USERS_API
            launch {
                val synced = apiClient.syncUserProfile(updated, _uiState.value.stepState.steps)
                if (synced) repository.markSyncedNow()
            }
        }
    }

    fun updateBodyMetrics(heightCm: Float, weightKg: Float) {
        val h = heightCm.coerceIn(90f, 230f)
        val w = weightKg.coerceIn(20f, 200f)
        _uiState.update { it.copy(profile = it.profile.copy(heightCm = h, weightKg = w)) }
        viewModelScope.launch {
            repository.updateBodyMetrics(h, w)
        }
    }

    fun jumpToRecommendedYogaTrack(track: YogaTrack) {
        selectYogaTrack(track)
        selectTab(BottomTab.YOGA)
    }

    fun nextFoodSwap() {
        _uiState.update { it.copy(currentSwapIndex = (it.currentSwapIndex + 1) % StarterData.foodSwaps.size) }
    }

    // --- Step Counter ---

    fun toggleStepSensor(allowHardwareStepSensor: Boolean) {
        val currentlyOn = _uiState.value.stepState.sensorEnabled
        if (currentlyOn) {
            stepSensorController.stop()
            _uiState.update { it.copy(stepState = it.stepState.copy(sensorEnabled = false)) }
            showToast("Step sensor paused")
        } else {
            val started = stepSensorController.start(allowHardwareStepSensor)
            _uiState.update { it.copy(stepState = it.stepState.copy(sensorEnabled = started)) }
            showToast(if (started) "Live motion step sensor active" else "Motion sensor unavailable — use +250 Walk Test")
        }
    }

    fun addWalkTestSteps(delta: Int = 250) {
        incrementSteps(delta)
        showToast("+$delta steps logged!")
    }

    private fun incrementSteps(delta: Int) {
        val today = repository.todayIso()
        val currentState = _uiState.value.stepState
        val baseSteps = if (currentState.dateIso == today) currentState.steps else 0
        val updatedSteps = baseSteps + delta
        _uiState.update {
            it.copy(
                stepState = it.stepState.copy(
                    dateIso = today,
                    steps = updatedSteps
                )
            )
        }
        viewModelScope.launch {
            repository.saveSteps(updatedSteps, today)
        }
    }

    // --- Food Truth Scanner (Barcode + OCR + Voice + Community Submit) ---

    fun setLiveCameraOpen(open: Boolean) {
        _uiState.update { it.copy(isLiveCameraOpen = open) }
    }

    fun updateManualBarcode(input: String) {
        _uiState.update { it.copy(manualBarcodeInput = input) }
    }

    fun onBarcodeDetected(barcode: String) {
        if (_uiState.value.isScanningLookup) return
        _uiState.update {
            it.copy(
                isLiveCameraOpen = false,
                manualBarcodeInput = barcode
            )
        }
        lookupBarcode(barcode)
    }

    fun lookupBarcode(rawBarcode: String) {
        val code = rawBarcode.trim()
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
                val profile = _uiState.value.profile
                var analyzed = IngredientAnalyzer.analyze(found, profile.goal, profile.language)
                // Optional Account 3+ translation enhancement when configured
                if (profile.language != AppLanguage.EN && SatyadharConfig.activeScannerEndpoints.isNotEmpty()) {
                    val cloudTranslation = apiClient.translateVerdictViaPool(
                        analyzed.verdictSummary,
                        profile.language
                    )
                    if (!cloudTranslation.isNullOrBlank()) {
                        analyzed = analyzed.copy(translatedSummary = cloudTranslation)
                    }
                }
                _uiState.update {
                    it.copy(
                        isScanningLookup = false,
                        scanResult = analyzed,
                        notFoundBarcode = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isScanningLookup = false,
                        scanResult = null,
                        notFoundBarcode = code
                    )
                }
                showToast("Barcode not found — you can add it for Bharat!")
            }
        }
    }

    fun scanLabelPhotoUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningLookup = true, isLiveCameraOpen = false) }
            val result = IngredientOcrProcessor.extractTextFromUri(getApplication(), uri)
            result.fold(
                onSuccess = { extractedText ->
                    if (extractedText.length < 6) {
                        _uiState.update { it.copy(isScanningLookup = false) }
                        showToast("Could not read text clearly. Try a sharper, well-lit ingredient photo.")
                        return@fold
                    }
                    val profile = _uiState.value.profile
                    val ocrRecord = FoodProductRecord(
                        barcode = "PHOTO-OCR",
                        productName = "Scanned Packet Ingredients",
                        brand = "On-Device Label OCR",
                        ingredientsText = extractedText,
                        source = "ML Kit On-Device OCR"
                    )
                    val analyzed = IngredientAnalyzer.analyze(ocrRecord, profile.goal, profile.language)
                    _uiState.update {
                        it.copy(
                            isScanningLookup = false,
                            scanResult = analyzed,
                            notFoundBarcode = null
                        )
                    }
                    showToast("Ingredient label analyzed!")
                },
                onFailure = {
                    _uiState.update { it.copy(isScanningLookup = false) }
                    showToast("Photo OCR failed. Please try another photo.")
                }
            )
        }
    }

    fun submitMissingProduct(barcode: String, productName: String, brand: String, ingredients: String) {
        if (productName.isBlank() || ingredients.isBlank()) {
            showToast("Please enter product name and ingredients")
            return
        }
        val record = FoodProductRecord(
            barcode = barcode.trim(),
            productName = productName.trim(),
            brand = brand.ifBlank { "Indian Local Brand" }.trim(),
            ingredientsText = ingredients.trim(),
            source = "Community Verified Entry"
        )
        viewModelScope.launch {
            repository.saveSubmittedProduct(record)
            val profile = _uiState.value.profile
            val analyzed = IngredientAnalyzer.analyze(record, profile.goal, profile.language)
            _uiState.update {
                it.copy(
                    scanResult = analyzed,
                    notFoundBarcode = null
                )
            }
            val uploaded = apiClient.submitMissingProduct(record)
            showToast(
                if (uploaded) "Product shared to Satyadhar Community Sheet!"
                else "Saved locally & analyzed — ready for cloud sync!"
            )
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

    // --- Reports & Awareness Videos ---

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
        _uiState.update {
            it.copy(activeVideoModal = ActiveVideoModal(title, youtubeId, subtitle))
        }
    }

    fun closeVideoModal() {
        _uiState.update { it.copy(activeVideoModal = null) }
    }

    // --- Animated Yoga Studio ---

    fun selectYogaTrack(track: YogaTrack) {
        pauseYogaTimer()
        val firstPose = StarterData.yogaPoses.firstOrNull { it.track == track }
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
        if (_uiState.value.isYogaTimerRunning) {
            pauseYogaTimer()
        } else {
            startYogaTimer()
        }
    }

    private fun startYogaTimer() {
        yogaTimerJob?.cancel()
        val pose = _uiState.value.currentPose
        if (_uiState.value.poseSecondsRemaining <= 0) {
            _uiState.update { it.copy(poseSecondsRemaining = pose.durationSec) }
        }
        _uiState.update { it.copy(isYogaTimerRunning = true) }

        if (_uiState.value.voiceCoachEnabled) {
            voiceCoach.speak(
                "Begin ${pose.englishName}. ${pose.breathingCue}",
                _uiState.value.profile.language
            )
        }

        yogaTimerJob = viewModelScope.launch {
            while (isActive && _uiState.value.isYogaTimerRunning) {
                delay(1000L)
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
                voiceCoach.speak(
                    "Next pose: ${nextPose.englishName}. ${nextPose.breathingCue}",
                    _uiState.value.profile.language
                )
            }
        } else {
            pauseYogaTimer()
        }
    }

    // --- Profile Sync & Reset ---

    fun syncProgressToCloud() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true) }
            val synced = apiClient.syncUserProfile(
                _uiState.value.profile,
                _uiState.value.stepState.steps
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
            stepSensorController.stop()
            pauseYogaTimer()
            voiceCoach.stop()
            initializedTrackFromGoal = false
            repository.resetProfile()
            _uiState.update {
                SatyadharUiState(isLoaded = true)
            }
            showToast("Profile reset successfully")
        }
    }

    override fun onCleared() {
        super.onCleared()
        stepSensorController.stop()
        yogaTimerJob?.cancel()
        voiceCoach.release()
    }
}
