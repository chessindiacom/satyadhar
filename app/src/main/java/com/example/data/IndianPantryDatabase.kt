package com.example.data

import android.content.Context
import org.json.JSONArray

/**
 * Layer 1 Instant Offline Indian Pantry Database loaded from
 * app/src/main/assets/indian_pantry_top250.json.
 * Handles UPC-A (12-digit) <-> EAN-13 (13-digit) leading-zero normalization
 * and offline fuzzy Product Name Search.
 */
object IndianPantryDatabase {

    @Volatile
    private var loadedProducts: List<FoodProductRecord> = emptyList()

    @Volatile
    private var barcodeIndex: Map<String, FoodProductRecord> = emptyMap()

    fun ensureLoaded(context: Context) {
        if (loadedProducts.isNotEmpty()) return
        synchronized(this) {
            if (loadedProducts.isNotEmpty()) return
            val list = mutableListOf<FoodProductRecord>()
            runCatching {
                context.assets.open("indian_pantry_top250.json").bufferedReader().use { reader ->
                    val arr = JSONArray(reader.readText())
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val code = normalizeBarcode(o.optString("barcode"))
                        val name = o.optString("productName")
                        if (code.isNotBlank() && name.isNotBlank()) {
                            list.add(
                                FoodProductRecord(
                                    barcode = code,
                                    productName = name,
                                    brand = o.optString("brand", "Indian Brand"),
                                    ingredientsText = o.optString("ingredients"),
                                    sugarPer100g = o.optDouble("sugarPer100g").takeIf { !it.isNaN() }?.toFloat(),
                                    sodiumMgPer100g = o.optDouble("sodiumMg").takeIf { !it.isNaN() }?.toFloat(),
                                    category = o.optString("category", "Indian Staple"),
                                    fssaiLicense = o.optString("fssai").takeIf { it.isNotBlank() },
                                    source = "Satyadhar Offline Indian Pantry"
                                )
                            )
                        }
                    }
                }
            }
            // Also merge StarterData fallback entries
            val combined = (list + StarterData.starterProducts.values).distinctBy { it.barcode }
            val index = mutableMapOf<String, FoodProductRecord>()
            combined.forEach { rec ->
                barcodeVariants(rec.barcode).forEach { variant ->
                    index[variant] = rec
                }
            }
            loadedProducts = combined
            barcodeIndex = index
        }
    }

    fun normalizeBarcode(raw: String): String =
        raw.trim().replace(Regex("[^0-9]"), "")

    /**
     * Generates normalized lookup variants for 12-digit UPC-A and 13-digit EAN-13 barcodes
     * (e.g. adding or stripping a single leading zero).
     */
    fun barcodeVariants(raw: String): List<String> {
        val clean = normalizeBarcode(raw)
        if (clean.isBlank()) return emptyList()
        val variants = linkedSetOf(clean)
        if (clean.length == 12) {
            variants.add("0$clean")
        } else if (clean.length == 13 && clean.startsWith("0")) {
            variants.add(clean.substring(1))
        }
        return variants.toList()
    }

    fun findByBarcode(rawBarcode: String): FoodProductRecord? {
        for (variant in barcodeVariants(rawBarcode)) {
            barcodeIndex[variant]?.let { return it }
        }
        return null
    }

    fun searchByName(query: String, limit: Int = 15): List<FoodProductRecord> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()
        return loadedProducts.filter { item ->
            val hay = "${item.productName} ${item.brand} ${item.category}".lowercase()
            tokens.all { hay.contains(it) }
        }.take(limit)
    }
}
