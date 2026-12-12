package com.github.user.soilitouraplication.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.github.user.soilitouraplication.data.model.BilingualText
import kotlin.random.Random

data class SoilDemoSample(
    val id: String,
    val label: BilingualText,
    val baseColor: Int,
    val secondaryColor: Int,
    val speckleColor: Int,
    val grainDensity: Int,
    val seed: Int
)

/**
 * Generates textured synthetic macro soil swatches so users (and emulator testers)
 * can immediately test SoilIt's real MobileNetV2 TFLite model even indoors without soil nearby.
 */
object SampleSoilGenerator {

    val samples: List<SoilDemoSample> = listOf(
        SoilDemoSample(
            id = "vulkanik_sample",
            label = BilingualText("Sampel Vulkanik Gelap", "Dark Volcanic Sample"),
            baseColor = Color.rgb(42, 36, 32),
            secondaryColor = Color.rgb(68, 58, 50),
            speckleColor = Color.rgb(92, 82, 72),
            grainDensity = 950,
            seed = 101
        ),
        SoilDemoSample(
            id = "laterit_sample",
            label = BilingualText("Sampel Laterit Merah", "Red Laterite Sample"),
            baseColor = Color.rgb(154, 72, 42),
            secondaryColor = Color.rgb(122, 54, 30),
            speckleColor = Color.rgb(189, 108, 72),
            grainDensity = 850,
            seed = 202
        ),
        SoilDemoSample(
            id = "pasir_sample",
            label = BilingualText("Sampel Pasir Pesisir", "Coastal Sand Sample"),
            baseColor = Color.rgb(196, 171, 132),
            secondaryColor = Color.rgb(168, 144, 108),
            speckleColor = Color.rgb(225, 206, 172),
            grainDensity = 1200,
            seed = 303
        ),
        SoilDemoSample(
            id = "humus_sample",
            label = BilingualText("Sampel Humus Hutan", "Forest Humus Sample"),
            baseColor = Color.rgb(54, 41, 29),
            secondaryColor = Color.rgb(86, 67, 46),
            speckleColor = Color.rgb(34, 24, 18),
            grainDensity = 1050,
            seed = 404
        ),
        SoilDemoSample(
            id = "kapur_sample",
            label = BilingualText("Sampel Kapur Karst", "Limestone Karst Sample"),
            baseColor = Color.rgb(190, 183, 165),
            secondaryColor = Color.rgb(156, 149, 134),
            speckleColor = Color.rgb(224, 220, 208),
            grainDensity = 780,
            seed = 505
        ),
        SoilDemoSample(
            id = "gambut_sample",
            label = BilingualText("Sampel Gambut Rawa", "Peatland Sample"),
            baseColor = Color.rgb(66, 44, 28),
            secondaryColor = Color.rgb(98, 66, 40),
            speckleColor = Color.rgb(42, 26, 16),
            grainDensity = 1100,
            seed = 606
        )
    )

    fun generateBitmap(sample: SoilDemoSample, size: Int = 384): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(sample.baseColor)
        val rng = Random(sample.seed)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Coarse clods & soil aggregates
        repeat(160) {
            paint.color = adjustColor(sample.secondaryColor, rng.nextInt(-22, 22))
            paint.alpha = rng.nextInt(90, 210)
            val cx = rng.nextFloat() * size
            val cy = rng.nextFloat() * size
            val rx = rng.nextFloat() * 24f + 6f
            val ry = rng.nextFloat() * 18f + 5f
            canvas.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, paint)
        }

        // Fine mineral grains & organic speckles
        repeat(sample.grainDensity) {
            paint.color = adjustColor(
                if (rng.nextBoolean()) sample.speckleColor else sample.baseColor,
                rng.nextInt(-28, 28)
            )
            paint.alpha = rng.nextInt(120, 255)
            val x = rng.nextFloat() * size
            val y = rng.nextFloat() * size
            val r = rng.nextFloat() * 4.5f + 1.2f
            canvas.drawCircle(x, y, r, paint)
        }

        return bitmap
    }

    private fun adjustColor(color: Int, delta: Int): Int {
        val r = (Color.red(color) + delta).coerceIn(0, 255)
        val g = (Color.green(color) + delta).coerceIn(0, 255)
        val b = (Color.blue(color) + delta).coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
