package com.github.user.soilitouraplication.domain

import com.github.user.soilitouraplication.data.model.BilingualText
import com.github.user.soilitouraplication.data.model.NutrientRating
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.model.SoilProfile
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class CropAgronomyPreset(
    val id: String,
    val name: BilingualText,
    val nKgPerHa: Double,
    val p2o5KgPerHa: Double,
    val k2oKgPerHa: Double,
    val compostTonPerHa: Double,
    val kcWaterFactor: Double,
    val defaultRowSpacingCm: Int,
    val defaultPlantSpacingCm: Int,
    val expectedYieldTonPerHa: Double
)

data class FertilizerPlan(
    val ureaKg: Double,       // 46% N
    val sp36Kg: Double,       // 36% P2O5
    val kclKg: Double,        // 60% K2O
    val compostKg: Double,
    val basalNPercent: Int,
    val topDress1NPercent: Int,
    val topDress2NPercent: Int
)

data class PhAmendmentPlan(
    val actionType: PhActionType,
    val materialName: BilingualText,
    val totalKg: Double,
    val kgPerSquareMeter: Double,
    val deltaPh: Float,
    val advice: BilingualText
)

enum class PhActionType {
    RAISE_WITH_DOLOMITE,
    LOWER_WITH_SULFUR,
    OPTIMAL_NO_CHANGE
}

data class IrrigationPlan(
    val dailyMm: Double,
    val dailyLitersTotal: Double,
    val intervalDays: Int,
    val litersPerEvent: Double,
    val urgency: SoilConditionStatus,
    val advice: BilingualText
)

data class PlantingPlan(
    val totalPlants: Int,
    val seedlingsWithBuffer: Int,
    val plantsPerHectare: Int,
    val estimatedYieldKg: Double
)

/**
 * Pure, deterministic precision-agronomy engines powering SoilIt's Calculator Suite
 * and IoT Soil Telemetry evaluator.
 */
object AgronomicCalculator {

    private fun t(id: String, en: String) = BilingualText(id, en)

    val cropPresets: List<CropAgronomyPreset> = listOf(
        CropAgronomyPreset("padi", t("Padi Sawah", "Lowland Rice"), 115.0, 50.0, 60.0, 4.0, 1.15, 25, 25, 6.2),
        CropAgronomyPreset("cabai", t("Cabai Merah", "Red Chili"), 140.0, 90.0, 130.0, 12.0, 1.05, 60, 50, 14.0),
        CropAgronomyPreset("jagung", t("Jagung Hibrida", "Hybrid Corn"), 135.0, 65.0, 65.0, 5.0, 1.0, 75, 25, 8.5),
        CropAgronomyPreset("tomat", t("Tomat", "Tomato"), 130.0, 85.0, 140.0, 12.0, 1.1, 60, 50, 28.0),
        CropAgronomyPreset("bawang_merah", t("Bawang Merah", "Shallot"), 120.0, 75.0, 100.0, 10.0, 0.95, 20, 15, 12.5),
        CropAgronomyPreset("kentang", t("Kentang", "Potato"), 150.0, 110.0, 160.0, 15.0, 1.1, 70, 30, 22.0),
        CropAgronomyPreset("singkong", t("Singkong", "Cassava"), 90.0, 45.0, 100.0, 6.0, 0.75, 100, 80, 25.0),
        CropAgronomyPreset("kopi", t("Kopi", "Coffee"), 120.0, 50.0, 120.0, 8.0, 0.95, 250, 250, 1.8),
        CropAgronomyPreset("nanas", t("Nanas", "Pineapple"), 110.0, 40.0, 140.0, 8.0, 0.65, 90, 40, 35.0),
        CropAgronomyPreset("sawi", t("Sawi / Sayuran Daun", "Leafy Greens"), 95.0, 45.0, 70.0, 10.0, 0.95, 25, 20, 16.0)
    )

