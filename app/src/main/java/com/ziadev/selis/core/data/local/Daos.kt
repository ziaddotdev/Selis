package com.ziadev.selis.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.ziadev.selis.core.model.PageTextHit
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeTrash(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 AND folderId = :folderId ORDER BY updatedAt DESC")
    fun observeInFolder(folderId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 AND folderId IS NULL ORDER BY updatedAt DESC")
    fun observeUnfiled(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DocumentEntity?

    @Query("SELECT id FROM documents WHERE isDeleted = 1 AND deletedAt IS NOT NULL AND deletedAt < :ts")
    suspend fun getDeletedIdsBefore(ts: Long): List<String>

    @Query("SELECT id FROM documents WHERE folderId = :folderId AND isDeleted = 0")
    suspend fun getDocumentIdsInFolder(folderId: String): List<String>

    @Upsert
    suspend fun upsert(document: DocumentEntity)

    @Query("UPDATE documents SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun rename(id: String, title: String, updatedAt: Long)

    @Query("UPDATE documents SET folderId = :folderId, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun moveToFolder(ids: List<String>, folderId: String?, updatedAt: Long)

    @Query("UPDATE documents SET folderId = NULL WHERE folderId = :folderId")
    suspend fun unfileFolder(folderId: String)

    @Query("UPDATE documents SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDelete(id: String, deletedAt: Long)

    @Query("UPDATE documents SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: String)

    @Query("UPDATE documents SET pageCount = :count, coverPath = :coverPath, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSummary(id: String, count: Int, coverPath: String?, updatedAt: Long)

    @Query("UPDATE documents SET ocrDisabled = :disabled WHERE id = :id")
    suspend fun setOcrDisabled(id: String, disabled: Boolean)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM documents WHERE isDeleted = 1 AND deletedAt IS NOT NULL AND deletedAt < :ts")
    suspend fun purgeDeletedBefore(ts: Long)
}

@Dao
interface PageDao {
    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY `index` ASC")
    fun observeByDocument(documentId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE documentId = :documentId ORDER BY `index` ASC")
    suspend fun getByDocument(documentId: String): List<PageEntity>

    @Query("SELECT * FROM pages WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PageEntity?

    @Upsert
    suspend fun upsert(page: PageEntity)

    @Upsert
    suspend fun upsertAll(pages: List<PageEntity>)

    @Query("DELETE FROM pages WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pages WHERE documentId = :documentId")
    suspend fun deleteByDocument(documentId: String)

    @Query("UPDATE pages SET `index` = :index WHERE id = :id")
    suspend fun updateIndex(id: String, index: Int)

    @Query("UPDATE pages SET ocrStatus = :status WHERE id = :id")
    suspend fun updateOcrStatus(id: String, status: String)

    @Query("UPDATE pages SET filter = :filter, processedPath = :processedPath WHERE id = :id")
    suspend fun updateProcessed(id: String, filter: String, processedPath: String?)

    @Query("UPDATE pages SET rotation = :rotation WHERE id = :id")
    suspend fun updateRotation(id: String, rotation: Int)

    @Query("UPDATE pages SET maskPath = :maskPath WHERE id = :id")
    suspend fun updateMask(id: String, maskPath: String?)

    @Query("UPDATE pages SET quadJson = :quadJson WHERE id = :id")
    suspend fun updateQuad(id: String, quadJson: String?)
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY isSystem DESC, createdAt ASC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT COUNT(*) FROM documents WHERE folderId = :folderId AND isDeleted = 0")
    fun observeDocumentCount(folderId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM documents WHERE folderId = :folderId AND isDeleted = 0")
    suspend fun getDocumentCount(folderId: String): Int

    @Upsert
    suspend fun upsert(folder: FolderEntity)

    @Query("UPDATE folders SET name = :name WHERE id = :id")
    suspend fun rename(id: String, name: String)

    @Query("DELETE FROM folders WHERE id = :id AND isSystem = 0")
    suspend fun delete(id: String)
}

@Dao
interface PageTextDao {
    @Query("SELECT * FROM page_text WHERE pageId = :pageId LIMIT 1")
    fun observeByPage(pageId: String): Flow<PageTextEntity?>

    @Query("SELECT * FROM page_text WHERE documentId = :documentId")
    suspend fun getByDocument(documentId: String): List<PageTextEntity>

    @Query("SELECT * FROM page_text WHERE pageId = :pageId LIMIT 1")
    suspend fun getByPage(pageId: String): PageTextEntity?

    @Upsert
    suspend fun upsert(entity: PageTextEntity)

    @Query("""
        SELECT p.pageId AS pageId, p.documentId AS documentId, p.text AS text
        FROM page_text p
        JOIN page_text_fts ON page_text_fts.docid = p.rowid
        JOIN documents d ON d.id = p.documentId
        WHERE page_text_fts MATCH :query AND d.isDeleted = 0 AND d.ocrDisabled = 0
        ORDER BY p.updatedAt DESC
    """)
    fun search(query: String): Flow<List<PageTextHit>>

    @Query("DELETE FROM page_text WHERE pageId = :pageId")
    suspend fun deleteByPage(pageId: String)

    @Query("DELETE FROM page_text WHERE documentId = :documentId")
    suspend fun deleteByDocument(documentId: String)
}

@Dao
interface SignatureDao {
    @Query("SELECT * FROM signatures ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SignatureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SignatureEntity)

    @Query("DELETE FROM signatures WHERE id = :id")
    suspend fun delete(id: String)
}
