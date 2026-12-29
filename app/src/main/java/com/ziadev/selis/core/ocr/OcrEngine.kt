package com.ziadev.selis.core.ocr

import android.content.Context
import android.graphics.Bitmap
import com.googlecode.tesseract.android.TessBaseAPI
import com.ziadev.selis.core.model.OcrLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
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

/**
 * Offline OCR engine backed by Tesseract4Android (Tesseract 5 core).
 *
 * Language files live in [Context.getFilesDir]/tessdata and are copied there from the APK
 * assets on first use, so recognition never touches the network.
 */
class LocalOcrEngine(private val context: Context) : OcrEngine {
    override val id: String = "selis-tesseract"

    private val mutex = Mutex()
    private var tess: TessBaseAPI? = null
    private var loadedLang: String? = null

    /** Tesseract expects `<dataPath>/tessdata/<lang>.traineddata`. */
    private val dataPath: String get() = context.filesDir.absolutePath

    fun tessdataDir(): File = File(context.filesDir, "tessdata").apply { mkdirs() }

    /** Copies bundled traineddata from the APK into the app's private storage. */
    fun ensureBundledAssetsCopied() {
        val assetManager = context.assets
        val bundled = runCatching { assetManager.list("tessdata") }.getOrNull() ?: return
        for (name in bundled) {
            if (!name.endsWith(".traineddata")) continue
            val out = File(tessdataDir(), name)
            val assetSize = runCatching {
                assetManager.openFd("tessdata/$name").use { it.length }
            }.getOrDefault(-1L)
            val upToDate = out.exists() && out.length() > 0L &&
                (assetSize <= 0L || out.length() == assetSize)
            if (upToDate) continue
            runCatching {
                assetManager.open("tessdata/$name").use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
    }

    fun installedFiles(): List<File> =
        tessdataDir().listFiles()?.filter { it.isFile && it.name.endsWith(".traineddata") }.orEmpty()

    override fun isLanguageInstalled(lang: OcrLang): Boolean = lang.code.split("+").all { code ->
        File(tessdataDir(), "$code.traineddata").exists()
    }

    override suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            ensureBundledAssetsCopied()
            if (!isLanguageInstalled(lang)) {
                return@withLock OcrResult(text = "", confidence = 0, dataMissing = true)
            }
            val api = tess ?: TessBaseAPI().also { tess = it }
            val langCode = lang.code
            if (loadedLang != langCode) {
                // init() can be called again on the same instance to switch languages
                val ok = runCatching { api.init(dataPath, langCode) }.getOrDefault(false)
                if (!ok) {
                    loadedLang = null
                    return@withLock OcrResult(text = "", confidence = 0, dataMissing = true)
                }
                api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
                api.setVariable("preserve_interword_spaces", "1")
                loadedLang = langCode
            }
            val raw = runCatching {
                api.setImage(bitmap)
                api.getUTF8Text().orEmpty()
            }.getOrNull() ?: return@withLock OcrResult(text = "", confidence = 0, dataMissing = true)
            val confidence = runCatching { api.meanConfidence() }.getOrDefault(0)
            runCatching { api.clear() }
            OcrResult(text = raw.trim(), confidence = confidence, dataMissing = false)
        }
    }

    /** Frees the native Tesseract instance. Call from the owning scope's teardown. */
    fun close() {
        runCatching { tess?.recycle() }
        tess = null
        loadedLang = null
    }
}