    private fun nutrientMultiplier(rating: NutrientRating): Double = when (rating) {
        NutrientRating.LOW -> 1.25
        NutrientRating.MODERATE -> 1.0
        NutrientRating.HIGH -> 0.72
    }

    /**
     * Computes commercial Urea (46% N), SP-36 (36% P2O5), KCl (60% K2O), and organic compost dosages
     * adjusted by the soil's native NPK fertility baseline.
     */
    fun calculateFertilizer(
        soil: SoilProfile,
        crop: CropAgronomyPreset,
        areaSquareMeters: Double
    ): FertilizerPlan {
        val safeAreaHa = max(1.0, areaSquareMeters) / 10_000.0
        val neededN = crop.nKgPerHa * nutrientMultiplier(soil.nitrogen) * safeAreaHa
        val neededP = crop.p2o5KgPerHa * nutrientMultiplier(soil.phosphorus) * safeAreaHa
        val neededK = crop.k2oKgPerHa * nutrientMultiplier(soil.potassium) * safeAreaHa

        val organicBoost = when (soil.fertilityScore) {
            in 0..59 -> 1.35
            in 60..79 -> 1.1
            else -> 0.85
        }
        val compostKg = crop.compostTonPerHa * 1000.0 * organicBoost * safeAreaHa

        return FertilizerPlan(
            ureaKg = neededN / 0.46,
            sp36Kg = neededP / 0.36,
            kclKg = neededK / 0.60,
            compostKg = compostKg,
            basalNPercent = 40,
            topDress1NPercent = 30,
            topDress2NPercent = 30
        )
    }

    /**
     * Computes Dolomite Lime (to raise acidic soil pH) or Elemental Sulfur (to lower alkaline pH)
     * scaled by the soil's buffer capacity (peat & clay need ~2x more amendment per pH unit than sand).
     */
    fun calculatePhAmendment(
        soil: SoilProfile,
        currentPh: Float,
        targetPh: Float,
        areaSquareMeters: Double
    ): PhAmendmentPlan {
        val safeArea = max(1.0, areaSquareMeters)
        val delta = targetPh - currentPh

        if (abs(delta) < 0.15f) {
            return PhAmendmentPlan(
                actionType = PhActionType.OPTIMAL_NO_CHANGE,
                materialName = t("Tidak Perlu Amelioran", "No Amendment Needed"),
                totalKg = 0.0,
                kgPerSquareMeter = 0.0,
                deltaPh = delta,
                advice = t(
                    "pH tanah Anda sudah sangat dekat dengan target ideal. Fokuskan pada pemberian kompos rutin untuk menjaga kestabilan pH.",
                    "Your soil pH is already within the ideal target range. Maintain pH stability with seasonal compost applications."
                )
            )
        }

        return if (delta > 0f) {
            // Base ~0.22 kg dolomite / m² per 1.0 pH rise * soil buffer capacity
            val kgPerM2 = 0.22 * delta * soil.bufferCapacity
            val totalKg = kgPerM2 * safeArea
            PhAmendmentPlan(
                actionType = PhActionType.RAISE_WITH_DOLOMITE,
                materialName = t("Kapur Dolomit (CaMg(CO₃)₂)", "Dolomite Lime (CaMg(CO₃)₂)"),
                totalKg = totalKg,
                kgPerSquareMeter = kgPerM2,
                deltaPh = delta,
                advice = t(
                    "Tebarkan dolomit merata dan campurkan ke lapisan olah (15–20 cm) minimal 14 hari sebelum tanam agar reaksi penetralan optimal.",
                    "Broadcast dolomite evenly and incorporate into the top 15–20 cm at least 14 days prior to planting for full neutralization."
                )
            )
        } else {
            // Elemental sulfur ~0.075 kg / m² per 1.0 pH drop * buffer capacity
            val kgPerM2 = 0.075 * abs(delta) * soil.bufferCapacity
            val totalKg = kgPerM2 * safeArea
            PhAmendmentPlan(
                actionType = PhActionType.LOWER_WITH_SULFUR,
                materialName = t("Belerang Unsur / Pupuk ZA", "Elemental Sulfur / Ammonium Sulfate"),
                totalKg = totalKg,
                kgPerSquareMeter = kgPerM2,
                deltaPh = delta,
                advice = t(
                    "Aplikasikan belerang secara bertahap bersama bahan organik (kompos) 3–4 minggu sebelum tanam agar mikroba tanah mengoksidasi belerang dengan aman.",
                    "Incorporate elemental sulfur gradually alongside organic compost 3–4 weeks ahead of planting for safe microbial acidification."
                )
            )
        }
    }

