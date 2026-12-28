package com.ziadev.selis.core.model

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class FilterMode { ORIGINAL, ENHANCED_COLOR, GRAYSCALE, BLACK_WHITE }

enum class ShadowIntensity { OFF, LIGHT, MEDIUM, STRONG }

enum class OcrStatus { PENDING, RUNNING, DONE, FAILED, DISABLED }

enum class OcrLang(val code: String) {
    ARABIC("ara"),
    ENGLISH("eng"),
    ARABIC_ENGLISH("ara+eng")
}

enum class PageSize { A4, LETTER, IMAGE }

enum class ScanMode { SINGLE, BOOK, ID_CARD }

data class Document(
    val id: String,
    val title: String,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val pageCount: Int,
    val coverPath: String?,
    val isDeleted: Boolean,
    val deletedAt: Long?,
    val ocrDisabled: Boolean = false
)

data class Page(
    val id: String,
    val documentId: String,
    val index: Int,
    val originalPath: String,
    val processedPath: String?,
    val maskPath: String?,
    val quadJson: String?,
    val rotation: Int,
    val filter: FilterMode,
    val ocrStatus: OcrStatus
)

data class Folder(
    val id: String,
    val name: String,
    val parentId: String?,
    val createdAt: Long,
    val isSystem: Boolean
)

data class PointF2(val x: Float, val y: Float)

data class Quad(val points: List<PointF2>)

data class SignatureItem(
    val id: String,
    val path: String,
    val createdAt: Long
)

data class PageTextHit(
    val pageId: String,
    val documentId: String,
    val text: String
)

sealed class AppError {
    data object CameraBusy : AppError()
    data object OutOfSpace : AppError()
    data object FileCorrupt : AppError()
    data object PermissionDenied : AppError()
    data object PermissionDeniedForever : AppError()
    data object WarpFailed : AppError()
    data object ExportFailed : AppError()
    data object PdfUnsupported : AppError()
    data object OcrFailed : AppError()
    data object OcrDataMissing : AppError()
}

/** UI state covering all 7 mandated screen states */
sealed class ListUiState<out T> {
    data object Idle : ListUiState<Nothing>()
    data object Loading : ListUiState<Nothing>()
    data object Empty : ListUiState<Nothing>()
    data class Processing(val message: String, val progress: Float? = null) : ListUiState<Nothing>()
    data class Paused(val message: String) : ListUiState<Nothing>()
    data class Failed(val error: AppError) : ListUiState<Nothing>()
    data class Done<T>(val data: T) : ListUiState<T>()
}
