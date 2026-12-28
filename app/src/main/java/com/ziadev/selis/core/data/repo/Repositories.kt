package com.ziadev.selis.core.data.repo

import androidx.room.withTransaction
import com.ziadev.selis.core.data.file.FileStore
import com.ziadev.selis.core.data.local.DocumentDao
import com.ziadev.selis.core.data.local.DocumentEntity
import com.ziadev.selis.core.data.local.FolderDao
import com.ziadev.selis.core.data.local.FolderEntity
import com.ziadev.selis.core.data.local.PageDao
import com.ziadev.selis.core.data.local.PageEntity
import com.ziadev.selis.core.data.local.PageTextDao
import com.ziadev.selis.core.data.local.PageTextEntity
import com.ziadev.selis.core.data.local.SelisDatabase
import com.ziadev.selis.core.data.local.SignatureDao
import com.ziadev.selis.core.data.local.SignatureEntity
import com.ziadev.selis.core.model.Document
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.Folder
import com.ziadev.selis.core.model.OcrStatus
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.model.PageMetadata
import com.ziadev.selis.core.model.PageTextHit
import com.ziadev.selis.core.model.SignatureItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val metaJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

fun DocumentEntity.toDomain(): Document = Document(
    id = id,
    title = title,
    folderId = folderId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    pageCount = pageCount,
    coverPath = coverPath,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    ocrDisabled = ocrDisabled
)

fun PageEntity.toDomain(): Page = Page(
    id = id,
    documentId = documentId,
    index = index,
    originalPath = originalPath,
    processedPath = processedPath,
    maskPath = maskPath,
    quadJson = quadJson,
    rotation = rotation,
    filter = runCatching { FilterMode.valueOf(filter) }.getOrDefault(FilterMode.BLACK_WHITE),
    ocrStatus = runCatching { OcrStatus.valueOf(ocrStatus) }.getOrDefault(OcrStatus.PENDING)
)

fun FolderEntity.toDomain(): Folder = Folder(
    id = id,
    name = name,
    parentId = parentId,
    createdAt = createdAt,
    isSystem = isSystem
)

