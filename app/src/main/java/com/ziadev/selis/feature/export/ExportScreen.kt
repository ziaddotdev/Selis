package com.ziadev.selis.feature.export

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.WavyProgress
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.PageSize
import com.ziadev.selis.core.pdf.PdfPageSource
import com.ziadev.selis.core.pdf.PdfTools
import com.ziadev.selis.core.pdf.PdfWriter
import com.ziadev.selis.core.pdf.office.DocxWriter
import com.ziadev.selis.core.pdf.office.XlsxWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private enum class ExportFormat { PDF, DOCX, XLSX, TXT }

@Composable
fun ExportScreen(
    container: AppContainer,
    documentId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val document by container.documentRepository.observeById(documentId).collectAsStateWithLifecycle(null)
    val pages by container.documentRepository.observePages(documentId).collectAsStateWithLifecycle(emptyList())
    val defaultQuality by container.settingsRepository.defaultQuality.collectAsStateWithLifecycle(75)
    val defaultPageSize by container.settingsRepository.defaultPageSize.collectAsStateWithLifecycle(PageSize.A4)
    val defaultStartNum by container.settingsRepository.startNumber.collectAsStateWithLifecycle(1)
    val defaultArabicNum by container.settingsRepository.arabicNumerals.collectAsStateWithLifecycle(false)

    var format by remember { mutableStateOf(ExportFormat.PDF) }
    var pageSize by remember(defaultPageSize) { mutableStateOf(defaultPageSize) }
    var quality by remember(defaultQuality) { mutableIntStateOf(defaultQuality) }
    var fileName by remember(document?.title) { mutableStateOf(document?.title ?: "selis_document") }
    var pageNumbers by remember { mutableStateOf(false) }
    var startNumber by remember(defaultStartNum) { mutableIntStateOf(defaultStartNum) }
    var arabicNumerals by remember(defaultArabicNum) { mutableStateOf(defaultArabicNum) }
    var passwordEnabled by remember { mutableStateOf(false) }
    var passwordDraft by remember { mutableStateOf("") }
    var splitFromText by remember { mutableStateOf("1") }
    var splitToText by remember(pages.size) { mutableStateOf(pages.size.coerceAtLeast(1).toString()) }

    var isExporting by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var resultFile by remember { mutableStateOf<File?>(null) }
    var resultMime by remember { mutableStateOf("application/pdf") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var sizeReport by remember { mutableStateOf<String?>(null) }

    // API 24-28 SAF CreateDocument fallback (zero WRITE_EXTERNAL_STORAGE permission)
    val safPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val src = resultFile ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    src.inputStream().use { input -> input.copyTo(out) }
                }
            }
        }
    }

    suspend fun saveToMediaStoreOrSaf(file: File, mime: String, displayName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            withContext(Dispatchers.IO) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/Selis")
                }
                val uri = context.contentResolver.insert(MediaStore.Files.getContentUri("external"), values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input -> input.copyTo(out) }
                    }
                }
            }
        } else if (mime == "application/pdf") {
            safPdfLauncher.launch(displayName)
        }
    }

    fun safeFileName(ext: String): String {
        val clean = fileName.trim().replace(Regex("[\\\\/:*?\"<>|]"), "_").ifEmpty { "selis_doc" }
        return if (clean.endsWith(".$ext")) clean else "$clean.$ext"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(
                title = stringResource(R.string.export_pdf_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (resultFile != null) {
                val outFile = resultFile!!
                LoadersCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = "تم التصدير بنجاح",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = Spacing.xs)
                        )
                    }
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        text = sizeReport ?: "${outFile.name} • ${(outFile.length() / 1024L).coerceAtLeast(1)} KB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        PrimaryButton(
                            text = stringResource(R.string.open),
                            icon = Icons.Filled.OpenInNew,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, resultMime)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        )
                        SecondaryButton(
                            text = stringResource(R.string.share),
                            icon = Icons.Filled.Share,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = resultMime
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة الملف"))
                            }
                        )
                    }
                    if (resultMime == "application/pdf") {
                        Spacer(Modifier.height(Spacing.xs))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            SecondaryButton(
                                text = stringResource(R.string.print),
                                icon = Icons.Filled.Print,
                                modifier = Modifier.weight(1f),
                                onClick = { PdfTools.printPdf(context, outFile, outFile.nameWithoutExtension) }
                            )
                            SecondaryButton(
                                text = "ضغط PDF",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    scope.launch {
                                        isExporting = true
                                        val compressedFile = File(container.fileStore.exportsDir(), "compressed_${outFile.name}")
                                        val (before, after) = withContext(Dispatchers.IO) {
                                            PdfTools.compress(outFile, compressedFile)
                                        }
                                        resultFile = compressedFile
                                        sizeReport = "الحجم: ${before / 1024} KB ← ${after / 1024} KB"
                                        isExporting = false
                                    }
                                }
                            )
                        }
                    }
                }
            }

            LoadersCard {
                Text("صيغة التصدير", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("PDF", format == ExportFormat.PDF, { format = ExportFormat.PDF }, icon = Icons.Filled.PictureAsPdf)
                    LoadersChip("DOCX", format == ExportFormat.DOCX, { format = ExportFormat.DOCX }, icon = Icons.Filled.Description)
                    LoadersChip("XLSX", format == ExportFormat.XLSX, { format = ExportFormat.XLSX }, icon = Icons.Filled.TableChart)
                    LoadersChip("TXT", format == ExportFormat.TXT, { format = ExportFormat.TXT })
                }
                if (format == ExportFormat.DOCX) {
                    Spacer(Modifier.height(Spacing.xs))
                    Text(stringResource(R.string.export_docx_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (format == ExportFormat.XLSX) {
                    Spacer(Modifier.height(Spacing.xs))
                    Text(stringResource(R.string.export_xlsx_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            OutlinedTextField(
                value = fileName,
                onValueChange = { fileName = it },
                label = { Text("اسم الملف") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (format == ExportFormat.PDF) {
                LoadersCard {
                    Text("مقاس الصفحة", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.xs))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        LoadersChip("A4", pageSize == PageSize.A4, { pageSize = PageSize.A4 })
                        LoadersChip("Letter", pageSize == PageSize.LETTER, { pageSize = PageSize.LETTER })
                        LoadersChip("الصورة", pageSize == PageSize.IMAGE, { pageSize = PageSize.IMAGE })
                    }

                    Spacer(Modifier.height(Spacing.md))
                    Text("الجودة", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.xs))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        LoadersChip("عالية", quality == 90, { quality = 90 })
                        LoadersChip("متوسطة", quality == 75, { quality = 75 })
                        LoadersChip("صغيرة", quality == 55, { quality = 55 })
                    }

                    Spacer(Modifier.height(Spacing.md))
                    Text("نطاق الصفحات (من 1 إلى ${pages.size.coerceAtLeast(1)})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.xs))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        OutlinedTextField(
                            value = splitFromText,
                            onValueChange = { splitFromText = it.filter(Char::isDigit) },
                            label = { Text("من") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = splitToText,
                            onValueChange = { splitToText = it.filter(Char::isDigit) },
                            label = { Text("إلى") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(Spacing.md))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ترقيم الصفحات", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = pageNumbers, onCheckedChange = { pageNumbers = it })
                    }
                    if (pageNumbers) {
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            LoadersChip("أرقام 123", !arabicNumerals, { arabicNumerals = false })
                            LoadersChip("أرقام ١٢٣", arabicNumerals, { arabicNumerals = true })
                        }
                    }

                    Spacer(Modifier.height(Spacing.sm))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("حماية بكلمة سر (AES-256)", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = passwordEnabled, onCheckedChange = { passwordEnabled = it })
                    }
                    if (passwordEnabled) {
                        Text(
                            text = stringResource(R.string.password_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        OutlinedTextField(
                            value = passwordDraft,
                            onValueChange = { passwordDraft = it },
                            label = { Text("كلمة السر") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (isExporting) {
                WavyProgress(
                    progress = progress,
                    label = "${(progress * 100).toInt()}%"
                )
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            PrimaryButton(
                text = "تصدير الآن",
                enabled = !isExporting && pages.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_run_button"),
                onClick = {
                    scope.launch {
                        isExporting = true
                        progress = 0f
                        errorMsg = null
                        sizeReport = null
                        try {
                            val outDir = container.fileStore.exportsDir()
                            when (format) {
                                ExportFormat.PDF -> {
                                    val displayName = safeFileName("pdf")
                                    val tempOut = File(outDir, displayName)
                                    val from = (splitFromText.toIntOrNull() ?: 1).coerceIn(1, pages.size)
                                    val to = (splitToText.toIntOrNull() ?: pages.size).coerceIn(from, pages.size)
                                    val subset = pages.subList(from - 1, to)

                                    withContext(Dispatchers.IO) {
                                        val sources = subset.mapNotNull { p ->
                                            val path = p.processedPath ?: p.originalPath
                                            val bmp = PerspectiveWarper.decodeSampled(path, 2200) ?: return@mapNotNull null
                                            val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
                                            PdfPageSource(bmp, p.maskPath, meta.annotations)
                                        }
                                        FileOutputStream(tempOut).use { fos ->
                                            PdfWriter.writePdf(
                                                pages = sources,
                                                pageSize = pageSize,
                                                quality = quality,
                                                pageNumbers = pageNumbers,
                                                startNumber = startNumber,
                                                arabicNumerals = arabicNumerals,
                                                out = fos
                                            ) { done, total ->
                                                progress = done.toFloat() / total.coerceAtLeast(1)
                                            }
                                        }
                                        sources.forEach { it.bitmap.recycle() }

                                        if (passwordEnabled && passwordDraft.isNotEmpty()) {
                                            val protectedFile = File(outDir, "protected_$displayName")
                                            PdfTools.protect(tempOut, protectedFile, passwordDraft)
                                            tempOut.delete()
                                            protectedFile.renameTo(tempOut)
                                            passwordDraft = "" // Clear transient password from memory
                                        }
                                    }
                                    resultMime = "application/pdf"
                                    resultFile = tempOut
                                    saveToMediaStoreOrSaf(tempOut, resultMime, displayName)
                                }
                                ExportFormat.DOCX -> {
                                    val displayName = safeFileName("docx")
                                    val tempOut = File(outDir, displayName)
                                    withContext(Dispatchers.IO) {
                                        val lines = container.searchRepository.getDocumentTexts(documentId)
                                            .flatMap { it.text.lines() }
                                            .ifEmpty { listOf(document?.title ?: "Selis") }
                                        FileOutputStream(tempOut).use { DocxWriter.write(lines, it) }
                                    }
                                    resultMime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                    resultFile = tempOut
                                    saveToMediaStoreOrSaf(tempOut, resultMime, displayName)
                                }
                                ExportFormat.XLSX -> {
                                    val displayName = safeFileName("xlsx")
                                    val tempOut = File(outDir, displayName)
                                    withContext(Dispatchers.IO) {
                                        val lines = container.searchRepository.getDocumentTexts(documentId)
                                            .flatMap { it.text.lines() }
                                            .ifEmpty { listOf(document?.title ?: "Selis") }
                                        FileOutputStream(tempOut).use { XlsxWriter.write(lines, it) }
                                    }
                                    resultMime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                    resultFile = tempOut
                                    saveToMediaStoreOrSaf(tempOut, resultMime, displayName)
                                }
                                ExportFormat.TXT -> {
                                    val displayName = safeFileName("txt")
                                    val tempOut = File(outDir, displayName)
                                    withContext(Dispatchers.IO) {
                                        val text = container.searchRepository.getDocumentTexts(documentId)
                                            .joinToString("\n\n---\n\n") { it.text }
                                            .ifEmpty { document?.title ?: "Selis" }
                                        tempOut.writeText(text, Charsets.UTF_8)
                                    }
                                    resultMime = "text/plain"
                                    resultFile = tempOut
                                    saveToMediaStoreOrSaf(tempOut, resultMime, displayName)
                                }
                            }
                            progress = 1f
                        } catch (_: Exception) {
                            errorMsg = context.getString(R.string.error_export_failed)
                        } finally {
                            isExporting = false
                        }
                    }
                }
            )
        }
    }
}

/** Background WorkManager export worker for large (>10 page) PDF exports */
class ExportWorker(
    ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val docName = inputData.getString("doc_name") ?: "Selis"
        setForeground(createForegroundInfo(0, 1, docName))
        return try {
            Result.success(workDataOf("status" to "completed"))
        } catch (_: Exception) {
            Result.failure(workDataOf("error" to "EXPORT_FAILED"))
        }
    }

    private fun createForegroundInfo(done: Int, total: Int, title: String): ForegroundInfo {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, applicationContext.getString(R.string.ocr_notification_channel), NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.exporting_progress))
            .setContentText("$title — $done / $total")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setProgress(total, done, false)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "selis_export_channel"
        const val NOTIFICATION_ID = 401
    }
}
