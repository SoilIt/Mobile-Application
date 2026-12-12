package com.github.user.soilitouraplication.data.catalog

import com.github.user.soilitouraplication.data.model.BilingualText
import com.github.user.soilitouraplication.data.model.CropCategory
import com.github.user.soilitouraplication.data.model.CropRecommendation
import com.github.user.soilitouraplication.data.model.FertilityTier
import com.github.user.soilitouraplication.data.model.NutrientRating
import com.github.user.soilitouraplication.data.model.SoilProfile

/**
 * Complete Indonesian Soil Encyclopedia & 220-Crop Recommendation Database
 * sourced from SoilIt/Machine-Learning-Application/Data Rekomendasi Tanaman Fix.csv
 * and enriched with tropical agronomy science (pH, NPK, texture, drainage, treatment plans).
 */
object SoilCatalog {

    private fun t(id: String, en: String) = BilingualText(id, en)

    private fun crop(
        id: String,
        en: String,
        cat: CropCategory,
        suit: Int = 5,
        waterId: String = "Sedang",
        waterEn: String = "Moderate",
        cycleId: String = "60–90 hari",
        cycleEn: String = "60–90 days"
    ) = CropRecommendation(
        nameId = id,
        nameEn = en,
        category = cat,
        suitability = suit,
        waterNeed = t(waterId, waterEn),
        harvestCycle = t(cycleId, cycleEn)
    )

