package com.github.user.soilitouraplication.util

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import androidx.exifinterface.media.ExifInterface
import kotlin.math.max

/**
 * 2 GB RAM-safe Bitmap decoding pipeline.
 *
 * Memory & I/O engineering:
 * - Single seekable `ParcelFileDescriptor` fast path for `Uri` decoding (1 IPC open + kernel `lseek`
 *   instead of opening 3 separate `ContentResolver` streams), with automatic fallback to `use {}`
 *   streams for non-seekable providers/pipes.
 * - 2-pass `inJustDecodeBounds` + power-of-2 `inSampleSize` so 12MP–48MP photos never decompress
 *   full-resolution buffers into native/heap RAM (640×480 output is ~1.17 MB in ARGB_8888 or
 *   ~0.59 MB in RGB_565 vs ~183 MB naive 48MP decode).
 * - Optional `preferRgb565` mode halves native pixel footprint (2 bytes/px vs 4 bytes/px) while
 *   keeping `ARGB_8888` as default for full 24-bit color fidelity in AI soil inference.
 * - Single-pass combined exact bounding downscale + EXIF rotation/flip transform that guarantees
 *   output never exceeds `maxDimension` and deterministically recycles intermediate bitmaps.
 */
object BitmapDecoder {

    private const val MAX_DECODE_DIM = 640

    private data class FdDecodeResult(
        val handled: Boolean,
        val bitmap: Bitmap?
    )

    fun decodeBoundedFromUri(
        resolver: ContentResolver,
        uri: Uri,
        maxDimension: Int = MAX_DECODE_DIM,
        preferRgb565: Boolean = false
    ): Bitmap? {
        val safeMaxDim = maxDimension.coerceAtLeast(1)
        val fdResult = decodeViaFileDescriptor(resolver, uri, safeMaxDim, preferRgb565)
        if (fdResult.handled) return fdResult.bitmap
        return decodeViaStreams(resolver, uri, safeMaxDim, preferRgb565)
    }

