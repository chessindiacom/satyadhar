package com.example.data

object StarterData {

    const val SAMPLE_BARCODE_RED = "8901058851434"
    const val SAMPLE_BARCODE_GREEN = "8901491101837"

    val starterProducts: Map<String, FoodProductRecord> = mapOf(
        SAMPLE_BARCODE_RED to FoodProductRecord(
            barcode = SAMPLE_BARCODE_RED,
            productName = "Instant Masala 2-Min Noodles",
            brand = "Popular Packaged Noodle Brand",
            ingredientsText = "Refined Wheat Flour (Maida 68%), Refined Palm Oil, Salt, Wheat Gluten, Maltodextrin, Sugar, Hydrolysed Groundnut Protein, Flavour Enhancer (INS 635, INS 621 MSG), Artificial Flavouring Substances, Thickener (INS 508), Acidity Regulator (INS 330).",
            sugarPer100g = 4.2f,
            source = "Satyadhar India Starter DB"
        ),
        SAMPLE_BARCODE_GREEN to FoodProductRecord(
            barcode = SAMPLE_BARCODE_GREEN,
            productName = "Himalayan Pink Salt Roasted Makhana & Chana",
            brand = "Swasth Bharat Wholefoods",
            ingredientsText = "Popped Lotus Seeds (Makhana 65%), Roasted Bengal Gram (Bhuna Chana 25%), Cold-Pressed Groundnut Oil (6%), Himalayan Pink Salt, Roasted Cumin Powder, Black Pepper, Turmeric.",
            sugarPer100g = 1.4f,
            source = "Satyadhar India Starter DB"
        ),
        "8901063010123" to FoodProductRecord(
            barcode = "8901063010123",
            productName = "Chocolate Cream Sandwich Biscuits",
            brand = "Everyday Bakery",
            ingredientsText = "Refined Wheat Flour (Maida), Sugar (31%), Refined Palmolein Oil, Invert Sugar Syrup, Cocoa Solids, Raising Agents, Emulsifier (INS 322), Artificial Vanilla Flavour, Caramel Colour (INS 150d).",
            sugarPer100g = 31.0f,
            source = "Satyadhar India Starter DB"
        ),
        "8901571010011" to FoodProductRecord(
            barcode = "8901571010011",
            productName = "Kids Chocolate Malt Health Drink",
            brand = "Classic Malt Mix",
            ingredientsText = "Sugar (37%), Cereal Extract (Malted Barley), Liquid Glucose, Maltodextrin, Cocoa Powder, Milk Solids, Artificial Flavour, Vitamins & Minerals.",
            sugarPer100g = 37.5f,
            source = "Satyadhar India Starter DB"
        ),
        "8901725133221" to FoodProductRecord(
            barcode = "8901725133221",
            productName = "Whole Wheat Atta Multigrain Khakhra",
            brand = "Desi Ghar Kitchen",
            ingredientsText = "Whole Wheat Flour (Atta 78%), Bajra Flour, Methi Leaves, Cold-Pressed Sesame Oil, Rock Salt, Jeera, Turmeric.",
            sugarPer100g = 1.1f,
            source = "Satyadhar India Starter DB"
        )
    )

    val foodSwaps: List<FoodSwap> = listOf(
        FoodSwap(
            id = "swap_chips",
            avoidTitle = "Deep-Fried Palm Oil Chips",
            avoidReason = "High in refined palmolein oil, excess sodium & inflammatory trans fats.",
            swapTitle = "Roasted Makhana & Peanuts",
            swapBenefit = "Rich in plant protein, magnesium, gut-friendly fiber & zero refined oil.",
            costTag = "₹20 / serving"
        ),
        FoodSwap(
            id = "swap_biscuits",
            avoidTitle = "Maida Cream Biscuits",
            avoidReason = "60%+ refined wheat flour (maida), 30g sugar & palm oil shortening.",
            swapTitle = "Bhuna Chana + Natural Gur",
            swapBenefit = "Slow-release energy, iron, folate & 19g protein per 100g.",
            costTag = "₹12 / serving"
        ),
        FoodSwap(
            id = "swap_malt",
            avoidTitle = "Sugary Kids Malt Drink Powders",
            avoidReason = "Up to 37% added sugar, liquid glucose & maltodextrin causing sugar spikes.",
            swapTitle = "Spiced Sattu or Elaichi Haldi Milk",
            swapBenefit = "Natural roasted gram protein, cooling electrolytes & real micronutrients.",
            costTag = "₹10 / glass"
        ),
        FoodSwap(
            id = "swap_soda",
            avoidTitle = "Packaged Fruit Drinks & Colas",
            avoidReason = "7–9 teaspoons of dissolved sugar per bottle with synthetic colours.",
            swapTitle = "Fresh Nimbu Shikanji or Jeera Chaas",
            swapBenefit = "Probiotic gut support, natural Vitamin C & zero hidden syrups.",
            costTag = "₹8 / glass"
        )
    )

