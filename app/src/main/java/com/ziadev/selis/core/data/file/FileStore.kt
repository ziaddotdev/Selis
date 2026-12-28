package com.ziadev.selis.core.data.file

import android.content.Context
import android.os.StatFs
import java.io.File
import java.util.Locale
import java.util.UUID

class FileStore(private val context: Context) {
    val filesDir: File get() = context.filesDir

    fun documentsRoot(): File = File(context.filesDir, "documents").apply { mkdirs() }

    fun documentDir(documentId: String): File = File(documentsRoot(), documentId).apply { mkdirs() }

    fun originalFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "original").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.jpg", index + 1))
    }

    fun processedFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "processed").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.jpg", index + 1))
    }

    fun thumbFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "thumbs").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.jpg", index + 1))
    }

    fun maskFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "mask").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.png", index + 1))
    }

    fun pageJsonFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "meta").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.json", index + 1))
    }

    fun ocrTextFile(documentId: String, index: Int): File {
        val dir = File(documentDir(documentId), "ocr").apply { mkdirs() }
        return File(dir, String.format(Locale.US, "p%03d.txt", index + 1))
    }

    fun signaturesDir(): File = File(context.filesDir, "signatures").apply { mkdirs() }

    fun newSignatureFile(): Pair<String, File> {
        val id = UUID.randomUUID().toString()
        return id to File(signaturesDir(), "$id.png")
    }

    fun exportsDir(): File = File(context.filesDir, "exports").apply { mkdirs() }

    fun tessdataDir(): File = File(context.filesDir, "tessdata").apply { mkdirs() }

    fun newDocumentId(): String = UUID.randomUUID().toString()

    fun newPageId(): String = UUID.randomUUID().toString()

    fun newFolderId(): String = UUID.randomUUID().toString()

    fun deleteDocumentFiles(documentId: String) {
        val dir = File(documentsRoot(), documentId)
        if (dir.exists()) {
            dir.deleteRecursively()
        }
    }

    fun cleanOldExports(olderThanMs: Long = 24 * 60 * 60 * 1000L) {
        val dir = File(context.filesDir, "exports")
        if (!dir.exists()) return
        val cutoff = System.currentTimeMillis() - olderThanMs
        dir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoff) {
                file.deleteRecursively()
            }
        }
    }

    fun clearExportsNow() {
        val dir = File(context.filesDir, "exports")
        if (dir.exists()) {
            dir.listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    fun documentsSizeBytes(): Long {
        val root = File(context.filesDir, "documents")
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun exportsSizeBytes(): Long {
        val root = File(context.filesDir, "exports")
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun freeSpaceBytes(): Long {
        return try {
            StatFs(context.filesDir.path).availableBytes
        } catch (_: Exception) {
            0L
        }
    }

    fun totalSpaceBytes(): Long {
        return try {
            StatFs(context.filesDir.path).totalBytes
        } catch (_: Exception) {
            0L
        }
    }

    fun isStorageOver80Percent(): Boolean {
        val total = totalSpaceBytes()
        val free = freeSpaceBytes()
        if (total <= 0L) return false
        val usedRatio = (total - free).toDouble() / total.toDouble()
        return usedRatio >= 0.80
    }
}
