package com.example.data

object IngredientAnalyzer {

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
            category = "Added / Hidden Sugars",
            severity = VerdictLevel.YELLOW,
            patterns = listOf(
                "liquid glucose", "invert sugar", "corn syrup", "high fructose", "dextrose",
                "sucrose", "fructose", "glucose syrup", "sugar", "caramel syrup", "maltose"
            ),
            explanation = "Refined or disguised sweeteners add empty calories and trigger insulin spikes."
        ),
        FlagRule(
            category = "Refined Wheat Flour (Maida)",
            severity = VerdictLevel.YELLOW,
            patterns = listOf("maida", "refined wheat flour", "enriched wheat flour", "bleached flour"),
            explanation = "Stripped of bran and fiber; digests rapidly into glucose."
        ),
        FlagRule(
            category = "MSG / Artificial Additives",
            severity = VerdictLevel.YELLOW,
            patterns = listOf(
                "monosodium glutamate", "msg", "ins 621", "e621", "ins 635", "ins 211",
                "sodium benzoate", "artificial flavour", "artificial flavor", "artificial colour",
                "synthetic food colour", "ins 150d", "bha", "bht", "tbhq", "ins 319"
            ),
            explanation = "Synthetic flavour enhancers, preservatives, or artificial dyes best minimized."
        )
    )

    fun analyze(
        product: FoodProductRecord,
        userGoal: HealthGoal,
        language: AppLanguage
    ): FoodScanResult {
        val lower = product.ingredientsText.lowercase()
        val foundFlags = mutableListOf<RedFlag>()

        for (rule in rules) {
            val matched = rule.patterns.firstOrNull { lower.contains(it) }
            if (matched != null) {
                var effectiveSeverity = rule.severity
                // Extra-strict sugar alerts for Diabetes or Kids & Family goals
                if (rule.category == "Added / Hidden Sugars" &&
                    (userGoal == HealthGoal.DIABETES_ALERTS || userGoal == HealthGoal.KIDS_FAMILY)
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

        val strictGoalAlert = buildStrictGoalAlert(foundFlags, product.sugarPer100g, userGoal, language)

        val redCount = foundFlags.count { it.severity == VerdictLevel.RED }
        val yellowCount = foundFlags.count { it.severity == VerdictLevel.YELLOW }
        val highSugar = (product.sugarPer100g ?: 0f) >= 15f
        val moderateSugar = (product.sugarPer100g ?: 0f) >= 8f

        val verdict = when {
            redCount >= 1 -> VerdictLevel.RED
            (userGoal == HealthGoal.DIABETES_ALERTS || userGoal == HealthGoal.KIDS_FAMILY) && moderateSugar -> VerdictLevel.RED
            highSugar || yellowCount >= 2 -> VerdictLevel.RED
            yellowCount == 1 || moderateSugar -> VerdictLevel.YELLOW
            else -> VerdictLevel.GREEN
        }

        val score = (100 - redCount * 30 - yellowCount * 15 - if (highSugar) 20 else 0)
            .coerceIn(8, 98)

        val (headline, summary) = buildLocalizedVerdict(
            productName = product.productName,
            verdict = verdict,
            flags = foundFlags,
            strictAlert = strictGoalAlert,
            lang = language
        )

        return FoodScanResult(
            barcode = product.barcode,
            productName = product.productName,
            brand = product.brand,
            ingredientsText = product.ingredientsText,
            verdict = verdict,
            score = score,
            verdictHeadline = headline,
            verdictSummary = summary,
            flags = foundFlags,
            sugarPer100g = product.sugarPer100g,
            strictGoalAlert = strictGoalAlert,
            source = product.source
        )
    }

    private fun buildStrictGoalAlert(
        flags: List<RedFlag>,
        sugarPer100g: Float?,
        goal: HealthGoal,
        lang: AppLanguage
    ): String? {
        val hasSugarOrMaltodextrin = flags.any {
            it.category.contains("Sugar") || it.category.contains("Maltodextrin")
        } || (sugarPer100g != null && sugarPer100g >= 8f)

        if (!hasSugarOrMaltodextrin) return null

        return when (goal) {
            HealthGoal.DIABETES_ALERTS -> when (lang) {
                AppLanguage.HI -> "⚠️ डायबिटीज़ सख्त चेतावनी: इसमें शुगर या माल्टोडेक्सट्रिन है जो ब्लड शुगर तेज़ी से बढ़ा सकता है।"
                else -> "⚠️ Strict Diabetes Alert: Contains sugar or high-GI maltodextrin that can spike blood glucose."
            }
            HealthGoal.KIDS_FAMILY -> when (lang) {
                AppLanguage.HI -> "⚠️ बच्चों के लिए सख्त चेतावनी: अतिरिक्त चीनी बच्चों की सेहत और दांतों के लिए हानिकारक है।"
                else -> "⚠️ Strict Kids Alert: Elevated added/hidden sugars detected — better to swap with whole Indian snacks."
            }
            else -> null
        }
    }

    private fun buildLocalizedVerdict(
        productName: String,
        verdict: VerdictLevel,
        flags: List<RedFlag>,
        strictAlert: String?,
        lang: AppLanguage
    ): Pair<String, String> {
        val flagNames = flags.joinToString(", ") { it.category }
        val suffix = strictAlert?.let { " $it" } ?: ""
        return when (lang) {
            AppLanguage.HI -> when (verdict) {
                VerdictLevel.RED -> "बचें — उच्च जोखिम सामग्री" to
                    "$productName में $flagNames जैसे हानिकारक तत्व मिले हैं। इसे नियमित खाने से बचें और घर के शुद्ध विकल्प चुनें।$suffix"
                VerdictLevel.YELLOW -> "सीमित मात्रा में लें" to
                    "$productName में $flagNames पाया गया है। इसे कभी-कभार ही सीमित मात्रा में लें।$suffix"
                VerdictLevel.GREEN -> "सुरक्षित और स्वच्छ विकल्प" to
                    "$productName में पाम ऑयल, मैदा, ट्रांस फैट या हानिकारक एडिटिव्स नहीं मिले। यह बेहतर विकल्प है।"
            }
            AppLanguage.BN -> when (verdict) {
                VerdictLevel.RED -> "এড়িয়ে চলুন — ঝুঁকিপূর্ণ উপাদান" to
                    "$productName-এ $flagNames পাওয়া গেছে। নিয়মিত খাওয়া এড়িয়ে চলুন।$suffix"
                VerdictLevel.YELLOW -> "সীমিত পরিমাণে খান" to
                    "$productName-এ $flagNames আছে। মাঝে মাঝে অল্প পরিমাণে গ্রহণ করুন।$suffix"
                VerdictLevel.GREEN -> "নিরাপদ ও পরিচ্ছন্ন পছন্দ" to
                    "$productName-এ পাম অয়েল, ময়দা বা লুকানো চিনি পাওয়া যায়নি।"
            }
            AppLanguage.MR -> when (verdict) {
                VerdictLevel.RED -> "टाळा — धोकादायक घटक आढळले" to
                    "$productName मध्ये $flagNames आढळले आहेत. नियमित खाणे टाळा आणि घरगुती पर्याय निवडा.$suffix"
                VerdictLevel.YELLOW -> "मर्यादित प्रमाणात घ्या" to
                    "$productName मध्ये $flagNames आहे. क्वचित आणि मर्यादित प्रमाणात सेवन करा.$suffix"
                VerdictLevel.GREEN -> "सुरक्षित व शुद्ध पर्याय" to
                    "$productName मध्ये पाम ऑईल, मैदा किंवा हानिकारक घटक नाहीत."
            }
            AppLanguage.TA -> when (verdict) {
                VerdictLevel.RED -> "தவிர்க்கவும் — அபாயக் கூறுகள்" to
                    "$productName-இல் $flagNames கண்டறியப்பட்டுள்ளது. தினசரி உணவில் தவிர்க்கவும்.$suffix"
                VerdictLevel.YELLOW -> "அளவோடு பயன்படுத்தவும்" to
                    "$productName-இல் $flagNames உள்ளது. எப்போதாவது குறைந்த அளவில் எடுத்துக்கொள்ளவும்.$suffix"
                VerdictLevel.GREEN -> "பாதுகாப்பான தேர்வு" to
                    "$productName-இல் பாம் ஆயில், மைதா அல்லது மறைந்த சர்க்கரை இல்லை."
            }
            AppLanguage.TE -> when (verdict) {
                VerdictLevel.RED -> "తప్పించుకోండి — ప్రమాదకర పదార్థాలు" to
                    "$productName లో $flagNames గుర్తించబడ్డాయి. దీనిని తరచూ తీసుకోకండి.$suffix"
                VerdictLevel.YELLOW -> "మితంగా తీసుకోండి" to
                    "$productName లో $flagNames ఉంది. అప్పుడప్పుడు తక్కువ మోతాదులో మాత్రమే తీసుకోండి.$suffix"
                VerdictLevel.GREEN -> "సురక్షితమైన ఎంపిక" to
                    "$productName లో పామ్ ఆయిల్, మైదా లేదా దాచిన చక్కెర లేదు."
            }
            AppLanguage.GU -> when (verdict) {
                VerdictLevel.RED -> "ટાળો — જોખમી સામગ્રી મળી" to
                    "$productName માં $flagNames જેવા તત્વો મળ્યા છે. નિયમિત ખાવું ટાળો.$suffix"
                VerdictLevel.YELLOW -> "મર્યાદિત માત્રામાં લો" to
                    "$productName માં $flagNames છે. ક્યારેક જ ઓછી માત્રામાં લો.$suffix"
                VerdictLevel.GREEN -> "સુરક્ષિત અને શુદ્ધ પસંદગી" to
                    "$productName માં પામ ઓઇલ, મેંદો કે હાનિકારક તત્વો નથી."
            }
            AppLanguage.EN -> when (verdict) {
                VerdictLevel.RED -> "AVOID — High-Risk Ingredients Found" to
                    "$productName contains $flagNames. Avoid regular consumption and swap for clean Indian whole foods.$suffix"
                VerdictLevel.YELLOW -> "LIMIT — Consume Occasionally" to
                    "$productName contains $flagNames. Best kept to small, occasional portions.$suffix"
                VerdictLevel.GREEN -> "SAFE CHOICE — Clean Label" to
                    "$productName has no detected palm oil, maida, trans fats, or hidden syrups. Great everyday pick!"
            }
        }
    }
}
