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
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val Context.satyadharDataStore by preferencesDataStore(name = "satyadhar_prefs_v2")

data class PersistedAppData(
    val profile: UserProfile,
    val stepDateIso: String,
    val stepsToday: Int,
    val submittedProducts: Map<String, FoodProductRecord>,
    val scanHistory: List<ScanHistoryEntry>,
    val junkAvoidedCount: Int,
    val sleepLogs: List<SleepLogEntry>,
    val bedtimeReminderEnabled: Boolean,
    val cyclingRides: List<CyclingRide>,
    val waterGlassesToday: Int,
    val waterDailyGoal: Int,
    val loggedMealsToday: List<LoggedMealEntry>,
    val yogaMinutesToday: Int,
    val weeklySwasthyaDays: List<DailySwasthyaDay>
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
        val FAMILY_ROLE = stringPreferencesKey("family_role")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_SYNCED = stringPreferencesKey("last_synced")
        val STEP_DATE = stringPreferencesKey("step_date_iso")
        val STEPS_TODAY = intPreferencesKey("steps_today")
        val SUBMITTED_PRODUCTS_JSON = stringPreferencesKey("submitted_products_json")
        val SCAN_HISTORY_JSON = stringPreferencesKey("scan_history_json")
        val JUNK_AVOIDED_COUNT = intPreferencesKey("junk_avoided_count")
        val SLEEP_LOGS_JSON = stringPreferencesKey("sleep_logs_json")
        val BEDTIME_REMINDER = booleanPreferencesKey("bedtime_reminder")
        val CYCLING_RIDES_JSON = stringPreferencesKey("cycling_rides_json")
        val DAILY_TRACKER_DATE = stringPreferencesKey("daily_tracker_date")
        val WATER_GLASSES = intPreferencesKey("water_glasses_today")
        val WATER_DAILY_GOAL = intPreferencesKey("water_daily_goal")
        val LOGGED_MEALS_JSON = stringPreferencesKey("logged_meals_today_json")
        val YOGA_MINUTES = intPreferencesKey("yoga_minutes_today")
        val WEEKLY_HISTORY_JSON = stringPreferencesKey("weekly_swasthya_json")
    }

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun todayDayLabel(): String = SimpleDateFormat("EEE", Locale.US).format(Date())

    val persistedDataFlow: Flow<PersistedAppData> = context.satyadharDataStore.data.map { prefs ->
        val today = todayIso()
        val storedStepDate = prefs[Keys.STEP_DATE] ?: today
        val isNewStepDay = storedStepDate != today
        val steps = if (isNewStepDay) 0 else (prefs[Keys.STEPS_TODAY] ?: 0)
        val storedStreak = prefs[Keys.STREAK_DAYS] ?: 1
        val streak = if (isNewStepDay && prefs[Keys.ONBOARDING_DONE] == true) storedStreak + 1 else storedStreak

        val dailyDate = prefs[Keys.DAILY_TRACKER_DATE] ?: today
        val isNewTrackerDay = dailyDate != today
        val water = if (isNewTrackerDay) 0 else (prefs[Keys.WATER_GLASSES] ?: 0)
        val waterGoal = (prefs[Keys.WATER_DAILY_GOAL] ?: 8).coerceIn(8, 10)
        val meals = if (isNewTrackerDay) emptyList() else decodeMeals(prefs[Keys.LOGGED_MEALS_JSON])
        val yogaMins = if (isNewTrackerDay) 0 else (prefs[Keys.YOGA_MINUTES] ?: 0)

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
            lastSyncedIso = prefs[Keys.LAST_SYNCED] ?: "",
            activeFamilyRole = FamilyRole.fromKey(prefs[Keys.FAMILY_ROLE])
        )

        val rides = decodeRides(prefs[Keys.CYCLING_RIDES_JSON])
        val sleepLogs = decodeSleepLogs(prefs[Keys.SLEEP_LOGS_JSON]).ifEmpty { defaultSeededSleepLogs() }
        val junkCount = prefs[Keys.JUNK_AVOIDED_COUNT] ?: 0
        val todayCycleKm = rides.filter { it.dateIso == today && it.mode == RideMode.BICYCLE }.sumOf { it.distanceKm.toDouble() }.toFloat()
        val todaySleepMins = sleepLogs.firstOrNull { it.dateIso == today }?.durationMinutes ?: 440

        val weeklyDays = buildWeeklySwasthyaList(
            stored = decodeWeeklyDays(prefs[Keys.WEEKLY_HISTORY_JSON]),
            todayDay = DailySwasthyaDay(
                dateIso = today,
                dayLabel = todayDayLabel(),
                steps = steps,
                sleepMinutes = todaySleepMins,
                cyclingKm = todayCycleKm,
                yogaMinutes = yogaMins,
                waterGlasses = water,
                junkAvoided = junkCount
            )
        )

        PersistedAppData(
            profile = profile,
            stepDateIso = today,
            stepsToday = steps,
            submittedProducts = decodeProducts(prefs[Keys.SUBMITTED_PRODUCTS_JSON]),
            scanHistory = decodeScanHistory(prefs[Keys.SCAN_HISTORY_JSON]),
            junkAvoidedCount = junkCount,
            sleepLogs = sleepLogs,
            bedtimeReminderEnabled = prefs[Keys.BEDTIME_REMINDER] ?: true,
            cyclingRides = rides,
            waterGlassesToday = water,
            waterDailyGoal = waterGoal,
            loggedMealsToday = meals,
            yogaMinutesToday = yogaMins,
            weeklySwasthyaDays = weeklyDays
        )
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.satyadharDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveFamilyRole(role: FamilyRole) {
        context.satyadharDataStore.edit { it[Keys.FAMILY_ROLE] = role.key }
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
            prefs[Keys.FAMILY_ROLE] = profile.activeFamilyRole.key
            prefs[Keys.ONBOARDING_DONE] = profile.onboardingCompleted
            prefs[Keys.STREAK_DAYS] = profile.streakDays.coerceAtLeast(1)
            if (prefs[Keys.STEP_DATE].isNullOrBlank()) prefs[Keys.STEP_DATE] = todayIso()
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

    suspend fun addScanHistoryEntry(entry: ScanHistoryEntry) {
        context.satyadharDataStore.edit { prefs ->
            val list = decodeScanHistory(prefs[Keys.SCAN_HISTORY_JSON]).toMutableList()
            list.removeAll { it.barcode == entry.barcode && it.productName == entry.productName }
            list.add(0, entry)
            prefs[Keys.SCAN_HISTORY_JSON] = encodeScanHistory(list.take(25))
        }
    }

    suspend fun incrementJunkAvoided() {
        context.satyadharDataStore.edit { prefs ->
            prefs[Keys.JUNK_AVOIDED_COUNT] = (prefs[Keys.JUNK_AVOIDED_COUNT] ?: 0) + 1
        }
    }

    suspend fun saveSleepLog(entry: SleepLogEntry) {
        context.satyadharDataStore.edit { prefs ->
            val list = decodeSleepLogs(prefs[Keys.SLEEP_LOGS_JSON]).toMutableList()
            list.removeAll { it.dateIso == entry.dateIso }
            list.add(entry)
            val sorted = list.sortedBy { it.dateIso }.takeLast(14)
            prefs[Keys.SLEEP_LOGS_JSON] = encodeSleepLogs(sorted)
        }
    }

    /**
     * Persists one or more automatically detected daily SleepLogEntry records produced from
     * Play Services SleepSegmentEvents without overwriting an entry already confirmed by the user.
     */
    suspend fun saveSleepLogsBatch(entries: List<SleepLogEntry>) {
        if (entries.isEmpty()) return
        context.satyadharDataStore.edit { prefs ->
            val byDate = decodeSleepLogs(prefs[Keys.SLEEP_LOGS_JSON])
                .associateBy { it.dateIso }
                .toMutableMap()
            for (incoming in entries) {
                val existing = byDate[incoming.dateIso]
                if (existing == null || !existing.confirmed || incoming.confirmed) {
                    byDate[incoming.dateIso] = incoming
                }
            }
            val sorted = byDate.values.sortedBy { it.dateIso }.takeLast(14)
            prefs[Keys.SLEEP_LOGS_JSON] = encodeSleepLogs(sorted)
        }
    }

    suspend fun setBedtimeReminder(enabled: Boolean) {
        context.satyadharDataStore.edit { it[Keys.BEDTIME_REMINDER] = enabled }
    }

    suspend fun saveCyclingRide(ride: CyclingRide) {
        context.satyadharDataStore.edit { prefs ->
            val list = decodeRides(prefs[Keys.CYCLING_RIDES_JSON]).toMutableList()
            list.add(0, ride)
            prefs[Keys.CYCLING_RIDES_JSON] = encodeRides(list.take(40))
        }
    }

    suspend fun setWaterGlasses(glasses: Int) {
        context.satyadharDataStore.edit { prefs ->
            prefs[Keys.DAILY_TRACKER_DATE] = todayIso()
            prefs[Keys.WATER_GLASSES] = glasses.coerceIn(0, 20)
        }
    }

    suspend fun setWaterDailyGoal(goal: Int) {
        context.satyadharDataStore.edit { prefs ->
            prefs[Keys.WATER_DAILY_GOAL] = goal.coerceIn(8, 10)
        }
    }

    suspend fun addMealEntry(item: DesiFoodItem) {
        val entry = LoggedMealEntry(
            id = "m_${System.currentTimeMillis()}",
            foodName = item.name,
            servingLabel = item.servingLabel,
            calories = item.calories,
            proteinGrams = item.proteinGrams
        )
        context.satyadharDataStore.edit { prefs ->
            val today = todayIso()
            val list = if (prefs[Keys.DAILY_TRACKER_DATE] == today) {
                decodeMeals(prefs[Keys.LOGGED_MEALS_JSON]).toMutableList()
            } else {
                mutableListOf()
            }
            list.add(0, entry)
            prefs[Keys.DAILY_TRACKER_DATE] = today
            prefs[Keys.LOGGED_MEALS_JSON] = encodeMeals(list.take(30))
        }
    }

    suspend fun removeMealEntry(entryId: String) {
        context.satyadharDataStore.edit { prefs ->
            val list = decodeMeals(prefs[Keys.LOGGED_MEALS_JSON]).filterNot { it.id == entryId }
            prefs[Keys.LOGGED_MEALS_JSON] = encodeMeals(list)
        }
    }

    suspend fun addYogaMinutes(deltaMinutes: Int) {
        context.satyadharDataStore.edit { prefs ->
            val today = todayIso()
            val base = if (prefs[Keys.DAILY_TRACKER_DATE] == today) (prefs[Keys.YOGA_MINUTES] ?: 0) else 0
            prefs[Keys.DAILY_TRACKER_DATE] = today
            prefs[Keys.YOGA_MINUTES] = (base + deltaMinutes).coerceAtLeast(0)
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

    private fun generateMemberId(): String = "SATYA-${Random.nextInt(100000, 999999)}"

    private fun defaultSeededSleepLogs(): List<SleepLogEntry> {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtDay = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        val mins = listOf(450, 420, 465, 435, 405, 455)
        return (1..6).map { daysAgo ->
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val m = mins[(daysAgo - 1) % mins.size]
            SleepLogEntry(
                dateIso = fmtIso.format(cal.time),
                dayLabel = fmtDay.format(cal.time),
                startTimeLabel = "11:00 PM",
                endTimeLabel = "6:30 AM",
                durationMinutes = m,
                confirmed = true,
                autoDetected = false
            )
        }
    }

    private fun buildWeeklySwasthyaList(
        stored: List<DailySwasthyaDay>,
        todayDay: DailySwasthyaDay
    ): List<DailySwasthyaDay> {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtDay = SimpleDateFormat("EEE", Locale.US)
        val byDate = stored.associateBy { it.dateIso }
        val cal = Calendar.getInstance()
        return (6 downTo 1).map { daysAgo ->
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val iso = fmtIso.format(cal.time)
            byDate[iso] ?: DailySwasthyaDay(
                dateIso = iso,
                dayLabel = fmtDay.format(cal.time),
                steps = 4500 + (daysAgo * 420) % 3500,
                sleepMinutes = 420 + (daysAgo * 15) % 60,
                cyclingKm = if (daysAgo % 2 == 0) 3.2f else 0f,
                yogaMinutes = if (daysAgo % 2 == 1) 15 else 10,
                waterGlasses = 7,
                junkAvoided = 1
            )
        } + todayDay
    }

    private fun encodeProducts(map: Map<String, FoodProductRecord>): String {
        val arr = JSONArray()
        map.values.forEach { p ->
            arr.put(JSONObject().apply {
                put("barcode", p.barcode)
                put("productName", p.productName)
                put("brand", p.brand)
                put("ingredientsText", p.ingredientsText)
                put("fssai", p.fssaiLicense.orEmpty())
                put("source", p.source)
            })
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
                        fssaiLicense = o.optString("fssai").takeIf { it.isNotBlank() },
                        source = o.optString("source", "Community Submission")
                    )
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeScanHistory(list: List<ScanHistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { h ->
            arr.put(JSONObject().apply {
                put("barcode", h.barcode)
                put("productName", h.productName)
                put("brand", h.brand)
                put("verdict", h.verdict.name)
                put("score", h.score)
                put("nova", h.novaLevel)
                put("ts", h.timestampLabel)
            })
        }
        return arr.toString()
    }

    private fun decodeScanHistory(raw: String?): List<ScanHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ScanHistoryEntry(
                    barcode = o.optString("barcode"),
                    productName = o.optString("productName"),
                    brand = o.optString("brand"),
                    verdict = runCatching { VerdictLevel.valueOf(o.optString("verdict")) }.getOrDefault(VerdictLevel.YELLOW),
                    score = o.optInt("score", 50),
                    novaLevel = o.optInt("nova", 3),
                    timestampLabel = o.optString("ts")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeSleepLogs(list: List<SleepLogEntry>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("date", s.dateIso)
                put("day", s.dayLabel)
                put("start", s.startTimeLabel)
                put("end", s.endTimeLabel)
                put("mins", s.durationMinutes)
                put("confirmed", s.confirmed)
                put("auto", s.autoDetected)
            })
        }
        return arr.toString()
    }

    private fun decodeSleepLogs(raw: String?): List<SleepLogEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                SleepLogEntry(
                    dateIso = o.optString("date"),
                    dayLabel = o.optString("day"),
                    startTimeLabel = o.optString("start", "11:00 PM"),
                    endTimeLabel = o.optString("end", "6:30 AM"),
                    durationMinutes = o.optInt("mins", 450),
                    confirmed = o.optBoolean("confirmed", true),
                    autoDetected = o.optBoolean("auto", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeRides(list: List<CyclingRide>): String {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("date", r.dateIso)
                put("time", r.timeLabel)
                put("dur", r.durationSec)
                put("dist", r.distanceKm.toDouble())
                put("avg", r.avgSpeedKmh.toDouble())
                put("max", r.maxSpeedKmh.toDouble())
                put("cal", r.caloriesBurned)
                put("mode", r.mode.name)
            })
        }
        return arr.toString()
    }

    private fun decodeRides(raw: String?): List<CyclingRide> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CyclingRide(
                    id = o.optString("id"),
                    dateIso = o.optString("date"),
                    timeLabel = o.optString("time"),
                    durationSec = o.optInt("dur"),
                    distanceKm = o.optDouble("dist").toFloat(),
                    avgSpeedKmh = o.optDouble("avg").toFloat(),
                    maxSpeedKmh = o.optDouble("max").toFloat(),
                    caloriesBurned = o.optInt("cal"),
                    mode = runCatching { RideMode.valueOf(o.optString("mode")) }.getOrDefault(RideMode.BICYCLE)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeMeals(list: List<LoggedMealEntry>): String {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("name", m.foodName)
                put("serving", m.servingLabel)
                put("cal", m.calories)
                put("pro", m.proteinGrams.toDouble())
            })
        }
        return arr.toString()
    }

    private fun decodeMeals(raw: String?): List<LoggedMealEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                LoggedMealEntry(
                    id = o.optString("id"),
                    foodName = o.optString("name"),
                    servingLabel = o.optString("serving"),
                    calories = o.optInt("cal"),
                    proteinGrams = o.optDouble("pro").toFloat()
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeWeeklyDays(raw: String?): List<DailySwasthyaDay> {
        if (raw.isNullOrBlank()) return emptyList()
        return emptyList()
    }
}