class DocumentRepository(
    private val database: SelisDatabase,
    private val documentDao: DocumentDao,
    private val pageDao: PageDao,
    private val pageTextDao: PageTextDao,
    val fileStore: FileStore
) {
    fun observeAll(): Flow<List<Document>> = documentDao.observeAll().map { it.map(DocumentEntity::toDomain) }

    fun observeTrash(): Flow<List<Document>> = documentDao.observeTrash().map { it.map(DocumentEntity::toDomain) }

    fun observeInFolder(folderId: String): Flow<List<Document>> =
        documentDao.observeInFolder(folderId).map { it.map(DocumentEntity::toDomain) }

    fun observeUnfiled(): Flow<List<Document>> =
        documentDao.observeUnfiled().map { it.map(DocumentEntity::toDomain) }

    fun observeById(id: String): Flow<Document?> = documentDao.observeById(id).map { it?.toDomain() }

    suspend fun getById(id: String): Document? = documentDao.getById(id)?.toDomain()

    fun observePages(documentId: String): Flow<List<Page>> =
        pageDao.observeByDocument(documentId).map { it.map(PageEntity::toDomain) }

    suspend fun getPages(documentId: String): List<Page> =
        pageDao.getByDocument(documentId).map(PageEntity::toDomain)

    suspend fun getPageById(pageId: String): Page? = pageDao.getById(pageId)?.toDomain()

    fun defaultTitle(): String {
        val fmt = SimpleDateFormat("d MMMM yyyy، h:mm a", Locale("ar"))
        return "مستند ${fmt.format(Date())}"
    }

    suspend fun createDocument(title: String = defaultTitle(), folderId: String? = null): Document {
        val now = System.currentTimeMillis()
        val id = fileStore.newDocumentId()
        val entity = DocumentEntity(
            id = id,
            title = title,
            folderId = folderId,
            createdAt = now,
            updatedAt = now,
            pageCount = 0,
            coverPath = null
        )
        documentDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun addPage(
        documentId: String,
        originalPath: String,
        processedPath: String? = null,
        filter: FilterMode = FilterMode.BLACK_WHITE,
        rotation: Int = 0,
        insertAtIndex: Int? = null
    ): Page {
        val existing = pageDao.getByDocument(documentId).toMutableList()
        val targetIndex = (insertAtIndex ?: existing.size).coerceIn(0, existing.size)
        val newPage = PageEntity(
            id = fileStore.newPageId(),
            documentId = documentId,
            index = targetIndex,
            originalPath = originalPath,
            processedPath = processedPath,
            maskPath = null,
            quadJson = null,
            rotation = rotation,
            filter = filter.name,
            ocrStatus = OcrStatus.PENDING.name
        )
        existing.add(targetIndex, newPage)
        val reindexed = existing.mapIndexed { idx, p -> p.copy(index = idx) }
        database.withTransaction {
            pageDao.upsertAll(reindexed)
            val cover = reindexed.firstOrNull()?.let { it.processedPath ?: it.originalPath }
            documentDao.updateSummary(documentId, reindexed.size, cover, System.currentTimeMillis())
        }
        return reindexed[targetIndex].toDomain()
    }

    suspend fun duplicatePage(page: Page): Page = withContext(Dispatchers.IO) {
        val existing = pageDao.getByDocument(page.documentId)
        val newIdx = existing.size
        val origDest = fileStore.originalFile(page.documentId, newIdx)
        File(page.originalPath).takeIf { it.exists() }?.copyTo(origDest, overwrite = true)
        val procDest = page.processedPath?.let { src ->
            val f = fileStore.processedFile(page.documentId, newIdx)
            File(src).takeIf { it.exists() }?.copyTo(f, overwrite = true)
            f.absolutePath
        }
        addPage(
            documentId = page.documentId,
            originalPath = origDest.absolutePath,
            processedPath = procDest,
            filter = page.filter,
            rotation = page.rotation,
            insertAtIndex = page.index + 1
        )
    }

    suspend fun reorderPages(documentId: String, orderedIds: List<String>) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            orderedIds.forEachIndexed { idx, pageId ->
                pageDao.updateIndex(pageId, idx)
            }
            val pages = pageDao.getByDocument(documentId)
            val cover = pages.firstOrNull()?.let { it.processedPath ?: it.originalPath }
            documentDao.updateSummary(documentId, pages.size, cover, now)
        }
    }

    suspend fun deletePage(page: Page) {
        database.withTransaction {
            pageDao.deleteById(page.id)
            pageTextDao.deleteByPage(page.id)
            val remaining = pageDao.getByDocument(page.documentId)
                .mapIndexed { idx, p -> p.copy(index = idx) }
            pageDao.upsertAll(remaining)
            val cover = remaining.firstOrNull()?.let { it.processedPath ?: it.originalPath }
            documentDao.updateSummary(page.documentId, remaining.size, cover, System.currentTimeMillis())
        }
    }

    suspend fun restorePage(page: Page) {
        val existing = pageDao.getByDocument(page.documentId).toMutableList()
        val insertIdx = page.index.coerceIn(0, existing.size)
        existing.add(
            insertIdx,
            PageEntity(
                id = page.id,
                documentId = page.documentId,
                index = insertIdx,
                originalPath = page.originalPath,
                processedPath = page.processedPath,
                maskPath = page.maskPath,
                quadJson = page.quadJson,
                rotation = page.rotation,
                filter = page.filter.name,
                ocrStatus = page.ocrStatus.name
            )
        )
        val reindexed = existing.mapIndexed { idx, p -> p.copy(index = idx) }
        database.withTransaction {
            pageDao.upsertAll(reindexed)
            val cover = reindexed.firstOrNull()?.let { it.processedPath ?: it.originalPath }
            documentDao.updateSummary(page.documentId, reindexed.size, cover, System.currentTimeMillis())
        }
    }

    suspend fun updatePageProcessed(pageId: String, documentId: String, filter: FilterMode, processedPath: String?) {
        database.withTransaction {
            pageDao.updateProcessed(pageId, filter.name, processedPath)
            val pages = pageDao.getByDocument(documentId)
            val cover = pages.firstOrNull()?.let { it.processedPath ?: it.originalPath }
            documentDao.updateSummary(documentId, pages.size, cover, System.currentTimeMillis())
        }
    }

    suspend fun updatePageRotation(pageId: String, rotation: Int) {
        pageDao.updateRotation(pageId, ((rotation % 360) + 360) % 360)
    }

    suspend fun updatePageMask(pageId: String, maskPath: String?) {
        pageDao.updateMask(pageId, maskPath)
    }

    suspend fun updatePageQuad(pageId: String, quadJson: String?) {
        pageDao.updateQuad(pageId, quadJson)
    }

    suspend fun updatePageOcrStatus(pageId: String, status: OcrStatus) {
        pageDao.updateOcrStatus(pageId, status.name)
    }

    suspend fun renameDocument(id: String, title: String) {
        documentDao.rename(id, title.trim().ifEmpty { defaultTitle() }, System.currentTimeMillis())
    }

    suspend fun moveToFolder(ids: List<String>, folderId: String?) {
        if (ids.isEmpty()) return
        documentDao.moveToFolder(ids, folderId, System.currentTimeMillis())
    }

    suspend fun softDelete(id: String) {
        documentDao.softDelete(id, System.currentTimeMillis())
    }

    suspend fun restore(id: String) {
        documentDao.restore(id)
    }

    suspend fun setOcrDisabled(id: String, disabled: Boolean) {
        database.withTransaction {
            documentDao.setOcrDisabled(id, disabled)
            val pages = pageDao.getByDocument(id)
            pages.forEach {
                pageDao.updateOcrStatus(it.id, if (disabled) OcrStatus.DISABLED.name else OcrStatus.PENDING.name)
            }
        }
    }

    suspend fun permanentlyDelete(id: String) = withContext(Dispatchers.IO) {
        database.withTransaction {
            pageTextDao.deleteByDocument(id)
            pageDao.deleteByDocument(id)
            documentDao.deleteById(id)
        }
        fileStore.deleteDocumentFiles(id)
    }

    suspend fun purgeExpiredTrash(maxAgeMs: Long = 30L * 24 * 60 * 60 * 1000L) = withContext(Dispatchers.IO) {
        val cutoff = System.currentTimeMillis() - maxAgeMs
        val expiredIds = documentDao.getDeletedIdsBefore(cutoff)
        expiredIds.forEach { permanentlyDelete(it) }
    }

    suspend fun loadPageMetadata(documentId: String, pageIndex: Int): PageMetadata = withContext(Dispatchers.IO) {
        val file = fileStore.pageJsonFile(documentId, pageIndex)
        if (!file.exists()) return@withContext PageMetadata()
        runCatching { metaJson.decodeFromString(PageMetadata.serializer(), file.readText()) }
            .getOrDefault(PageMetadata())
    }

    suspend fun savePageMetadata(documentId: String, pageIndex: Int, metadata: PageMetadata) = withContext(Dispatchers.IO) {
        val file = fileStore.pageJsonFile(documentId, pageIndex)
        file.writeText(metaJson.encodeToString(PageMetadata.serializer(), metadata))
    }
}

