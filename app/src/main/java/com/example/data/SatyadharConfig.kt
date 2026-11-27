package com.example.data

/**
 * Satyadhar Zero-Cost Multi-Account Backend Configuration (v2.0)
 *
 * Designed so free Google Apps Script / Google Sheets quotas are never exhausted.
 * Zero paid APIs. Zero hardcoded secret keys. 100% offline-first out of the box.
 */
object SatyadharConfig {
    // Account 1: User registration, step/sleep/cycling & Swasthya streak sync
    const val USERS_API: String = ""

    // Account 2: Dynamic curated awareness videos, lab safety reports & yoga poses
    const val CONTENT_API: String = ""

    // Account 3+: Round-robin failover pool for Indian product DB, translation & community submissions
    val SCANNER_APIS: List<String> = listOf(
        // "https://script.google.com/macros/s/YOUR_ACCOUNT_3_DEPLOYMENT_ID/exec",
        // "https://script.google.com/macros/s/YOUR_ACCOUNT_4_DEPLOYMENT_ID/exec"
    )

    // Mandatory production Open Facts servers (.org — never .net) & custom User-Agent
    const val USER_AGENT: String =
        "SatyadharAndroid/2.0 (https://github.com/chessindiacom/satyadhar)"

    const val OPEN_FOOD_FACTS_PRODUCT_URL: String =
        "https://world.openfoodfacts.org/api/v2/product/"

    const val OPEN_PRODUCTS_FACTS_PRODUCT_URL: String =
        "https://world.openproductsfacts.org/api/v2/product/"

    const val OPEN_BEAUTY_FACTS_PRODUCT_URL: String =
        "https://world.openbeautyfacts.org/api/v2/product/"

    const val OPEN_FOOD_FACTS_INDIA_SEARCH_URL: String =
        "https://in.openfoodfacts.org/cgi/search.pl"

    const val FSSAI_FOSCOS_PORTAL_URL: String = "https://foscos.fssai.gov.in/"

    val isUsersApiConfigured: Boolean get() = USERS_API.isNotBlank()
    val isContentApiConfigured: Boolean get() = CONTENT_API.isNotBlank()
    val activeScannerEndpoints: List<String> get() = SCANNER_APIS.filter { it.isNotBlank() }
}
