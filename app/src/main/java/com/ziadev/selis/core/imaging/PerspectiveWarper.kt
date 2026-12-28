package com.ziadev.selis.core.imaging

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import com.ziadev.selis.core.model.PointF2
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin perspective warper using an exact 3x3 homography solved via Gaussian elimination
 * with inverse bilinear sampling, plus EXIF-aware memory-safe Bitmap decoding.
 */
object PerspectiveWarper {

    fun decodeSampled(path: String, maxLongSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val longSide = max(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (longSide / sampleSize > maxLongSide) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeFile(path, opts) ?: return null
        val exifDeg = readExifDegrees(path)
        return if (exifDeg != 0) rotateBitmap(raw, exifDeg) else raw
    }

    fun readExifDegrees(path: String): Int {
        return try {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: Exception) {
            0
        }
    }

    fun readExifTag(path: String): Int {
        return try {
            ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    fun rotateBitmap(source: Bitmap, degrees: Int): Bitmap {
        val norm = ((degrees % 360) + 360) % 360
        if (norm == 0) return source
        val m = Matrix().apply { postRotate(norm.toFloat()) }
        val out = Bitmap.createBitmap(source, 0, 0, source.width, source.height, m, true)
        if (out !== source) source.recycle()
        return out
    }

    fun warp(source: Bitmap, quad: List<PointF2>, rotationDegrees: Int = 0): Bitmap {
        val q = QuadUtils.fixSelfIntersection(quad)
        val sw = source.width
        val sh = source.height
        val (outW, outH) = QuadUtils.outputSize(q, sw, sh)

        val dstPts = arrayOf(
            0.0 to 0.0,
            outW.toDouble() to 0.0,
            outW.toDouble() to outH.toDouble(),
            0.0 to outH.toDouble()
        )
        val srcPts = q.map { (it.x * sw).toDouble() to (it.y * sh).toDouble() }.toTypedArray()

        // Solve inverse homography mapping destination pixel -> source pixel
        val h = computeHomography(dstPts, srcPts)
            ?: return rotateBitmap(source.copy(Bitmap.Config.ARGB_8888, true), rotationDegrees)

        val srcPixels = IntArray(sw * sh)
        source.getPixels(srcPixels, 0, sw, 0, 0, sw, sh)
        val dstPixels = IntArray(outW * outH)

        for (y in 0 until outH) {
            val rowOffset = y * outW
            for (x in 0 until outW) {
                val denom = h[6] * x + h[7] * y + 1.0
                if (abs(denom) < 1e-8) continue
                val sx = (h[0] * x + h[1] * y + h[2]) / denom
                val sy = (h[3] * x + h[4] * y + h[5]) / denom

                val x0 = sx.toInt().coerceIn(0, sw - 1)
                val y0 = sy.toInt().coerceIn(0, sh - 1)
                val x1 = (x0 + 1).coerceAtMost(sw - 1)
                val y1 = (y0 + 1).coerceAtMost(sh - 1)
                val fx = (sx - x0).toFloat().coerceIn(0f, 1f)
                val fy = (sy - y0).toFloat().coerceIn(0f, 1f)

                val p00 = srcPixels[y0 * sw + x0]
                val p10 = srcPixels[y0 * sw + x1]
                val p01 = srcPixels[y1 * sw + x0]
                val p11 = srcPixels[y1 * sw + x1]

                dstPixels[rowOffset + x] = bilerp(p00, p10, p01, p11, fx, fy)
            }
        }

        val warped = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        warped.setPixels(dstPixels, 0, outW, 0, 0, outW, outH)
        return if (rotationDegrees % 360 != 0) rotateBitmap(warped, rotationDegrees) else warped
    }

    private fun bilerp(p00: Int, p10: Int, p01: Int, p11: Int, fx: Float, fy: Float): Int {
        val w00 = (1f - fx) * (1f - fy)
        val w10 = fx * (1f - fy)
        val w01 = (1f - fx) * fy
        val w11 = fx * fy

        val r = (((p00 shr 16) and 0xFF) * w00 +
            ((p10 shr 16) and 0xFF) * w10 +
            ((p01 shr 16) and 0xFF) * w01 +
            ((p11 shr 16) and 0xFF) * w11).toInt().coerceIn(0, 255)
        val g = (((p00 shr 8) and 0xFF) * w00 +
            ((p10 shr 8) and 0xFF) * w10 +
            ((p01 shr 8) and 0xFF) * w01 +
            ((p11 shr 8) and 0xFF) * w11).toInt().coerceIn(0, 255)
        val b = ((p00 and 0xFF) * w00 +
            (p10 and 0xFF) * w10 +
            (p01 and 0xFF) * w01 +
            (p11 and 0xFF) * w11).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun computeHomography(
        from: Array<Pair<Double, Double>>,
        to: Array<Pair<Double, Double>>
    ): DoubleArray? {
        val a = Array(8) { DoubleArray(9) }
        for (i in 0 until 4) {
            val (x, y) = from[i]
            val (u, v) = to[i]
            a[i * 2][0] = x
            a[i * 2][1] = y
            a[i * 2][2] = 1.0
            a[i * 2][6] = -x * u
            a[i * 2][7] = -y * u
            a[i * 2][8] = u

            a[i * 2 + 1][3] = x
            a[i * 2 + 1][4] = y
            a[i * 2 + 1][5] = 1.0
            a[i * 2 + 1][6] = -x * v
            a[i * 2 + 1][7] = -y * v
            a[i * 2 + 1][8] = v
        }
        // Gaussian elimination with partial pivoting
        for (col in 0 until 8) {
            var pivot = col
            for (row in col + 1 until 8) {
                if (abs(a[row][col]) > abs(a[pivot][col])) pivot = row
            }
            if (abs(a[pivot][col]) < 1e-10) return null
            val tmp = a[col]; a[col] = a[pivot]; a[pivot] = tmp
            val div = a[col][col]
            for (k in col..8) a[col][k] /= div
            for (row in 0 until 8) {
                if (row == col) continue
                val factor = a[row][col]
                for (k in col..8) a[row][k] -= factor * a[col][k]
            }
        }
        return DoubleArray(8) { a[it][8] }
    }

    /** Splits a book spread bitmap vertically at normalizedX into right & left (RTL order) or left & right */
    fun splitBookSpread(source: Bitmap, splitNormalizedX: Float, rtlOrder: Boolean): Pair<Bitmap, Bitmap> {
        val splitX = (source.width * splitNormalizedX.coerceIn(0.25f, 0.75f)).toInt()
        val left = Bitmap.createBitmap(source, 0, 0, splitX, source.height)
        val right = Bitmap.createBitmap(source, splitX, 0, (source.width - splitX).coerceAtLeast(1), source.height)
        return if (rtlOrder) right to left else left to right
    }
}