class FolderRepository(
    private val folderDao: FolderDao,
    private val documentDao: DocumentDao,
    private val fileStore: FileStore
) {
    fun observeAll(): Flow<List<Folder>> = folderDao.observeAll().map { it.map(FolderEntity::toDomain) }

    fun observeDocumentCount(folderId: String): Flow<Int> = folderDao.observeDocumentCount(folderId)

    suspend fun getDocumentCount(folderId: String): Int = folderDao.getDocumentCount(folderId)

    suspend fun createFolder(name: String, parentId: String? = null): Folder {
        val entity = FolderEntity(
            id = fileStore.newFolderId(),
            name = name.trim(),
            parentId = parentId,
            createdAt = System.currentTimeMillis(),
            isSystem = false
        )
        folderDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun renameFolder(id: String, name: String) {
        folderDao.rename(id, name.trim())
    }

    suspend fun deleteFolderUnfilingDocuments(id: String) {
        documentDao.unfileFolder(id)
        folderDao.delete(id)
    }
}

class SearchRepository(
    private val pageTextDao: PageTextDao,
    private val fileStore: FileStore
) {
    fun observePageText(pageId: String): Flow<PageTextEntity?> = pageTextDao.observeByPage(pageId)

    suspend fun getPageText(pageId: String): PageTextEntity? = pageTextDao.getByPage(pageId)

    suspend fun getDocumentTexts(documentId: String): List<PageTextEntity> = pageTextDao.getByDocument(documentId)

    suspend fun savePageText(
        documentId: String,
        pageId: String,
        pageIndex: Int,
        rawText: String,
        normalizedText: String,
        lang: String
    ) = withContext(Dispatchers.IO) {
        val entity = PageTextEntity(
            pageId = pageId,
            documentId = documentId,
            text = rawText,
            normalized = normalizedText,
            lang = lang,
            updatedAt = System.currentTimeMillis()
        )
        pageTextDao.upsert(entity)
        fileStore.ocrTextFile(documentId, pageIndex).writeText(rawText)
    }

    fun searchFts(normalizedQuery: String): Flow<List<PageTextHit>> {
        val ftsQuery = normalizedQuery
            .split(" ")
            .map { it.trim().replace("\"", "") }
            .filter { it.isNotEmpty() }
            .joinToString(" AND ") { "$it*" }
        return pageTextDao.search(ftsQuery)
    }
}

class SignatureRepository(
    private val signatureDao: SignatureDao,
    private val fileStore: FileStore
) {
    fun observeAll(): Flow<List<SignatureItem>> =
        signatureDao.observeAll().map { list -> list.map { SignatureItem(it.id, it.path, it.createdAt) } }

    suspend fun addSignature(id: String, path: String) {
        signatureDao.insert(SignatureEntity(id = id, path = path, createdAt = System.currentTimeMillis()))
    }

    suspend fun deleteSignature(item: SignatureItem) = withContext(Dispatchers.IO) {
        signatureDao.delete(item.id)
        File(item.path).takeIf { it.exists() }?.delete()
    }

    fun newSignatureFile(): Pair<String, File> = fileStore.newSignatureFile()
}
