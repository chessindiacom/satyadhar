package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Multi-Account Zero-Cost HTTP Client for Google Apps Script Web Apps & Open Food Facts.
 * - Uses Content-Type: text/plain;charset=utf-8 and redirect following for Apps Script compatibility.
 * - Rotates across SCANNER_APIS in round-robin order with automatic failover if a quota/network error occurs.
 */
class SatyadharApiClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val plainTextJson = "text/plain;charset=utf-8".toMediaType()
    private val scannerRotationIndex = AtomicInteger(0)

    /**
     * Account 1: Register profile or sync daily steps & streak silently in background.
     */
    suspend fun syncUserProfile(profile: UserProfile, stepsToday: Int): Boolean =
        withContext(Dispatchers.IO) {
            val url = SatyadharConfig.USERS_API
            if (url.isBlank()) return@withContext false

            val payload = JSONObject().apply {
                put("action", "sync_user")
                put("memberId", profile.memberId)
                put("name", profile.name)
                put("heightCm", profile.heightCm)
                put("weightKg", profile.weightKg)
                put("bmi", String.format("%.1f", profile.bmi))
                put("ageGroup", profile.ageGroup.key)
                put("goal", profile.goal.key)
                put("language", profile.language.code)
                put("stepsToday", stepsToday)
                put("streakDays", profile.streakDays)
            }
            postToAppsScript(url, payload) != null
        }

    /**
     * Account 2: Fetch live curated videos & lab safety reports when CONTENT_API is configured.
     */
    suspend fun fetchLiveContent(): Pair<List<AwarenessVideo>, List<LabSafetyReport>>? =
        withContext(Dispatchers.IO) {
            val url = SatyadharConfig.CONTENT_API
            if (url.isBlank()) return@withContext null

            val request = Request.Builder().url(url).get().build()
            runCatching {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    val root = JSONObject(body)
                    val videos = parseVideos(root.optJSONArray("videos"))
                    val reports = parseLabReports(root.optJSONArray("reports"))
                    videos to reports
                }
            }.getOrNull()
        }

    /**
     * Lookup Chain:
     * 1. Account 3+ SCANNER_APIS pool with automatic round-robin rotation & failover
     * 2. Local Starter + Community-submitted Indian DB
     * 3. Free Open Food Facts v2 API fallback
     */
    suspend fun lookupBarcode(
        barcode: String,
        localSubmittedProducts: Map<String, FoodProductRecord>
    ): FoodProductRecord? = withContext(Dispatchers.IO) {
        val cleanCode = barcode.trim()
        if (cleanCode.isBlank()) return@withContext null

        // Step 1: Try Account 3+ SCANNER_APIS with round-robin & failover
        val remoteSheetHit = postToScannerPool(
            JSONObject().apply {
                put("action", "lookup_barcode")
                put("barcode", cleanCode)
            }
        )
        if (remoteSheetHit != null && remoteSheetHit.optBoolean("found", false)) {
            val name = remoteSheetHit.optString("productName")
            val ingredients = remoteSheetHit.optString("ingredients")
            if (name.isNotBlank() && ingredients.isNotBlank()) {
                return@withContext FoodProductRecord(
                    barcode = cleanCode,
                    productName = name,
                    brand = remoteSheetHit.optString("brand", "Indian Community Brand"),
                    ingredientsText = ingredients,
                    sugarPer100g = remoteSheetHit.optDouble("sugarPer100g").takeIf { !it.isNaN() }?.toFloat(),
                    source = "Satyadhar Cloud Sheet"
                )
            }
        }

        // Step 2: Check locally submitted or built-in Indian starter DB
        localSubmittedProducts[cleanCode]?.let { return@withContext it }
        StarterData.starterProducts[cleanCode]?.let { return@withContext it }

        // Step 3: Fallback to free Open Food Facts v2 API
        fetchFromOpenFoodFacts(cleanCode)
    }

    /**
     * Account 3+ round-robin translation call when non-English language is active.
     */
    suspend fun translateVerdictViaPool(
        text: String,
        targetLang: AppLanguage
    ): String? = withContext(Dispatchers.IO) {
        if (targetLang == AppLanguage.EN || SatyadharConfig.activeScannerEndpoints.isEmpty()) {
            return@withContext null
        }
        val response = postToScannerPool(
            JSONObject().apply {
                put("action", "translate")
                put("text", text)
                put("targetLang", targetLang.code)
            }
        )
        response?.optString("translatedText")?.takeIf { it.isNotBlank() }
    }

    /**
     * Account 3+ community missing product submission.
     */
    suspend fun submitMissingProduct(product: FoodProductRecord): Boolean =
        withContext(Dispatchers.IO) {
            if (SatyadharConfig.activeScannerEndpoints.isEmpty()) return@withContext false
            val response = postToScannerPool(
                JSONObject().apply {
                    put("action", "submit_product")
                    put("barcode", product.barcode)
                    put("productName", product.productName)
                    put("brand", product.brand)
                    put("ingredients", product.ingredientsText)
                }
            )
            response != null
        }

    private fun postToScannerPool(payload: JSONObject): JSONObject? {
        val endpoints = SatyadharConfig.activeScannerEndpoints
        if (endpoints.isEmpty()) return null

        val startIdx = Math.floorMod(scannerRotationIndex.getAndIncrement(), endpoints.size)
        for (offset in endpoints.indices) {
            val idx = (startIdx + offset) % endpoints.size
            val res = postToAppsScript(endpoints[idx], payload)
            if (res != null && !res.optBoolean("quotaExceeded", false) && !res.has("quota_error")) {
                return res
            }
        }
        return null
    }

    private fun postToAppsScript(url: String, payload: JSONObject): JSONObject? {
        val body = payload.toString().toRequestBody(plainTextJson)
        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("Content-Type", "text/plain;charset=utf-8")
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val raw = response.body?.string().orEmpty()
                if (raw.isBlank()) return@use null
                JSONObject(raw)
            }
        }.getOrNull()
    }

    private fun fetchFromOpenFoodFacts(barcode: String): FoodProductRecord? {
        val url = "${SatyadharConfig.OPEN_FOOD_FACTS_BASE_URL}$barcode.json"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Satyadhar-India-PublicHealth/1.0 (Free Public Good)")
            .get()
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val raw = response.body?.string().orEmpty()
                val root = JSONObject(raw)
                if (root.optInt("status", 0) != 1) return@use null
                val prod = root.optJSONObject("product") ?: return@use null
                val name = prod.optString("product_name").ifBlank {
                    prod.optString("product_name_en", "Packaged Food Item")
                }
                val brand = prod.optString("brands", "Unknown Brand")
                val ingredients = prod.optString("ingredients_text_en").ifBlank {
                    prod.optString("ingredients_text", "")
                }
                if (ingredients.isBlank()) return@use null
                val nutriments = prod.optJSONObject("nutriments")
                val sugar = nutriments?.optDouble("sugars_100g")
                    ?.takeIf { !it.isNaN() }?.toFloat()

                FoodProductRecord(
                    barcode = barcode,
                    productName = name,
                    brand = brand,
                    ingredientsText = ingredients,
                    sugarPer100g = sugar,
                    source = "Open Food Facts (Free API)"
                )
            }
        }.getOrNull()
    }

    private fun parseVideos(arr: JSONArray?): List<AwarenessVideo> {
        if (arr == null) return emptyList()
        val list = mutableListOf<AwarenessVideo>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val ytId = o.optString("youtubeId")
            val title = o.optString("title")
            if (ytId.isNotBlank() && title.isNotBlank()) {
                list.add(
                    AwarenessVideo(
                        id = o.optString("id", "live_vid_$i"),
                        title = title,
                        creator = o.optString("creator", "Satyadhar Community"),
                        youtubeId = ytId,
                        category = o.optString("category", "Awareness"),
                        duration = o.optString("duration", "5:00"),
                        summary = o.optString("summary", "")
                    )
                )
            }
        }
        return list
    }

    private fun parseLabReports(arr: JSONArray?): List<LabSafetyReport> {
        if (arr == null) return emptyList()
        val list = mutableListOf<LabSafetyReport>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("productName")
            if (name.isNotBlank()) {
                val verdict = when (o.optString("verdict").uppercase()) {
                    "GREEN" -> VerdictLevel.GREEN
                    "YELLOW" -> VerdictLevel.YELLOW
                    else -> VerdictLevel.RED
                }
                list.add(
                    LabSafetyReport(
                        id = o.optString("id", "live_lab_$i"),
                        productName = name,
                        brand = o.optString("brand", "Lab Tested"),
                        category = o.optString("category", "Food Safety"),
                        verdict = verdict,
                        summary = o.optString("summary", ""),
                        keyFinding = o.optString("keyFinding", ""),
                        sourceName = o.optString("sourceName", "Official Report"),
                        sourceUrl = o.optString("sourceUrl", "https://www.fssai.gov.in/"),
                        testedDate = o.optString("testedDate", "2025")
                    )
                )
            }
        }
        return list
    }
}