    val awarenessVideos: List<AwarenessVideo> = listOf(
        AwarenessVideo(
            id = "vid_1",
            title = "How to Read Indian Food Labels in 60 Seconds (Palm Oil & Hidden Sugar)",
            creator = "Food Label Literacy India",
            youtubeId = "d8tPkbFX8xU",
            category = "Label Reading",
            duration = "8:42",
            summary = "Spot disguised names for sugar (maltodextrin, invert syrup) and refined palm oil on back-of-pack labels."
        ),
        AwarenessVideo(
            id = "vid_2",
            title = "Why Palm Oil & Maida Dominate Packaged Indian Snacks",
            creator = "Swasth Aahar Awareness",
            youtubeId = "zJ7f8L0q5wE",
            category = "Packaged Snacks",
            duration = "11:15",
            summary = "A clear public-interest breakdown of ultra-processed biscuits, namkeens, and affordable whole-food replacements."
        ),
        AwarenessVideo(
            id = "vid_3",
            title = "Independent Lab Testing Explained: Protein, Spices & Heavy Metals",
            creator = "Consumer Lab India",
            youtubeId = "M7lc1UVf-VE",
            category = "Lab Testing",
            duration = "10:04",
            summary = "Understand what NABL-accredited lab tests check: protein accuracy, aflatoxins, pesticide residues, and heavy metals."
        ),
        AwarenessVideo(
            id = "vid_4",
            title = "Kids' Health Drinks Exposed: Reading Sugar per 100g vs Per Serve",
            creator = "Label Padhega India Style",
            youtubeId = "aqz-KE-bpKQ",
            category = "Kids Nutrition",
            duration = "7:28",
            summary = "How serving-size tricks hide high sugar percentages in children's chocolate malt drinks and cereals."
        )
    )

    val labSafetyReports: List<LabSafetyReport> = listOf(
        LabSafetyReport(
            id = "lab_1",
            productName = "Ultra-Processed Cream Biscuits (Category Audit)",
            brand = "Multiple Mass Brands",
            category = "Biscuits & Bakery",
            verdict = VerdictLevel.RED,
            summary = "Independent nutrient profiling shows 28–35g added sugar per 100g combined with refined wheat flour (maida) and refined palmolein oil.",
            keyFinding = "High glycemic load • 0.5g fiber • Palm oil primary fat",
            sourceName = "ICMR-NIN Dietary Guidelines for Indians (2024)",
            sourceUrl = "https://www.nin.res.in/dietaryguidelines/index.html",
            testedDate = "2025-01"
        ),
        LabSafetyReport(
            id = "lab_2",
            productName = "Children's Chocolate Malt Beverages",
            brand = "Packaged Malt Category",
            category = "Kids Drinks",
            verdict = VerdictLevel.RED,
            summary = "FSSAI advisory directed e-commerce platforms to stop tagging sugary malt powders as 'Health Drinks'. Several packs exceed 32% total sugar.",
            keyFinding = "32–38% total sugar + Maltodextrin + Liquid Glucose",
            sourceName = "FSSAI Official Advisory",
            sourceUrl = "https://www.fssai.gov.in/",
            testedDate = "2024-11"
        ),
        LabSafetyReport(
            id = "lab_3",
            productName = "Packaged Masala Oats & Flavoured Noodles",
            brand = "Instant Meal Category",
            category = "Instant Foods",
            verdict = VerdictLevel.YELLOW,
            summary = "Convenient, but seasoning sachets frequently contain 900–1300mg sodium per serving (over 50% of daily WHO limit) plus maltodextrin.",
            keyFinding = "High sodium sachets • Limit to occasional use & add veggies",
            sourceName = "WHO Sodium Reduction Fact Sheet",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/sodium-reduction",
            testedDate = "2025-02"
        ),
        LabSafetyReport(
            id = "lab_4",
            productName = "Unflavoured Roasted Chana, Sattu & Plain Oats",
            brand = "Whole Indian Staples",
            category = "Whole Foods",
            verdict = VerdictLevel.GREEN,
            summary = "Single-ingredient whole grains and pulses consistently pass heavy-metal and purity checks when sourced cleanly, offering 14–21g protein per 100g.",
            keyFinding = "Zero additives • Low GI • High fiber & natural minerals",
            sourceName = "ICMR-NIN Indian Food Composition Tables",
            sourceUrl = "https://www.nin.res.in/",
            testedDate = "2025-01"
        ),
        LabSafetyReport(
            id = "lab_5",
            productName = "Commercial Honey & NMR Purity Screening",
            brand = "Retail Honey Audit",
            category = "Pantry Staples",
            verdict = VerdictLevel.YELLOW,
            summary = "Consumer lab studies highlighted rice/corn sugar-syrup adulteration in some commercial jars. Always prefer NMR-tested or traceable raw honey.",
            keyFinding = "Check for NMR / FSSAI purity batch certificate",
            sourceName = "Centre for Science and Environment (CSE)",
            sourceUrl = "https://www.cseindia.org/",
            testedDate = "2024-12"
        )
    )