    /**
     * Computes daily irrigation volume (Liters/day) and recommended watering interval from
     * soil moisture %, ambient/soil temperature °C, crop Kc, and soil water-retention characteristics.
     */
    fun calculateIrrigation(
        soil: SoilProfile,
        crop: CropAgronomyPreset,
        currentMoisturePercent: Float,
        temperatureCelsius: Float,
        areaSquareMeters: Double
    ): IrrigationPlan {
        val safeArea = max(1.0, areaSquareMeters)
        val clampedMoisture = currentMoisturePercent.coerceIn(0f, 100f)

        // Base tropical reference ET0 (~3.5 to 6.5 mm/day driven by temperature)
        val et0Mm = (2.2 + max(0f, temperatureCelsius - 14f) * 0.19).coerceIn(2.0, 7.5)
        val cropEtcMm = et0Mm * crop.kcWaterFactor

        // Deficit scaling relative to soil's ideal moisture band
        val moistureFactor = when {
            clampedMoisture < soil.idealMoistureMin -> 1.35
            clampedMoisture > soil.idealMoistureMax -> 0.25
            else -> 0.85
        }

        val dailyMm = (cropEtcMm * moistureFactor).coerceIn(0.8, 10.5)
        // 1 mm rainfall/irrigation over 1 m² == 1 Liter
        val dailyLiters = dailyMm * safeArea

        val intervalDays = when {
            soil.bufferCapacity <= 0.9f -> 1 // Sandy / Regosol / Lithosol: frequent light watering
            clampedMoisture < soil.idealMoistureMin -> 1
            soil.bufferCapacity >= 1.7f -> 3 // Clay / Peat retains longer
            else -> 2
        }

        val urgency = evaluateIotCondition(temperatureCelsius, clampedMoisture)
        val advice = when {
            clampedMoisture < soil.idealMoistureMin -> t(
                "Kelembaban di bawah batas ideal (${soil.idealMoistureMin}%). Segera siram pagi/sore dan tambahkan mulsa penahan penguapan.",
                "Moisture is below ideal (${soil.idealMoistureMin}%). Irrigate at dawn/dusk immediately and mulch to curb evaporation."
            )
            clampedMoisture > soil.idealMoistureMax -> t(
                "Tanah sangat lembap/jenuh (>${soil.idealMoistureMax}%). Tunda penyiraman dan pastikan parit drainase mengalir lancar.",
                "Soil is saturated (>${soil.idealMoistureMax}%). Pause irrigation and verify drainage channels are open."
            )
            else -> t(
                "Kelembaban berada di zona optimal (${soil.idealMoistureMin}–${soil.idealMoistureMax}%). Pertahankan jadwal irigasi berkala setiap $intervalDays hari.",
                "Moisture is right inside the optimal band (${soil.idealMoistureMin}–${soil.idealMoistureMax}%). Keep steady watering every $intervalDays day(s)."
            )
        }

        return IrrigationPlan(
            dailyMm = dailyMm,
            dailyLitersTotal = dailyLiters,
            intervalDays = intervalDays,
            litersPerEvent = dailyLiters * intervalDays,
            urgency = urgency,
            advice = advice
        )
    }

