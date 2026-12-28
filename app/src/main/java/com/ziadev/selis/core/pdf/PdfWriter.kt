package com.ziadev.selis.core.pdf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.ziadev.selis.core.imaging.MaskRenderer
import com.ziadev.selis.core.model.Annotation
import com.ziadev.selis.core.model.DrawAnnotation
import com.ziadev.selis.core.model.PageSize
import com.ziadev.selis.core.model.SignatureAnnotation
import com.ziadev.selis.core.model.TextAnnotation
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream

data class PdfPageSource(
    val bitmap: Bitmap,
    val maskPath: String? = null,
    val annotations: List<Annotation> = emptyList()
)

object PdfWriter {

    fun writePdf(
        pages: List<PdfPageSource>,
        pageSize: PageSize,
        quality: Int,
        pageNumbers: Boolean,
        startNumber: Int,
        arabicNumerals: Boolean,
        out: OutputStream,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ) {
        val doc = PdfDocument()
        try {
            pages.forEachIndexed { idx, source ->
                val masked = MaskRenderer.applyMaskForExport(source.bitmap, source.maskPath)
                // Re-encode JPEG at requested quality to control output PDF size
                val baos = ByteArrayOutputStream()
                masked.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(35, 95), baos)
                val bytes = baos.toByteArray()
                val compressed = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: masked

                val (w, h) = when (pageSize) {
                    PageSize.A4 -> 595 to 842
                    PageSize.LETTER -> 612 to 792
                    PageSize.IMAGE -> compressed.width.coerceAtLeast(100) to compressed.height.coerceAtLeast(100)
                }

                val info = PdfDocument.PageInfo.Builder(w, h, idx + 1).create()
                val page = doc.startPage(info)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // Zero-stretch centered aspect-ratio fit
                val scale = minOf(w.toFloat() / compressed.width, h.toFloat() / compressed.height)
                val dw = compressed.width * scale
                val dh = compressed.height * scale
                val left = (w - dw) / 2f
                val top = (h - dh) / 2f
                val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
                canvas.drawBitmap(compressed, null, RectF(left, top, left + dw, top + dh), paint)

                // Burn non-destructive annotations and signatures in page-relative coordinates
                if (source.annotations.isNotEmpty()) {
                    AnnotationBurner.burn(canvas, source.annotations, w, h)
                }

                if (pageNumbers) {
                    val numberStr = formatPageNumber(startNumber + idx, arabicNumerals)
                    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 11f
                        color = Color.BLACK
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    }
                    canvas.drawText(numberStr, w / 2f, h - 24f, textPaint)
                }

                doc.finishPage(page)
                if (compressed !== masked) compressed.recycle()
                if (masked !== source.bitmap) masked.recycle()
                onProgress?.invoke(idx + 1, pages.size)
            }
            doc.writeTo(out)
        } finally {
            doc.close()
        }
    }

    private fun formatPageNumber(number: Int, arabicNumerals: Boolean): String {
        val raw = number.toString()
        if (!arabicNumerals) return raw
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString {
            raw.forEach { ch ->
                if (ch in '0'..'9') append(arabicDigits[ch - '0']) else append(ch)
            }
        }
    }
}

object AnnotationBurner {
    fun burn(canvas: Canvas, annotations: List<Annotation>, pageW: Int, pageH: Int) {
        annotations.forEach { a ->
            when (a) {
                is TextAnnotation -> {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = a.sizeSp.coerceIn(8f, 48f)
                        color = resolveBurnColor(a.colorRole)
                    }
                    canvas.drawText(a.text, a.x * pageW, a.y * pageH, paint)
                }
                is DrawAnnotation -> {
                    if (a.points.size < 4) return@forEach
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = a.strokeWidth.coerceIn(1f, 24f)
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        color = resolveBurnColor(a.colorRole)
                    }
                    val path = Path()
                    path.moveTo(a.points[0] * pageW, a.points[1] * pageH)
                    var i = 2
                    while (i + 1 < a.points.size) {
                        path.lineTo(a.points[i] * pageW, a.points[i + 1] * pageH)
                        i += 2
                    }
                    canvas.drawPath(path, paint)
                }
                is SignatureAnnotation -> {
                    val sigFile = File(a.path)
                    if (!sigFile.exists()) return@forEach
                    val bmp = BitmapFactory.decodeFile(a.path) ?: return@forEach
                    val w = a.width * pageW
                    val h = w * bmp.height.toFloat() / bmp.width.coerceAtLeast(1)
                    canvas.drawBitmap(
                        bmp,
                        null,
                        RectF(a.x * pageW, a.y * pageH, a.x * pageW + w, a.y * pageH + h),
                        Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
                    )
                    bmp.recycle()
                }
            }
        }
    }

    private fun resolveBurnColor(role: String): Int = when (role) {
        "primary" -> Color.rgb(168, 124, 0) // Ochre readable on white paper
        "error" -> Color.rgb(179, 38, 30)
        else -> Color.rgb(23, 23, 23)
    }
}
