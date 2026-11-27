package com.example.data

/**
 * Offline Indian Public Health Knowledge Base:
 * - FSSAI DART Kitchen Adulteration Home-Test Lab (8 staples)
 * - 62 Everyday Indian Home Thali Foods (Calories & Protein)
 * - 12-Step Surya Namaskar Guided Flow
 */
object IndianWellnessData {

    val kitchenTests: List<KitchenAdulterationTest> = listOf(
        KitchenAdulterationTest(
            id = "dart_milk",
            itemName = "Milk (दूध)",
            commonAdulterant = "Water Dilution & Synthetic Detergent",
            toolsNeeded = "Polished slanting plate + transparent glass bottle",
            steps = listOf(
                "Water test: Put 1 drop of raw milk on a clean polished slanted surface or stainless steel plate.",
                "Watch whether the drop stops/flows slowly leaving a white trail, or runs straight down instantly.",
                "Detergent test: Shake 5–10 ml milk with equal water vigorously in a bottle for 15 seconds."
            ),
            pureOutcome = "Pure milk flows slowly leaving a clear white trail, and produces only thin temporary froth when shaken.",
            adulteratedOutcome = "Watered milk slides straight down with no trail; detergent milk forms dense, soapy, long-lasting lather.",
            sourceRef = "FSSAI DART Manual — Milk Testing"
        ),
        KitchenAdulterationTest(
            id = "dart_paneer",
            itemName = "Paneer & Khoya (पनीर / खोया)",
            commonAdulterant = "Starch / Maida & Synthetic Palm-Oil Analogue",
            toolsNeeded = "Small bowl, hot water, 2–3 drops Tincture of Iodine (medical store ₹20)",
            steps = listOf(
                "Boil a small piece of paneer/khoya in a little water and let it cool down to room temperature.",
                "Add 2–3 drops of iodine tincture directly onto the cooled paneer and water."
            ),
            pureOutcome = "Color remains brownish-yellow (iodine's natural color) and paneer feels soft & slightly crumbly.",
            adulteratedOutcome = "Turns dark blue or purple-black immediately, confirming hidden starch/maida adulteration.",
            sourceRef = "FSSAI DART Manual — Dairy Starch Test"
        ),
        KitchenAdulterationTest(
            id = "dart_honey",
            itemName = "Honey (शहद)",
            commonAdulterant = "Sugar Syrup / Water Dilution",
            toolsNeeded = "Transparent glass of plain room-temperature water",
            steps = listOf(
                "Fill a clear glass with plain water at room temperature.",
                "Drop 1 teaspoon of honey gently into the water without stirring."
            ),
            pureOutcome = "Pure honey sinks smoothly as a thick ribbon and settles at the bottom without dissolving immediately.",
            adulteratedOutcome = "Sugar-syrup honey disperses quickly into clouds as it falls through the water.",
            sourceRef = "FSSAI DART Manual — Honey Purity Check"
        ),
        KitchenAdulterationTest(
            id = "dart_turmeric",
            itemName = "Turmeric / Haldi (हल्दी)",
            commonAdulterant = "Artificial Yellow Dye / Metanil Yellow / Chalk",
            toolsNeeded = "Transparent glass of warm water",
            steps = listOf(
                "Sprinkle 1 teaspoon of turmeric powder gently onto the surface of warm water in a glass.",
                "Do not stir — observe for 2 minutes."
            ),
            pureOutcome = "Pure haldi settles gently to the bottom leaving clear light-yellow water above.",
            adulteratedOutcome = "Artificial dye leaves bright neon-yellow cloudy streaks immediately as powder drops down.",
            sourceRef = "FSSAI DART Manual — Spice Dye Screening"
        ),
        KitchenAdulterationTest(
            id = "dart_chili",
            itemName = "Red Chili Powder (लाल मिर्च)",
            commonAdulterant = "Brick Powder, Sawdust & Artificial Red Dye",
            toolsNeeded = "Clear glass of water",
            steps = listOf(
                "Sprinkle 1 teaspoon of red chili powder onto the surface of a glass of water.",
                "Wait 60 seconds and inspect both the water streaks and sediment at the bottom."
            ),
            pureOutcome = "Pure chili sinks naturally without leaving bright crimson dye streaks; sediment feels soft, not gritty.",
            adulteratedOutcome = "Artificial dye creates instant neon-red trails; brick powder sinks fast and feels sandy/gritty between fingers.",
            sourceRef = "FSSAI DART Manual — Red Chili Check"
        ),
        KitchenAdulterationTest(
            id = "dart_ghee",
            itemName = "Desi Ghee (देसी घी)",
            commonAdulterant = "Vanaspati / Refined Vegetable Oil / Starch",
            toolsNeeded = "Warm palm test + small spoon & iodine",
            steps = listOf(
                "Palm test: Place 1/2 teaspoon of ghee on the center of your palm and wait 15–20 seconds.",
                "Starch test: Add 2 drops of iodine tincture to melted cooled ghee."
            ),
            pureOutcome = "Pure desi ghee melts naturally at body temperature on your palm and stays golden-brown with iodine.",
            adulteratedOutcome = "Remains waxy/greasy on palm (vanaspati) or turns blue-black with iodine (mashed potato/starch).",
            sourceRef = "FSSAI DART Manual — Ghee Screening"
        ),
        KitchenAdulterationTest(
            id = "dart_tea",
            itemName = "Tea Leaves (चाय पत्ती)",
            commonAdulterant = "Coal-Tar Artificial Color & Exhausted Re-dyed Leaves",
            toolsNeeded = "Damp white filter/blotting paper or tissue paper",
            steps = listOf(
                "Sprinkle a pinch of dry tea leaves onto a moistened white tissue or blotting paper.",
                "Wait 1 minute, then shake off the leaves and inspect the paper in bright light."
            ),
            pureOutcome = "Paper shows little to no instant staining (pure tea releases color only in hot water).",
            adulteratedOutcome = "Instant pink, orange, or dark red-brown blotches appear on cold damp paper, proving added artificial dye.",
            sourceRef = "FSSAI DART Manual — Tea Colour Test"
        ),
        KitchenAdulterationTest(
            id = "dart_sugar",
            itemName = "Sugar (चीनी)",
            commonAdulterant = "Chalk Powder / Washing Soda",
            toolsNeeded = "Transparent glass of water",
            steps = listOf(
                "Dissolve 1 tablespoon of sugar in a clear glass of water and stir completely.",
                "Let the glass stand undisturbed for 2 minutes."
            ),
            pureOutcome = "Pure sugar dissolves completely leaving crystal-clear water with zero white sediment.",
            adulteratedOutcome = "Insoluble white chalk powder settles visibly at the bottom of the glass.",
            sourceRef = "FSSAI DART Manual — Sugar Chalk Test"
        )
    )

