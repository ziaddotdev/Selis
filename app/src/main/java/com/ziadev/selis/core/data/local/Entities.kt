package com.ziadev.selis.core.data.local

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "documents",
    indices = [Index(value = ["folderId", "updatedAt"])]
)
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val pageCount: Int,
    val coverPath: String?,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val ocrDisabled: Boolean = false
)

@Entity(
    tableName = "pages",
    indices = [Index(value = ["documentId", "index"])]
)
data class PageEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val index: Int,
    val originalPath: String,
    val processedPath: String?,
    val maskPath: String?,
    val quadJson: String?,
    val rotation: Int = 0,
    val filter: String = "BLACK_WHITE",
    val ocrStatus: String = "PENDING"
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parentId: String?,
    val createdAt: Long,
    val isSystem: Boolean = false
)

@Entity(tableName = "page_text")
data class PageTextEntity(
    @PrimaryKey val pageId: String,
    val documentId: String,
    val text: String,
    val normalized: String,
    val lang: String,
    val updatedAt: Long
)

@Fts4(contentEntity = PageTextEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "page_text_fts")
data class PageTextFts(
    val normalized: String
)

@Entity(tableName = "signatures")
data class SignatureEntity(
    @PrimaryKey val id: String,
    val path: String,
    val createdAt: Long
)
