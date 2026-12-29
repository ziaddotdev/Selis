package com.ziadev.selis.core.ocr

import android.content.Context
import android.graphics.Bitmap
import com.ziadev.selis.core.imaging.ncnn.NcnnNet
import com.ziadev.selis.core.model.OcrLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Offline OCR engine backed by PaddleOCR's detection + Arabic recognition models running on NCNN.
 *
 * The pipeline is: a 960px-max detection pass produces a text-probability map, connected bright
 * regions become line boxes, each box is cropped to 48px height and fed to the recogniser, and the
 * CTC output is decoded against the bundled dictionary. Both models are fully convolutional, so
 * every image size is accepted at run time.
 *
 * The recogniser emits Arabic in visual order (left-to-right as drawn). [visualToLogical] turns
 * that into the logical order the rest of the app expects.
 */
class PaddleOcrEngine(private val context: Context) : OcrEngine {
    override val id: String = "selis-paddleocr"

    private val mutex = Mutex()
    private var detNet: NcnnNet? = null
    private var recNet: NcnnNet? = null
    private var dict: List<String> = emptyList()

    override fun isLanguageInstalled(lang: OcrLang): Boolean =
        runCatching { context.assets.open("$ASSET_DIR/$DET_PARAM").close(); true }.getOrDefault(false)

    override suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult =
        withContext(Dispatchers.Default) {
            mutex.withLock {
                if (!ensureLoaded()) return@withLock OcrResult("", 0, emptyList(), dataMissing = true)
                val boxes = runCatching { detectLines(bitmap) }.getOrNull()
                    ?: return@withLock OcrResult("", 0, emptyList(), dataMissing = false)
                val blocks = ArrayList<OcrBlock>(boxes.size)
                for (box in boxes) {
                    val text = runCatching { recognizeBox(bitmap, box) }.getOrNull().orEmpty()
                    if (text.isBlank()) continue
                    blocks += OcrBlock(
                        text = text,
                        left = box.x0, top = box.y0, right = box.x1, bottom = box.y1,
                        confidence = (box.score * 100f).roundToInt().coerceIn(0, 100)
                    )
                }
                val confidence = if (blocks.isEmpty()) 0 else blocks.sumOf { it.confidence } / blocks.size
                OcrResult(
                    text = blocks.joinToString("\n") { it.text }.trim(),
                    confidence = confidence,
                    blocks = blocks,
                    dataMissing = false
                )
            }
        }

    private fun ensureLoaded(): Boolean {
        if (detNet != null && recNet != null && dict.isNotEmpty()) return true
        return runCatching {
            val assets = context.assets
            detNet = detNet ?: NcnnNet.fromAssets(assets, "$ASSET_DIR/$DET_NAME", THREADS)
            recNet = recNet ?: NcnnNet.fromAssets(assets, "$ASSET_DIR/$REC_NAME", THREADS)
            if (dict.isEmpty()) {
                dict = assets.open("$ASSET_DIR/$REC_DICT").bufferedReader().use { r ->
                    r.readLines().filter { it.isNotEmpty() }
                }
            }
            dict.isNotEmpty()
        }.getOrDefault(false)
    }

    // --- detection ---------------------------------------------------------

    private class LineBox(val x0: Int, val y0: Int, val x1: Int, val y1: Int, val score: Float)

    private fun detectLines(bitmap: Bitmap): List<LineBox> {
        val net = detNet ?: return emptyList()
        val w = bitmap.width
        val h = bitmap.height
        if (w < 8 || h < 8) return emptyList()
        val scale = DET_MAX_SIDE / max(w, h).toFloat()
        val nw = max(32, (w * scale / 32f).roundToInt() * 32)
        val nh = max(32, (h * scale / 32f).roundToInt() * 32)
        val small = if (nw != w || nh != h) Bitmap.createScaledBitmap(bitmap, nw, nh, true) else bitmap
        val chw = toNormalizedChw(small, nw, nh)
        if (small !== bitmap) small.recycle()

        val out = net.run(chw, 3, nh, nw)
        val prob = out.data()
        val ph = out.height()
        val pw = out.width()
        if (ph <= 0 || pw <= 0 || prob.size < ph * pw) return emptyList()

        val visited = BooleanArray(ph * pw)
        val sx = w.toFloat() / pw
        val sy = h.toFloat() / ph
        val stack = IntArray(ph * pw)
        val result = ArrayList<LineBox>()
        for (start in prob.indices) {
            if (visited[start] || prob[start] <= DET_THRESHOLD) continue
            var top = 0
            stack[top++] = start
            visited[start] = true
            var count = 0
            var sum = 0f
            var minX = pw; var maxX = -1; var minY = ph; var maxY = -1
            while (top > 0) {
                val idx = stack[--top]
                val y = idx / pw
                val x = idx - y * pw
                count++
                sum += prob[idx]
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
                if (x > 0) push(stack, visited, prob, idx - 1)?.let { stack[top++] = it }
                if (x < pw - 1) push(stack, visited, prob, idx + 1)?.let { stack[top++] = it }
                if (y > 0) push(stack, visited, prob, idx - pw)?.let { stack[top++] = it }
                if (y < ph - 1) push(stack, visited, prob, idx + pw)?.let { stack[top++] = it }
            }
            if (count < DET_MIN_PIXELS) continue
            val score = sum / count
            if (score < DET_MIN_SCORE) continue
            val bx0 = (minX * sx).toInt()
            val bx1 = ((maxX + 1) * sx).toInt()
            val by0 = (minY * sy).toInt()
            val by1 = ((maxY + 1) * sy).toInt()
            val bh = by1 - by0
            if (bh < 4) continue
            val padX = (bh * BOX_EXPAND_X).toInt()
            val padY = (bh * BOX_EXPAND_Y).toInt()
            val x0 = (bx0 - padX).coerceAtLeast(0)
            val x1 = (bx1 + padX).coerceAtMost(w)
            val y0 = (by0 - padY).coerceAtLeast(0)
            val y1 = (by1 + padY).coerceAtMost(h)
            if (x1 - x0 < 12 || y1 - y0 < 8) continue
            result += LineBox(x0, y0, x1, y1, score)
        }
        result.sortBy { it.y0 }
        return result
    }

