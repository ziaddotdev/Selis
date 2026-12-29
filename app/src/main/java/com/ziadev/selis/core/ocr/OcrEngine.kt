package com.ziadev.selis.core.ocr

import android.content.Context
import android.graphics.Bitmap
import com.ziadev.selis.core.model.OcrLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Exact Arabic normalization function used identically at index time and query time */
fun normalizeArabic(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        val mapped = when (ch) {
            'أ', 'إ', 'آ', 'ٱ' -> 'ا'
            'ى' -> 'ي'
            'ة' -> 'ه'
            'ؤ' -> 'و'
            'ئ' -> 'ي'
            'ک' -> 'ك'
            'ی' -> 'ي'
            else -> ch
        }
        // Strip tashkeel (U+064B..U+0652) and tatweel (U+0640)
        if (mapped.code in 0x064B..0x0652 || mapped.code == 0x0640) continue
        if (mapped.isWhitespace()) {
            if (sb.isEmpty() || sb.last() == ' ') continue
            sb.append(' ')
        } else {
            sb.append(mapped.lowercaseChar())
        }
    }
    return sb.toString().trim()
}

/**
 * True when the first strong directional character in [text] is right-to-left.
 * The direction of the OCR text is decided from its own content, never from the device locale.
 */
fun isRtlText(text: String): Boolean {
    for (ch in text) {
        val code = ch.code
        // Arabic, Arabic Supplement, Arabic Extended-A, Arabic Presentation Forms, Hebrew
        if (code in 0x0590..0x08FF || code in 0xFB1D..0xFDFF || code in 0xFE70..0xFEFF) return true
        if (code in 'a'.code..'z'.code || code in 'A'.code..'Z'.code) return false
    }
    return false
}

data class OcrBlock(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val confidence: Int
)

data class OcrResult(
    val text: String,
    val confidence: Int,
    val blocks: List<OcrBlock> = emptyList(),
    val dataMissing: Boolean = false
)

/** Pluggable OCR engine contract so another engine can swap cleanly without touching UI */
interface OcrEngine {
    val id: String
    fun isLanguageInstalled(lang: OcrLang): Boolean
    suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult
}
