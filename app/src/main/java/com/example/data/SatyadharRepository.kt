package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val Context.satyadharDataStore by preferencesDataStore(name = "satyadhar_prefs")

data class PersistedAppData(
    val profile: UserProfile,
    val stepDateIso: String,
    val stepsToday: Int,
    val submittedProducts: Map<String, FoodProductRecord>
)

class SatyadharRepository(private val context: Context) {

    private object Keys {
        val MEMBER_ID = stringPreferencesKey("member_id")
        val NAME = stringPreferencesKey("user_name")
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val AGE_GROUP = stringPreferencesKey("age_group")
        val HEALTH_GOAL = stringPreferencesKey("health_goal")
        val LANGUAGE = stringPreferencesKey("language_code")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_SYNCED = stringPreferencesKey("last_synced")
        val STEP_DATE = stringPreferencesKey("step_date_iso")
        val STEPS_TODAY = intPreferencesKey("steps_today")
        val SUBMITTED_PRODUCTS_JSON = stringPreferencesKey("submitted_products_json")
    }

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val persistedDataFlow: Flow<PersistedAppData> = context.satyadharDataStore.data.map { prefs ->
        val today = todayIso()
        val storedDate = prefs[Keys.STEP_DATE] ?: today
        val isNewDay = storedDate != today
        val steps = if (isNewDay) 0 else (prefs[Keys.STEPS_TODAY] ?: 0)
        val storedStreak = prefs[Keys.STREAK_DAYS] ?: 1
        val streak = if (isNewDay && prefs[Keys.ONBOARDING_DONE] == true) storedStreak + 1 else storedStreak

        val memberId = prefs[Keys.MEMBER_ID] ?: generateMemberId()
        val profile = UserProfile(
            memberId = memberId,
            name = prefs[Keys.NAME] ?: "",
            heightCm = prefs[Keys.HEIGHT_CM] ?: 168f,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 64f,
            ageGroup = AgeGroup.fromKey(prefs[Keys.AGE_GROUP]),
            goal = HealthGoal.fromKey(prefs[Keys.HEALTH_GOAL]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            streakDays = streak,
            lastSyncedIso = prefs[Keys.LAST_SYNCED] ?: ""
        )

        PersistedAppData(
            profile = profile,
            stepDateIso = today,
            stepsToday = steps,
            submittedProducts = decodeProducts(prefs[Keys.SUBMITTED_PRODUCTS_JSON])
        )
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.satyadharDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveProfile(profile: UserProfile) {
        val id = profile.memberId.ifBlank { generateMemberId() }
        context.satyadharDataStore.edit { prefs ->
            prefs[Keys.MEMBER_ID] = id
            prefs[Keys.NAME] = profile.name.trim()
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.WEIGHT_KG] = profile.weightKg
            prefs[Keys.AGE_GROUP] = profile.ageGroup.key
            prefs[Keys.HEALTH_GOAL] = profile.goal.key
            prefs[Keys.LANGUAGE] = profile.language.code
            prefs[Keys.ONBOARDING_DONE] = profile.onboardingCompleted
            prefs[Keys.STREAK_DAYS] = profile.streakDays.coerceAtLeast(1)
            if (prefs[Keys.STEP_DATE].isNullOrBlank()) {
                prefs[Keys.STEP_DATE] = todayIso()
            }
        }
    }

    suspend fun updateBodyMetrics(heightCm: Float, weightKg: Float) {
        context.satyadharDataStore.edit { prefs ->
            prefs[Keys.HEIGHT_CM] = heightCm
            prefs[Keys.WEIGHT_KG] = weightKg
        }
    }

    suspend fun saveSteps(steps: Int, dateIso: String = todayIso()) {
        context.satyadharDataStore.edit { prefs ->
            val oldDate = prefs[Keys.STEP_DATE]
            if (oldDate != null && oldDate != dateIso) {
                prefs[Keys.STREAK_DAYS] = (prefs[Keys.STREAK_DAYS] ?: 1) + 1
            }
            prefs[Keys.STEP_DATE] = dateIso
            prefs[Keys.STEPS_TODAY] = steps.coerceAtLeast(0)
        }
    }

    suspend fun markSyncedNow() {
        val stamp = SimpleDateFormat("dd MMM, HH:mm", Locale.US).format(Date())
        context.satyadharDataStore.edit { it[Keys.LAST_SYNCED] = stamp }
    }

    suspend fun saveSubmittedProduct(product: FoodProductRecord) {
        context.satyadharDataStore.edit { prefs ->
            val current = decodeProducts(prefs[Keys.SUBMITTED_PRODUCTS_JSON]).toMutableMap()
            current[product.barcode] = product
            prefs[Keys.SUBMITTED_PRODUCTS_JSON] = encodeProducts(current)
        }
    }

    suspend fun resetProfile() {
        context.satyadharDataStore.edit { it.clear() }
    }

    private fun generateMemberId(): String {
        val digits = Random.nextInt(100000, 999999)
        return "SATYA-$digits"
    }

    private fun encodeProducts(map: Map<String, FoodProductRecord>): String {
        val arr = JSONArray()
        map.values.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("barcode", p.barcode)
                    put("productName", p.productName)
                    put("brand", p.brand)
                    put("ingredientsText", p.ingredientsText)
                    put("source", p.source)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeProducts(raw: String?): Map<String, FoodProductRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            val result = mutableMapOf<String, FoodProductRecord>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val barcode = o.optString("barcode")
                if (barcode.isNotBlank()) {
                    result[barcode] = FoodProductRecord(
                        barcode = barcode,
                        productName = o.optString("productName"),
                        brand = o.optString("brand"),
                        ingredientsText = o.optString("ingredientsText"),
                        source = o.optString("source", "Community Submission")
                    )
                }
            }
            result
        }.getOrDefault(emptyMap())
    }
}
