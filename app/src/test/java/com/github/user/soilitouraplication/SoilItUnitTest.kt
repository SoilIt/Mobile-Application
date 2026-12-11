package com.github.user.soilitouraplication

import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.domain.PhActionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoilItUnitTest {

    @Test
    fun soilCatalog_containsAll11IndonesianClassesWith20CropsEach() {
        val expectedKeys = setOf(
            "aluvial", "gambut", "humus", "laterit", "litosol",
            "kapur", "liat", "organosol", "pasir", "regosol", "vulkanik"
        )
        assertEquals(11, SoilCatalog.allSoils.size)
        assertEquals(expectedKeys, SoilCatalog.allSoils.map { it.key }.toSet())
        SoilCatalog.allSoils.forEach { soil ->
            assertEquals("Soil ${soil.key} must have 20 curated crops", 20, soil.crops.size)
            assertTrue("pH range invalid for ${soil.key}", soil.phMin < soil.phMax)
            assertEquals(4, soil.treatmentPlan.size)
        }
    }

    @Test
    fun fertilizerCalculator_scalesWithFertilityAndArea() {
        val volcanic = SoilCatalog.findByKey("vulkanik")
        val sandy = SoilCatalog.findByKey("pasir")
        val chili = AgronomicCalculator.cropPresets.first { it.id == "cabai" }

        val planVolcanic = AgronomicCalculator.calculateFertilizer(volcanic, chili, 1000.0)
        val planSandy = AgronomicCalculator.calculateFertilizer(sandy, chili, 1000.0)

        assertTrue("Sandy soil should require more Urea than fertile Volcanic soil", planSandy.ureaKg > planVolcanic.ureaKg)
        assertTrue("Sandy soil should require more Compost", planSandy.compostKg > planVolcanic.compostKg)
        assertEquals(100, planVolcanic.basalNPercent + planVolcanic.topDress1NPercent + planVolcanic.topDress2NPercent)
    }

    @Test
    fun phCalculator_recommendsDolomiteForAcidicPeatAndSulfurForAlkalineLimestone() {
        val peat = SoilCatalog.findByKey("gambut")
        val lime = SoilCatalog.findByKey("kapur")

        val peatPlan = AgronomicCalculator.calculatePhAmendment(peat, currentPh = 4.2f, targetPh = 6.0f, areaSquareMeters = 1000.0)
        assertEquals(PhActionType.RAISE_WITH_DOLOMITE, peatPlan.actionType)
        assertTrue(peatPlan.totalKg > 500.0)

        val limestonePlan = AgronomicCalculator.calculatePhAmendment(lime, currentPh = 8.0f, targetPh = 6.5f, areaSquareMeters = 1000.0)
        assertEquals(PhActionType.LOWER_WITH_SULFUR, limestonePlan.actionType)
        assertTrue(limestonePlan.totalKg > 100.0)

        val optimalPlan = AgronomicCalculator.calculatePhAmendment(peat, currentPh = 6.5f, targetPh = 6.5f, areaSquareMeters = 1000.0)
        assertEquals(PhActionType.OPTIMAL_NO_CHANGE, optimalPlan.actionType)
        assertEquals(0.0, optimalPlan.totalKg, 0.001)
    }

    @Test
    fun iotConditionEvaluator_correctlyClassifiesGoodAverageBad() {
        assertEquals(SoilConditionStatus.GOOD, AgronomicCalculator.evaluateIotCondition(25.0f, 45.0f))
        assertEquals(SoilConditionStatus.AVERAGE, AgronomicCalculator.evaluateIotCondition(25.0f, 12.0f))
        assertEquals(SoilConditionStatus.AVERAGE, AgronomicCalculator.evaluateIotCondition(35.0f, 45.0f))
        assertEquals(SoilConditionStatus.BAD, AgronomicCalculator.evaluateIotCondition(36.0f, 10.0f))
    }

    @Test
    fun cloudInferenceParser_supportsMultipleSchemas() {
        val client = SoilItNetworkClient()

        val schemaA = """
            {
              "model_version": "2.1.0",
              "predictions": [
                {"label": "vulkanik", "confidence": 0.91},
                {"label": "humus", "confidence": 0.06}
              ]
            }
        """.trimIndent()
        val parsedA = client.parseCloudInferenceResponse(schemaA)
        assertEquals("2.1.0", parsedA.modelVersion)
        assertEquals("vulkanik", parsedA.predictions.first().soilKey)
        assertEquals(0.91f, parsedA.predictions.first().confidence, 0.001f)

        val schemaB = """
            {
              "data": {
                "version": "cloud-v3",
                "probabilities": {"laterit": 0.84, "pasir": 0.11}
              }
            }
        """.trimIndent()
        val parsedB = client.parseCloudInferenceResponse(schemaB)
        assertEquals("cloud-v3", parsedB.modelVersion)
        assertEquals("laterit", parsedB.predictions.first().soilKey)
    }
}
