package com.ziadev.selis.core.ocr

import com.ziadev.selis.core.data.repo.DocumentRepository
import com.ziadev.selis.core.data.repo.SearchRepository
import com.ziadev.selis.core.data.settings.SettingsRepository
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.OcrLang
import com.ziadev.selis.core.model.OcrStatus
import com.ziadev.selis.core.model.Page
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Runs OCR over a document's pages and writes the result into the search index.
 *
 * The raw text is stored with the page (page_text + the FTS index) so library search can match
 * document content, and the page's OCR status reflects what actually happened.
 */
class OcrIndexer(
    private val ocrEngine: OcrEngine,
    private val documentRepository: DocumentRepository,
    private val searchRepository: SearchRepository,
    private val settingsRepository: SettingsRepository,
    private val scope: CoroutineScope
) {
    /** Fire-and-forget indexing used after a scan session is saved. */
    fun indexDocumentInBackground(documentId: String) {
        scope.launch { runCatching { indexDocument(documentId) } }
    }

    suspend fun indexDocument(documentId: String, force: Boolean = false) = withContext(Dispatchers.IO) {
        if (!force && !settingsRepository.autoIndexOcr.first()) return@withContext
        val document = documentRepository.getById(documentId) ?: return@withContext
        if (document.ocrDisabled) return@withContext
        val lang = settingsRepository.ocrLang.first()
        if (!ocrEngine.isLanguageInstalled(lang)) return@withContext
        for (page in documentRepository.getPages(documentId)) {
            indexPage(documentId, page, lang)
        }
    }

    suspend fun indexPage(documentId: String, page: Page, lang: OcrLang) = withContext(Dispatchers.IO) {
        val alreadyIndexed = searchRepository.getPageText(page.id)?.text?.isNotBlank() == true
        if (alreadyIndexed && page.ocrStatus == OcrStatus.DONE) return@withContext

        val bitmap = PerspectiveWarper.decodeSampled(page.processedPath ?: page.originalPath, 2000)
        if (bitmap == null) {
            documentRepository.updatePageOcrStatus(page.id, OcrStatus.FAILED)
            return@withContext
        }

        documentRepository.updatePageOcrStatus(page.id, OcrStatus.RUNNING)
        val result = runCatching { ocrEngine.recognize(bitmap, lang) }.getOrNull()
        bitmap.recycle()

        when {
            result == null -> documentRepository.updatePageOcrStatus(page.id, OcrStatus.FAILED)
            result.dataMissing -> documentRepository.updatePageOcrStatus(page.id, OcrStatus.PENDING)
            result.text.isBlank() -> documentRepository.updatePageOcrStatus(page.id, OcrStatus.FAILED)
            else -> {
                searchRepository.savePageText(
                    documentId = documentId,
                    pageId = page.id,
                    pageIndex = page.index,
                    rawText = result.text,
                    normalizedText = normalizeArabic(result.text),
                    lang = lang.code
                )
                documentRepository.updatePageOcrStatus(page.id, OcrStatus.DONE)
            }
        }
    }
}