    /**
     * Computes plant population, +10% replanting seedling buffer, and projected harvest weight.
     */
    fun calculatePlanting(
        crop: CropAgronomyPreset,
        areaSquareMeters: Double,
        rowSpacingCm: Int,
        plantSpacingCm: Int
    ): PlantingPlan {
        val safeArea = max(1.0, areaSquareMeters)
        val rowM = max(10, rowSpacingCm) / 100.0
        val plantM = max(10, plantSpacingCm) / 100.0
        val areaPerPlant = rowM * plantM
        val totalPlants = max(1, (safeArea / areaPerPlant).toInt())
        val buffer = (totalPlants * 1.10).roundToInt()
        val perHa = (10_000.0 / areaPerPlant).toInt()
        val yieldKg = (safeArea / 10_000.0) * crop.expectedYieldTonPerHa * 1000.0

        return PlantingPlan(
            totalPlants = totalPlants,
            seedlingsWithBuffer = buffer,
            plantsPerHectare = perHa,
            estimatedYieldKg = yieldKg
        )
    }

    /**
     * Corrected SoilIt IoT condition classifier (fixes the impossible `&&` range check in legacy Arduino code):
     * - Optimal Temp: 11..30 °C
     * - Optimal Moisture: 20..60 %
     * Both in range -> GOOD, one out of range -> AVERAGE, both out of range -> BAD.
     */
    fun evaluateIotCondition(temperatureCelsius: Float, moisturePercent: Float): SoilConditionStatus {
        val tempOk = temperatureCelsius in 11f..30f
        val moistureOk = moisturePercent in 20f..60f
        return when {
            tempOk && moistureOk -> SoilConditionStatus.GOOD
            tempOk || moistureOk -> SoilConditionStatus.AVERAGE
            else -> SoilConditionStatus.BAD
        }
    }

    fun iotFieldAdvice(temperatureCelsius: Float, moisturePercent: Float): BilingualText {
        val status = evaluateIotCondition(temperatureCelsius, moisturePercent)
        return when (status) {
            SoilConditionStatus.GOOD -> t(
                "Kondisi mikroklimat tanah ideal (suhu 11–30°C & kelembaban 20–60%). Tanaman dapat menyerap hara secara optimal.",
                "Root-zone microclimate is optimal (11–30°C & 20–60% moisture). Nutrient uptake efficiency is at peak."
            )
            SoilConditionStatus.AVERAGE -> when {
                moisturePercent < 20f -> t(
                    "Tanah mulai kering (${moisturePercent.roundToInt()}%). Jadwalkan penyiraman segera agar tanaman tidak stres air.",
                    "Soil is drying out (${moisturePercent.roundToInt()}%). Schedule watering soon to avoid moisture stress."
                )
                moisturePercent > 60f -> t(
                    "Kelembaban terlalu tinggi (${moisturePercent.roundToInt()}%). Periksa drainase agar akar tidak kekurangan oksigen.",
                    "Soil moisture is high (${moisturePercent.roundToInt()}%). Check drainage to prevent root hypoxia."
                )
                else -> t(
                    "Suhu tanah di luar rentang ideal (${"%.1f".format(temperatureCelsius)}°C). Tambahkan mulsa organik untuk menstabilkan suhu permukaan.",
                    "Soil temperature is outside ideal range (${"%.1f".format(temperatureCelsius)}°C). Add organic mulch to buffer root temperatures."
                )
            }
            SoilConditionStatus.BAD -> t(
                "Kondisi tanah kritis! Suhu & kelembaban keduanya di luar batas aman. Segera lakukan irigasi korektif dan penaungan/mulsa.",
                "Critical soil stress! Both temperature and moisture are out of bounds. Trigger corrective irrigation and shade/mulching immediately."
            )
            SoilConditionStatus.UNKNOWN -> t(
                "Hubungkan sensor IoT atau aktifkan mode simulator untuk memantau kondisi tanah.",
                "Connect an IoT probe or switch to Simulator mode to monitor field telemetry."
            )
        }
    }
}
