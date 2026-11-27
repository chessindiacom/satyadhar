package com.example.data

import androidx.annotation.Keep
import java.util.Locale

@Keep
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val ttsLocaleTag: String,
    val scriptHint: String
) {
    HI("hi", "हिन्दी", "Hindi", "hi-IN", "अ"),
    EN("en", "English", "English", "en-IN", "Aa"),
    BN("bn", "বাংলা", "Bengali", "bn-IN", "অ"),
    MR("mr", "मराठी", "Marathi", "mr-IN", "म"),
    TA("ta", "தமிழ்", "Tamil", "ta-IN", "அ"),
    TE("te", "తెలుగు", "Telugu", "te-IN", "అ"),
    GU("gu", "ગુજરાતી", "Gujarati", "gu-IN", "અ");

    fun toLocale(): Locale = Locale.forLanguageTag(ttsLocaleTag)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

@Keep
enum class AgeGroup(val key: String, val label: String) {
    UNDER_18("under_18", "Under 18"),
    AGE_18_35("18_35", "18–35"),
    AGE_36_55("36_55", "36–55"),
    AGE_55_PLUS("55_plus", "55+");

    companion object {
        fun fromKey(key: String?): AgeGroup = entries.firstOrNull { it.key == key } ?: AGE_18_35
    }
}

@Keep
enum class HealthGoal(
    val key: String,
    val defaultYogaTrack: YogaTrack,
    val dailyStepGoal: Int
) {
    HEIGHT_POSTURE("height_posture", YogaTrack.HEIGHT_POSTURE, 8000),
    WEIGHT_LOSS("weight_loss", YogaTrack.WEIGHT_LOSS, 10000),
    WEIGHT_GAIN("weight_gain", YogaTrack.WEIGHT_GAIN, 6500),
    DIABETES_ALERTS("diabetes_alerts", YogaTrack.WEIGHT_LOSS, 9000),
    KIDS_FAMILY("kids_family", YogaTrack.HEIGHT_POSTURE, 7500);

    companion object {
        fun fromKey(key: String?): HealthGoal = entries.firstOrNull { it.key == key } ?: HEIGHT_POSTURE
    }
}

@Keep
enum class FamilyRole(val key: String) {
    SELF("self"),
    KIDS("kids"),
    PARENTS_DIABETES_BP("parents_diabetes_bp");

    companion object {
        fun fromKey(key: String?): FamilyRole = entries.firstOrNull { it.key == key } ?: SELF
    }
}

@Keep
data class FamilyProfile(
    val id: String,
    val name: String,
    val role: FamilyRole,
    val heightCm: Float = 168f,
    val weightKg: Float = 64f,
    val ageGroup: AgeGroup = AgeGroup.AGE_18_35,
    val goal: HealthGoal = HealthGoal.HEIGHT_POSTURE
)

@Keep
data class UserProfile(
    val memberId: String = "",
    val name: String = "",
    val heightCm: Float = 168f,
    val weightKg: Float = 64f,
    val ageGroup: AgeGroup = AgeGroup.AGE_18_35,
    val goal: HealthGoal = HealthGoal.HEIGHT_POSTURE,
    val language: AppLanguage = AppLanguage.HI,
    val onboardingCompleted: Boolean = false,
    val streakDays: Int = 1,
    val lastSyncedIso: String = "",
    val activeFamilyRole: FamilyRole = FamilyRole.SELF
) {
    val bmi: Float
        get() {
            val hMeters = (heightCm / 100f).coerceAtLeast(0.5f)
            return weightKg / (hMeters * hMeters)
        }

    /** Height-calibrated stride length in meters: (heightCm * 0.415) / 100.0 */
    val strideMeters: Double
        get() = (heightCm.coerceIn(100f, 220f) * 0.415) / 100.0
}

@Keep
enum class BmiCategory { UNDERWEIGHT, HEALTHY, OVERWEIGHT }

fun classifyBmi(bmi: Float): BmiCategory = when {
    bmi < 18.5f -> BmiCategory.UNDERWEIGHT
    bmi < 25.0f -> BmiCategory.HEALTHY
    else -> BmiCategory.OVERWEIGHT
}

@Keep
data class StepTrackerState(
    val dateIso: String = "",
    val steps: Int = 0,
    val dailyGoal: Int = 8000,
    val sensorEnabled: Boolean = false,
    val sensorAvailable: Boolean = true,
    val usingHardwareHub: Boolean = false,
    val pausedInVehicle: Boolean = false,
    val heightCm: Float = 168f,
    val weightKg: Float = 64f
) {
    val progress: Float get() = (steps.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val strideMeters: Double get() = (heightCm.coerceIn(100f, 220f) * 0.415) / 100.0
    val distanceKm: Float get() = ((steps * strideMeters) / 1000.0).toFloat()
    val caloriesBurned: Int get() = (distanceKm * weightKg * 0.72f).toInt()
}

@Keep
enum class VerdictLevel { GREEN, YELLOW, RED }

@Keep
data class RedFlag(
    val category: String,
    val matchedTerm: String,
    val severity: VerdictLevel,
    val detail: String
)

@Keep
data class AdditiveInfo(
    val code: String,
    val name: String,
    val riskLevel: VerdictLevel,
    val category: String,
    val explanation: String
)

@Keep
data class FoodProductRecord(
    val barcode: String,
    val productName: String,
    val brand: String,
    val ingredientsText: String,
    val sugarPer100g: Float? = null,
    val sodiumMgPer100g: Float? = null,
    val category: String = "",
    val fssaiLicense: String? = null,
    val source: String = "Satyadhar India DB"
)

@Keep
data class FoodScanResult(
    val barcode: String,
    val productName: String,
    val brand: String,
    val ingredientsText: String,
    val verdict: VerdictLevel,
    val score: Int,
    val novaLevel: Int = 3,
    val verdictHeadline: String,
    val verdictSummary: String,
    val translatedSummary: String? = null,
    val flags: List<RedFlag>,
    val decodedAdditives: List<AdditiveInfo> = emptyList(),
    val desiCleanSwap: String = "",
    val fssaiLicense: String? = null,
    val sugarPer100g: Float? = null,
    val sodiumMgPer100g: Float? = null,
    val strictGoalAlert: String? = null,
    val evaluatedForRole: FamilyRole = FamilyRole.SELF,
    val source: String,
    val scannedAtIso: String = ""
)

@Keep
data class ScanHistoryEntry(
    val barcode: String,
    val productName: String,
    val brand: String,
    val verdict: VerdictLevel,
    val score: Int,
    val novaLevel: Int,
    val timestampLabel: String
)

@Keep
data class SleepLogEntry(
    val dateIso: String,
    val dayLabel: String,
    val startTimeLabel: String,
    val endTimeLabel: String,
    val durationMinutes: Int,
    val confirmed: Boolean = true,
    val autoDetected: Boolean = false
)

@Keep
enum class RideMode { BICYCLE, MOTORBIKE_COMMUTE }

@Keep
data class CyclingRide(
    val id: String,
    val dateIso: String,
    val timeLabel: String,
    val durationSec: Int,
    val distanceKm: Float,
    val avgSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val caloriesBurned: Int,
    val mode: RideMode = RideMode.BICYCLE
)

@Keep
data class CyclingLiveState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val mode: RideMode = RideMode.BICYCLE,
    val motorbikeDetected: Boolean = false,
    val distanceKm: Float = 0f,
    val currentSpeedKmh: Float = 0f,
    val avgSpeedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val durationSec: Int = 0,
    val caloriesBurned: Int = 0
)

@Keep
data class KitchenAdulterationTest(
    val id: String,
    val itemName: String,
    val commonAdulterant: String,
    val toolsNeeded: String,
    val steps: List<String>,
    val pureOutcome: String,
    val adulteratedOutcome: String,
    val sourceRef: String
)

@Keep
data class DesiFoodItem(
    val id: String,
    val name: String,
    val servingLabel: String,
    val calories: Int,
    val proteinGrams: Float,
    val category: String
)

@Keep
data class LoggedMealEntry(
    val id: String,
    val foodName: String,
    val servingLabel: String,
    val calories: Int,
    val proteinGrams: Float
)

@Keep
data class DailySwasthyaDay(
    val dateIso: String,
    val dayLabel: String,
    val steps: Int,
    val sleepMinutes: Int,
    val cyclingKm: Float,
    val yogaMinutes: Int,
    val waterGlasses: Int,
    val junkAvoided: Int
) {
    val score: Int
        get() {
            val stepPts = ((steps / 8000f).coerceAtMost(1f) * 30f).toInt()
            val sleepPts = if (sleepMinutes in 420..540) 20 else ((sleepMinutes / 450f).coerceAtMost(1f) * 16f).toInt()
            val waterPts = ((waterGlasses / 8f).coerceAtMost(1f) * 15f).toInt()
            val yogaPts = ((yogaMinutes / 15f).coerceAtMost(1f) * 15f).toInt()
            val cyclePts = ((cyclingKm / 5f).coerceAtMost(1f) * 10f).toInt()
            val junkPts = (junkAvoided * 5).coerceAtMost(10)
            return (stepPts + sleepPts + waterPts + yogaPts + cyclePts + junkPts).coerceIn(0, 100)
        }
}

@Keep
data class AwarenessVideo(
    val id: String,
    val title: String,
    val creator: String,
    val youtubeId: String,
    val category: String,
    val duration: String,
    val summary: String
) {
    val thumbnailUrl: String get() = "https://img.youtube.com/vi/$youtubeId/hqdefault.jpg"
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$youtubeId"
}

@Keep
data class LabSafetyReport(
    val id: String,
    val productName: String,
    val brand: String,
    val category: String,
    val verdict: VerdictLevel,
    val summary: String,
    val keyFinding: String,
    val sourceName: String,
    val sourceUrl: String,
    val testedDate: String
)

@Keep
enum class YogaTrack(val key: String) {
    HEIGHT_POSTURE("height_posture"),
    WEIGHT_LOSS("weight_loss"),
    WEIGHT_GAIN("weight_gain"),
    SURYA_12_STEP("surya_12_step"),
    PRANAYAMA("pranayama")
}

@Keep
enum class PranayamaType(
    val title: String,
    val sanskrit: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val benefit: String
) {
    ANULOM_VILOM(
        "Anulom Vilom",
        "अनुलोम विलोम",
        inhaleSec = 4,
        holdSec = 4,
        exhaleSec = 6,
        benefit = "Balances left & right brain hemispheres, lowers BP & calms anxiety."
    ),
    BHRAMARI(
        "Bhramari (Deep Sleep)",
        "भ्रामरी प्राणायाम",
        inhaleSec = 4,
        holdSec = 2,
        exhaleSec = 6,
        benefit = "Gentle humming exhale lowers cortisol and induces deep restorative sleep in 5 mins."
    ),
    KAPALBHATI(
        "Kapalbhati",
        "कपालभाति",
        inhaleSec = 2,
        holdSec = 0,
        exhaleSec = 2,
        benefit = "Energizes abdominal core, clears sinuses, and awakens metabolism."
    )
}

@Keep
enum class PoseAnimationType {
    TADASANA,
    BHUJANGASANA,
    PASCHIMOTTANASANA,
    SURYA_NAMASKAR,
    NAUKASANA,
    KAPALBHATI,
    VAJRASANA,
    MOBILITY_FLOW
}

@Keep
data class YogaPose(
    val id: String,
    val sanskritName: String,
    val englishName: String,
    val track: YogaTrack,
    val durationSec: Int,
    val instructions: String,
    val breathingCue: String,
    val benefits: String,
    val youtubeId: String,
    val animationType: PoseAnimationType
)

@Keep
data class FoodSwap(
    val id: String,
    val avoidTitle: String,
    val avoidReason: String,
    val swapTitle: String,
    val swapBenefit: String,
    val costTag: String
)

@Keep
enum class BottomTab(val route: String) {
    HOME("home"),
    SCAN("scan"),
    REPORTS("reports"),
    YOGA("yoga"),
    PROFILE("profile")
}
