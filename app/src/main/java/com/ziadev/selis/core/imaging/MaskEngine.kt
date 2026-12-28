package com.ziadev.selis.core.imaging

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.ziadev.selis.core.model.EraseStroke
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * Non-destructive mask layer stored as PNG (white = erase/heal, black = keep).
 * Applied ONLY at export/render time so original & processed files stay untouched.
 */
object MaskRenderer {

    fun renderMaskToPng(width: Int, height: Int, strokes: List<EraseStroke>, destFile: File) {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        strokes.forEach { stroke ->
            if (stroke.points.size < 2) return@forEach
            paint.strokeWidth = stroke.radiusPx * 2f
            val path = Path()
            val x0 = stroke.points[0] * width
            val y0 = stroke.points[1] * height
            path.moveTo(x0, y0)
            var i = 2
            while (i + 1 < stroke.points.size) {
                path.lineTo(stroke.points[i] * width, stroke.points[i + 1] * height)
                i += 2
            }
            if (stroke.points.size == 2) {
                canvas.drawCircle(x0, y0, stroke.radiusPx, paint.apply { style = Paint.Style.FILL })
                paint.style = Paint.Style.STROKE
            } else {
                canvas.drawPath(path, paint)
            }
        }

        destFile.parentFile?.mkdirs()
        destFile.outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bmp.recycle()
    }

    /** Applies saved mask PNG onto a mutable copy of source Bitmap (export-time only) */
    fun applyMaskForExport(source: Bitmap, maskPath: String?, useHeal: Boolean = false): Bitmap {
        if (maskPath == null) return source
        val maskFile = File(maskPath)
        if (!maskFile.exists()) return source
        val maskRaw = BitmapFactory.decodeFile(maskPath) ?: return source
        val mask = if (maskRaw.width != source.width || maskRaw.height != source.height) {
            Bitmap.createScaledBitmap(maskRaw, source.width, source.height, false).also {
                if (it !== maskRaw) maskRaw.recycle()
            }
        } else maskRaw

        val w = source.width
        val h = source.height
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val srcPixels = IntArray(w * h)
        val maskPixels = IntArray(w * h)
        out.getPixels(srcPixels, 0, w, 0, 0, w, h)
        mask.getPixels(maskPixels, 0, w, 0, 0, w, h)
        mask.recycle()

        // Compute representative paper tone around mask border for heal mode
        val healColor = if (useHeal) sampleRingAverageColor(srcPixels, maskPixels, w, h) else Color.WHITE

        for (i in srcPixels.indices) {
            val m = (maskPixels[i] shr 16) and 0xFF
            if (m > 128) {
                srcPixels[i] = healColor
            }
        }
        out.setPixels(srcPixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun sampleRingAverageColor(src: IntArray, mask: IntArray, w: Int, h: Int): Int {
        var rSum = 0L; var gSum = 0L; var bSum = 0L; var count = 0L
        val step = max(1, min(w, h) / 100)
        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val idx = y * w + x
                if (((mask[idx] shr 16) and 0xFF) <= 128) {
                    val c = src[idx]
                    rSum += (c shr 16) and 0xFF
                    gSum += (c shr 8) and 0xFF
                    bSum += c and 0xFF
                    count++
                }
                x += step
            }
            y += step
        }
        if (count == 0L) return Color.WHITE
        return Color.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }
}

/** Suggests dark edge-attached regions (>2% of image area) likely representing fingers or shadows */
object FingerDetector {
    data class Region(val left: Float, val top: Float, val right: Float, val bottom: Float)

    fun detectEdgeDarkRegions(bitmap: Bitmap): List<Region> {
        val w = 80
        val h = (w * bitmap.height.toFloat() / bitmap.width.coerceAtLeast(1)).toInt().coerceIn(60, 120)
        val scaled = Bitmap.createScaledBitmap(bitmap, w, h, false)
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        if (scaled !== bitmap) scaled.recycle()

        val edgeStrips = listOf(
            // Left strip
            Region(0f, 0f, 0.14f, 1f),
            // Right strip
            Region(0.86f, 0f, 1f, 1f),
            // Bottom strip
            Region(0f, 0.88f, 1f, 1f)
        )
        val detected = mutableListOf<Region>()
        for (strip in edgeStrips) {
            val x0 = (strip.left * w).toInt()
            val x1 = (strip.right * w).toInt().coerceAtMost(w)
            val y0 = (strip.top * h).toInt()
            val y1 = (strip.bottom * h).toInt().coerceAtMost(h)
            var darkCount = 0
            var total = 0
            var minX = x1; var maxX = x0; var minY = y1; var maxY = y0
            for (y in y0 until y1) {
                for (x in x0 until x1) {
                    val c = pixels[y * w + x]
                    val l = (((c shr 16) and 0xFF) * 299 + ((c shr 8) and 0xFF) * 587 + (c and 0xFF) * 114) / 1000
                    total++
                    if (l < 90) {
                        darkCount++
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
            if (darkCount.toFloat() / (w * h) > 0.02f && total > 0) {
                detected.add(
                    Region(
                        minX.toFloat() / w,
                        minY.toFloat() / h,
                        (maxX + 1).toFloat() / w,
                        (maxY + 1).toFloat() / h
                    )
                )
            }
        }
        return detected
    }
}
