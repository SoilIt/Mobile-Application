package com.github.user.soilitouraplication.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a clean, publication-grade A4 Soil Lab Report PDF using Android PdfDocument
 * and shares it safely via FileProvider (100% Scoped Storage compliant on Android 10–16).
 */
object PdfReportGenerator {

    private val gson = Gson()

    fun generateAndShare(
        context: Context,
        record: ScanRecord,
        language: AppLanguage
    ): Result<File> = runCatching {
        val file = generateReportFile(context, record, language)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                "SoilIt Lab Report — ${SoilCatalog.findByKey(record.soilKey).name.get(language)}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, if (language == AppLanguage.INDONESIAN) "Bagikan Laporan PDF" else "Share PDF Report")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        file
    }

    fun generateReportFile(
        context: Context,
        record: ScanRecord,
        language: AppLanguage
    ): File {
        val profile = SoilCatalog.findByKey(record.soilKey)
        val predictions: List<SoilPrediction> = runCatching {
            val type = object : TypeToken<List<SoilPrediction>>() {}.type
            gson.fromJson<List<SoilPrediction>>(record.topPredictionsJson, type)
        }.getOrNull().orEmpty()

        val pdf = PdfDocument()
        val pageWidth = 595 // A4 @ 72dpi
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val forest = Color.parseColor("#1F4E35")
        val earth = Color.parseColor("#8C5327")
        val cream = Color.parseColor("#F5F7F1")
        val ink = Color.parseColor("#17211B")
        val muted = Color.parseColor("#546358")
        val border = Color.parseColor("#D5DEC9")

        // Background
        canvas.drawColor(Color.WHITE)

        // Header Banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = forest }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5EBC4")
            textSize = 11f
        }
        canvas.drawText("SoilIt • Precision Soil Lab Report", 36f, 44f, titlePaint)
        val dateStr = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
            .format(Date(record.createdAtMillis))
        canvas.drawText(
            "Report ID: ${record.id.take(8).uppercase()}  |  $dateStr  |  Model: ${record.modelVersion}",
            36f,
            68f,
            subtitlePaint
        )

        var y = 120f