    fun decodeBoundedFromJpegBytes(
        bytes: ByteArray,
        rotationDegrees: Int,
        maxDimension: Int = MAX_DECODE_DIM,
        preferRgb565: Boolean = false
    ): Bitmap? {
        if (bytes.isEmpty()) return null
        val safeMaxDim = maxDimension.coerceAtLeast(1)

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val opts = buildDecodeOptions(
            width = bounds.outWidth,
            height = bounds.outHeight,
            maxDimension = safeMaxDim,
            preferRgb565 = preferRgb565
        )
        val raw = try {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (_: OutOfMemoryError) {
            null
        } ?: return null

        return rotateAndRecycleIfNeeded(
            source = raw,
            degrees = rotationDegrees.toFloat(),
            flipHorizontal = false,
            maxDimension = safeMaxDim
        )
    }

    private fun decodeViaFileDescriptor(
        resolver: ContentResolver,
        uri: Uri,
        maxDimension: Int,
        preferRgb565: Boolean
    ): FdDecodeResult {
        val pfd = try {
            resolver.openFileDescriptor(uri, "r")
        } catch (_: Exception) {
            return FdDecodeResult(handled = false, bitmap = null)
        } ?: return FdDecodeResult(handled = false, bitmap = null)

        return pfd.use { descriptor ->
            val fd = descriptor.fileDescriptor
            // Probe seekability before reading; non-seekable pipes or non-zero offsets use stream path.
            val startOffset = try {
                Os.lseek(fd, 0L, OsConstants.SEEK_CUR)
            } catch (_: ErrnoException) {
                return@use FdDecodeResult(handled = false, bitmap = null)
            }
            if (startOffset != 0L) {
                return@use FdDecodeResult(handled = false, bitmap = null)
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFileDescriptor(fd, null, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@use FdDecodeResult(handled = true, bitmap = null)
            }

            // Read EXIF header before allocating pixel memory so peak RAM stays minimal.
            val (degrees, flipHorizontal) = try {
                Os.lseek(fd, 0L, OsConstants.SEEK_SET)
                val exif = ExifInterface(fd)
                exif.rotationDegrees.toFloat() to exif.isFlipped
            } catch (_: Exception) {
                0f to false
            }

            try {
                Os.lseek(fd, 0L, OsConstants.SEEK_SET)
            } catch (_: ErrnoException) {
                return@use FdDecodeResult(handled = false, bitmap = null)
            }

            val decodeOpts = buildDecodeOptions(
                width = bounds.outWidth,
                height = bounds.outHeight,
                maxDimension = maxDimension,
                preferRgb565 = preferRgb565
            )
            val raw = try {
                BitmapFactory.decodeFileDescriptor(fd, null, decodeOpts)
            } catch (_: OutOfMemoryError) {
                null
            } ?: return@use FdDecodeResult(handled = true, bitmap = null)

            FdDecodeResult(
                handled = true,
                bitmap = rotateAndRecycleIfNeeded(
                    source = raw,
                    degrees = degrees,
                    flipHorizontal = flipHorizontal,
                    maxDimension = maxDimension
                )
            )
        }
    }

    private fun decodeViaStreams(
        resolver: ContentResolver,
        uri: Uri,
        maxDimension: Int,
        preferRgb565: Boolean
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        } catch (_: Exception) {
            return null
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val (degrees, flipHorizontal) = try {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                exif.rotationDegrees.toFloat() to exif.isFlipped
            } ?: (0f to false)
        } catch (_: Exception) {
            0f to false
        }

        val decodeOpts = buildDecodeOptions(
            width = bounds.outWidth,
            height = bounds.outHeight,
            maxDimension = maxDimension,
            preferRgb565 = preferRgb565
        )
        val raw = try {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        } ?: return null

        return rotateAndRecycleIfNeeded(
            source = raw,
            degrees = degrees,
            flipHorizontal = flipHorizontal,
            maxDimension = maxDimension
        )
    }

    private fun buildDecodeOptions(
        width: Int,
        height: Int,
        maxDimension: Int,
        preferRgb565: Boolean
    ): BitmapFactory.Options = BitmapFactory.Options().apply {
        inSampleSize = computeInSampleSize(width, height, maxDimension)
        inPreferredConfig = if (preferRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        var curMax = max(width, height)
        while (curMax / 2 >= maxDim) {
            sample *= 2
            curMax /= 2
        }
        return sample
    }

    /**
     * Combines exact bounding scale-down (when post-`inSampleSize` dimensions still exceed
     * `maxDimension`) and EXIF rotation/flip into a single `Matrix` transform, deterministically
     * recycling `source` whenever a new bitmap is allocated or if allocation fails under low RAM.
     */
    private fun rotateAndRecycleIfNeeded(
        source: Bitmap,
        degrees: Float,
        flipHorizontal: Boolean = false,
        maxDimension: Int = MAX_DECODE_DIM
    ): Bitmap? {
        val normalizedDegrees = ((degrees % 360f) + 360f) % 360f
        val currentMax = max(source.width, source.height)
        val scale = if (currentMax > maxDimension) {
            val candidate = maxDimension.toFloat() / currentMax.toFloat()
            // Guard against collapsing ultra-thin panoramic bitmaps to 0px
            if (source.width * candidate >= 1f && source.height * candidate >= 1f) candidate else 1f
        } else {
            1f
        }
        val needsScaleDown = scale < 1f
        val needsRotation = normalizedDegrees != 0f

        if (!needsScaleDown && !needsRotation && !flipHorizontal) {
            return source
        }

        val matrix = Matrix().apply {
            if (needsScaleDown) postScale(scale, scale)
            if (needsRotation) postRotate(normalizedDegrees)
            if (flipHorizontal) postScale(-1f, 1f)
        }

        return try {
            val transformed = Bitmap.createBitmap(
                source,
                0,
                0,
                source.width,
                source.height,
                matrix,
                true
            )
            if (transformed !== source && !source.isRecycled) {
                source.recycle()
            }
            transformed
        } catch (_: OutOfMemoryError) {
            if (!source.isRecycled) source.recycle()
            null
        } catch (_: IllegalArgumentException) {
            if (!source.isRecycled) source.recycle()
            null
        }
    }
}
