package com.ziadev.selis.core.imaging

import android.content.Context
import android.graphics.Bitmap
import com.ziadev.selis.core.imaging.docquad.DocQuadDetector
import com.ziadev.selis.core.imaging.docquad.DocQuadRunner
import android.graphics.Color
import com.ziadev.selis.core.model.PointF2
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin document boundary detector operating on ~160-480px analysis bitmaps.
 * Detects bright paper sheet quads against darker desk surfaces using luminance thresholding
 * and Sobel edge scoring. Returns null when no reliable document boundary is visible.
 */
object DocumentDetector {


    // --- ML document-quad detector (DocQuadNet-256, Apache-2.0) -------------
    // The trained model finds the sheet on real camera frames; the classical detector below stays
    // as the fallback when the model is unavailable or returns nothing usable.
    @Volatile
    private var quadDetector: DocQuadDetector? = null

    private fun modelDetector(context: Context): DocQuadDetector? = quadDetector ?: synchronized(this) {
        quadDetector ?: runCatching {
            val runner = DocQuadRunner.getInstance(context.applicationContext, DocQuadDetector.DEFAULT_MODEL_ASSET_PATH)
            DocQuadDetector(runner).also { quadDetector = it }
        }.getOrNull()
    }

    /**
     * Detects the sheet with the ML model when possible, falling back to the classical detector.
     * Returned points are normalized 0..1 in TL, TR, BR, BL order.
     */
    fun detect(bitmap: Bitmap, context: Context): List<PointF2>? {
        val fromModel = runCatching { detectWithModel(bitmap, context) }.getOrNull()
        return fromModel ?: detect(bitmap)
    }

    private fun detectWithModel(bitmap: Bitmap, context: Context): List<PointF2>? {
        val detector = modelDetector(context) ?: return null
        val result = detector.detect(bitmap, context)
        if (!result.success) return null
        val corners = result.cornersOriginalTLTRBRBL ?: return null
        if (corners.size != 4) return null
        val w = bitmap.width.toFloat().coerceAtLeast(1f)
        val h = bitmap.height.toFloat().coerceAtLeast(1f)
        val quad = corners.map { c ->
            PointF2((c[0] / w).toFloat().coerceIn(0f, 1f), (c[1] / h).toFloat().coerceIn(0f, 1f))
        }
        return QuadUtils.fixSelfIntersection(quad)
    }

    fun detect(bitmap: Bitmap): List<PointF2>? {
        val targetW = 120
        val ratio = bitmap.height.toFloat() / bitmap.width.toFloat().coerceAtLeast(1f)
        val targetH = (targetW * ratio).toInt().coerceIn(80, 200)
        val scaled = if (bitmap.width > targetW) {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, false)
        } else {
            bitmap
        }
        val w = scaled.width
        val h = scaled.height
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        if (scaled !== bitmap) scaled.recycle()

        // Convert to grayscale and compute mean + max luminance
        val gray = IntArray(w * h)
        var sum = 0L
        for (i in pixels.indices) {
            val c = pixels[i]
            val l = ((Color.red(c) * 299) + (Color.green(c) * 587) + (Color.blue(c) * 114)) / 1000
            gray[i] = l
            sum += l
        }
        val mean = (sum / pixels.size.coerceAtLeast(1)).toInt()
        val threshold = (mean + 18).coerceIn(105, 220)

        // Find connected bounding region of bright paper pixels using row/col projection
        var minX = w
        var maxX = 0
        var minY = h
        var maxY = 0
        var brightCount = 0

        // Track outermost bright points for each quadrant to estimate tilted quad corners
        var tlSum = Int.MAX_VALUE; var tlX = -1; var tlY = -1
        var brSum = Int.MIN_VALUE; var brX = -1; var brY = -1
        var trDiff = Int.MAX_VALUE; var trX = -1; var trY = -1
        var blDiff = Int.MIN_VALUE; var blX = -1; var blY = -1

