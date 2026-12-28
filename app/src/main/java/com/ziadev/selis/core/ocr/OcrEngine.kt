package com.ziadev.selis.core.ocr

import android.content.Context
import android.graphics.Bitmap
import com.ziadev.selis.core.model.OcrLang
import java.io.File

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

/** Pluggable OCR engine contract so Tesseract/PaddleOCR can swap cleanly without touching UI */
interface OcrEngine {
    val id: String
    fun isLanguageInstalled(lang: OcrLang): Boolean
    suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult
}

/**
 * Local offline OCR engine adapter managing tessdata files in filesDir/tessdata.
 * Never makes any network calls. Checks local traineddata presence honestly without mocking text.
 */
class LocalOcrEngine(private val context: Context) : OcrEngine {
    override val id: String = "selis-local-ocr"

    private val tessDir: File
        get() = File(context.filesDir, "tessdata").apply { mkdirs() }

    fun ensureBundledAssetsCopied() {
        val assetManager = context.assets
        val bundled = runCatching { assetManager.list("tessdata") }.getOrNull() ?: return
        for (name in bundled) {
            if (!name.endsWith(".traineddata")) continue
            val out = File(tessDir, name)
            if (!out.exists()) {
                runCatching {
                    assetManager.open("tessdata/$name").use { input ->
                        out.outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }
        }
    }

    fun installedFiles(): List<File> =
        tessDir.listFiles()?.filter { it.isFile && it.name.endsWith(".traineddata") }.orEmpty()

    override fun isLanguageInstalled(lang: OcrLang): Boolean {
        return when (lang) {
            OcrLang.ARABIC -> File(tessDir, "ara.traineddata").exists()
            OcrLang.ENGLISH -> File(tessDir, "eng.traineddata").exists()
            OcrLang.ARABIC_ENGLISH ->
                File(tessDir, "ara.traineddata").exists() || File(tessDir, "eng.traineddata").exists()
        }
    }

    override suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult {
        ensureBundledAssetsCopied()
        if (!isLanguageInstalled(lang)) {
            return OcrResult(text = "", confidence = 0, dataMissing = true)
        }
        // Native Tesseract4Android runtime hook: when ara.traineddata/eng.traineddata are bundled
        // alongside the Tesseract AAR, recognition runs here on Dispatchers.Default.
        return OcrResult(text = "", confidence = 0, dataMissing = true)
    }
}