    private fun push(stack: IntArray, visited: BooleanArray, prob: FloatArray, idx: Int): Int? {
        if (idx < 0 || idx >= prob.size) return null
        if (visited[idx] || prob[idx] <= DET_THRESHOLD) return null
        visited[idx] = true
        return idx
    }

    // --- recognition -------------------------------------------------------

    private fun recognizeBox(bitmap: Bitmap, box: LineBox): String {
        val net = recNet ?: return ""
        val cw = box.x1 - box.x0
        val ch = box.y1 - box.y0
        if (cw <= 0 || ch <= 0) return ""
        val crop = Bitmap.createBitmap(bitmap, box.x0, box.y0, cw, ch)
        val rw = min(REC_MAX_WIDTH, max(16, (cw * REC_HEIGHT.toFloat() / ch).roundToInt()))
        val scaled = Bitmap.createScaledBitmap(crop, rw, REC_HEIGHT, true)
        if (scaled !== crop) crop.recycle()
        val chw = toNormalizedChw(scaled, rw, REC_HEIGHT)
        scaled.recycle()

        val out = net.run(chw, 3, REC_HEIGHT, rw)
        val data = out.data()
        val steps = out.height()
        val classes = out.width()
        if (steps <= 0 || classes <= 0 || data.size < steps * classes) return ""
        val sb = StringBuilder()
        var prev = -1
        for (t in 0 until steps) {
            val base = t * classes
            var best = 0
            var bestVal = data[base]
            for (c in 1 until classes) {
                val v = data[base + c]
                if (v > bestVal) { bestVal = v; best = c }
            }
            if (best != 0 && best != prev && best - 1 < dict.size) sb.append(dict[best - 1])
            prev = best
        }
        return visualToLogical(sb.toString())
    }

    /** Builds a channel-first float tensor in [0,1] scaled the way the PaddleOCR models expect. */
    private fun toNormalizedChw(bitmap: Bitmap, w: Int, h: Int): FloatArray {
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = FloatArray(w * h * 3)
        val plane = w * h
        for (i in 0 until plane) {
            val c = pixels[i]
            out[i] = (((c shr 16) and 0xFF) - 127.5f) / 127.5f
            out[plane + i] = (((c shr 8) and 0xFF) - 127.5f) / 127.5f
            out[2 * plane + i] = ((c and 0xFF) - 127.5f) / 127.5f
        }
        return out
    }

    fun close() {
        runCatching { detNet?.close() }
        runCatching { recNet?.close() }
        detNet = null
        recNet = null
    }

    companion object {
        private const val ASSET_DIR = "paddleocr"
        private const val DET_NAME = "det"
        private const val REC_NAME = "arabic_rec"
        private const val REC_DICT = "arabic_rec_dict.txt"
        private const val DET_PARAM = "$DET_NAME.ncnn.param"
        private const val THREADS = 2
        private const val DET_MAX_SIDE = 960f
        private const val DET_THRESHOLD = 0.3f
        private const val DET_MIN_SCORE = 0.4f
        private const val DET_MIN_PIXELS = 40
        private const val BOX_EXPAND_X = 0.45f
        private const val BOX_EXPAND_Y = 0.25f
        private const val REC_HEIGHT = 48
        private const val REC_MAX_WIDTH = 640

        private val LTR_RUN = Regex("[0-9\\u0660-\\u0669A-Za-z:.,/\\-]+")

        /**
         * PaddleOCR draws Arabic right to left but emits the glyphs in the order they are drawn,
         * so the whole string is reversed and every left-to-right run (digits, latin, punctuation)
         * inside it is reversed back.
         */
        fun visualToLogical(text: String): String =
            LTR_RUN.replace(text.reversed()) { it.value.reversed() }
    }
}
