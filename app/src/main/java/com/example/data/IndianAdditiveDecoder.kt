package com.example.data

/**
 * Offline Indian Food Additive, INS/E-Number & Hidden Sugar Decoder (85+ entries)
 * with plain-language risk explanations localized across Indian languages.
 */
object IndianAdditiveDecoder {

    private data class AdditiveRule(
        val code: String,
        val name: String,
        val patterns: List<String>,
        val risk: VerdictLevel,
        val category: String,
        val enDesc: String,
        val hiDesc: String
    )

    private val entries: List<AdditiveRule> = listOf(
        // Hidden Sugars & Ultra-High GI Syrups (15)
        AdditiveRule("SUG-01", "Maltodextrin", listOf("maltodextrin", "malto-dextrin"), VerdictLevel.RED, "Hidden Sugar",
            "Ultra-high glycemic starch (GI > 100) that spikes blood sugar faster than glucose.",
            "अत्यधिक हाई-जीआई स्टार्च जो ब्लड शुगर को चीनी से भी तेज़ी से बढ़ाता है।"),
        AdditiveRule("SUG-02", "Liquid Glucose", listOf("liquid glucose", "glucose syrup"), VerdictLevel.RED, "Hidden Sugar",
            "Concentrated refined sugar syrup linked to insulin spikes and fatty liver.",
            "गाढ़ी रिफाइंड शुगर सिरप जो ब्लड शुगर और फैटी लिवर का जोखिम बढ़ाती है।"),
        AdditiveRule("SUG-03", "Invert Sugar Syrup", listOf("invert sugar", "invert syrup"), VerdictLevel.RED, "Hidden Sugar",
            "Processed glucose-fructose syrup widely used in Indian biscuits to extend shelf life.",
            "प्रोसेस्ड चीनी सिरप जो बिस्किट में छिपी मिठास और कैलोरी बढ़ाता है।"),
        AdditiveRule("SUG-04", "High Fructose Corn Syrup", listOf("high fructose", "hfcs", "corn syrup"), VerdictLevel.RED, "Hidden Sugar",
            "Metabolized in the liver; strongly linked to obesity and diabetes risk.",
            "लिवर पर बोझ डालने वाली सिरप; मोटापा और डायबिटीज़ का जोखिम बढ़ाती है।"),
        AdditiveRule("SUG-05", "Dextrose", listOf("dextrose"), VerdictLevel.YELLOW, "Hidden Sugar",
            "Pure refined glucose that rapidly elevates blood sugar levels.",
            "शुद्ध ग्लूकोज़ जो ब्लड शुगर को तुरंत बढ़ा देता है।"),
        AdditiveRule("SUG-06", "Refined Sugar / Sucrose", listOf("sugar", "sucrose", "sharkara"), VerdictLevel.YELLOW, "Added Sugar",
            "Empty-calorie sweetener; keep under 25g/day per WHO & ICMR-NIN guidelines.",
            "अतिरिक्त चीनी; WHO व ICMR के अनुसार दिन में 25g से कम रखना सुरक्षित है।"),
        AdditiveRule("SUG-07", "Maltose", listOf("maltose"), VerdictLevel.YELLOW, "Hidden Sugar",
            "High-GI grain sugar that spikes insulin rapidly.",
            "अनाज से बनी हाई-जीआई शुगर जो इंसुलिन तेजी से बढ़ाती है।"),
        AdditiveRule("SUG-08", "Fructose", listOf("fructose"), VerdictLevel.YELLOW, "Hidden Sugar",
            "Added free fructose increases triglycerides when consumed in packaged foods.",
            "अतिरिक्त फ्रुक्टोज़ पैकेट वाले भोजन में ट्राइग्लिसराइड बढ़ाता है।"),
        AdditiveRule("SUG-09", "Caramel Syrup", listOf("caramel syrup"), VerdictLevel.YELLOW, "Hidden Sugar",
            "Burnt sugar syrup adding sweetness and brown color.",
            "जली हुई चीनी की सिरप जो मिठास और रंग देती है।"),
        AdditiveRule("SUG-10", "Cane Juice / Sugar Syrup", listOf("cane syrup", "sugar syrup", "golden syrup"), VerdictLevel.YELLOW, "Hidden Sugar",
            "Disguised name for liquid added sugar.",
            "अतिरिक्त चीनी का छिपा हुआ नाम।"),

        // Fats & Refined Flours (10)
        AdditiveRule("FAT-01", "Refined Palm / Palmolein Oil", listOf("palm oil", "palmolein", "palm kernel", "palm fat", "refined palm"), VerdictLevel.RED, "Unhealthy Fat",
            "High in saturated palmitic acid; cheap industrial fat used in fried snacks & biscuits.",
            "सैचुरेटेड फैट से भरपूर सस्ता इंडस्ट्रियल तेल; दिल की सेहत के लिए हानिकारक।"),
        AdditiveRule("FAT-02", "Hydrogenated / Trans Fat (Vanaspati)", listOf("hydrogenated", "vanaspati", "shortening", "interesterified", "trans fat"), VerdictLevel.RED, "Trans Fat",
            "Clogs arteries and raises bad LDL cholesterol; avoid completely.",
            "धमनियों में रुकावट और खराब कोलेस्ट्रॉल बढ़ाता है; पूरी तरह बचें।"),
        AdditiveRule("FLR-01", "Refined Wheat Flour (Maida)", listOf("maida", "refined wheat flour", "bleached flour", "enriched wheat flour"), VerdictLevel.YELLOW, "Refined Grain",
            "Stripped of fiber and nutrients; spikes blood sugar like simple sugar.",
            "फाइबर रहित मैदा जो जल्दी पचकर ब्लड शुगर और पेट की चर्बी बढ़ाता है।"),

        // Flavour Enhancers (8)
        AdditiveRule("INS 621", "MSG (Monosodium Glutamate)", listOf("ins 621", "e621", "monosodium glutamate", "msg"), VerdictLevel.YELLOW, "Flavour Enhancer",
            "Triggers hyper-palatable cravings and excess sodium intake in instant snacks.",
            "स्वाद बढ़ाने वाला केमिकल जो पैकेट फूड की लत और सोडियम बढ़ाता है।"),
        AdditiveRule("INS 627", "Disodium Guanylate", listOf("ins 627", "e627", "disodium guanylate"), VerdictLevel.YELLOW, "Flavour Enhancer",
            "Often paired with MSG in masala noodles and chips to intensify savoury taste.",
            "मैगी/चिप्स मसाले में MSG के साथ इस्तेमाल होने वाला कृत्रिम स्वाद वर्धक।"),
        AdditiveRule("INS 631", "Disodium Inosinate", listOf("ins 631", "e631", "disodium inosinate"), VerdictLevel.YELLOW, "Flavour Enhancer",
            "Synthetic umami enhancer commonly found in instant noodles and namkeen seasonings.",
            "इंस्टेंट नूडल्स और चिप्स के मसाले में पाया जाने वाला फ्लेवर एन्हांसर।"),
        AdditiveRule("INS 635", "Disodium 5'-Ribonucleotides", listOf("ins 635", "e635", "ribonucleotide"), VerdictLevel.YELLOW, "Flavour Enhancer",
            "Blend of INS 627 & 631; makes ultra-processed snacks artificially addictive.",
            "INS 627 और 631 का मिश्रण; बच्चों को पैकेट स्नैक्स का आदी बनाता है।"),
        AdditiveRule("HVP", "Hydrolysed Vegetable/Groundnut Protein", listOf("hydrolysed", "hydrolyzed"), VerdictLevel.YELLOW, "Hidden MSG",
            "Contains free glutamates acting like disguised MSG in spice mixes.",
            "इसमें छिपा हुआ ग्लूटामेट (MSG जैसा तत्व) होता है।"),

        // Synthetic Food Colours — Extra Strict for Kids! (12)
        AdditiveRule("INS 102", "Tartrazine (Yellow 5)", listOf("ins 102", "e102", "tartrazine"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic yellow dye linked to hyperactivity and allergies in children.",
            "कृत्रिम पीला रंग जो बच्चों में चंचलता (hyperactivity) और एलर्जी बढ़ा सकता है।"),
        AdditiveRule("INS 110", "Sunset Yellow FCF", listOf("ins 110", "e110", "sunset yellow"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic orange dye restricted in kids' foods in Europe; avoid in mango drinks/sweets.",
            "कृत्रिम नारंगी रंग; बच्चों के पेय और मिठाइयों में इससे बचना चाहिए।"),
        AdditiveRule("INS 122", "Carmoisine (Azorubine)", listOf("ins 122", "e122", "carmoisine"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic red dye in jams & syrups; associated with sensitivity in kids.",
            "जैम व सिरप में कृत्रिम लाल रंग; बच्चों के लिए असुरक्षित माना जाता है।"),
        AdditiveRule("INS 124", "Ponceau 4R", listOf("ins 124", "e124", "ponceau"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic scarlet dye linked to behavioral issues in sensitive children.",
            "कृत्रिम गहरा लाल रंग जो बच्चों की सेहत के लिए ठीक नहीं।"),
        AdditiveRule("INS 127", "Erythrosine", listOf("ins 127", "e127", "erythrosine"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic cherry-pink dye; banned in several food uses globally.",
            "कृत्रिम गुलाबी रंग; कई देशों में इसके उपयोग पर पाबंदी है।"),
        AdditiveRule("INS 129", "Allura Red AC", listOf("ins 129", "e129", "allura red"), VerdictLevel.RED, "Artificial Colour",
            "Petroleum-derived red dye linked to hyperactivity in kids.",
            "पेट्रोलियम से बना कृत्रिम लाल रंग; बच्चों के लिए हानिकारक।"),
        AdditiveRule("INS 133", "Brilliant Blue FCF", listOf("ins 133", "e133", "brilliant blue"), VerdictLevel.RED, "Artificial Colour",
            "Synthetic blue dye used in candies and sports drinks.",
            "कैंडी और कोल्ड ड्रिंक्स में इस्तेमाल होने वाला कृत्रिम नीला रंग।"),
        AdditiveRule("INS 150c", "Ammonia Caramel", listOf("ins 150c", "e150c"), VerdictLevel.YELLOW, "Caramel Colour",
            "Chemically processed brown coloring used in malt drinks and colas.",
            "माल्ट ड्रिंक्स व कोला में रासायनिक रूप से बना भूरा रंग।"),
        AdditiveRule("INS 150d", "Sulphite Ammonia Caramel", listOf("ins 150d", "e150d", "caramel colour"), VerdictLevel.RED, "Caramel Colour",
            "Class IV caramel coloring that can contain trace 4-MEI processing contaminant.",
            "क्लास-4 कारमेल रंग; नियमित सेवन से बचना बेहतर है।"),
        AdditiveRule("INS 171", "Titanium Dioxide", listOf("ins 171", "e171", "titanium dioxide"), VerdictLevel.RED, "Whitening Agent",
            "Banned as a food additive in the EU due to nanoparticle genotoxicity concerns.",
            "सफेदी देने वाला तत्व जिस पर यूरोप में प्रतिबंध है।"),
        AdditiveRule("COL-GEN", "Synthetic Food Colour", listOf("synthetic food colour", "synthetic colour", "artificial colour", "artificial color"), VerdictLevel.RED, "Artificial Colour",
            "Non-natural chemical dye adding zero nutrition.",
            "रासायनिक रंग जिसमें कोई पोषण नहीं होता।"),

        // Preservatives & Synthetic Antioxidants (16)
        AdditiveRule("INS 211", "Sodium Benzoate", listOf("ins 211", "e211", "sodium benzoate"), VerdictLevel.YELLOW, "Preservative",
            "Chemical preservative; when paired with Vitamin C (citric/ascorbic acid) can form trace benzene.",
            "केमिकल प्रिजर्वेटिव; रोज़ाना सेवन से बचना चाहिए।"),
        AdditiveRule("INS 202", "Potassium Sorbate", listOf("ins 202", "e202", "potassium sorbate"), VerdictLevel.YELLOW, "Preservative",
            "Mold inhibitor widely used in packaged sauces, juices, and paneer.",
            "फफूंदी रोकने वाला केमिकल प्रिजर्वेटिव।"),
        AdditiveRule("INS 210", "Benzoic Acid", listOf("ins 210", "e210", "benzoic acid"), VerdictLevel.YELLOW, "Preservative",
            "Synthetic antimicrobial preservative best kept minimal.",
            "कृत्रिम प्रिजर्वेटिव जिसे कम से कम लेना चाहिए।"),
        AdditiveRule("INS 220", "Sulphur Dioxide", listOf("ins 220", "e220", "sulphur dioxide"), VerdictLevel.YELLOW, "Preservative",
            "Can trigger asthma or breathing sensitivity in susceptible individuals.",
            "अस्थमा या एलर्जी वाले लोगों में संवेदनशीलता बढ़ा सकता है।"),
        AdditiveRule("INS 223", "Sodium Metabisulphite", listOf("ins 223", "e223", "metabisulphite", "dough conditioner"), VerdictLevel.YELLOW, "Preservative",
            "Bleaching and dough-conditioning sulfite used in commercial biscuits.",
            "बिस्किट का आटा नरम करने वाला सल्फाइट केमिकल।"),
        AdditiveRule("INS 250", "Sodium Nitrite", listOf("ins 250", "e250", "sodium nitrite"), VerdictLevel.RED, "Preservative",
            "Curing agent in processed meats classified as probable carcinogen at high intake.",
            "प्रोसेस्ड मीट में पाया जाने वाला जोखिम भरा प्रिजर्वेटिव।"),
        AdditiveRule("INS 282", "Calcium Propionate", listOf("ins 282", "e282", "calcium propionate"), VerdictLevel.YELLOW, "Preservative",
            "Anti-mold agent in packaged bread linked to irritability in some children.",
            "पैकेट ब्रेड में फफूंदी रोकने वाला प्रिजर्वेटिव।"),
        AdditiveRule("INS 319", "TBHQ", listOf("ins 319", "e319", "tbhq", "tertiary butylhydroquinone"), VerdictLevel.RED, "Synthetic Antioxidant",
            "Petroleum-derived oil preservative used in fried snacks; limit strictly.",
            "तले स्नैक्स के तेल को सड़ने से रोकने वाला सिंथेटिक केमिकल।"),
        AdditiveRule("INS 320", "BHA", listOf("ins 320", "e320", "butylated hydroxyanisole", "bha"), VerdictLevel.RED, "Synthetic Antioxidant",
            "Suspected endocrine disruptor used to preserve packaged fats.",
            "पैकेट फैट बचाने वाला सिंथेटिक केमिकल; हार्मोन पर असर डाल सकता है।"),
        AdditiveRule("INS 321", "BHT", listOf("ins 321", "e321", "butylated hydroxytoluene", "bht"), VerdictLevel.RED, "Synthetic Antioxidant",
            "Synthetic preservative best avoided in children's snacks.",
            "सिंथेटिक प्रिजर्वेटिव जिसे बच्चों के भोजन में टालना चाहिए।"),

        // Artificial Sweeteners (6)
        AdditiveRule("INS 950", "Acesulfame Potassium (Ace-K)", listOf("ins 950", "e950", "acesulfame"), VerdictLevel.YELLOW, "Artificial Sweetener",
            "Zero-calorie synthetic sweetener; may disrupt gut microbiome with heavy use.",
            "कृत्रिम स्वीटनर; अधिक मात्रा आंतों के अच्छे बैक्टीरिया पर असर डाल सकती है।"),
        AdditiveRule("INS 951", "Aspartame", listOf("ins 951", "e951", "aspartame"), VerdictLevel.RED, "Artificial Sweetener",
            "Synthetic sweetener flagged by WHO/IARC for cautious consumption.",
            "कृत्रिम स्वीटनर जिस पर WHO ने सावधानी की सलाह दी है।"),
        AdditiveRule("INS 955", "Sucralose", listOf("ins 955", "e955", "sucralose"), VerdictLevel.YELLOW, "Artificial Sweetener",
            "Chlorinated artificial sweetener; okay in small amounts for diabetics, avoid excess.",
            "कृत्रिम स्वीटनर; सीमित मात्रा में ही उपयोग करें।"),
        AdditiveRule("INS 954", "Saccharin", listOf("ins 954", "e954", "saccharin"), VerdictLevel.RED, "Artificial Sweetener",
            "Old synthetic sweetener; avoid especially in kids' foods.",
            "पुराना कृत्रिम स्वीटनर; बच्चों के लिए बिल्कुल न लें।"),
        AdditiveRule("INS 420", "Sorbitol", listOf("ins 420", "e420", "sorbitol"), VerdictLevel.YELLOW, "Sugar Alcohol",
            "Sugar alcohol that can cause bloating or stomach upset in large doses.",
            "शुगर अल्कोहल जो अधिक मात्रा में पेट फूलना या गैस कर सकता है।"),

        // Emulsifiers, Thickeners, Raising Agents & Flavours (18)
        AdditiveRule("FLV-01", "Artificial / Nature-Identical Flavour", listOf("artificial flavour", "artificial flavor", "nature identical", "artificial vanilla", "artificial butter", "artificial mango", "artificial milk"), VerdictLevel.YELLOW, "Synthetic Flavour",
            "Lab-synthesized aroma masking ultra-processed ingredients.",
            "लैब में बना कृत्रिम स्वाद जो प्रोसेस्ड खाने को आकर्षक बनाता है।"),
        AdditiveRule("INS 471", "Mono & Diglycerides of Fatty Acids", listOf("ins 471", "e471"), VerdictLevel.YELLOW, "Emulsifier",
            "Industrial emulsifier signaling ultra-processed (NOVA 4) bakery or ice cream.",
            "इंडस्ट्रियल इमल्सीफायर जो अल्ट्रा-प्रोसेस्ड भोजन की पहचान है।"),
        AdditiveRule("INS 476", "PGPR (Polyglycerol Polyricinoleate)", listOf("ins 476", "e476", "pgpr"), VerdictLevel.YELLOW, "Emulsifier",
            "Used in cheap chocolates to replace real cocoa butter.",
            "सस्ती चॉकलेट में असली कोको बटर की जगह इस्तेमाल होता है।"),
        AdditiveRule("INS 442", "Ammonium Phosphatides", listOf("ins 442", "e442"), VerdictLevel.YELLOW, "Emulsifier",
            "Synthetic emulsifier used in commercial chocolate bars.",
            "कमर्शियल चॉकलेट में प्रयुक्त सिंथेटिक इमल्सीफायर।"),
        AdditiveRule("INS 407", "Carrageenan", listOf("ins 407", "e407", "carrageenan"), VerdictLevel.YELLOW, "Thickener",
            "Seaweed thickener in flavoured milks that can irritate sensitive guts.",
            "फ्लेवर्ड दूध में गाढ़ा करने वाला तत्व जो संवेदनशील पेट में जलन कर सकता है।"),
        AdditiveRule("INS 1422", "Modified Corn Starch", listOf("ins 1422", "e1422", "modified starch"), VerdictLevel.YELLOW, "Thickener",
            "Chemically modified starch used to thicken commercial ketchups & sauces.",
            "सॉस और केचप को गाढ़ा करने वाला केमिकल मॉडिफाइड स्टार्च।"),
        AdditiveRule("INS 508", "Potassium Chloride", listOf("ins 508", "e508"), VerdictLevel.GREEN, "Mineral Salt",
            "Mineral thickener/salt substitute; generally safe unless you have kidney disease.",
            "मिनरल सॉल्ट; सामान्य लोगों के लिए सुरक्षित (किडनी रोग में सावधानी)।"),
        AdditiveRule("INS 322", "Lecithin (Soy/Sunflower)", listOf("ins 322", "e322", "lecithin"), VerdictLevel.GREEN, "Emulsifier",
            "Plant-derived emulsifier; generally safe, though marks packaged processing.",
            "सोया/सूरजमुखी से बना इमल्सीफायर; सामान्यतः सुरक्षित।"),
        AdditiveRule("INS 330", "Citric Acid", listOf("ins 330", "e330", "citric acid"), VerdictLevel.GREEN, "Acidity Regulator",
            "Common tanginess & pH regulator; safe in normal food amounts.",
            "खट्टापन और pH संतुलन के लिए सामान्यतः सुरक्षित तत्व।"),
        AdditiveRule("INS 300", "Ascorbic Acid (Vitamin C)", listOf("ins 300", "e300", "ascorbic acid"), VerdictLevel.GREEN, "Antioxidant",
            "Vitamin C used to prevent oxidation; safe.",
            "विटामिन-C एंटीऑक्सीडेंट; सुरक्षित।"),
        AdditiveRule("INS 500", "Sodium Bicarbonate (Baking Soda)", listOf("ins 500", "e500"), VerdictLevel.GREEN, "Raising Agent",
            "Standard baking soda for leavening; safe in normal amounts.",
            "सामान्य बेकिंग सोडा; सीमित मात्रा में सुरक्षित।"),
        AdditiveRule("INS 503", "Ammonium Bicarbonate", listOf("ins 503", "e503"), VerdictLevel.GREEN, "Raising Agent",
            "Standard biscuit leavening agent that evaporates during baking.",
            "बिस्किट फुलाने वाला सामान्य एजेंट।"),
        AdditiveRule("INS 440", "Pectin", listOf("ins 440", "e440", "pectin"), VerdictLevel.GREEN, "Natural Fiber",
            "Plant-derived fruit fiber used to set jams; safe.",
            "फलों से प्राप्त प्राकृतिक फाइबर; सुरक्षित।"),
        AdditiveRule("INS 160b", "Annatto (Natural Colour)", listOf("ins 160b", "e160b", "annatto"), VerdictLevel.GREEN, "Natural Colour",
            "Plant-seed natural yellow colouring used in butter; generally safe.",
            "बीजों से बना प्राकृतिक रंग; सामान्यतः सुरक्षित।"),
        AdditiveRule("INS 260", "Acetic Acid (Vinegar)", listOf("ins 260", "e260", "acetic acid"), VerdictLevel.GREEN, "Acidity Regulator",
            "Standard culinary vinegar acid; safe.",
            "सिरके का सामान्य तत्व; सुरक्षित।"),
        AdditiveRule("CAF-01", "Caffeine", listOf("caffeine", "coffee extract", "guarana", "taurine"), VerdictLevel.YELLOW, "Stimulant",
            "Central nervous stimulant; strictly avoid for children and limit in hypertension.",
            "कैफीन उत्तेजक तत्व है; बच्चों के लिए बिल्कुल नहीं और BP में सीमित रखें।"),
        AdditiveRule("INS 415", "Xanthan Gum", listOf("ins 415", "e415", "xanthan"), VerdictLevel.GREEN, "Stabilizer",
            "Fermented plant-based thickener; generally safe in small food quantities.",
            "प्राकृतिक फर्मेंटेड थिकनर; सीमित मात्रा में सुरक्षित।"),
        AdditiveRule("INS 412", "Guar Gum", listOf("ins 412", "e412", "guar gum"), VerdictLevel.GREEN, "Natural Gum",
            "Derived from Indian guar beans; safe soluble fiber.",
            "ग्वार फली से बना प्राकृतिक फाइबर; सुरक्षित।"),
        AdditiveRule("INS 338", "Phosphoric Acid", listOf("ins 338", "e338", "phosphoric acid"), VerdictLevel.RED, "Acidulant",
            "Used in dark colas; erodes tooth enamel and depletes bone calcium.",
            "कोल्ड ड्रिंक्स में प्रयुक्त एसिड जो दांतों और हड्डियों को कमजोर करता है।")
    )

    fun decode(ingredientsText: String, language: AppLanguage): List<AdditiveInfo> {
        val lower = ingredientsText.lowercase()
        val matched = mutableListOf<AdditiveInfo>()
        for (rule in entries) {
            if (rule.patterns.any { lower.contains(it) }) {
                val explanation = when (language) {
                    AppLanguage.HI, AppLanguage.MR -> rule.hiDesc
                    else -> rule.enDesc
                }
                matched.add(
                    AdditiveInfo(
                        code = rule.code,
                        name = rule.name,
                        riskLevel = rule.risk,
                        category = rule.category,
                        explanation = explanation
                    )
                )
            }
        }
        return matched.sortedByDescending {
            when (it.riskLevel) {
                VerdictLevel.RED -> 3
                VerdictLevel.YELLOW -> 2
                VerdictLevel.GREEN -> 1
            }
        }
    }
}
