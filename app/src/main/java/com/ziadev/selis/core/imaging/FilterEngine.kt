package com.ziadev.selis.core.imaging

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.ShadowIntensity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin imaging filter engine implementing Selis's 4 modes:
 * ORIGINAL, ENHANCED_COLOR, GRAYSCALE, BLACK_WHITE,
 * plus morphological-style background illumination estimation & division shadow removal.
 */
object FilterEngine {

    fun applyFilter(
        source: Bitmap,
        mode: FilterMode,
        shadowIntensity: ShadowIntensity = ShadowIntensity.MEDIUM,
        contrastLevel: Float = 1.0f
    ): Bitmap {
        if (mode == FilterMode.ORIGINAL && shadowIntensity == ShadowIntensity.OFF) {
            return source.copy(Bitmap.Config.ARGB_8888, true)
        }
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val luma = IntArray(w * h)
        for (i in pixels.indices) {
            val c = pixels[i]
            luma[i] = (((c shr 16) and 0xFF) * 299 + ((c shr 8) and 0xFF) * 587 + (c and 0xFF) * 114) / 1000
        }

        val bg = if (shadowIntensity != ShadowIntensity.OFF) {
            estimateBackground(luma, w, h, shadowIntensity)
        } else {
            null
        }

        val out = IntArray(w * h)
        when (mode) {
            FilterMode.ORIGINAL -> {
                for (i in pixels.indices) {
                    val c = pixels[i]
                    var r = (c shr 16) and 0xFF
                    var g = (c shr 8) and 0xFF
                    var b = c and 0xFF
                    if (bg != null) {
                        val gain = 245f / bg[i].coerceAtLeast(45)
                        r = (r * gain).toInt().coerceIn(0, 255)
                        g = (g * gain).toInt().coerceIn(0, 255)
                        b = (b * gain).toInt().coerceIn(0, 255)
                    }
                    out[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            FilterMode.ENHANCED_COLOR -> {
                val contrast = (1.18f * contrastLevel).coerceIn(0.7f, 2.0f)
                for (i in pixels.indices) {
                    val c = pixels[i]
                    var r = ((c shr 16) and 0xFF).toFloat()
                    var g = ((c shr 8) and 0xFF).toFloat()
                    var b = (c and 0xFF).toFloat()
                    if (bg != null) {
                        val gain = 248f / bg[i].coerceAtLeast(50)
                        r *= gain; g *= gain; b *= gain
                    }
                    r = ((r - 128f) * contrast + 132f).coerceIn(0f, 255f)
                    g = ((g - 128f) * contrast + 132f).coerceIn(0f, 255f)
                    b = ((b - 128f) * contrast + 132f).coerceIn(0f, 255f)
                    out[i] = (0xFF shl 24) or (r.toInt() shl 16) or (g.toInt() shl 8) or b.toInt()
                }
            }
            FilterMode.GRAYSCALE -> {
                val contrast = (1.22f * contrastLevel).coerceIn(0.7f, 2.2f)
                for (i in pixels.indices) {
                    var v = luma[i].toFloat()
                    if (bg != null) {
                        v = (v * 245f / bg[i].coerceAtLeast(45)).coerceIn(0f, 255f)
                    }
                    val adj = ((v - 128f) * contrast + 132f).toInt().coerceIn(0, 255)
                    out[i] = (0xFF shl 24) or (adj shl 16) or (adj shl 8) or adj
                }
            }
            FilterMode.BLACK_WHITE -> {
                val flat = IntArray(w * h) { i ->
                    val v = luma[i]
                    if (bg != null) (v * 245 / bg[i].coerceAtLeast(40)).coerceIn(0, 255) else v
                }
                val radius = when {
                    max(w, h) > 1600 -> 20
                    else -> 15
                }
                val cOffset = (12f / contrastLevel.coerceIn(0.6f, 1.8f)).toInt()
                val integral = buildIntegral(flat, w, h)
                for (y in 0 until h) {
                    val y0 = (y - radius).coerceAtLeast(0)
                    val y1 = (y + radius).coerceAtMost(h - 1)
                    for (x in 0 until w) {
                        val x0 = (x - radius).coerceAtLeast(0)
                        val x1 = (x + radius).coerceAtMost(w - 1)
                        val area = (x1 - x0 + 1) * (y1 - y0 + 1)
                        val localMean = rectSum(integral, w, x0, y0, x1, y1) / area
                        val v = if (flat[y * w + x] < localMean - cOffset) 0 else 255
                        out[y * w + x] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
                    }
                }
            }
        }

        val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        result.setPixels(out, 0, w, 0, 0, w, h)
        return result
    }

    /** Estimates slow-varying paper illumination using downsampled max-box filter (morphological close approximation) */
    private fun estimateBackground(luma: IntArray, w: Int, h: Int, intensity: ShadowIntensity): IntArray {
        val radius = when (intensity) {
            ShadowIntensity.OFF -> return IntArray(w * h) { 255 }
            ShadowIntensity.LIGHT -> max(8, min(w, h) / 28)
            ShadowIntensity.MEDIUM -> max(14, min(w, h) / 16)
            ShadowIntensity.STRONG -> max(22, min(w, h) / 10)
        }
        // Compute via downsampled grid for speed on 12MP images
        val step = (max(w, h) / 160).coerceAtLeast(1)
        val sw = (w + step - 1) / step
        val sh = (h + step - 1) / step
        val small = IntArray(sw * sh)
        for (sy in 0 until sh) {
            val yStart = sy * step
            val yEnd = min(h, yStart + step)
            for (sx in 0 until sw) {
                val xStart = sx * step
                val xEnd = min(w, xStart + step)
                var maxVal = 0
                for (y in yStart until yEnd) {
                    for (x in xStart until xEnd) {
                        val v = luma[y * w + x]
                        if (v > maxVal) maxVal = v
                    }
                }
                small[sy * sw + sx] = maxVal
            }
        }
        val sr = (radius / step).coerceIn(2, 12)
        val integral = buildIntegral(small, sw, sh)
        val smooth = IntArray(sw * sh)
        for (sy in 0 until sh) {
            val y0 = (sy - sr).coerceAtLeast(0)
            val y1 = (sy + sr).coerceAtMost(sh - 1)
            for (sx in 0 until sw) {
                val x0 = (sx - sr).coerceAtLeast(0)
                val x1 = (sx + sr).coerceAtMost(sw - 1)
                val area = (x1 - x0 + 1) * (y1 - y0 + 1)
                smooth[sy * sw + sx] = (rectSum(integral, sw, x0, y0, x1, y1) / area).toInt().coerceIn(40, 255)
            }
        }
        val full = IntArray(w * h)
        for (y in 0 until h) {
            val sy = (y / step).coerceAtMost(sh - 1)
            val rowOff = y * w
            val sRowOff = sy * sw
            for (x in 0 until w) {
                full[rowOff + x] = smooth[sRowOff + (x / step).coerceAtMost(sw - 1)]
            }
        }
        return full
    }

    private fun buildIntegral(src: IntArray, w: Int, h: Int): LongArray {
        val integral = LongArray((w + 1) * (h + 1))
        for (y in 0 until h) {
            var rowSum = 0L
            val sOff = y * w
            val iOff = (y + 1) * (w + 1)
            val prevOff = y * (w + 1)
            for (x in 0 until w) {
                rowSum += src[sOff + x]
                integral[iOff + x + 1] = integral[prevOff + x + 1] + rowSum
            }
        }
        return integral
    }

    private fun rectSum(integral: LongArray, w: Int, x0: Int, y0: Int, x1: Int, y1: Int): Long {
        val stride = w + 1
        return integral[(y1 + 1) * stride + (x1 + 1)] -
            integral[y0 * stride + (x1 + 1)] -
            integral[(y1 + 1) * stride + x0] +
            integral[y0 * stride + x0]
    }

    fun scaleToMaxSide(source: Bitmap, maxSide: Int): Bitmap {
        val longSide = max(source.width, source.height)
        if (longSide <= maxSide) return source
        val scale = maxSide.toFloat() / longSide
        return Bitmap.createScaledBitmap(
            source,
            (source.width * scale).toInt().coerceAtLeast(1),
            (source.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }

    fun saveJpeg(bitmap: Bitmap, file: File, quality: Int = 88) {
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(30, 100), out)
        }
    }

    /** Combines front and back ID card scans stacked neatly onto a single A4-proportioned white sheet */
    fun combineIdCardSides(front: Bitmap, back: Bitmap, onA4: Boolean = true): Bitmap {
        val outW = if (onA4) 1240 else max(front.width, back.width)
        val outH = if (onA4) 1754 else (front.height + back.height + 64)
        val canvasBmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(canvasBmp)
        canvas.drawColor(Color.WHITE)

        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        val cardW = outW * (if (onA4) 0.72f else 0.94f)
        val cardH = cardW / QuadUtils.ID_CARD_RATIO
        val left = (outW - cardW) / 2f
        val gap = outH * 0.06f
        val top1 = (outH - (cardH * 2 + gap)) / 2f
        val top2 = top1 + cardH + gap

        canvas.drawBitmap(front, null, RectF(left, top1, left + cardW, top1 + cardH), paint)
        canvas.drawBitmap(back, null, RectF(left, top2, left + cardW, top2 + cardH), paint)
        return canvasBmp
    }
}
