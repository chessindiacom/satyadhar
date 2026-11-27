package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Satyadhar v2.0 Zero-Cost Multi-Account & 5-Layer Indian Barcode Lookup Client.
 *
 * Waterfall:
 * - Layer 1: Instant Offline Indian Pantry JSON + Local Submitted (with UPC-A / EAN-13 normalization)
 * - Layer 2: Account 3+ SCANNER_APIS Google Sheets round-robin pool with automatic quota failover
 * - Layer 3: Multi-Registry Production Open Facts (.org):
 *            world.openfoodfacts.org -> world.openproductsfacts.org -> world.openbeautyfacts.org
 * - Layer 4: Product Name Search (Offline Indian Pantry + in.openfoodfacts.org)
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

    suspend fun syncUserProfile(
        profile: UserProfile,
        stepsToday: Int,
        swasthyaScore: Int = 0
    ): Boolean = withContext(Dispatchers.IO) {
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
            put("swasthyaScore", swasthyaScore)
            put("streakDays", profile.streakDays)
        }
        postToAppsScript(url, payload) != null
    }

    suspend fun fetchLiveContent(): Pair<List<AwarenessVideo>, List<LabSafetyReport>>? =
        withContext(Dispatchers.IO) {
            val url = SatyadharConfig.CONTENT_API
            if (url.isBlank()) return@withContext null

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", SatyadharConfig.USER_AGENT)
                .get()
                .build()

            runCatching {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    val root = JSONObject(body)
                    parseVideos(root.optJSONArray("videos")) to parseLabReports(root.optJSONArray("reports"))
                }
            }.getOrNull()
        }

    /**
     * Exact Layers 1 -> 2 -> 3 Barcode Lookup Waterfall
     */
    suspend fun lookupBarcode(
        rawBarcode: String,
        localSubmittedProducts: Map<String, FoodProductRecord>
    ): FoodProductRecord? = withContext(Dispatchers.IO) {
        val variants = IndianPantryDatabase.barcodeVariants(rawBarcode)
        if (variants.isEmpty()) return@withContext null
        val primaryCode = variants.first()

        // Layer 1: Instant Offline (Local community submissions + Bundled Indian Pantry JSON)
        for (variant in variants) {
            localSubmittedProducts[variant]?.let { return@withContext it }
        }
        IndianPantryDatabase.findByBarcode(primaryCode)?.let { return@withContext it }

        // Layer 2: Account 3+ Community Sheet (SCANNER_APIS round-robin failover)
        val sheetHit = postToScannerPool(
            JSONObject().apply {
                put("action", "lookup_barcode")
                put("barcode", primaryCode)
            }
        )
        if (sheetHit != null && sheetHit.optBoolean("found", false)) {
            val name = sheetHit.optString("productName")
            val ingredients = sheetHit.optString("ingredients")
            if (name.isNotBlank() && ingredients.isNotBlank()) {
                return@withContext FoodProductRecord(
                    barcode = primaryCode,
                    productName = name,
                    brand = sheetHit.optString("brand", "Indian Community Brand"),
                    ingredientsText = ingredients,
                    sugarPer100g = sheetHit.optDouble("sugarPer100g").takeIf { !it.isNaN() }?.toFloat(),
                    source = "Satyadhar Community Sheet"
                )
            }
        }

        // Layer 3: Multi-Registry Production Open Facts (.org)
        val registries = listOf(
            SatyadharConfig.OPEN_FOOD_FACTS_PRODUCT_URL to "Open Food Facts (.org)",
            SatyadharConfig.OPEN_PRODUCTS_FACTS_PRODUCT_URL to "Open Products Facts (.org)",
            SatyadharConfig.OPEN_BEAUTY_FACTS_PRODUCT_URL to "Open Beauty Facts (.org)"
        )
        for ((baseUrl, sourceLabel) in registries) {
            for (variant in variants) {
                fetchFromOpenFactsRegistry(baseUrl, variant, sourceLabel)?.let {
                    return@withContext it
                }
            }
        }

        null
    }

    /**
     * Layer 4: Product Name Search combining Instant Offline Indian Pantry + in.openfoodfacts.org
     */
    suspend fun searchByProductName(query: String): List<FoodProductRecord> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()

            val offlineHits = IndianPantryDatabase.searchByName(trimmed, limit = 10)
            val remoteHits = fetchFromOpenFoodFactsIndiaSearch(trimmed)
            (offlineHits + remoteHits)
                .distinctBy { "${it.barcode}_${it.productName.lowercase()}" }
                .take(16)
        }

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
                    put("fssai", product.fssaiLicense.orEmpty())
                }
            )
            response != null
        }

    private fun fetchFromOpenFactsRegistry(
        baseUrl: String,
        barcode: String,
        sourceLabel: String
    ): FoodProductRecord? {
        val url = "$baseUrl$barcode.json"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", SatyadharConfig.USER_AGENT)
            .get()
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val raw = response.body?.string().orEmpty()
                val root = JSONObject(raw)
                if (root.optInt("status", 0) != 1) return@use null
                val prod = root.optJSONObject("product") ?: return@use null
                parseOpenFactsProduct(prod, barcode, sourceLabel)
            }
        }.getOrNull()
    }

    private fun fetchFromOpenFoodFactsIndiaSearch(query: String): List<FoodProductRecord> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "${SatyadharConfig.OPEN_FOOD_FACTS_INDIA_SEARCH_URL}?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=8"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", SatyadharConfig.USER_AGENT)
            .get()
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val raw = response.body?.string().orEmpty()
                val root = JSONObject(raw)
                val products = root.optJSONArray("products") ?: return@use emptyList()
                val out = mutableListOf<FoodProductRecord>()
                for (i in 0 until products.length()) {
                    val prod = products.optJSONObject(i) ?: continue
                    val code = prod.optString("code")
                    parseOpenFactsProduct(prod, code, "Open Food Facts India")?.let { out.add(it) }
                }
                out
            }
        }.getOrDefault(emptyList())
    }

    private fun parseOpenFactsProduct(
        prod: JSONObject,
        fallbackBarcode: String,
        sourceLabel: String
    ): FoodProductRecord? {
        val name = prod.optString("product_name").ifBlank {
            prod.optString("product_name_en", "")
        }.trim()
        val ingredients = prod.optString("ingredients_text_en").ifBlank {
            prod.optString("ingredients_text", "")
        }.trim()
        if (name.isBlank()) return null

        val brand = prod.optString("brands", "Packaged Brand").ifBlank { "Packaged Brand" }
        val nutriments = prod.optJSONObject("nutriments")
        val sugar = nutriments?.optDouble("sugars_100g")?.takeIf { !it.isNaN() }?.toFloat()
        val sodiumG = nutriments?.optDouble("sodium_100g")?.takeIf { !it.isNaN() }?.toFloat()
        val sodiumMg = sodiumG?.times(1000f)

        val effectiveIngredients = ingredients.ifBlank {
            "Ingredients not listed on Open Facts — tap Scan Back-Label Ingredients Now for exact analysis."
        }

        return FoodProductRecord(
            barcode = fallbackBarcode.ifBlank { prod.optString("code", "SEARCH") },
            productName = name,
            brand = brand,
            ingredientsText = effectiveIngredients,
            sugarPer100g = sugar,
            sodiumMgPer100g = sodiumMg,
            category = prod.optString("categories", ""),
            fssaiLicense = IngredientAnalyzer.extractFssaiLicense(effectiveIngredients),
            source = sourceLabel
        )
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
            .header("User-Agent", SatyadharConfig.USER_AGENT)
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
