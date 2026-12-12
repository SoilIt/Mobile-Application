package com.github.user.soilitouraplication.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.github.user.soilitouraplication.R
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.data.model.SoilProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Generates a clean, Apple-grade A4 Soil Lab Report PDF using Android PdfDocument
 * and shares it safely via FileProvider (100% Scoped Storage compliant on Android 10–16).
 *
 * Engineered for 2 GB RAM safety:
 * - Decodes thumbnails strictly bounded to <= 256px in RGB_565 (<= 128 KB) and recycles immediately
 * - Pre-allocates all Paint, RectF, Path, and StringBuilder objects once per report (zero loop churn)
 * - Deterministically closes PdfDocument and finishes pages inside `finally` blocks
 */
object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 @ 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val CONTENT_RIGHT = PAGE_WIDTH - MARGIN_X
    private const val CONTENT_WIDTH = CONTENT_RIGHT - MARGIN_X // 523 pt
    private const val FOOTER_RULE_Y = 804f
    private const val MAX_CONTENT_Y = 792f
    private const val MAX_THUMBNAIL_DIM = 256

    private val gson = Gson()
    private val predictionsListType = object : TypeToken<List<SoilPrediction>>() {}.type
    private val filenameSanitizer = Regex("[^a-zA-Z0-9_-]")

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
            Intent.createChooser(
                shareIntent,
                if (language == AppLanguage.INDONESIAN) "Bagikan Laporan PDF" else "Share PDF Report"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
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
            gson.fromJson<List<SoilPrediction>>(record.topPredictionsJson, predictionsListType)
        }.getOrNull().orEmpty()

        val document = PdfDocument()
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            try {
                val paints = ReportPaints(context)
                renderLabSheet(page.canvas, paints, record, profile, predictions, language)
            } finally {
                document.finishPage(page)
            }

            val reportDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeKey = filenameSanitizer.replace(record.soilKey, "_")
            val outFile = File(reportDir, "SoilIt_Report_${safeKey}_${record.id.take(6)}.pdf")
            FileOutputStream(outFile).use { out ->
                document.writeTo(out)
                out.flush()
            }
            outFile
        } finally {
            document.close()
        }
    }

    private fun renderLabSheet(
        canvas: Canvas,
        p: ReportPaints,
        record: ScanRecord,
        profile: SoilProfile,
        predictions: List<SoilPrediction>,
        language: AppLanguage
    ) {
        val isId = language == AppLanguage.INDONESIAN

        // Crisp white A4 sheet
        canvas.drawColor(Color.WHITE)

        // Subtle botanical emerald accent bar along top edge
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 5f, p.accentFill)

        // Editorial Apple-grade lab header
        canvas.drawText(
            if (isId) "SOILIT AGRONOMI PRESISI  •  LAPORAN LABORATORIUM"
            else "SOILIT PRECISION AGRONOMY  •  SOIL LAB SHEET",
            MARGIN_X,
            32f,
            p.eyebrow
        )
        canvas.drawText(
            if (isId) "Laporan Analisis Tanah" else "Soil Analysis Report",
            MARGIN_X,
            56f,
            p.headerTitle
        )

        val dateStr = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
            .format(Date(record.createdAtMillis))
        val reportCode = "ID #${record.id.take(8).uppercase(Locale.US)}"
        val badgeW = p.badgeText.measureText(reportCode) + 18f
        p.scratchRectF.set(CONTENT_RIGHT - badgeW, 20f, CONTENT_RIGHT, 37f)
        canvas.drawRoundRect(p.scratchRectF, 8.5f, 8.5f, p.accentSoftFill)
        canvas.drawText(reportCode, CONTENT_RIGHT - 9f, 31.5f, p.badgeText)
        canvas.drawText(dateStr, CONTENT_RIGHT, 55f, p.headerMetaRight)

        // Crisp header hairline divider
        canvas.drawLine(MARGIN_X, 74f, CONTENT_RIGHT, 74f, p.hairline)

        // Hero Specimen Summary Card
        var y = 90f
        val heroBottom = y + 134f
        p.scratchRectF.set(MARGIN_X, y, CONTENT_RIGHT, heroBottom)
        canvas.drawRoundRect(p.scratchRectF, 12f, 12f, p.cardFill)
        canvas.drawRoundRect(p.scratchRectF, 12f, 12f, p.cardStroke)

        // Specimen Thumbnail (bounded <= 256px RGB_565, center-cropped, rounded clip, immediately recycled)
        val photoLeft = MARGIN_X + 14f
        val photoTop = y + 13f
        val photoSize = 108f
        val photoBox = RectF(photoLeft, photoTop, photoLeft + photoSize, photoTop + photoSize)
        val thumb = loadBoundedThumbnail(record.imagePath, MAX_THUMBNAIL_DIM)
        if (thumb != null) {
            try {
                val cropDim = min(thumb.width, thumb.height)
                val srcX = (thumb.width - cropDim) / 2
                val srcY = (thumb.height - cropDim) / 2
                p.scratchSrcRect.set(srcX, srcY, srcX + cropDim, srcY + cropDim)
                p.scratchClipPath.reset()
                p.scratchClipPath.addRoundRect(photoBox, 10f, 10f, Path.Direction.CW)
                canvas.save()
                try {
                    canvas.clipPath(p.scratchClipPath)
                    canvas.drawBitmap(thumb, p.scratchSrcRect, photoBox, p.bitmapPaint)
                } finally {
                    canvas.restore()
                }
            } finally {
                if (!thumb.isRecycled) thumb.recycle()
            }
        } else {
            p.swatchFill.color = profile.primarySwatchHex.toInt()
            canvas.drawRoundRect(photoBox, 10f, 10f, p.swatchFill)
        }
        canvas.drawRoundRect(photoBox, 10f, 10f, p.cardStroke)

        // Specimen identity & key metrics
        val infoX = photoLeft + photoSize + 18f
        canvas.drawText(profile.name.get(language), infoX, y + 32f, p.soilTitle)
        canvas.drawText(profile.scientificName, infoX, y + 48f, p.scientificName)

        // Inline 3-column structured lab metrics
        val metricsTop = y + 66f
        val colStep = 122f
        val confPct = (record.confidence * 100f).toInt().coerceIn(0, 100)

        canvas.drawText(if (isId) "KEYAKINAN AI" else "AI CONFIDENCE", infoX, metricsTop, p.metricLabel)
        canvas.drawText("$confPct%", infoX, metricsTop + 17f, p.metricValueAccent)

        val col2X = infoX + colStep
        canvas.drawText(if (isId) "KESUBURAN" else "FERTILITY INDEX", col2X, metricsTop, p.metricLabel)
        canvas.drawText("${profile.fertilityScore}/100", col2X, metricsTop + 17f, p.metricValueInk)

        val col3X = infoX + colStep * 2f
        canvas.drawText(if (isId) "RENTANG pH" else "IDEAL pH", col3X, metricsTop, p.metricLabel)
        canvas.drawText("${profile.phMin}–${profile.phMax}", col3X, metricsTop + 17f, p.metricValueInk)

        // Subtle divider inside hero card above telemetry line
        canvas.drawLine(infoX, y + 97f, CONTENT_RIGHT - 16f, y + 97f, p.hairline)

        val tempText = record.temperatureCelsius?.let { String.format(Locale.US, "%.1f°C", it) } ?: "—"
        val moistText = record.moisturePercent?.let { "${it.toInt()}%" } ?: "—"
        val iotLabel = if (isId) "Sensor IoT" else "IoT Probe"
        canvas.drawText(
            "$iotLabel: $tempText  •  $moistText  •  ${record.soilCondition}   |   ${record.inferenceEngine} (${record.inferenceLatencyMs} ms)",
            infoX,
            y + 114f,
            p.bodyMutedTabular
        )

        y = heroBottom + 22f

        // 1. Scientific Overview
        canvas.drawText(
            if (isId) "Ringkasan Ilmiah" else "Scientific Overview",
            MARGIN_X,
            y,
            p.sectionTitle
        )
        y += 16f
        y = drawWrappedText(
            canvas = canvas,
            text = profile.description.get(language),
            x = MARGIN_X,
            startY = y,
            maxWidth = CONTENT_WIDTH,
            maxY = MAX_CONTENT_Y,
            paint = p.body,
            lineHeight = 14f,
            lineBuffer = p.lineBuffer
        )
        y += 12f

        // 2. Top-5 AI Probability Distribution
        if (predictions.isNotEmpty() && y < MAX_CONTENT_Y - 40f) {
            canvas.drawText(
                if (isId) "Distribusi Probabilitas AI (Top-5)" else "AI Probability Breakdown (Top-5)",
                MARGIN_X,
                y,
                p.sectionTitle
            )
            y += 15f
            val barLeft = MARGIN_X + 162f
            val barWidth = 312f
            val barHeight = 8f
            val count = min(5, predictions.size)
            for (idx in 0 until count) {
                if (y > MAX_CONTENT_Y - 14f) break
                val pred = predictions[idx]
                val pProfile = SoilCatalog.findByKey(pred.soilKey)
                val labelPaint = if (idx == 0) p.bodySemibold else p.body
                val fillPaint = if (idx == 0) p.barPrimary else p.barSecondary

                canvas.drawText(pProfile.name.get(language).take(26), MARGIN_X, y + 8.5f, labelPaint)

                p.scratchRectF.set(barLeft, y + 1f, barLeft + barWidth, y + 1f + barHeight)
                canvas.drawRoundRect(p.scratchRectF, 4f, 4f, p.barTrack)

                val fillW = barWidth * pred.confidence.coerceIn(0.02f, 1f)
                p.scratchRectF.set(barLeft, y + 1f, barLeft + fillW, y + 1f + barHeight)
                canvas.drawRoundRect(p.scratchRectF, 4f, 4f, fillPaint)

                canvas.drawText(
                    "${(pred.confidence * 100f).toInt().coerceIn(0, 100)}%",
                    CONTENT_RIGHT,
                    y + 8.5f,
                    p.bodyTabularRight
                )
                y += 17f
            }
            y += 10f
        }

        // 3. Agronomic & NPK Specification Card
        if (y < MAX_CONTENT_Y - 70f) {
            val specTop = y
            val specBottom = specTop + 56f
            p.scratchRectF.set(MARGIN_X, specTop, CONTENT_RIGHT, specBottom)
            canvas.drawRoundRect(p.scratchRectF, 10f, 10f, p.cardFill)
            canvas.drawRoundRect(p.scratchRectF, 10f, 10f, p.cardStroke)

            val specX = MARGIN_X + 14f
            canvas.drawText(
                "pH ${profile.phMin}–${profile.phMax}   •   N: ${profile.nitrogen.name}   •   P: ${profile.phosphorus.name}   •   K: ${profile.potassium.name}   •   ${profile.organicMatter.get(language)}",
                specX,
                specTop + 22f,
                p.bodyTabular
            )
            canvas.drawText(
                "${profile.texture.get(language)}   •   ${profile.drainage.get(language)}   •   ${profile.waterRetention.get(language)}",
                specX,
                specTop + 41f,
                p.bodyMuted
            )
            y = specBottom + 20f
        }

        // 4. Soil Conditioning Action Plan
        if (y < MAX_CONTENT_Y - 40f) {
            canvas.drawText(
                if (isId) "Rencana Perlakuan Tanah" else "Soil Conditioning Action Plan",
                MARGIN_X,
                y,
                p.sectionTitle
            )
            y += 16f
            val stepTextX = MARGIN_X + 18f
            val stepMaxW = CONTENT_WIDTH - 18f
            for (idx in profile.treatmentPlan.indices) {
                if (y > MAX_CONTENT_Y - 12f) break
                val step = profile.treatmentPlan[idx]
                canvas.drawText("${idx + 1}.", MARGIN_X, y, p.stepBadgeText)
                y = drawWrappedText(
                    canvas = canvas,
                    text = step.get(language),
                    x = stepTextX,
                    startY = y,
                    maxWidth = stepMaxW,
                    maxY = MAX_CONTENT_Y,
                    paint = p.body,
                    lineHeight = 13.5f,
                    lineBuffer = p.lineBuffer
                )
                y += 4f
            }
            y += 10f
        }

        // 5. Curated Crop Recommendations
        if (y < MAX_CONTENT_Y - 26f) {
            canvas.drawText(
                if (isId) "Rekomendasi Tanaman Unggulan (${profile.crops.size} Komoditas)"
                else "Curated Crop Recommendations (${profile.crops.size} Crops)",
                MARGIN_X,
                y,
                p.sectionTitleEarth
            )
            y += 15f
            val cropListText = profile.crops.joinToString("  •  ") { it.displayName(language) }
            drawWrappedText(
                canvas = canvas,
                text = cropListText,
                x = MARGIN_X,
                startY = y,
                maxWidth = CONTENT_WIDTH,
                maxY = MAX_CONTENT_Y,
                paint = p.body,
                lineHeight = 14f,
                lineBuffer = p.lineBuffer
            )
        }

        // Editorial Footer
        canvas.drawLine(MARGIN_X, FOOTER_RULE_Y, CONTENT_RIGHT, FOOTER_RULE_Y, p.hairline)
        canvas.drawText(
            "SoilIt Precision Agronomy  •  github.com/SoilIt",
            MARGIN_X,
            820f,
            p.footerLeft
        )
        canvas.drawText(
            "Model: ${record.modelVersion}  •  1 / 1",
            CONTENT_RIGHT,
            820f,
            p.footerRight
        )
    }

    /**
     * Zero-allocation word wrapper using a single reusable StringBuilder and CharSequence Canvas APIs.
     */
    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        maxY: Float,
        paint: Paint,
        lineHeight: Float,
        lineBuffer: StringBuilder
    ): Float {
        var y = startY
        lineBuffer.setLength(0)
        val len = text.length
        var i = 0
        while (i < len) {
            while (i < len && text[i] == ' ') i++
            if (i >= len) break
            val wordStart = i
            while (i < len && text[i] != ' ') i++
            val wordEnd = i

            val prevLen = lineBuffer.length
            if (prevLen > 0) lineBuffer.append(' ')
            lineBuffer.append(text, wordStart, wordEnd)

            if (paint.measureText(lineBuffer, 0, lineBuffer.length) > maxWidth && prevLen > 0) {
                lineBuffer.setLength(prevLen)
                if (y > maxY) return y
                canvas.drawText(lineBuffer, 0, lineBuffer.length, x, y, paint)
                y += lineHeight
                lineBuffer.setLength(0)
                lineBuffer.append(text, wordStart, wordEnd)
            }
        }
        if (lineBuffer.isNotEmpty() && y <= maxY) {
            canvas.drawText(lineBuffer, 0, lineBuffer.length, x, y, paint)
            y += lineHeight
        }
        return y
    }

    /**
     * Two-pass bounded thumbnail decoder strictly capped to <= 256px in RGB_565 (<= 128 KB RAM).
     */
    private fun loadBoundedThumbnail(path: String, maxDim: Int): Bitmap? = runCatching {
        if (path.isBlank()) return@runCatching null
        val file = File(path)
        if (!file.exists() || !file.isFile) return@runCatching null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

        var sampleSize = 1
        var curMax = max(bounds.outWidth, bounds.outHeight)
        while (curMax / 2 >= maxDim) {
            sampleSize *= 2
            curMax /= 2
        }
        if (curMax > maxDim) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }.getOrNull()

    /**
     * Pre-allocated Paint palette, typography, and scratch geometry created once per PDF render.
     */
    private class ReportPaints(context: Context) {
        private val emerald = Color.parseColor("#1A7A4C")
        private val emeraldSoft = Color.parseColor("#E6F4EC")
        private val earth = Color.parseColor("#8E5528")
        private val cardBg = Color.parseColor("#F6F8F7")
        private val border = Color.parseColor("#DCE3DF")
        private val rule = Color.parseColor("#E4E9E6")
        private val trackBg = Color.parseColor("#E8EFEA")
        private val barMuted = Color.parseColor("#9BB6A7")
        private val ink = Color.parseColor("#111815")
        private val bodyInk = Color.parseColor("#1F2924")
        private val muted = Color.parseColor("#5A6560")
        private val tertiary = Color.parseColor("#7A8480")

        private val tfRegular: Typeface = loadTypeface(context, R.font.plus_jakarta_sans_regular, Typeface.NORMAL)
        private val tfMedium: Typeface = loadTypeface(context, R.font.plus_jakarta_sans_medium, Typeface.NORMAL)
        private val tfSemibold: Typeface = loadTypeface(context, R.font.plus_jakarta_sans_semibold, Typeface.BOLD)
        private val tfBold: Typeface = loadTypeface(context, R.font.plus_jakarta_sans_bold, Typeface.BOLD)

        val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald }
        val accentSoftFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emeraldSoft }
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
            color = border
        }
        val hairline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
            color = rule
        }
        val barTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackBg }
        val barPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald }
        val barSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = barMuted }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val swatchFill = Paint(Paint.ANTI_ALIAS_FLAG)

        val eyebrow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 8f
            typeface = tfBold
            letterSpacing = 0.08f
        }
        val headerTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 19f
            typeface = tfBold
            letterSpacing = -0.02f
        }
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 8.5f
            typeface = tfSemibold
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }
        val headerMetaRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 9.5f
            typeface = tfMedium
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }
        val soilTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 17.5f
            typeface = tfBold
            letterSpacing = -0.02f
        }
        val scientificName = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 10f
            typeface = tfMedium
        }
        val metricLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tertiary
            textSize = 7.5f
            typeface = tfSemibold
            letterSpacing = 0.05f
        }
        val metricValueAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 13f
            typeface = tfBold
            fontFeatureSettings = "tnum"
        }
        val metricValueInk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 13f
            typeface = tfBold
            fontFeatureSettings = "tnum"
        }
        val sectionTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 11.5f
            typeface = tfBold
            letterSpacing = -0.01f
        }
        val sectionTitleEarth = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = earth
            textSize = 11.5f
            typeface = tfBold
            letterSpacing = -0.01f
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bodyInk
            textSize = 9.5f
            typeface = tfRegular
        }
        val bodySemibold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 9.5f
            typeface = tfSemibold
        }
        val bodyTabular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 9.5f
            typeface = tfSemibold
            fontFeatureSettings = "tnum"
        }
        val bodyTabularRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 9.5f
            typeface = tfSemibold
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }
        val bodyMuted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 9f
            typeface = tfRegular
        }
        val bodyMutedTabular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 8.5f
            typeface = tfMedium
            fontFeatureSettings = "tnum"
        }
        val stepBadgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 9.5f
            typeface = tfBold
            fontFeatureSettings = "tnum"
        }
        val footerLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tertiary
            textSize = 8.5f
            typeface = tfRegular
        }
        val footerRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tertiary
            textSize = 8.5f
            typeface = tfRegular
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }

        val scratchRectF = RectF()
        val scratchSrcRect = Rect()
        val scratchClipPath = Path()
        val lineBuffer = StringBuilder(128)

        private fun loadTypeface(context: Context, fontResId: Int, fallbackStyle: Int): Typeface =
            runCatching { ResourcesCompat.getFont(context, fontResId) }.getOrNull()
                ?: Typeface.create(Typeface.SANS_SERIF, fallbackStyle)
    }
}