        // Hero Row: Photo + Primary Summary
        val photoBox = RectF(36f, y, 168f, y + 132f)
        val boxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream }
        canvas.drawRoundRect(photoBox, 12f, 12f, boxBg)
        val sampleBmp = loadBitmapSafe(record.imagePath)
        if (sampleBmp != null) {
            canvas.drawBitmap(
                sampleBmp,
                Rect(0, 0, sampleBmp.width, sampleBmp.height),
                photoBox,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            sampleBmp.recycle()
        } else {
            val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = profile.primarySwatchHex.toInt()
            }
            canvas.drawRoundRect(photoBox, 12f, 12f, swatchPaint)
        }

        val h2Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 10f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forest
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawText(profile.name.get(language), 186f, y + 24f, h2Paint)
        canvas.drawText(profile.scientificName, 186f, y + 42f, mutedPaint)

        val confPct = (record.confidence * 100f).toInt()
        val metricsLine = if (language == AppLanguage.INDONESIAN) {
            "Keyakinan AI: $confPct%   •   Indeks Kesuburan: ${profile.fertilityScore}/100   •   pH: ${profile.phMin}–${profile.phMax}"
        } else {
            "AI Confidence: $confPct%   •   Fertility Index: ${profile.fertilityScore}/100   •   pH: ${profile.phMin}–${profile.phMax}"
        }
        canvas.drawText(metricsLine, 186f, y + 66f, Paint(bodyPaint).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            color = forest
        })

        val iotLine = buildString {
            append(if (language == AppLanguage.INDONESIAN) "Sensor IoT: " else "IoT Telemetry: ")
            append(record.temperatureCelsius?.let { "${"%.1f".format(it)}°C" } ?: "—")
            append("  |  ")
            append(record.moisturePercent?.let { "${it.toInt()}% moisture" } ?: "—")
            append("  |  Status: ${record.soilCondition}")
        }
        canvas.drawText(iotLine, 186f, y + 86f, bodyPaint)
        canvas.drawText(
            "Engine: ${record.inferenceEngine} (${record.inferenceLatencyMs} ms)",
            186f,
            y + 104f,
            mutedPaint
        )

        y += 156f

        // Description
        canvas.drawText(
            if (language == AppLanguage.INDONESIAN) "Ringkasan Ilmiah" else "Scientific Overview",
            36f,
            y,
            sectionPaint
        )
        y += 16f
        y = drawWrappedText(canvas, profile.description.get(language), 36f, y, 523f, bodyPaint, 15f)
        y += 14f

        // Top-5 AI Probabilities Bar Chart
        if (predictions.isNotEmpty()) {
            canvas.drawText(
                if (language == AppLanguage.INDONESIAN) "Distribusi Probabilitas AI (Top-5)" else "AI Probability Breakdown (Top-5)",
                36f,
                y,
                sectionPaint
            )
            y += 16f
            val barTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E9EEE1") }
            val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = forest }
            predictions.take(5).forEach { pred ->
                val pProfile = SoilCatalog.findByKey(pred.soilKey)
                canvas.drawText(pProfile.name.get(language).take(26), 36f, y + 10f, bodyPaint)
                val barLeft = 200f
                val barWidth = 300f
                canvas.drawRoundRect(RectF(barLeft, y, barLeft + barWidth, y + 11f), 5f, 5f, barTrack)
                canvas.drawRoundRect(
                    RectF(barLeft, y, barLeft + (barWidth * pred.confidence.coerceIn(0.02f, 1f)), y + 11f),
                    5f,
                    5f,
                    barFill
                )
                canvas.drawText("${(pred.confidence * 100).toInt()}%", barLeft + barWidth + 12f, y + 10f, bodyPaint)
                y += 18f
            }
            y += 10f
        }

        // Specs Card
        val specCard = RectF(36f, y, 559f, y + 64f)
        canvas.drawRoundRect(specCard, 10f, 10f, boxBg)
        canvas.drawRoundRect(specCard, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = border
        })
        canvas.drawText("pH: ${profile.phMin}–${profile.phMax}  |  N: ${profile.nitrogen.name}  P: ${profile.phosphorus.name}  K: ${profile.potassium.name}", 50f, y + 24f, bodyPaint)
        canvas.drawText("${profile.texture.get(language)}  •  ${profile.drainage.get(language)}  •  ${profile.organicMatter.get(language)}", 50f, y + 46f, mutedPaint)
        y += 84f

        // Treatment Plan
        canvas.drawText(
            if (language == AppLanguage.INDONESIAN) "Rencana Perlakuan Tanah" else "Soil Conditioning Action Plan",
            36f,
            y,
            sectionPaint
        )
        y += 16f
        profile.treatmentPlan.forEachIndexed { idx, step ->
            y = drawWrappedText(canvas, "${idx + 1}. ${step.get(language)}", 40f, y, 515f, bodyPaint, 14f)
            y += 4f
        }
        y += 10f

        // Recommended Crops
        canvas.drawText(
            if (language == AppLanguage.INDONESIAN) "Rekomendasi Tanaman Unggulan (${profile.crops.size} Komoditas)" else "Curated Crop Recommendations (${profile.crops.size} Crops)",
            36f,
            y,
            Paint(sectionPaint).apply { color = earth }
        )
        y += 16f
        val cropListText = profile.crops.joinToString("  •  ") { it.displayName(language) }
        drawWrappedText(canvas, cropListText, 36f, y, 523f, bodyPaint, 15f)

        // Footer
        canvas.drawText(
            "Generated by SoilIt v2.0 • github.com/SoilIt",
            36f,
            pageHeight - 24f,
            mutedPaint
        )

        pdf.finishPage(page)

        val reportDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val outFile = File(reportDir, "SoilIt_Report_${record.soilKey}_${record.id.take(6)}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) <= maxWidth) {
                line = StringBuilder(test)
            } else {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line = StringBuilder(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun loadBitmapSafe(path: String): Bitmap? = runCatching {
        val file = File(path)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }.getOrNull()
}
