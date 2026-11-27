package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object IngredientAnalyzer {

    private val fssaiRegex = Regex("\\b[12]\\d{13}\\b")

    private data class FlagRule(
        val category: String,
        val severity: VerdictLevel,
        val patterns: List<String>,
        val explanation: String
    )

    private val rules = listOf(
        FlagRule(
            category = "Palm Oil / Palmolein",
            severity = VerdictLevel.RED,
            patterns = listOf("palm oil", "palmolein", "palm kernel", "refined palm", "palm fat", "vegetable oil (palm"),
            explanation = "High in saturated palmitic acid; heavily used in ultra-processed packaged snacks."
        ),
        FlagRule(
            category = "Trans / Hydrogenated Fats",
            severity = VerdictLevel.RED,
            patterns = listOf("hydrogenated", "vanaspati", "partially hydrogenated", "shortening", "interesterified", "trans fat"),
            explanation = "Linked to arterial inflammation and cardiovascular risk; avoid completely."
        ),
        FlagRule(
            category = "Maltodextrin",
            severity = VerdictLevel.RED,
            patterns = listOf("maltodextrin", "malto-dextrin"),
            explanation = "Ultra-high glycemic starch (GI > 100) that spikes blood glucose faster than table sugar."
        ),
        FlagRule(
            category = "Artificial Food Colours",
            severity = VerdictLevel.RED,
            patterns = listOf("ins 102", "ins 110", "ins 122", "ins 124", "ins 127", "ins 129", "ins 133", "tartrazine", "sunset yellow", "carmoisine", "synthetic food colour", "artificial colour", "artificial color", "ins 150d"),
            explanation = "Synthetic petroleum dyes linked to hyperactivity and sensitivity, especially in kids."
        ),
        FlagRule(
            category = "Added / Hidden Sugars",
            severity = VerdictLevel.YELLOW,
            patterns = listOf(
                "liquid glucose", "invert sugar", "invert syrup", "corn syrup", "high fructose", "dextrose",
                "sucrose", "fructose", "glucose syrup", "sugar", "sharkara", "caramel syrup", "maltose"
            ),
            explanation = "Refined or disguised sweeteners add empty calories and trigger insulin spikes."
        ),
        FlagRule(
            category = "Refined Wheat Flour (Maida)",
            severity = VerdictLevel.YELLOW,
            patterns = listOf("maida", "refined wheat flour", "enriched wheat flour", "bleached flour"),
            explanation = "Stripped of bran and fiber; digests rapidly into blood glucose."
        ),
        FlagRule(
            category = "Caffeine / Stimulants",
            severity = VerdictLevel.YELLOW,
            patterns = listOf("caffeine", "coffee extract", "guarana", "taurine"),
            explanation = "Stimulant unsafe for kids and should be moderated for high BP."
        ),
        FlagRule(
            category = "MSG / Preservatives & Additives",
            severity = VerdictLevel.YELLOW,
            patterns = listOf(
                "monosodium glutamate", "msg", "ins 621", "e621", "ins 627", "ins 631", "ins 635",
                "ins 211", "sodium benzoate", "artificial flavour", "artificial flavor",
                "bha", "bht", "tbhq", "ins 319", "ins 320", "ins 321", "ins 250", "ins 951"
            ),
            explanation = "Synthetic flavour enhancers, preservatives, or lab-made aromas best minimized."
        )
    )

    fun extractFssaiLicense(text: String): String? =
        fssaiRegex.find(text)?.value

    fun analyze(
        product: FoodProductRecord,
        userGoal: HealthGoal,
        language: AppLanguage,
        familyRole: FamilyRole = FamilyRole.SELF
    ): FoodScanResult {
        val lower = product.ingredientsText.lowercase()
        val foundFlags = mutableListOf<RedFlag>()
        val decodedAdditives = IndianAdditiveDecoder.decode(product.ingredientsText, language)

        val isKidsStrict = familyRole == FamilyRole.KIDS || userGoal == HealthGoal.KIDS_FAMILY
        val isDiabetesBpStrict = familyRole == FamilyRole.PARENTS_DIABETES_BP || userGoal == HealthGoal.DIABETES_ALERTS

        for (rule in rules) {
            val matched = rule.patterns.firstOrNull { lower.contains(it) }
            if (matched != null) {
                var effectiveSeverity = rule.severity
                if (isKidsStrict && (
                        rule.category.contains("Sugar") ||
                            rule.category.contains("Colour") ||
                            rule.category.contains("Caffeine") ||
                            rule.category.contains("Palm")
                        )
                ) {
                    effectiveSeverity = VerdictLevel.RED
                }
                if (isDiabetesBpStrict && (
                        rule.category.contains("Sugar") ||
                            rule.category.contains("Maida") ||
                            rule.category.contains("Maltodextrin")
                        )
                ) {
                    effectiveSeverity = VerdictLevel.RED
                }
                foundFlags.add(
                    RedFlag(
                        category = rule.category,
                        matchedTerm = matched.replaceFirstChar { it.uppercase() },
                        severity = effectiveSeverity,
                        detail = rule.explanation
                    )
                )
            }
        }

        // High sodium alert for Parents (Diabetes/BP)
        val highSodium = (product.sodiumMgPer100g ?: 0f) >= 600f
        if (highSodium && isDiabetesBpStrict) {
            foundFlags.add(
                RedFlag(
                    category = "High Sodium (BP Alert)",
                    matchedTerm = "${product.sodiumMgPer100g?.toInt()} mg/100g",
                    severity = VerdictLevel.RED,
                    detail = "Elevated sodium raises blood pressure; limit strictly for hypertension."
                )
            )
        }

        val strictGoalAlert = buildStrictAlert(
            flags = foundFlags,
            sugarPer100g = product.sugarPer100g,
            sodiumMg = product.sodiumMgPer100g,
            isKids = isKidsStrict,
            isDiabetesBp = isDiabetesBpStrict,
            lang = language
        )

        val novaLevel = estimateNovaLevel(lower, foundFlags, decodedAdditives)

        val redCount = foundFlags.count { it.severity == VerdictLevel.RED }
        val yellowCount = foundFlags.count { it.severity == VerdictLevel.YELLOW }
        val highSugar = (product.sugarPer100g ?: 0f) >= 15f
        val moderateSugar = (product.sugarPer100g ?: 0f) >= 8f

        val verdict = when {
            redCount >= 1 -> VerdictLevel.RED
            (isDiabetesBpStrict || isKidsStrict) && (moderateSugar || highSodium) -> VerdictLevel.RED
            highSugar || yellowCount >= 2 -> VerdictLevel.RED
            yellowCount == 1 || moderateSugar || novaLevel == 4 -> VerdictLevel.YELLOW
            else -> VerdictLevel.GREEN
        }

        val novaPenalty = when (novaLevel) {
            4 -> 22
            3 -> 10
            2 -> 4
            else -> 0
        }
        val truthScore = (100 - redCount * 24 - yellowCount * 11 - novaPenalty -
            (if (highSugar) 14 else 0) - (if (highSodium) 8 else 0))
            .coerceIn(6, 98)

        val desiCleanSwap = recommendDesiSwap(product, verdict)
        val fssai = product.fssaiLicense?.takeIf { it.isNotBlank() }
            ?: extractFssaiLicense(product.ingredientsText)

        val (headline, summary) = buildLocalizedVerdict(
            productName = product.productName,
            verdict = verdict,
            truthScore = truthScore,
            novaLevel = novaLevel,
            flags = foundFlags,
            strictAlert = strictGoalAlert,
            lang = language
        )

        val timestamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())

        return FoodScanResult(
            barcode = product.barcode,
            productName = product.productName,
            brand = product.brand,
            ingredientsText = product.ingredientsText,
            verdict = verdict,
            score = truthScore,
            novaLevel = novaLevel,
            verdictHeadline = headline,
            verdictSummary = summary,
            flags = foundFlags,
            decodedAdditives = decodedAdditives,
            desiCleanSwap = desiCleanSwap,
            fssaiLicense = fssai,
            sugarPer100g = product.sugarPer100g,
            sodiumMgPer100g = product.sodiumMgPer100g,
            strictGoalAlert = strictGoalAlert,
            evaluatedForRole = familyRole,
            source = product.source,
            scannedAtIso = timestamp
        )
    }

    private fun estimateNovaLevel(
        lowerIngredients: String,
        flags: List<RedFlag>,
        additives: List<AdditiveInfo>
    ): Int {
        val hasUltraProcessedMarkers = listOf(
            "maltodextrin", "invert", "liquid glucose", "artificial", "ins 621", "ins 635",
            "ins 627", "ins 631", "ins 471", "ins 476", "ins 150", "ins 102", "ins 110",
            "ins 211", "hydrogenated", "palmolein", "palm oil", "hydrolysed", "modified starch",
            "sucralose", "aspartame", "tbhq"
        ).any { lowerIngredients.contains(it) }

        val highRiskAdditives = additives.count { it.riskLevel != VerdictLevel.GREEN }
        return when {
            hasUltraProcessedMarkers || highRiskAdditives >= 2 || flags.size >= 2 -> 4
            lowerIngredients.contains("sugar") || lowerIngredients.contains("salt") ||
                lowerIngredients.contains("oil") || flags.size == 1 -> 3
            lowerIngredients.contains("ghee") || lowerIngredients.contains("butter") ||
                lowerIngredients.contains("honey") -> 2
            else -> 1
        }
    }

    private fun recommendDesiSwap(product: FoodProductRecord, verdict: VerdictLevel): String {
        if (verdict == VerdictLevel.GREEN) return ""
        val hay = "${product.productName} ${product.category}".lowercase()
        return when {
            hay.contains("chyawanprash") ->
                "Desi Clean Swap: Fresh Amla / Amla Murabba (low sugar) or Sugar-Free Chyawanprash with 1 tsp pure honey."
            hay.contains("noodle") || hay.contains("maggi") || hay.contains("yippee") ->
                "Desi Clean Swap: Homemade Veg Vermicelli (Sevaiya) Upma, Besan Chilla, or Roasted Dalia Khichdi (₹15/bowl)."
            hay.contains("biscuit") || hay.contains("cookie") || hay.contains("oreo") ->
                "Desi Clean Swap: Roasted Bhuna Chana + Natural Gur, Whole-Wheat Khakhra, or Roasted Makhana (₹12/serve)."
            hay.contains("malt") || hay.contains("bournvita") || hay.contains("horlicks") || hay.contains("boost") || hay.contains("complan") ->
                "Desi Clean Swap: Warm Haldi-Elaichi Milk, Homemade Ragi Malt, or Spiced Chana Sattu Shake (₹10/glass)."
            hay.contains("chip") || hay.contains("namkeen") || hay.contains("bhujia") || hay.contains("kurkure") ->
                "Desi Clean Swap: Himalayan Salt Roasted Makhana, Roasted Peanuts (Moongfali), or Sprouted Moong Chaat."
            hay.contains("juice") || hay.contains("maaza") || hay.contains("frooti") || hay.contains("drink") ->
                "Desi Clean Swap: Whole seasonal fruit, Fresh Nimbu Shikanji, Coconut Water, or Spiced Jeera Chaas."
            hay.contains("jam") || hay.contains("ketchup") ->
                "Desi Clean Swap: Fresh Mint-Coriander (Hari) Chutney or Homemade Tomato-Garlic Chutney with zero preservatives."
            else ->
                "Desi Clean Swap: Choose single-ingredient Indian whole foods — Roasted Makhana, Bhuna Chana, Sattu, Fruits, or Cold-Pressed Oils."
        }
    }

    private fun buildStrictAlert(
        flags: List<RedFlag>,
        sugarPer100g: Float?,
        sodiumMg: Float?,
        isKids: Boolean,
        isDiabetesBp: Boolean,
        lang: AppLanguage
    ): String? {
        val hasSugarOrGi = flags.any { it.category.contains("Sugar") || it.category.contains("Maltodextrin") } ||
            (sugarPer100g ?: 0f) >= 8f
        val hasKidsTrap = flags.any {
            it.category.contains("Colour") || it.category.contains("Caffeine") || it.category.contains("Palm")
        } || hasSugarOrGi
        val hasBpTrap = (sodiumMg ?: 0f) >= 600f

        return when {
            isKids && hasKidsTrap -> when (lang) {
                AppLanguage.HI -> "⚠️ Kids प्रोफ़ाइल सख्त चेतावनी: इसमें बच्चों के लिए असुरक्षित चीनी, कृत्रिम रंग, कैफीन या पाम ऑयल है।"
                else -> "⚠️ Strict Kids Profile Alert: Flagged for added sugar, synthetic dyes, caffeine, or palm oil unsafe for children."
            }
            isDiabetesBp && (hasSugarOrGi || hasBpTrap) -> when (lang) {
                AppLanguage.HI -> "⚠️ Diabetes / BP प्रोफ़ाइल चेतावनी: हाई-जीआई शुगर, माल्टोडेक्सट्रिन, मैदा या अधिक सोडियम मिला है।"
                else -> "⚠️ Strict Diabetes/BP Alert: Contains high-GI sugar, maltodextrin, refined flour, or excess sodium."
            }
            else -> null
        }
    }

    private fun buildLocalizedVerdict(
        productName: String,
        verdict: VerdictLevel,
        truthScore: Int,
        novaLevel: Int,
        flags: List<RedFlag>,
        strictAlert: String?,
        lang: AppLanguage
    ): Pair<String, String> {
        val flagNames = flags.joinToString(", ") { it.category }
        val suffix = strictAlert?.let { " $it" } ?: ""
        return when (lang) {
            AppLanguage.HI -> when (verdict) {
                VerdictLevel.RED -> "बचें • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName में $flagNames मिले हैं। इसे नियमित खाने से बचें और नीचे दिया देसी विकल्प चुनें।$suffix"
                VerdictLevel.YELLOW -> "सीमित करें • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName में $flagNames पाया गया है। कभी-कभार और सीमित मात्रा में ही लें।$suffix"
                VerdictLevel.GREEN -> "सुरक्षित विकल्प • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName स्वच्छ सामग्री से बना है—पाम ऑयल, मैदा या हानिकारक केमिकल नहीं मिले।"
            }
            AppLanguage.BN -> when (verdict) {
                VerdictLevel.RED -> "এড়িয়ে চলুন • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName-এ $flagNames পাওয়া গেছে। নিয়মিত খাওয়া এড়িয়ে চলুন।$suffix"
                VerdictLevel.YELLOW -> "সীমিত • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName-এ $flagNames আছে। অল্প পরিমাণে গ্রহণ করুন।$suffix"
                VerdictLevel.GREEN -> "নিরাপদ • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName পরিচ্ছন্ন উপাদানে তৈরি—পাম অয়েল বা ক্ষতিকর রাসায়নিক নেই।"
            }
            AppLanguage.MR -> when (verdict) {
                VerdictLevel.RED -> "टाळा • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName मध्ये $flagNames आढळले आहेत. घरगुती देसी पर्याय निवडा.$suffix"
                VerdictLevel.YELLOW -> "मर्यादित • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName मध्ये $flagNames आहे. क्वचितच मर्यादित प्रमाणात घ्या.$suffix"
                VerdictLevel.GREEN -> "सुरक्षित • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName मध्ये पाम ऑईल, मैदा किंवा हानिकारक घटक नाहीत."
            }
            AppLanguage.TA -> when (verdict) {
                VerdictLevel.RED -> "தவிர்க்கவும் • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName-இல் $flagNames கண்டறியப்பட்டுள்ளது. ஆரோக்கியமான இந்திய மாற்றைத் தேர்ந்தெடுக்கவும்.$suffix"
                VerdictLevel.YELLOW -> "அளவோடு • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName-இல் $flagNames உள்ளது. குறைந்த அளவில் எடுத்துக்கொள்ளவும்.$suffix"
                VerdictLevel.GREEN -> "பாதுகாப்பு • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName சுத்தமான மூலப்பொருட்களைக் கொண்டுள்ளது."
            }
            AppLanguage.TE -> when (verdict) {
                VerdictLevel.RED -> "తప్పించుకోండి • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName లో $flagNames గుర్తించబడ్డాయి. ఆరోగ్యకరమైన దేశీ ప్రత్యామ్నాయాన్ని ఎంచుకోండి.$suffix"
                VerdictLevel.YELLOW -> "మితంగా • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName లో $flagNames ఉంది. తక్కువ మోతాదులో తీసుకోండి.$suffix"
                VerdictLevel.GREEN -> "సురక్షితం • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName శుభ్రమైన పదార్థాలతో తయారైంది."
            }
            AppLanguage.GU -> when (verdict) {
                VerdictLevel.RED -> "ટાળો • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName માં $flagNames મળ્યા છે. નિયમિત ખાવું ટાળો અને દેશી વિકલ્પ પસંદ કરો.$suffix"
                VerdictLevel.YELLOW -> "મર્યાદિત • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName માં $flagNames છે. ક્યારેક જ ઓછી માત્રામાં લો.$suffix"
                VerdictLevel.GREEN -> "સુરક્ષિત • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName શુદ્ધ સામગ્રીથી બનેલું છે."
            }
            AppLanguage.EN -> when (verdict) {
                VerdictLevel.RED -> "AVOID • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName contains $flagNames. Avoid daily use and try the Desi Clean Swap below.$suffix"
                VerdictLevel.YELLOW -> "LIMIT • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName contains $flagNames. Enjoy only occasionally in small portions.$suffix"
                VerdictLevel.GREEN -> "SAFE CHOICE • Truth Score $truthScore/100 (NOVA $novaLevel)" to
                    "$productName has a clean ingredient profile with no palm oil, trans fats, or harsh synthetic additives."
            }
        }
    }
}