    // 62 Everyday Indian Home Foods (Offline Thali Nutrition DB)
    val desiFoods: List<DesiFoodItem> = listOf(
        DesiFoodItem("f01", "Whole Wheat Roti / Phulka", "1 medium", 105, 3.5f, "Roti & Rice"),
        DesiFoodItem("f02", "Ghee Roti", "1 medium", 145, 3.5f, "Roti & Rice"),
        DesiFoodItem("f03", "Jowar / Bajra Bhakri", "1 medium", 120, 3.8f, "Roti & Rice"),
        DesiFoodItem("f04", "Aloo Paratha (Home)", "1 piece", 240, 5.5f, "Breakfast"),
        DesiFoodItem("f05", "Paneer Paratha", "1 piece", 290, 11.5f, "Breakfast"),
        DesiFoodItem("f06", "Steamed White Rice", "1 katori", 170, 3.2f, "Roti & Rice"),
        DesiFoodItem("f07", "Brown Rice", "1 katori", 160, 4.0f, "Roti & Rice"),
        DesiFoodItem("f08", "Jeera Rice", "1 katori", 200, 3.5f, "Roti & Rice"),
        DesiFoodItem("f09", "Toor Dal Tadka", "1 katori", 150, 7.8f, "Dal & Curry"),
        DesiFoodItem("f10", "Moong Dal (Yellow)", "1 katori", 135, 8.5f, "Dal & Curry"),
        DesiFoodItem("f11", "Masoor Dal", "1 katori", 140, 8.2f, "Dal & Curry"),
        DesiFoodItem("f12", "Dal Makhani (Home)", "1 katori", 230, 9.5f, "Dal & Curry"),
        DesiFoodItem("f13", "Rajma Curry", "1 katori", 195, 10.0f, "Dal & Curry"),
        DesiFoodItem("f14", "Chole / Kabuli Chana", "1 katori", 210, 10.5f, "Dal & Curry"),
        DesiFoodItem("f15", "Kala Chana Sabzi", "1 katori", 185, 11.0f, "Dal & Curry"),
        DesiFoodItem("f16", "Sambhar", "1 katori", 120, 5.5f, "Dal & Curry"),
        DesiFoodItem("f17", "Kadhi Pakora", "1 katori", 190, 6.2f, "Dal & Curry"),
        DesiFoodItem("f18", "Kanda Poha (with Peanuts)", "1 bowl", 250, 6.5f, "Breakfast"),
        DesiFoodItem("f19", "Steamed Idli", "2 pieces", 140, 4.5f, "Breakfast"),
        DesiFoodItem("f20", "Plain Dosa", "1 dosa", 165, 4.2f, "Breakfast"),
        DesiFoodItem("f21", "Masala Dosa", "1 dosa", 295, 6.8f, "Breakfast"),
        DesiFoodItem("f22", "Rava / Suji Upma", "1 bowl", 215, 5.5f, "Breakfast"),
        DesiFoodItem("f23", "Moong Dal Chilla", "2 pieces", 220, 13.0f, "Breakfast"),
        DesiFoodItem("f24", "Besan Chilla", "2 pieces", 235, 12.0f, "Breakfast"),
        DesiFoodItem("f25", "Dalia (Broken Wheat) Khichdi", "1 bowl", 210, 7.5f, "Roti & Rice"),
        DesiFoodItem("f26", "Moong Dal Khichdi", "1 bowl", 240, 9.8f, "Roti & Rice"),
        DesiFoodItem("f27", "Sabudana Khichdi", "1 bowl", 310, 4.5f, "Breakfast"),
        DesiFoodItem("f28", "Vegetable Oats", "1 bowl", 195, 7.5f, "Breakfast"),
        DesiFoodItem("f29", "Ragi Malt / Ambali", "1 glass", 150, 4.2f, "Breakfast"),
        DesiFoodItem("f30", "Paneer Bhurji", "1 katori", 265, 16.5f, "High Protein"),
        DesiFoodItem("f31", "Palak Paneer", "1 katori", 240, 13.5f, "High Protein"),
        DesiFoodItem("f32", "Matar Paneer", "1 katori", 255, 13.0f, "High Protein"),
        DesiFoodItem("f33", "Raw Fresh Paneer Cubes", "100g", 265, 18.0f, "High Protein"),
        DesiFoodItem("f34", "Soya Chunks Sabzi", "1 bowl (50g dry)", 190, 26.0f, "High Protein"),
        DesiFoodItem("f35", "Boiled Eggs", "2 whole", 155, 12.6f, "High Protein"),
        DesiFoodItem("f36", "Masala Omelette", "2 eggs", 195, 13.0f, "High Protein"),
        DesiFoodItem("f37", "Home Chicken Curry", "1 katori", 250, 24.0f, "High Protein"),
        DesiFoodItem("f38", "Grilled / Tawa Fish", "100g", 180, 22.0f, "High Protein"),
        DesiFoodItem("f39", "Fresh Curd / Dahi", "1 katori", 98, 5.0f, "Dairy & Drinks"),
        DesiFoodItem("f40", "Spiced Chaas / Buttermilk", "1 glass", 55, 2.5f, "Dairy & Drinks"),
        DesiFoodItem("f41", "Toned Milk (Warm)", "1 glass (250ml)", 150, 7.8f, "Dairy & Drinks"),
        DesiFoodItem("f42", "Haldi Elaichi Milk", "1 glass", 165, 8.0f, "Dairy & Drinks"),
        DesiFoodItem("f43", "Banana + Milk Shake (No Sugar)", "1 tall glass", 270, 9.5f, "Dairy & Drinks"),
        DesiFoodItem("f44", "Spiced Chana Sattu Drink", "1 glass (40g)", 160, 8.5f, "Snacks"),
        DesiFoodItem("f45", "Sattu + Banana Weight-Gain Shake", "1 glass", 380, 16.0f, "High Protein"),
        DesiFoodItem("f46", "Roasted Makhana (Fox Nuts)", "1 bowl (30g)", 110, 3.0f, "Snacks"),
        DesiFoodItem("f47", "Bhuna Chana (Roasted Gram)", "1 handful (40g)", 145, 8.0f, "Snacks"),
        DesiFoodItem("f48", "Roasted Peanuts (Moongfali)", "1 handful (30g)", 170, 7.8f, "Snacks"),
        DesiFoodItem("f49", "Sprouted Moong Salad", "1 bowl", 130, 9.5f, "Snacks"),
        DesiFoodItem("f50", "Peanut Gur Chikki", "1 bar (30g)", 150, 4.5f, "Snacks"),
        DesiFoodItem("f51", "Soaked Almonds (Badam)", "10 pieces", 70, 2.6f, "Snacks"),
        DesiFoodItem("f52", "Bhindi Sabzi (Okra)", "1 katori", 115, 2.5f, "Sabzi"),
        DesiFoodItem("f53", "Aloo Gobhi Sabzi", "1 katori", 145, 3.2f, "Sabzi"),
        DesiFoodItem("f54", "Lauki / Bottle Gourd Sabzi", "1 katori", 85, 1.8f, "Sabzi"),
        DesiFoodItem("f55", "Mix Veg Sabzi", "1 katori", 135, 3.8f, "Sabzi"),
        DesiFoodItem("f56", "Baingan Bharta", "1 katori", 125, 2.4f, "Sabzi"),
        DesiFoodItem("f57", "Kachumber Fresh Salad", "1 bowl", 45, 1.5f, "Sabzi"),
        DesiFoodItem("f58", "Ripe Banana", "1 medium", 105, 1.3f, "Fruits"),
        DesiFoodItem("f59", "Apple / Guava (Amrood)", "1 medium", 85, 1.2f, "Fruits"),
        DesiFoodItem("f60", "Papaya Bowl", "1 bowl", 65, 0.8f, "Fruits"),
        DesiFoodItem("f61", "Fresh Coconut Water", "1 glass", 48, 0.5f, "Dairy & Drinks"),
        DesiFoodItem("f62", "Nimbu Shikanji (Low Sugar)", "1 glass", 45, 0.2f, "Dairy & Drinks")
    )