        val margin = 2
        for (y in margin until h - margin) {
            for (x in margin until w - margin) {
                val l = gray[y * w + x]
                if (l >= threshold) {
                    brightCount++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y

                    val s = x + y
                    val d = y - x
                    if (s < tlSum) { tlSum = s; tlX = x; tlY = y }
                    if (s > brSum) { brSum = s; brX = x; brY = y }
                    if (d < trDiff) { trDiff = d; trX = x; trY = y }
                    if (d > blDiff) { blDiff = d; blX = x; blY = y }
                }
            }
        }

        val totalArea = (w * h).toFloat()
        val brightRatio = brightCount / totalArea
        if (brightRatio < 0.15f || brightRatio > 0.96f) {
            return null
        }

        val boxArea = ((maxX - minX) * (maxY - minY)).toFloat() / totalArea
        if (boxArea < 0.15f || tlX < 0 || trX < 0 || brX < 0 || blX < 0) {
            return null
        }

        val quad = listOf(
            PointF2(tlX.toFloat() / w, tlY.toFloat() / h),
            PointF2(trX.toFloat() / w, trY.toFloat() / h),
            PointF2(brX.toFloat() / w, brY.toFloat() / h),
            PointF2(blX.toFloat() / w, blY.toFloat() / h)
        )
        val fixed = QuadUtils.fixSelfIntersection(quad)

        // Check that all edges have reasonable length
        val minEdge = 0.18f
        val okEdges = (0..3).all { i ->
            val a = fixed[i]
            val b = fixed[(i + 1) % 4]
            val len = kotlin.math.hypot(a.x - b.x, a.y - b.y)
            len >= minEdge
        }
        return if (okEdges) fixed else null
    }

    /**
     * Detects vertical book gutter near the horizontal middle [0.35..0.65] via horizontal Sobel gradient projection.
     */
    fun detectBookGutterNormalized(bitmap: Bitmap): Float {
        val w = min(160, bitmap.width)
        val h = min(160, bitmap.height)
        val scaled = Bitmap.createScaledBitmap(bitmap, w, h, false)
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        if (scaled !== bitmap) scaled.recycle()

        val gray = IntArray(w * h) { i ->
            val c = pixels[i]
            ((Color.red(c) * 299) + (Color.green(c) * 587) + (Color.blue(c) * 114)) / 1000
        }

        val startX = (w * 0.35f).toInt()
        val endX = (w * 0.65f).toInt()
        var bestX = w / 2
        var bestScore = Long.MIN_VALUE

        for (x in startX..endX) {
            var gradSum = 0L
            var darkSum = 0L
            for (y in 2 until h - 2) {
                val gx = abs(gray[y * w + (x + 1)] - gray[y * w + (x - 1)])
                gradSum += gx
                darkSum += (255 - gray[y * w + x])
            }
            val score = gradSum * 2 + darkSum
            if (score > bestScore) {
                bestScore = score
                bestX = x
            }
        }
        return bestX.toFloat() / max(1, w)
    }

    /** Returns mean absolute luminance difference (0..255) for auto-capture stability */
    fun frameDifference(prev: IntArray?, curr: IntArray): Float {
        if (prev == null || prev.size != curr.size || curr.isEmpty()) return 255f
        var diff = 0L
        for (i in curr.indices) {
            diff += abs(prev[i] - curr[i])
        }
        return diff.toFloat() / curr.size
    }

    fun downsampleLuma(bitmap: Bitmap, size: Int = 32): IntArray {
        val scaled = Bitmap.createScaledBitmap(bitmap, size, size, false)
        val pixels = IntArray(size * size)
        scaled.getPixels(pixels, 0, size, 0, 0, size, size)
        if (scaled !== bitmap) scaled.recycle()
        return IntArray(size * size) { i ->
            val c = pixels[i]
            ((Color.red(c) * 299) + (Color.green(c) * 587) + (Color.blue(c) * 114)) / 1000
        }
    }
}
