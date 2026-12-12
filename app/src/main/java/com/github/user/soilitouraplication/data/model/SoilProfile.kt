package com.github.user.soilitouraplication.data.model

import androidx.compose.runtime.Immutable

enum class FertilityTier {
    HIGH,
    MODERATE,
    CHALLENGING
}

enum class NutrientRating {
    LOW,
    MODERATE,
    HIGH
}

enum class CropCategory {
    ALL,
    VEGETABLE,
    FRUIT,
    GRAIN_STAPLE,
    PLANTATION,
    HERB_ORNAMENTAL
}

@Immutable
data class BilingualText(
    val id: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.INDONESIAN -> id
        AppLanguage.ENGLISH -> en
    }
}

@Immutable
data class CropRecommendation(
    val nameId: String,
    val nameEn: String,
    val category: CropCategory,
    val suitability: Int, // 1..5
    val waterNeed: BilingualText,
    val harvestCycle: BilingualText
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.INDONESIAN -> nameId
        AppLanguage.ENGLISH -> nameEn
    }
}

@Immutable
data class SoilProfile(
    val key: String, // matches labels.txt lowercase key (e.g., "vulkanik")
    val name: BilingualText,
    val scientificName: String,
    val subtitle: BilingualText,
    val description: BilingualText,
    val fertilityTier: FertilityTier,
    val fertilityScore: Int, // 0..100
    val phMin: Float,
    val phMax: Float,
    val idealMoistureMin: Int,
    val idealMoistureMax: Int,
    val texture: BilingualText,
    val drainage: BilingualText,
    val waterRetention: BilingualText,
    val organicMatter: BilingualText,
    val nitrogen: NutrientRating,
    val phosphorus: NutrientRating,
    val potassium: NutrientRating,
    val bufferCapacity: Float, // lime multiplier for pH calculator (0.6 sandy .. 2.2 peat/clay)
    val regions: BilingualText,
    val primarySwatchHex: Long,
    val secondarySwatchHex: Long,
    val treatmentPlan: List<BilingualText>,
    val crops: List<CropRecommendation>
) {
    val phMidpoint: Float get() = (phMin + phMax) / 2f
}