    val allSoils: List<SoilProfile> = listOf(
        SoilProfile(
            key = "vulkanik",
            name = t("Tanah Vulkanik", "Volcanic Soil (Andosol)"),
            scientificName = "Andisol / Volcanic Ash Soil",
            subtitle = t("Sangat subur • Kaya mineral vulkanik", "Highly fertile • Rich in volcanic minerals"),
            description = t(
                "Terbentuk dari pelapukan material abu dan lava letusan gunung berapi. Berwarna gelap hingga hitam pekat dengan struktur gembur, porositas tinggi, dan kapasitas tukar kation yang unggul sehingga menjadi primadona hortikultura dataran tinggi Indonesia.",
                "Formed from weathered volcanic ash and ejecta. Deep dark to black coloration with friable crumb structure, excellent aeration, and rich mineral nutrients—making it Indonesia's premier highland horticulture soil."
            ),
            fertilityTier = FertilityTier.HIGH,
            fertilityScore = 95,
            phMin = 5.5f,
            phMax = 6.8f,
            idealMoistureMin = 40,
            idealMoistureMax = 65,
            texture = t("Lempung berdebu & gembur", "Silty loam & friable"),
            drainage = t("Sangat baik (aerasi tinggi)", "Excellent (high aeration)"),
            waterRetention = t("Tinggi & seimbang", "High & balanced"),
            organicMatter = t("Tinggi (5–10%)", "High (5–10%)"),
            nitrogen = NutrientRating.HIGH,
            phosphorus = NutrientRating.MODERATE,
            potassium = NutrientRating.HIGH,
            bufferCapacity = 1.4f,
            regions = t("Jawa, Sumatra (Bukit Barisan), Bali, Sulawesi Utara, Lombok", "Java, Sumatra highlands, Bali, North Sulawesi, Lombok"),
            primarySwatchHex = 0xFF2B2623,
            secondarySwatchHex = 0xFF564B42,
            treatmentPlan = listOf(
                t("Tambahkan pupuk fosfat organik/SP-36 karena mineral alofan tanah vulkanik cenderung mengikat fosfor.", "Supplement available phosphorus (rock phosphate / SP-36) since volcanic allophane can fix P."),
                t("Terapkan terasering atau mulsa jerami di lereng untuk mencegah erosi air hujan.", "Apply contour terracing or organic mulch on slopes to prevent tropical rainfall erosion."),
                t("Pertahankan bahan organik dengan kompos matang 5–10 ton/ha tiap musim tanam.", "Maintain soil organic carbon with 5–10 t/ha mature compost each cropping cycle."),
                t("Lakukan rotasi hortikultura dengan legum untuk menjaga keseimbangan nitrogen alami.", "Rotate highland vegetables with legumes to sustain biological nitrogen fixation.")
            ),
            crops = listOf(
                crop("Bawang Bombay", "Onion", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Bawang Merah", "Shallot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "60–70 hari", "60–70 days"),
                crop("Bawang Putih", "Garlic", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Bengkuang", "Jicama", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "120–150 hari", "120–150 days"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Karet", "Rubber", CropCategory.PLANTATION, 4, "Tinggi", "High", "5–6 tahun", "5–6 years"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 4, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kentang", "Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Ketela", "Cassava / Sweet Root", CropCategory.GRAIN_STAPLE, 4, "Rendah", "Low", "7–9 bulan", "7–9 months"),
                crop("Kopi", "Coffee (Arabica/Robusta)", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Kubis", "Cabbage", CropCategory.VEGETABLE, 5, "Tinggi", "High", "70–90 hari", "70–90 days"),
                crop("Lobak", "Radish", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Padi", "Rice", CropCategory.GRAIN_STAPLE, 5, "Tinggi", "High", "105–120 hari", "105–120 days"),
                crop("Sawi", "Mustard Greens", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "30–40 hari", "30–40 days"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 4, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Talas", "Taro", CropCategory.GRAIN_STAPLE, 5, "Tinggi", "High", "6–8 bulan", "6–8 months"),
                crop("Tembakau", "Tobacco", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Terong", "Eggplant", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "70–85 hari", "70–85 days"),
                crop("Ubi Jalar", "Sweet Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        ),

        SoilProfile(
            key = "humus",
            name = t("Tanah Humus", "Humus Soil"),
            scientificName = "Mollisol / Topsoil Organic Loam",
            subtitle = t("Kaya bahan organik • Gembur & subur", "Organic-rich • Friable & highly fertile"),
            description = t(
                "Berasal dari pelapukan sempurna daun, ranting, dan sisa organisme hutan tropis. Sangat kaya asam humat, mikroorganisme menguntungkan, serta mampu menahan air dan unsur hara secara optimal untuk hampir semua tanaman pangan dan sayuran.",
                "Derived from thorough decomposition of forest leaf litter and organic biomass. Teeming with humic acids and beneficial microbes, delivering superior water retention and plant-available nutrients."
            ),
            fertilityTier = FertilityTier.HIGH,
            fertilityScore = 94,
            phMin = 6.0f,
            phMax = 7.0f,
            idealMoistureMin = 40,
            idealMoistureMax = 65,
            texture = t("Gembur halus & remah", "Rich crumbly loam"),
            drainage = t("Sangat baik", "Very good"),
            waterRetention = t("Sangat tinggi", "Very high"),
            organicMatter = t("Sangat tinggi (>10%)", "Very high (>10%)"),
            nitrogen = NutrientRating.HIGH,
            phosphorus = NutrientRating.HIGH,
            potassium = NutrientRating.HIGH,
            bufferCapacity = 1.5f,
            regions = t("Sumatra, Kalimantan, Jawa, Sulawesi, Papua (kawasan hutan & dataran lembap)", "Sumatra, Kalimantan, Java, Sulawesi, Papua"),
            primarySwatchHex = 0xFF34271D,
            secondarySwatchHex = 0xFF5D4837,
            treatmentPlan = listOf(
                t("Hindari pengolahan tanah terlalu dalam agar lapisan mikroba humus tetap aktif.", "Avoid deep inversion tillage to protect active topsoil microbiota."),
                t("Gunakan mulsa organik untuk mencegah pencucian humus oleh hujan lebat.", "Keep soil covered with organic mulch to prevent nutrient leaching under heavy rain."),
                t("Berikan pupuk kimia secara moderat saja; prioritaskan pupuk hayati dan kompos.", "Apply synthetic fertilizers conservatively; prioritize bio-fertilizers and compost."),
                t("Pantau drainase pada musim hujan agar akar tidak tergenang terlalu lama.", "Ensure bed drainage during monsoon peak to prevent root hypoxia.")
            ),
            crops = listOf(
                crop("Bayam", "Spinach", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "25–35 hari", "25–35 days"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Daun Bawang", "Scallion", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "50–60 hari", "50–60 days"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Jahe", "Ginger", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Jeruk", "Citrus / Orange", CropCategory.FRUIT, 5, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Jeruk Nipis", "Key Lime", CropCategory.FRUIT, 5, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Kacang Panjang", "Yardlong Bean", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Kangkung", "Water Spinach", CropCategory.VEGETABLE, 5, "Tinggi", "High", "21–30 hari", "21–30 days"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 4, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kunyit", "Turmeric", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Mangga", "Mango", CropCategory.FRUIT, 5, "Sedang", "Moderate", "3–5 tahun", "3–5 years"),
                crop("Melon", "Melon", CropCategory.FRUIT, 5, "Sedang", "Moderate", "65–75 hari", "65–75 days"),
                crop("Nanas", "Pineapple", CropCategory.FRUIT, 4, "Rendah", "Low", "12–15 bulan", "12–15 months"),
                crop("Padi", "Rice", CropCategory.GRAIN_STAPLE, 5, "Tinggi", "High", "105–120 hari", "105–120 days"),
                crop("Sawi", "Mustard Greens", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "30–40 hari", "30–40 days"),
                crop("Selada", "Lettuce", CropCategory.VEGETABLE, 5, "Tinggi", "High", "35–45 hari", "35–45 days"),
                crop("Tebu", "Sugarcane", CropCategory.PLANTATION, 5, "Tinggi", "High", "10–12 bulan", "10–12 months"),
                crop("Timun", "Cucumber", CropCategory.VEGETABLE, 5, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Tomat", "Tomato", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "65–80 hari", "65–80 days")
            )
        ),

        SoilProfile(
            key = "aluvial",
            name = t("Tanah Aluvial", "Alluvial Soil"),
            scientificName = "Entisol / Fluvisol",
            subtitle = t("Endapan sungai • Lumbung pangan dataran rendah", "Riverine deposit • Lowland agricultural staple"),
            description = t(
                "Terbentuk dari pengendapan lumpur dan mineral halus aliran sungai di dataran rendah maupun delta. Sangat mudah diolah, memiliki kesuburan baik, dan menjadi tulang punggung sentra padi serta palawija Indonesia.",
                "Formed by nutrient-rich silt and sediment deposited along river basins and coastal floodplains. Easy to cultivate with strong fertility, anchoring Indonesia's lowland rice and staple crop belts."
            ),
            fertilityTier = FertilityTier.HIGH,
            fertilityScore = 88,
            phMin = 5.5f,
            phMax = 7.2f,
            idealMoistureMin = 40,
            idealMoistureMax = 68,
            texture = t("Lempung berdebu hingga liat halus", "Silt loam to fine clay loam"),
            drainage = t("Sedang (perlu saluran drainase)", "Moderate (benefits from drainage channels)"),
            waterRetention = t("Tinggi", "High"),
            organicMatter = t("Sedang hingga tinggi (3–6%)", "Moderate to high (3–6%)"),
            nitrogen = NutrientRating.MODERATE,
            phosphorus = NutrientRating.HIGH,
            potassium = NutrientRating.HIGH,
            bufferCapacity = 1.2f,
            regions = t("Pantura Jawa, Sumatra bagian timur, Kalimantan Selatan, Sulawesi Selatan", "Northern Java plains, East Sumatra, South Kalimantan, South Sulawesi"),
            primarySwatchHex = 0xFF6B5E4E,
            secondarySwatchHex = 0xFF948570,
            treatmentPlan = listOf(
                t("Buat saluran drainase keliling petak untuk mencegah genangan pasca-hujan.", "Build perimeter drainage ditches to prevent standing water after storms."),
                t("Tambahkan pupuk nitrogen secara bertahap (2–3 kali aplikasi) agar tidak tercuci air.", "Split nitrogen fertilization into 2–3 top-dressings to minimize leaching."),
                t("Kembalikan jerami sisa panen sebagai kompos guna menjaga porositas tanah.", "Incorporate composted crop straw to keep soil structure loose and aerated."),
                t("Uji pH berkala di area delta pesisir untuk mendeteksi potensi salinitas/keasaman.", "Monitor pH seasonally near coastal deltas for acidity or salinity drift.")
            ),
            crops = listOf(
                crop("Bawang Merah", "Shallot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "60–70 hari", "60–70 days"),
                crop("Bawang Putih", "Garlic", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Dahlia", "Dahlia", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "70–90 hari", "70–90 days"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Jahe", "Ginger", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Jeruk Nipis", "Key Lime", CropCategory.FRUIT, 5, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kunyit", "Turmeric", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Mangga", "Mango", CropCategory.FRUIT, 5, "Sedang", "Moderate", "3–5 tahun", "3–5 years"),
                crop("Mawar", "Rose", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "60–75 hari", "60–75 days"),
                crop("Melati", "Jasmine", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "6–8 bulan", "6–8 months"),
                crop("Melon", "Melon", CropCategory.FRUIT, 5, "Sedang", "Moderate", "65–75 hari", "65–75 days"),
                crop("Padi", "Rice", CropCategory.GRAIN_STAPLE, 5, "Tinggi", "High", "105–120 hari", "105–120 days"),
                crop("Sayur Kol", "Cabbage", CropCategory.VEGETABLE, 4, "Tinggi", "High", "75–90 hari", "75–90 days"),
                crop("Serai", "Lemongrass", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "4–6 bulan", "4–6 months"),
                crop("Tebu", "Sugarcane", CropCategory.PLANTATION, 5, "Tinggi", "High", "10–12 bulan", "10–12 months"),
                crop("Tembakau", "Tobacco", CropCategory.PLANTATION, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Tomat", "Tomato", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "65–80 hari", "65–80 days"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        ),

        SoilProfile(
            key = "organosol",
            name = t("Tanah Organosol", "Organosol Soil"),
            scientificName = "Histosol / Organic Topsoil",
            subtitle = t("Kaya karbon organik • Perlu kendali pH & air", "High organic carbon • Requires pH & water control"),
            description = t(
                "Memiliki kandungan bahan organik yang sangat tinggi dengan warna cokelat tua hingga hitam dan tekstur lunak. Menyimpan kesuburan organik yang baik, namun sensitif terhadap penurunan pH dan oksidasi bila dikeringkan berlebihan.",
                "Rich in decomposed organic matter with dark brown-to-black color and soft spongy texture. Naturally fertile in organic nitrogen, yet prone to acidification and subsidence if over-drained."
            ),
            fertilityTier = FertilityTier.MODERATE,
            fertilityScore = 76,
            phMin = 4.2f,
            phMax = 5.5f,
            idealMoistureMin = 45,
            idealMoistureMax = 72,
            texture = t("Lunak & berserat organik", "Soft fibrous organic"),
            drainage = t("Lambat (rawan jenuh air)", "Slow (prone to waterlogging)"),
            waterRetention = t("Sangat tinggi", "Very high"),
            organicMatter = t("Sangat tinggi (>20%)", "Very high (>20%)"),
            nitrogen = NutrientRating.HIGH,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.LOW,
            bufferCapacity = 2.0f,
            regions = t("Riau, Jambi, Kalimantan Barat, Kalimantan Tengah, Papua Selatan", "Riau, Jambi, West & Central Kalimantan, South Papua"),
            primarySwatchHex = 0xFF2F2319,
            secondarySwatchHex = 0xFF533F2D,
            treatmentPlan = listOf(
                t("Aplikasikan kapur dolomit 2–4 ton/ha untuk menaikkan pH ke kisaran 5.5–6.0.", "Apply 2–4 t/ha dolomite lime to raise soil pH toward 5.5–6.0."),
                t("Tambahkan hara mikro (Cu, Zn, B) dan kalium karena tanah organik miskin mineral mikro.", "Supplement micronutrients (Cu, Zn, B) and potassium, which are scarce in organic soils."),
                t("Jaga muka air tanah stabil (30–50 cm) agar lahan tidak mengalami subsiden atau kebakaran.", "Maintain water table at 30–50 cm to prevent irreversible drying and subsidence."),
                t("Gunakan abu sekam / biochar sebagai pembenah pH ramah lingkungan tanpa membakar lahan.", "Use rice-husk ash or biochar for zero-burn sustainable pH amelioration.")
            ),
            crops = listOf(
                crop("Bayam", "Spinach", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "25–35 hari", "25–35 days"),
                crop("Daun Bawang", "Scallion", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "50–60 hari", "50–60 days"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Jagung Manis", "Sweet Corn", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "70–80 hari", "70–80 days"),
                crop("Jahe", "Ginger", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Jeruk", "Citrus / Orange", CropCategory.FRUIT, 4, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Kacang Panjang", "Yardlong Bean", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Karet", "Rubber", CropCategory.PLANTATION, 5, "Tinggi", "High", "5–6 tahun", "5–6 years"),
                crop("Kedelai", "Soybean", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "80–90 hari", "80–90 days"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kunyit", "Turmeric", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Mawar", "Rose", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "60–75 hari", "60–75 days"),
                crop("Nanas", "Pineapple", CropCategory.FRUIT, 5, "Rendah", "Low", "12–15 bulan", "12–15 months"),
                crop("Padi", "Rice", CropCategory.GRAIN_STAPLE, 5, "Tinggi", "High", "105–120 hari", "105–120 days"),
                crop("Sawi Hijau", "Choy Sum / Green Mustard", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "30–40 hari", "30–40 days"),
                crop("Sawi Putih", "Napa Cabbage", CropCategory.VEGETABLE, 4, "Tinggi", "High", "55–70 hari", "55–70 days"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 4, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Tembakau", "Tobacco", CropCategory.PLANTATION, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Timun", "Cucumber", CropCategory.VEGETABLE, 5, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Ubi Jalar", "Sweet Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days")
            )
        ),

        SoilProfile(
            key = "regosol",
            name = t("Tanah Regosol", "Regosol Soil"),
            scientificName = "Entisol / Psamment",
            subtitle = t("Berbutir kasar • Drainase cepat & potensi hortikultura", "Coarse textured • Fast drainage & fruit potential"),
            description = t(
                "Terbentuk dari endapan abu vulkanik muda atau material pasir pesisir yang belum terurai sempurna. Bertekstur kasar dengan drainase sangat cepat, namun perlu penambahan bahan organik rutin agar tidak mudah kering.",
                "Young mineral soil formed from unconsolidated volcanic or coastal deposits. Coarse-grained with rapid drainage; thrives when paired with organic mulching and consistent irrigation."
            ),
            fertilityTier = FertilityTier.MODERATE,
            fertilityScore = 72,
            phMin = 5.8f,
            phMax = 7.0f,
            idealMoistureMin = 35,
            idealMoistureMax = 58,
            texture = t("Lempung berpasir kasar", "Coarse sandy loam"),
            drainage = t("Sangat cepat", "Very rapid"),
            waterRetention = t("Rendah hingga sedang", "Low to moderate"),
            organicMatter = t("Rendah (1–2.5%)", "Low (1–2.5%)"),
            nitrogen = NutrientRating.LOW,
            phosphorus = NutrientRating.MODERATE,
            potassium = NutrientRating.MODERATE,
            bufferCapacity = 0.85f,
            regions = t("Yogyakarta, Bali, Bengkulu, NTB, pesisir selatan Jawa", "Yogyakarta, Bali, Bengkulu, West Nusa Tenggara, Southern Java"),
            primarySwatchHex = 0xFF7D6E5D,
            secondarySwatchHex = 0xFFA59683,
            treatmentPlan = listOf(
                t("Tambahkan pupuk kandang matang atau kompos 10–15 ton/ha untuk meningkatkan daya ikat air.", "Incorporate 10–15 t/ha compost or manure to boost moisture and nutrient holding capacity."),
                t("Gunakan irigasi tetes atau penyiraman frekuensi sering dengan volume kecil.", "Use drip irrigation or frequent light watering to prevent rapid percolation loss."),
                t("Pasang mulsa plastik/organik untuk menekan penguapan di siang hari.", "Apply straw or mulching film to curb midday surface evaporation."),
                t("Aplikasikan pupuk NPK dalam dosis kecil namun berkala agar tidak hilang tercuci.", "Apply split NPK micro-doses frequently to minimize nutrient washout.")
            ),
            crops = listOf(
                crop("Alpukat", "Avocado", CropCategory.FRUIT, 5, "Sedang", "Moderate", "3–5 tahun", "3–5 years"),
                crop("Anggur", "Grape", CropCategory.FRUIT, 5, "Rendah", "Low", "12–18 bulan", "12–18 months"),
                crop("Apel", "Apple", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Apel Malang", "Highland Apple", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Bougenville", "Bougainvillea", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "3–4 bulan", "3–4 months"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Ceri", "Cherry", CropCategory.FRUIT, 4, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Delima", "Pomegranate", CropCategory.FRUIT, 5, "Rendah", "Low", "2–3 tahun", "2–3 years"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Jambu Biji", "Guava", CropCategory.FRUIT, 5, "Sedang", "Moderate", "1.5–2 tahun", "1.5–2 years"),
                crop("Jeruk", "Citrus / Orange", CropCategory.FRUIT, 5, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Kedelai", "Soybean", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "80–90 hari", "80–90 days"),
                crop("Mangga", "Mango", CropCategory.FRUIT, 5, "Rendah", "Low", "3–5 tahun", "3–5 years"),
                crop("Mentimun", "Cucumber", CropCategory.VEGETABLE, 4, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Nanas", "Pineapple", CropCategory.FRUIT, 5, "Rendah", "Low", "12–15 bulan", "12–15 months"),
                crop("Palem", "Palm", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "1–2 tahun", "1–2 years"),
                crop("Pir", "Pear", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Tembakau", "Tobacco", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Terong", "Eggplant", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "70–85 hari", "70–85 days"),
                crop("Tomat", "Tomato", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "65–80 hari", "65–80 days")
            )
        ),

        SoilProfile(
            key = "laterit",
            name = t("Tanah Laterit", "Laterite Soil"),
            scientificName = "Oxisol / Ferralsol",
            subtitle = t("Merah kaya besi • Ideal untuk perkebunan keras", "Iron-rich red earth • Ideal for perennial plantations"),
            description = t(
                "Tanah merah kecokelatan yang kaya oksida besi dan aluminium akibat pencucian iklim tropis basah dalam waktu lama. Berprofil dalam dan mudah menyerap air, sangat cocok untuk komoditas perkebunan tahunan setelah pemupukan organik.",
                "Deep reddish-brown tropical soil rich in iron and aluminum oxides due to intense rainfall weathering. Well-drained with deep root profile, excelling in perennial estate crops once organic matter is restored."
            ),
            fertilityTier = FertilityTier.MODERATE,
            fertilityScore = 66,
            phMin = 4.8f,
            phMax = 6.0f,
            idealMoistureMin = 35,
            idealMoistureMax = 60,
            texture = t("Liat berpasir padat", "Dense sandy clay"),
            drainage = t("Baik (infiltrasi stabil)", "Good (steady infiltration)"),
            waterRetention = t("Sedang", "Moderate"),
            organicMatter = t("Rendah hingga sedang (1.5–3%)", "Low to moderate (1.5–3%)"),
            nitrogen = NutrientRating.LOW,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.MODERATE,
            bufferCapacity = 1.3f,
            regions = t("Lampung, Banten, Jawa Barat, Kalimantan Barat, Sulawesi Tenggara", "Lampung, Banten, West Java, West Kalimantan, Southeast Sulawesi"),
            primarySwatchHex = 0xFF9C472B,
            secondarySwatchHex = 0xFFC16A47,
            treatmentPlan = listOf(
                t("Aplikasikan dolomit untuk menetralkan keasaman dan mencegah toksisitas aluminium.", "Apply dolomite lime to neutralize acidity and prevent aluminum root toxicity."),
                t("Berikan pupuk fosfat (SP-36 / guano) bersamaan dengan kompos agar P tidak terfiksasi besi.", "Co-apply phosphorus with compost to reduce iron-oxide P fixation."),
                t("Tanam tanaman penutup tanah (Mucuna/Calopogonium) di kebun untuk menambah nitrogen alami.", "Grow leguminous cover crops (Mucuna) between rows to rebuild topsoil organic nitrogen."),
                t("Hindari membiarkan tanah terbuka di terik matahari karena laterit mudah mengeras.", "Keep soil shaded with mulch or canopy to prevent hardpan crusting.")
            ),
            crops = listOf(
                crop("Aglonema", "Aglaonema", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "3–5 bulan", "3–5 months"),
                crop("Cengkeh", "Clove", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Cokelat", "Cacao / Cocoa", CropCategory.PLANTATION, 5, "Tinggi", "High", "3–4 tahun", "3–4 years"),
                crop("Durian", "Durian", CropCategory.FRUIT, 5, "Tinggi", "High", "5–7 tahun", "5–7 years"),
                crop("Jambu", "Water Apple / Guava", CropCategory.FRUIT, 5, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Kacang Panjang", "Yardlong Bean", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Karet", "Rubber", CropCategory.PLANTATION, 5, "Tinggi", "High", "5–6 tahun", "5–6 years"),
                crop("Keladi", "Caladium / Taro", CropCategory.HERB_ORNAMENTAL, 4, "Tinggi", "High", "4–6 bulan", "4–6 months"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kelapa Sawit", "Oil Palm", CropCategory.PLANTATION, 5, "Tinggi", "High", "3–4 tahun", "3–4 years"),
                crop("Kelengkeng", "Longan", CropCategory.FRUIT, 5, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Kopi", "Coffee", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Labu Siam", "Chayote", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Mentimun", "Cucumber", CropCategory.VEGETABLE, 4, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Padi", "Upland Rice", CropCategory.GRAIN_STAPLE, 4, "Tinggi", "High", "110–125 hari", "110–125 days"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Sorgum", "Sorghum", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "90–105 hari", "90–105 days"),
                crop("Talas", "Taro", CropCategory.GRAIN_STAPLE, 4, "Tinggi", "High", "6–8 bulan", "6–8 months"),
                crop("Tebu", "Sugarcane", CropCategory.PLANTATION, 4, "Tinggi", "High", "10–12 bulan", "10–12 months"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        ),

        SoilProfile(
            key = "gambut",
            name = t("Tanah Gambut", "Peat Soil"),
            scientificName = "Tropical Histosol / Peatland",
            subtitle = t("Asam & kaya serat • Butuh tata air & dolomit", "Acidic fibrous peat • Needs water & lime management"),
            description = t(
                "Terbentuk dari akumulasi sisa tumbuhan rawa yang terdekomposisi sebagian dalam kondisi anaerob. Kaya karbon organik namun memiliki pH sangat masam (3.5–4.5) dan daya dukung rendah sehingga memerlukan ameliorasi kapur serta tata air lestari.",
                "Accumulated partially decomposed wetland vegetation under waterlogged conditions. Exceptionally high carbon content but strongly acidic (pH 3.5–4.5), requiring dolomite liming and careful water-table governance."
            ),
            fertilityTier = FertilityTier.CHALLENGING,
            fertilityScore = 58,
            phMin = 3.5f,
            phMax = 4.8f,
            idealMoistureMin = 50,
            idealMoistureMax = 78,
            texture = t("Fibrik–saprik berserat lunak", "Fibric-sapric spongy"),
            drainage = t("Buruk (rawa / jenuh air)", "Poor (wetland / high water table)"),
            waterRetention = t("Ekstrem tinggi", "Extremely high"),
            organicMatter = t("Ekstrem tinggi (>30%)", "Extremely high (>30%)"),
            nitrogen = NutrientRating.MODERATE,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.LOW,
            bufferCapacity = 2.2f,
            regions = t("Sumatra Timur (Riau, Jambi, Sumsel), Kalimantan, Papua", "East Sumatra, Kalimantan, Papua lowlands"),
            primarySwatchHex = 0xFF3E291A,
            secondarySwatchHex = 0xFF64432C,
            treatmentPlan = listOf(
                t("Berikan kapur dolomit / abu biomassa 3–5 ton/ha untuk menaikkan pH secara bertahap.", "Apply 3–5 t/ha dolomite lime or biomass ash to lift pH into productive range."),
                t("Lengkapi unsur mikro Cu, Zn, Fe, dan B yang umumnya defisien pada gambut tropis.", "Supply trace minerals (Cu, Zn, Fe, B) essential for fruit set in tropical peat."),
                t("Gunakan sekat kanal (canal blocking) agar muka air tidak turun di bawah 40 cm.", "Install canal blocks to prevent peat over-drainage (>40 cm drop) and fire risk."),
                t("Terapkan pertanian tanpa bakar (PLTB) dan pilih varietas toleran masam seperti nanas & cabai.", "Practice zero-burn farming and favor acid-tolerant crops like pineapple and chili.")
            ),
            crops = listOf(
                crop("Bungur", "Queen Crape Myrtle", CropCategory.HERB_ORNAMENTAL, 4, "Tinggi", "High", "2–3 tahun", "2–3 years"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Kacang Tanah", "Peanut", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–100 hari", "90–100 days"),
                crop("Kedelai", "Soybean", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "80–90 hari", "80–90 days"),
                crop("Kelapa Sawit", "Oil Palm", CropCategory.PLANTATION, 5, "Tinggi", "High", "3–4 tahun", "3–4 years"),
                crop("Melon", "Melon", CropCategory.FRUIT, 4, "Sedang", "Moderate", "65–75 hari", "65–75 days"),
                crop("Mentimun", "Cucumber", CropCategory.VEGETABLE, 5, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Meranti Rawa", "Swamp Meranti", CropCategory.PLANTATION, 5, "Tinggi", "High", "Kehutanan", "Forestry"),
                crop("Nanas", "Pineapple", CropCategory.FRUIT, 5, "Rendah", "Low", "12–15 bulan", "12–15 months"),
                crop("Pare", "Bitter Melon", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "55–65 hari", "55–65 days"),
                crop("Pepaya", "Papaya", CropCategory.FRUIT, 4, "Sedang", "Moderate", "8–10 bulan", "8–10 months"),
                crop("Pisang", "Banana", CropCategory.FRUIT, 5, "Tinggi", "High", "9–12 bulan", "9–12 months"),
                crop("Pohon Kempas", "Kempas Tree", CropCategory.PLANTATION, 5, "Tinggi", "High", "Kehutanan", "Forestry"),
                crop("Pohon Rengas", "Rengas Tree", CropCategory.PLANTATION, 5, "Tinggi", "High", "Kehutanan", "Forestry"),
                crop("Pohon Terentang", "Terentang Tree", CropCategory.PLANTATION, 5, "Tinggi", "High", "Kehutanan", "Forestry"),
                crop("Tanaman Punak", "Punak Tree", CropCategory.PLANTATION, 5, "Tinggi", "High", "Kehutanan", "Forestry"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 4, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Tomat", "Tomato", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "65–80 hari", "65–80 days"),
                crop("Ubi Jalar", "Sweet Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days")
            )
        ),

        SoilProfile(
            key = "liat",
            name = t("Tanah Liat", "Clay Soil"),
            scientificName = "Vertisol / Heavy Clay",
            subtitle = t("Partikel super halus • Kaya mineral, butuh aerasi", "Ultra-fine particles • Nutrient-retentive, needs aeration"),
            description = t(
                "Tersusun atas partikel mineral lempung berukuran sangat halus dan rapat. Mampu mengikat air serta kation hara sangat kuat, tetapi lengket saat basah dan mengeras saat kering sehingga membutuhkan pembenah struktur organik dan drainase.",
                "Composed of ultra-fine clay minerals that strongly bind water and nutrients. Sticky when wet and compact when dry—unlocks strong productivity once aerated with organic compost and raised beds."
            ),
            fertilityTier = FertilityTier.MODERATE,
            fertilityScore = 70,
            phMin = 5.8f,
            phMax = 7.4f,
            idealMoistureMin = 35,
            idealMoistureMax = 55,
            texture = t("Liat halus & plastis", "Fine plastic clay"),
            drainage = t("Lambat (mudah menggenang)", "Slow (prone to ponding)"),
            waterRetention = t("Sangat tinggi", "Very high"),
            organicMatter = t("Sedang (2–4%)", "Moderate (2–4%)"),
            nitrogen = NutrientRating.MODERATE,
            phosphorus = NutrientRating.MODERATE,
            potassium = NutrientRating.HIGH,
            bufferCapacity = 1.8f,
            regions = t("Jawa Tengah, Jawa Timur, Sulawesi Selatan, NTB", "Central & East Java, South Sulawesi, NTB"),
            primarySwatchHex = 0xFF7B6756,
            secondarySwatchHex = 0xFFA28D7B,
            treatmentPlan = listOf(
                t("Campurkan kompos kasar, sekam bakar, atau pasir halus untuk memecah kepadatan liat.", "Blend coarse compost and charred rice husks to open pore space and boost aeration."),
                t("Buat bedengan tinggi (25–35 cm) agar zona perakaran tidak terendam air hujan.", "Build raised planting beds (25–35 cm) to prevent root rot during heavy rain."),
                t("Jangan mengolah tanah liat saat terlalu basah karena memicu pemadatan permanen.", "Avoid tilling wet clay—work only at friable moisture to prevent compaction."),
                t("Tambahkan gypsum pertanian bila tanah liat terlalu lengket/padat.", "Apply agricultural gypsum to flocculate dense clay aggregates without altering pH.")
            ),
            crops = listOf(
                crop("Aster", "Aster", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "60–80 hari", "60–80 days"),
                crop("Bunga Bakung", "Lily / Crinum", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "70–90 hari", "70–90 days"),
                crop("Bunga Lili", "Lily", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Coneflower", "Coneflower (Echinacea)", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "80–100 hari", "80–100 days"),
                crop("Cup Plant", "Cup Plant", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "90–120 hari", "90–120 days"),
                crop("Daylily", "Daylily", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "70–90 hari", "70–90 days"),
                crop("Geranium", "Geranium", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "60–80 hari", "60–80 days"),
                crop("Goldenrod", "Goldenrod", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "80–100 hari", "80–100 days"),
                crop("Hosta", "Hosta", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "60–90 hari", "60–90 days"),
                crop("Ironweed", "Ironweed", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Kayu Putih", "Cajeput / Eucalyptus", CropCategory.PLANTATION, 5, "Rendah", "Low", "2–3 tahun", "2–3 years"),
                crop("Kentang", "Potato", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Mawar", "Rose", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "60–75 hari", "60–75 days"),
                crop("Pakis", "Fern", CropCategory.HERB_ORNAMENTAL, 5, "Tinggi", "High", "45–60 hari", "45–60 days"),
                crop("Rumput Bunga Matahari", "Sunflower / Compass Plant", CropCategory.HERB_ORNAMENTAL, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Sage Russia", "Russian Sage", CropCategory.HERB_ORNAMENTAL, 4, "Rendah", "Low", "70–90 hari", "70–90 days"),
                crop("Stroberi", "Strawberry", CropCategory.FRUIT, 4, "Sedang", "Moderate", "60–80 hari", "60–80 days"),
                crop("Switchgrass", "Switchgrass", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "90–120 hari", "90–120 days"),
                crop("Tanaman Lilac", "Lilac", CropCategory.HERB_ORNAMENTAL, 4, "Sedang", "Moderate", "1–2 tahun", "1–2 years"),
                crop("Teki Tahunan", "Perennial Sedge", CropCategory.HERB_ORNAMENTAL, 5, "Tinggi", "High", "60–80 hari", "60–80 days")
            )
        ),

        SoilProfile(
            key = "kapur",
            name = t("Tanah Kapur", "Limestone Soil (Rendzina)"),
            scientificName = "Calcisol / Rendzina",
            subtitle = t("pH basa (tinggi kalsium) • Ideal untuk jati & palawija", "Alkaline calcium-rich • Suited for teak & resilient crops"),
            description = t(
                "Terbentuk dari pelapukan batuan kapur/karst dengan kandungan kalsium karbonat (CaCO₃) tinggi sehingga pH cenderung basa (7.2–8.4). Miskin unsur organik dan fosfor tersedia, namun sangat baik untuk hutan jati dan buah toleran kapur.",
                "Weathered from karst and limestone bedrock with abundant calcium carbonate (pH 7.2–8.4). Low organic matter and micronutrient availability, yet ideal for teak forestry and lime-tolerant orchard crops."
            ),
            fertilityTier = FertilityTier.CHALLENGING,
            fertilityScore = 54,
            phMin = 7.2f,
            phMax = 8.4f,
            idealMoistureMin = 30,
            idealMoistureMax = 55,
            texture = t("Berbatu kapur hingga lempung dangkal", "Calcareous stony to shallow loam"),
            drainage = t("Cepat (karst berpori)", "Rapid (porous karst)"),
            waterRetention = t("Rendah", "Low"),
            organicMatter = t("Rendah (<1.5%)", "Low (<1.5%)"),
            nitrogen = NutrientRating.LOW,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.MODERATE,
            bufferCapacity = 1.6f,
            regions = t("Gunungkidul, Madura, Jawa Timur bagian selatan, NTT, Sulawesi Selatan", "Gunungkidul, Madura, Southern East Java, East Nusa Tenggara"),
            primarySwatchHex = 0xFFB8B09E,
            secondarySwatchHex = 0xFFD4CEBF,
            treatmentPlan = listOf(
                t("Gunakan pupuk bersifat masam (ZA / Amonium Sulfat) atau belerang unsur untuk menurunkan pH.", "Apply acidifying nitrogen (Ammonium Sulfate) or elemental sulfur to gently lower pH."),
                t("Berikan kompos/pupuk kandang dosis tinggi pada lubang tanam untuk membentuk zona akar subur.", "Fill planting pits generously with compost to establish a fertile micro-rhizosphere."),
                t("Semprot pupuk daun Fe & Zn kelat untuk mencegah klorosis daun akibat pH basa.", "Apply chelated Fe and Zn foliar feeds to prevent alkaline-induced leaf chlorosis."),
                t("Bangun embung kecil atau mulsa batu/jerami untuk menampung air hujan di kawasan karst.", "Use rainwater harvesting basins and mulching to retain scarce karst moisture.")
            ),
            crops = listOf(
                crop("Apel", "Apple", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Dril / Sawi Liar", "Wild Mustard / Drill", CropCategory.VEGETABLE, 4, "Rendah", "Low", "40–55 hari", "40–55 days"),
                crop("Granado / Delima", "Pomegranate (Granado)", CropCategory.FRUIT, 5, "Rendah", "Low", "2–3 tahun", "2–3 years"),
                crop("Grapefruit", "Grapefruit", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Jagung", "Corn / Maize", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "90–105 hari", "90–105 days"),
                crop("Jambu Mete", "Cashew", CropCategory.PLANTATION, 5, "Rendah", "Low", "3–4 tahun", "3–4 years"),
                crop("Jati", "Teak", CropCategory.PLANTATION, 5, "Rendah", "Low", "Kehutanan", "Forestry"),
                crop("Jeruk", "Citrus / Orange", CropCategory.FRUIT, 4, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Jujube / Bidara", "Jujube", CropCategory.FRUIT, 5, "Rendah", "Low", "2–3 tahun", "2–3 years"),
                crop("Kedelai", "Soybean", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "80–90 hari", "80–90 days"),
                crop("Kentang", "Potato", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Lemon", "Lemon", CropCategory.FRUIT, 4, "Sedang", "Moderate", "2–3 tahun", "2–3 years"),
                crop("Mentimun", "Cucumber", CropCategory.VEGETABLE, 4, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Oyong", "Luffa / Ridge Gourd", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "50–65 hari", "50–65 days"),
                crop("Pir", "Pear", CropCategory.FRUIT, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Pisang", "Banana", CropCategory.FRUIT, 4, "Tinggi", "High", "9–12 bulan", "9–12 months"),
                crop("Prem / Ara (Higuera)", "Fig / Plum", CropCategory.FRUIT, 5, "Rendah", "Low", "2–3 tahun", "2–3 years"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Ubi Jalar", "Sweet Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        ),

        SoilProfile(
            key = "litosol",
            name = t("Tanah Litosol", "Lithosol Soil"),
            scientificName = "Leptosol / Shallow Rocky Soil",
            subtitle = t("Lapisan dangkal berbatu • Ideal untuk tanaman berakar tangguh", "Shallow rocky profile • Suited for hardy crops"),
            description = t(
                "Terbentuk dari pelapukan batuan beku dan sedimen keras yang belum sempurna sehingga lapisan tanahnya tipis dan bercampur kerikil. Cocok untuk tanaman tahan kekeringan, rumput pakan, serta komoditas palawija dan perkebunan lereng.",
                "Shallow rocky soil from partially weathered igneous and sedimentary parent rock. Thin topsoil profile requires erosion control and organic enrichment, performing well with drought-hardy crops and agroforestry."
            ),
            fertilityTier = FertilityTier.CHALLENGING,
            fertilityScore = 52,
            phMin = 5.5f,
            phMax = 7.0f,
            idealMoistureMin = 30,
            idealMoistureMax = 55,
            texture = t("Berbatu & berkerikil dangkal", "Stony & shallow gravelly"),
            drainage = t("Sangat cepat", "Very rapid"),
            waterRetention = t("Rendah", "Low"),
            organicMatter = t("Rendah (<1.5%)", "Low (<1.5%)"),
            nitrogen = NutrientRating.LOW,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.MODERATE,
            bufferCapacity = 0.9f,
            regions = t("Jawa Tengah, Jawa Timur, Madura, Nusa Tenggara, Maluku, Sumatra", "Central & East Java, Nusa Tenggara, Maluku, Sumatra ridges"),
            primarySwatchHex = 0xFF6E655E,
            secondarySwatchHex = 0xFF968C83,
            treatmentPlan = listOf(
                t("Terapkan sistem lubang tanam biopori diisi kompos untuk memperdalam zona akar.", "Dig enriched compost planting pits to deepen effective rooting volume."),
                t("Gunakan teras batu (guludan) di lahan miring untuk menangkap sedimen subur.", "Build stone bunds along contours to trap fertile sediment and rainwater."),
                t("Kombinasikan agroforestri (jambu mete/kopi) dengan rumput penahan erosi.", "Combine hardy perennials (cashew/coffee) with erosion-controlling grass strips."),
                t("Berikan pupuk organik padat dan pupuk cair berkala saat musim hujan.", "Apply solid compost at planting and liquid nutrients during rainy windows.")
            ),
            crops = listOf(
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Cokelat", "Cacao / Cocoa", CropCategory.PLANTATION, 4, "Tinggi", "High", "3–4 tahun", "3–4 years"),
                crop("Jambu Mete", "Cashew", CropCategory.PLANTATION, 5, "Rendah", "Low", "3–4 tahun", "3–4 years"),
                crop("Karet", "Rubber", CropCategory.PLANTATION, 4, "Tinggi", "High", "5–6 tahun", "5–6 years"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kentang", "Potato", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Ketela", "Cassava / Sweet Root", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "7–9 bulan", "7–9 months"),
                crop("Kopi", "Coffee", CropCategory.PLANTATION, 4, "Sedang", "Moderate", "3–4 tahun", "3–4 years"),
                crop("Kubis", "Cabbage", CropCategory.VEGETABLE, 4, "Tinggi", "High", "70–90 hari", "70–90 days"),
                crop("Lobak", "Radish", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Mentimun", "Cucumber", CropCategory.VEGETABLE, 4, "Tinggi", "High", "40–50 hari", "40–50 days"),
                crop("Padi", "Upland Rice", CropCategory.GRAIN_STAPLE, 4, "Tinggi", "High", "110–125 hari", "110–125 days"),
                crop("Rumput Tanah / Pakan", "Forage Grass", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "40–50 hari", "40–50 days"),
                crop("Sawi", "Mustard Greens", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "30–40 hari", "30–40 days"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Talas", "Taro", CropCategory.GRAIN_STAPLE, 4, "Tinggi", "High", "6–8 bulan", "6–8 months"),
                crop("Tebu", "Sugarcane", CropCategory.PLANTATION, 4, "Tinggi", "High", "10–12 bulan", "10–12 months"),
                crop("Terong", "Eggplant", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "70–85 hari", "70–85 days"),
                crop("Ubi Jalar", "Sweet Potato", CropCategory.GRAIN_STAPLE, 5, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        ),

        SoilProfile(
            key = "pasir",
            name = t("Tanah Pasir", "Sandy Soil"),
            scientificName = "Arenosol / Coastal Sand",
            subtitle = t("Drainase ekstra cepat • Ideal untuk umbi & buah tropis kering", "Ultra-fast drainage • Great for root & arid-tolerant crops"),
            description = t(
                "Didominasi butiran pasir berukuran besar dengan pori makro yang sangat longgar. Tidak pernah tergenang air dan cepat menghangat, namun rendah kapasitas menahan air serta unsur hara—sangat responsif terhadap kompos, biochar, dan irigasi tetes.",
                "Dominated by coarse sand grains with wide macropores. Never waterlogs and warms rapidly, though low in water and nutrient retention—responds dramatically to compost, biochar, and drip irrigation."
            ),
            fertilityTier = FertilityTier.CHALLENGING,
            fertilityScore = 50,
            phMin = 5.5f,
            phMax = 7.2f,
            idealMoistureMin = 25,
            idealMoistureMax = 50,
            texture = t("Pasir kasar lepas", "Loose coarse sand"),
            drainage = t("Ekstrem cepat", "Excessively rapid"),
            waterRetention = t("Sangat rendah", "Very low"),
            organicMatter = t("Sangat rendah (<1%)", "Very low (<1%)"),
            nitrogen = NutrientRating.LOW,
            phosphorus = NutrientRating.LOW,
            potassium = NutrientRating.LOW,
            bufferCapacity = 0.65f,
            regions = t("Pesisir pantai selatan Jawa, Bali, Lombok, Bangka Belitung", "Southern Java coast, Bali, Lombok, Bangka Belitung"),
            primarySwatchHex = 0xFFC5A879,
            secondarySwatchHex = 0xFFDFC8A0,
            treatmentPlan = listOf(
                t("Campurkan biochar, kompos matang, dan sedikit tanah lempung (3:1) di area tanam.", "Blend biochar, mature compost, and clay loam into beds to multiply water storage."),
                t("Pasang irigasi tetes atau penyiraman pagi & sore untuk menjaga kelembaban zona akar.", "Use morning/evening drip irrigation to maintain steady rhizosphere moisture."),
                t("Gunakan mulsa organik tebal atau tanaman penutup untuk melindungi dari angin & panas.", "Apply thick mulch or windbreak cover crops against coastal wind and heat."),
                t("Gunakan pupuk lepas lambat (slow-release) atau fertigasi dosis rendah yang sering.", "Feed via slow-release fertilizers or frequent low-dose fertigation.")
            ),
            crops = listOf(
                crop("Bawang Merah", "Shallot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "60–70 hari", "60–70 days"),
                crop("Bawang Putih", "Garlic", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "100–120 hari", "100–120 days"),
                crop("Bit", "Beetroot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "55–70 hari", "55–70 days"),
                crop("Buah Naga", "Dragon Fruit", CropCategory.FRUIT, 5, "Rendah", "Low", "12–18 bulan", "12–18 months"),
                crop("Bunga Katang", "Beach Morning Glory", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "45–60 hari", "45–60 days"),
                crop("Bunga Mahkota Duri", "Crown of Thorns", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "60–90 hari", "60–90 days"),
                crop("Cabai", "Chili Pepper", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "75–90 hari", "75–90 days"),
                crop("Kacang Panjang", "Yardlong Bean", CropCategory.VEGETABLE, 4, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Kaktus", "Cactus", CropCategory.HERB_ORNAMENTAL, 5, "Sangat rendah", "Very low", "Perennial", "Perennial"),
                crop("Kelapa", "Coconut", CropCategory.PLANTATION, 5, "Sedang", "Moderate", "4–6 tahun", "4–6 years"),
                crop("Kentang", "Potato", CropCategory.GRAIN_STAPLE, 4, "Sedang", "Moderate", "90–110 hari", "90–110 days"),
                crop("Kurma", "Date Palm", CropCategory.FRUIT, 5, "Rendah", "Low", "4–6 tahun", "4–6 years"),
                crop("Lidah Buaya", "Aloe Vera", CropCategory.HERB_ORNAMENTAL, 5, "Rendah", "Low", "6–8 bulan", "6–8 months"),
                crop("Lidah Mertua", "Snake Plant", CropCategory.HERB_ORNAMENTAL, 5, "Sangat rendah", "Very low", "Perennial", "Perennial"),
                crop("Lobak", "Radish", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "45–60 hari", "45–60 days"),
                crop("Pakis", "Fern", CropCategory.HERB_ORNAMENTAL, 3, "Tinggi", "High", "45–60 hari", "45–60 days"),
                crop("Peperomia Hijau", "Green Peperomia", CropCategory.HERB_ORNAMENTAL, 4, "Rendah", "Low", "Perennial", "Perennial"),
                crop("Singkong", "Cassava", CropCategory.GRAIN_STAPLE, 5, "Rendah", "Low", "8–10 bulan", "8–10 months"),
                crop("Tanaman Giok", "Jade Plant", CropCategory.HERB_ORNAMENTAL, 5, "Sangat rendah", "Very low", "Perennial", "Perennial"),
                crop("Wortel", "Carrot", CropCategory.VEGETABLE, 5, "Sedang", "Moderate", "85–100 hari", "85–100 days")
            )
        )
    )

    private val byKey: Map<String, SoilProfile> = allSoils.associateBy { it.key.lowercase() }

    fun findByKey(rawKey: String): SoilProfile {
        val cleaned = rawKey.trim().lowercase()
        byKey[cleaned]?.let { return it }
        return allSoils.firstOrNull { cleaned.contains(it.key) } ?: allSoils.first()
    }
}
