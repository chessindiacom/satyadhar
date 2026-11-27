package com.example.data

import java.util.Locale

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

enum class AgeGroup(val key: String, val label: String) {
    UNDER_18("under_18", "Under 18"),
    AGE_18_35("18_35", "18–35"),
    AGE_36_55("36_55", "36–55"),
    AGE_55_PLUS("55_plus", "55+");

    companion object {
        fun fromKey(key: String?): AgeGroup = entries.firstOrNull { it.key == key } ?: AGE_18_35
    }
}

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
    val lastSyncedIso: String = ""
) {
    val bmi: Float
        get() {
            val hMeters = (heightCm / 100f).coerceAtLeast(0.5f)
            return weightKg / (hMeters * hMeters)
        }
}

enum class BmiCategory { UNDERWEIGHT, HEALTHY, OVERWEIGHT }

fun classifyBmi(bmi: Float): BmiCategory = when {
    bmi < 18.5f -> BmiCategory.UNDERWEIGHT
    bmi < 25.0f -> BmiCategory.HEALTHY
    else -> BmiCategory.OVERWEIGHT
}

data class StepTrackerState(
    val dateIso: String = "",
    val steps: Int = 0,
    val dailyGoal: Int = 8000,
    val sensorEnabled: Boolean = false,
    val sensorAvailable: Boolean = true
) {
    val progress: Float get() = (steps.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val caloriesBurned: Int get() = (steps * 0.042f).toInt()
    val distanceKm: Float get() = steps * 0.00076f
}

enum class VerdictLevel { GREEN, YELLOW, RED }

data class RedFlag(
    val category: String,
    val matchedTerm: String,
    val severity: VerdictLevel,
    val detail: String
)

data class FoodProductRecord(
    val barcode: String,
    val productName: String,
    val brand: String,
    val ingredientsText: String,
    val sugarPer100g: Float? = null,
    val source: String = "Satyadhar India DB"
)

data class FoodScanResult(
    val barcode: String,
    val productName: String,
    val brand: String,
    val ingredientsText: String,
    val verdict: VerdictLevel,
    val score: Int,
    val verdictHeadline: String,
    val verdictSummary: String,
    val translatedSummary: String? = null,
    val flags: List<RedFlag>,
    val sugarPer100g: Float? = null,
    val strictGoalAlert: String? = null,
    val source: String
)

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

enum class YogaTrack(val key: String) {
    HEIGHT_POSTURE("height_posture"),
    WEIGHT_LOSS("weight_loss"),
    WEIGHT_GAIN("weight_gain")
}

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

data class FoodSwap(
    val id: String,
    val avoidTitle: String,
    val avoidReason: String,
    val swapTitle: String,
    val swapBenefit: String,
    val costTag: String
)

enum class BottomTab(val route: String) {
    HOME("home"),
    SCAN("scan"),
    REPORTS("reports"),
    YOGA("yoga"),
    PROFILE("profile")
}