    val yogaPoses: List<YogaPose> = listOf(
        // Track 1: Height & Posture Boost
        YogaPose(
            id = "pose_tadasana",
            sanskritName = "ताड़ासन • Tadasana",
            englishName = "Palm Tree Spine Stretch",
            track = YogaTrack.HEIGHT_POSTURE,
            durationSec = 45,
            instructions = "Stand tall with feet together, interlock fingers, stretch arms skyward and rise smoothly onto your toes while elongating your spine.",
            breathingCue = "Inhale deeply as you rise onto toes • Hold steady • Exhale lowering heels.",
            benefits = "Decompresses spinal discs, corrects slouching, and strengthens ankles & posture.",
            youtubeId = "2HTvZp5rPrg",
            animationType = PoseAnimationType.TADASANA
        ),
        YogaPose(
            id = "pose_bhujangasana_h",
            sanskritName = "भुजंगासन • Bhujangasana",
            englishName = "Cobra Spine Extension",
            track = YogaTrack.HEIGHT_POSTURE,
            durationSec = 45,
            instructions = "Lie face down with palms beneath shoulders. Gently lift your chest using back strength while keeping elbows softly tucked and shoulders away from ears.",
            breathingCue = "Inhale to lift chest smoothly • Exhale to release gently.",
            benefits = "Opens rounded shoulders, stretches chest & spine, and counteracts phone/desk posture.",
            youtubeId = "fOdrW7nf9gw",
            animationType = PoseAnimationType.BHUJANGASANA
        ),
        YogaPose(
            id = "pose_paschimottanasana",
            sanskritName = "पश्चिमोत्तानासन • Paschimottanasana",
            englishName = "Seated Forward Spine Fold",
            track = YogaTrack.HEIGHT_POSTURE,
            durationSec = 50,
            instructions = "Sit with legs extended straight. Inhale arms up tall, then hinge smoothly from the hips reaching toward your shins or toes with a long spine.",
            breathingCue = "Inhale lengthen spine • Exhale fold deeper without straining.",
            benefits = "Lengthens hamstrings and entire posterior spine chain while calming the nervous system.",
            youtubeId = "T8sgVyF4Ux4",
            animationType = PoseAnimationType.PASCHIMOTTANASANA
        ),

        // Track 2: Weight Loss & Fat Burn
        YogaPose(
            id = "pose_surya",
            sanskritName = "सूर्य नमस्कार • Surya Namaskar",
            englishName = "Dynamic Sun Salutation Flow",
            track = YogaTrack.WEIGHT_LOSS,
            durationSec = 60,
            instructions = "Flow rhythmically from Pranamasana to Raised Arms, Forward Fold, Plank, Cobra, and Downward Dog to engage every major muscle group.",
            breathingCue = "Sync every upward stretch with an Inhale and every fold with an Exhale.",
            benefits = "Boosts metabolic rate, burns calories evenly, and builds full-body cardiovascular endurance.",
            youtubeId = "AbPufvvYiSw",
            animationType = PoseAnimationType.SURYA_NAMASKAR
        ),
        YogaPose(
            id = "pose_naukasana",
            sanskritName = "नौकासन • Naukasana",
            englishName = "Core Boat Balance",
            track = YogaTrack.WEIGHT_LOSS,
            durationSec = 40,
            instructions = "Sit tall, lean slightly back on sit-bones, lift legs to a 45° V-shape and reach arms parallel to the floor while engaging your core.",
            breathingCue = "Steady rhythmic nasal breathing • Keep chest lifted and jaw relaxed.",
            benefits = "Targets deep abdominal core muscles, trims waist fat, and boosts digestive fire.",
            youtubeId = "8KSy_LEjlbY",
            animationType = PoseAnimationType.NAUKASANA
        ),
        YogaPose(
            id = "pose_kapalbhati",
            sanskritName = "कपालभाति • Kapalbhati Breathwork",
            englishName = "Energizing Core Pranayama",
            track = YogaTrack.WEIGHT_LOSS,
            durationSec = 60,
            instructions = "Sit comfortably cross-legged with an upright spine. Perform brisk, gentle abdominal exhalations through the nose letting inhalations happen passively.",
            breathingCue = "Short rhythmic active exhales • Relaxed passive inhales (skip if pregnant/high BP).",
            benefits = "Activates abdominal wall, oxygenates blood, and reduces stress-induced cravings.",
            youtubeId = "1iV2S28f8bI",
            animationType = PoseAnimationType.KAPALBHATI
        ),

        // Track 3: Healthy Weight Gain & Digestion
        YogaPose(
            id = "pose_vajrasana",
            sanskritName = "वज्रासन • Vajrasana",
            englishName = "Post-Meal Thunderbolt Digestion Pose",
            track = YogaTrack.WEIGHT_GAIN,
            durationSec = 60,
            instructions = "Kneel softly and sit back on your heels with palms resting on thighs and spine naturally erect. Ideal for 5–10 minutes right after meals.",
            breathingCue = "Slow, deep belly breaths: inhale 4 counts • exhale 6 counts.",
            benefits = "Redirects blood flow to the digestive tract for superior nutrient absorption and appetite.",
            youtubeId = "q8s79P92r9Y",
            animationType = PoseAnimationType.VAJRASANA
        ),
        YogaPose(
            id = "pose_bhujangasana_g",
            sanskritName = "भुजंगासन • Bhujangasana",
            englishName = "Appetite & Vitality Cobra Pose",
            track = YogaTrack.WEIGHT_GAIN,
            durationSec = 45,
            instructions = "Lie flat on your belly, press palms softly, and glide your chest upward to stimulate digestive organs and build upper-body tone.",
            breathingCue = "Deep slow inhalation on lift • Gentle controlled release.",
            benefits = "Improves gut motility, tones back & arms, and supports healthy lean mass gain.",
            youtubeId = "fOdrW7nf9gw",
            animationType = PoseAnimationType.BHUJANGASANA
        ),
        YogaPose(
            id = "pose_mobility",
            sanskritName = "संचालन • Prana Mobility Flow",
            englishName = "Full-Body Joint & Strength Mobility",
            track = YogaTrack.WEIGHT_GAIN,
            durationSec = 50,
            instructions = "Perform slow shoulder circles, thoracic openers, and controlled standing squats with raised arms to stimulate lean tissue growth.",
            breathingCue = "Inhale open chest wide • Exhale lower smoothly with control.",
            benefits = "Builds functional strength and prepares muscles to absorb post-workout Indian nutrition.",
            youtubeId = "v7AYKMP6rOE",
            animationType = PoseAnimationType.MOBILITY_FLOW
        )
    )

    val trackNutritionTips: Map<YogaTrack, List<String>> = mapOf(
        YogaTrack.HEIGHT_POSTURE to listOf(
            "Ragi Malt or Curd + Sesame (Til): Rich bioavailable calcium for bone density.",
            "Moong Dal Chilla / Sprouts: Clean vegetarian protein for growing posture.",
            "15 mins morning sunlight (before 9 AM) for natural Vitamin D3 synthesis."
        ),
        YogaTrack.WEIGHT_LOSS to listOf(
            "Start lunch & dinner with 1 bowl of kachumber salad + roasted dal before rice/roti.",
            "Replace evening maida biscuits with ₹10 roasted bhuna chana or spiced makhana.",
            "Finish dinner 2 hours before sleep and sip warm jeera-ajwain water."
        ),
        YogaTrack.WEIGHT_GAIN to listOf(
            "Sattu + Banana + Milk/Water shake after yoga (~420 kcal clean Indian protein).",
            "Handful of soaked peanuts + roasted chana + 1 piece of natural gur daily.",
            "Add 1 tsp homemade desi ghee to hot dal-chawal & practice Vajrasana after meals."
        )
    )
}
