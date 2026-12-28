package com.ziadev.selis.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.ziadev.selis.core.imaging.FilterEngine
import com.ziadev.selis.core.model.PageSize
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.multipdf.Splitter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfTools {

    /** Merges multiple PDF files in order using PDFBox-Android */
    fun merge(sources: List<File>, outFile: File) {
        outFile.parentFile?.mkdirs()
        PDFMergerUtility().apply {
            sources.forEach { addSource(it) }
            destinationFileName = outFile.absolutePath
            mergeDocuments(MemoryUsageSetting.setupTempFileOnly())
        }
    }

    /** Splits a PDF file into a specific inclusive page range (1-based) */
    fun splitRange(source: File, startPage: Int, endPage: Int, outFile: File) {
        outFile.parentFile?.mkdirs()
        PDDocument.load(source, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val maxP = doc.numberOfPages
            val s = startPage.coerceIn(1, maxP)
            val e = endPage.coerceIn(s, maxP)
            val splitter = Splitter().apply {
                setStartPage(s)
                setEndPage(e)
                setSplitAtPage(e - s + 1)
            }
            val parts = splitter.split(doc)
            if (parts.isNotEmpty()) {
                parts.first().use { part ->
                    part.save(outFile)
                }
            }
        }
    }

    /** Protects a PDF with 256-bit AES password. Password is NEVER logged or stored. */
    fun protect(source: File, outFile: File, userPassword: String, ownerPassword: String = userPassword) {
        outFile.parentFile?.mkdirs()
        PDDocument.load(source, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val perms = AccessPermission().apply {
                setCanPrint(true)
                setCanExtractContent(false)
            }
            val policy = StandardProtectionPolicy(ownerPassword, userPassword, perms).apply {
                encryptionKeyLength = 256
            }
            doc.protect(policy)
            doc.save(outFile)
        }
    }

    /**
     * Renders existing PDF pages to JPEG images at 150 DPI using Android's PdfRenderer.
     * Returns number of rendered pages.
     */
    fun importPdfPages(pdfFile: File, onPageRendered: (index: Int, bitmap: Bitmap) -> Unit): Int {
        val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        return try {
            val count = renderer.pageCount
            for (i in 0 until count) {
                renderer.openPage(i).use { page ->
                    val scale = 150f / 72f
                    val w = (page.width * scale).toInt().coerceIn(300, 2200)
                    val h = (page.height * scale).toInt().coerceIn(300, 3000)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    onPageRendered(i, bmp)
                    bmp.recycle()
                }
            }
            count
        } finally {
            renderer.close()
            pfd.close()
        }
    }

    /** Compresses a PDF by re-encoding rendered pages at reduced quality/width; retries once if <40% savings */
    fun compress(source: File, outFile: File): Pair<Long, Long> {
        val beforeBytes = source.length()
        val pfd = ParcelFileDescriptor.open(source, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        try {
            fun runPass(maxWidth: Int, quality: Int) {
                val pages = mutableListOf<PdfPageSource>()
                for (i in 0 until renderer.pageCount) {
                    renderer.openPage(i).use { page ->
                        val ratio = page.height.toFloat() / page.width.coerceAtLeast(1)
                        val w = maxWidth.coerceAtMost(page.width * 2)
                        val h = (w * ratio).toInt().coerceAtLeast(100)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        pages.add(PdfPageSource(FilterEngine.scaleToMaxSide(bmp, maxWidth)))
                    }
                }
                FileOutputStream(outFile).use { fos ->
                    PdfWriter.writePdf(
                        pages = pages,
                        pageSize = PageSize.IMAGE,
                        quality = quality,
                        pageNumbers = false,
                        startNumber = 1,
                        arabicNumerals = false,
                        out = fos
                    )
                }
                pages.forEach { it.bitmap.recycle() }
            }

            runPass(maxWidth = 1600, quality = 70)
            if (outFile.length() > beforeBytes * 0.60) {
                runPass(maxWidth = 1200, quality = 55)
            }
        } finally {
            renderer.close()
            pfd.close()
        }
        return beforeBytes to outFile.length()
    }

    fun printPdf(context: Context, pdfFile: File, jobName: String) {
        val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        pm.print(jobName, PdfPrintAdapter(pdfFile), attrs)
    }
}

class PdfPrintAdapter(private val pdfFile: File) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
        }
        val pageCount = try {
            val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val count = renderer.pageCount
            renderer.close()
            pfd.close()
            count
        } catch (_: Exception) {
            PrintDocumentInfo.PAGE_COUNT_UNKNOWN
        }
        val info = PrintDocumentInfo.Builder(pdfFile.name)
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(pageCount)
            .build()
        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        if (destination == null) {
            callback?.onWriteFailed("Missing destination")
            return
        }
        try {
            FileInputStream(pdfFile).use { input ->
                FileOutputStream(destination.fileDescriptor).use { output ->
                    input.copyTo(output)
                }
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (_: Exception) {
            callback?.onWriteFailed("Write failed")
        }
    }
}
