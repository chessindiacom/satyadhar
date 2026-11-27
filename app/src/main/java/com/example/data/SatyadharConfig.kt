package com.example.data

/**
 * Satyadhar Zero-Cost Multi-Account Backend Configuration
 *
 * Designed so free Google Apps Script / Google Sheets quotas are never exhausted.
 * Leave any URL blank to run 100% offline-first using built-in Indian starter data
 * and local DataStore persistence.
 *
 * When deploying your own free Google Apps Script Web Apps:
 * - Account 1 -> USERS_API: User registration, daily steps & streak sync
 * - Account 2 -> CONTENT_API: Dynamic awareness videos, lab reports & yoga poses
 * - Account 3+ -> SCANNER_APIS: Round-robin failover pool for local product lookup,
 *   multilingual verdict translation & community missing-product submissions
 */
object SatyadharConfig {
    // Account 1: User registration & step/streak sync Web App URL
    const val USERS_API: String = ""

    // Account 2: Curated awareness videos, lab safety reports & yoga poses Web App URL
    const val CONTENT_API: String = ""

    // Account 3+: Round-robin failover pool for Indian product DB, translation & community submissions
    val SCANNER_APIS: List<String> = listOf(
        // "https://script.google.com/macros/s/YOUR_ACCOUNT_3_DEPLOYMENT_ID/exec",
        // "https://script.google.com/macros/s/YOUR_ACCOUNT_4_DEPLOYMENT_ID/exec"
    )

    // Free, zero-key public Open Food Facts API v2 fallback
    const val OPEN_FOOD_FACTS_BASE_URL: String =
        "https://world.openfoodfacts.net/api/v2/product/"

    val isUsersApiConfigured: Boolean get() = USERS_API.isNotBlank()
    val isContentApiConfigured: Boolean get() = CONTENT_API.isNotBlank()
    val activeScannerEndpoints: List<String> get() = SCANNER_APIS.filter { it.isNotBlank() }
}