    // Complete 12-Step Surya Namaskar Guided Flow
    val suryaNamaskar12Steps: List<YogaPose> = listOf(
        YogaPose("sn_01", "1. प्रणामासन • Pranamasana", "Prayer Pose", YogaTrack.SURYA_12_STEP, 15,
            "Stand tall at the front of your mat with feet together and palms joined at heart center.",
            "Exhale calmly • Center your breath and posture.", "Calms nervous system & grounds balance.", "AbPufvvYiSw", PoseAnimationType.TADASANA),
        YogaPose("sn_02", "2. हस्त उत्तानासन • Hasta Uttanasana", "Raised Arms Stretch", YogaTrack.SURYA_12_STEP, 15,
            "Inhale and sweep both arms overhead, gently arching upper back while keeping biceps near ears.",
            "Deep slow Inhale lifting chest skyward.", "Stretches abdomen, shoulders & expands lung capacity.", "AbPufvvYiSw", PoseAnimationType.TADASANA),
        YogaPose("sn_03", "3. पादहस्तासन • Padahastasana", "Standing Forward Fold", YogaTrack.SURYA_12_STEP, 15,
            "Exhale and hinge from the hips to bring fingertips beside feet; soften knees if hamstrings are tight.",
            "Full Exhale folding forward smoothly.", "Improves spinal flexibility & boosts blood flow to head.", "AbPufvvYiSw", PoseAnimationType.PASCHIMOTTANASANA),
        YogaPose("sn_04", "4. अश्व संचालनासन • Ashwa Sanchalanasana", "Equestrian Lunge (Right)", YogaTrack.SURYA_12_STEP, 15,
            "Inhale and step your right leg far back, drop right knee softly, and lift your chest forward.",
            "Inhale • Open hip flexors & gaze forward.", "Strengthens legs, hips & tones abdominal organs.", "AbPufvvYiSw", PoseAnimationType.MOBILITY_FLOW),
        YogaPose("sn_05", "5. दण्डासन • Dandasana", "Plank Alignment", YogaTrack.SURYA_12_STEP, 15,
            "Step left leg back to join right, forming a strong straight line from head to heels.",
            "Hold steady breath • Engage core firmly.", "Builds core, shoulder, wrist & arm strength.", "AbPufvvYiSw", PoseAnimationType.NAUKASANA),
        YogaPose("sn_06", "6. अष्टांग नमस्कार • Ashtanga Namaskara", "Eight-Limbed Salute", YogaTrack.SURYA_12_STEP, 15,
            "Exhale and lower knees, chest, and chin gently to the mat while keeping hips slightly lifted.",
            "Slow Exhale lowering with control.", "Strengthens chest, triceps & relieves spinal tension.", "AbPufvvYiSw", PoseAnimationType.BHUJANGASANA),
        YogaPose("sn_07", "7. भुजंगासन • Bhujangasana", "Cobra Rise", YogaTrack.SURYA_12_STEP, 15,
            "Inhale and glide chest forward and up into Cobra, rolling shoulders down away from ears.",
            "Deep Inhale opening chest wide.", "Decompresses spine & invigorates digestion.", "fOdrW7nf9gw", PoseAnimationType.BHUJANGASANA),
        YogaPose("sn_08", "8. अधो मुख श्वानासन • Parvatasana", "Downward Dog / Mountain", YogaTrack.SURYA_12_STEP, 15,
            "Exhale, tuck toes, and press hips high into an inverted V-shape pressing heels toward the floor.",
            "Long Exhale lengthening spine & calves.", "Stretches calves, hamstrings & strengthens upper back.", "AbPufvvYiSw", PoseAnimationType.SURYA_NAMASKAR),
        YogaPose("sn_09", "9. अश्व संचालनासन • Ashwa Sanchalanasana", "Equestrian Lunge (Left)", YogaTrack.SURYA_12_STEP, 15,
            "Inhale and step your right foot forward between palms, dropping left knee gently.",
            "Inhale deeply lifting gaze forward.", "Balances hip mobility & leg endurance.", "AbPufvvYiSw", PoseAnimationType.MOBILITY_FLOW),
        YogaPose("sn_10", "10. पादहस्तासन • Padahastasana", "Standing Forward Fold", YogaTrack.SURYA_12_STEP, 15,
            "Exhale and bring left foot forward beside right, folding smoothly over extended legs.",
            "Complete Exhale releasing lower back.", "Stretches posterior chain & aids digestion.", "AbPufvvYiSw", PoseAnimationType.PASCHIMOTTANASANA),
        YogaPose("sn_11", "11. हस्त उत्तानासन • Hasta Uttanasana", "Raised Arms Rise", YogaTrack.SURYA_12_STEP, 15,
            "Inhale, rise tall with strong legs, sweep arms overhead and open your heart skyward.",
            "Energizing Inhale stretching fingertips high.", "Elongates spine & boosts prana vitality.", "AbPufvvYiSw", PoseAnimationType.TADASANA),
        YogaPose("sn_12", "12. प्रणामासन • Pranamasana", "Closing Gratitude Pose", YogaTrack.SURYA_12_STEP, 15,
            "Exhale and return palms gently to heart center, feeling warmth and steady rhythm in your breath.",
            "Calm Exhale • 1 complete Surya Namaskar round done!", "Restores calm focus & cardiovascular harmony.", "AbPufvvYiSw", PoseAnimationType.TADASANA)
    )
}
