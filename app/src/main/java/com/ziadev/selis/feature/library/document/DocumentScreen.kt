package com.ziadev.selis.feature.library.document

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.EmptyState
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.SelisTextButton
import com.ziadev.selis.core.design.theme.PillShape
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.OcrLang
import com.ziadev.selis.core.model.OcrStatus
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.ocr.isRtlText
import com.ziadev.selis.core.ocr.normalizeArabic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentScreen(
    container: AppContainer,
    documentId: String,
    onBack: () -> Unit,
    onAddPage: (String) -> Unit,
    onCropPage: (String, String) -> Unit,
    onFilterPage: (String, String) -> Unit,
    onErasePage: (String, String) -> Unit,
    onAnnotatePage: (String, String) -> Unit,
    onExport: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val document by container.documentRepository.observeById(documentId).collectAsStateWithLifecycle(null)
    val pages by container.documentRepository.observePages(documentId).collectAsStateWithLifecycle(emptyList())
    val ocrLang by container.settingsRepository.ocrLang.collectAsStateWithLifecycle(OcrLang.ARABIC_ENGLISH)

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf("") }
    var ocrSheetPage by remember { mutableStateOf<Page?>(null) }
    var ocrTextDraft by remember { mutableStateOf("") }
    var ocrNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ocrSheetPage?.id) {
        val p = ocrSheetPage ?: return@LaunchedEffect
        val existing = container.searchRepository.getPageText(p.id)
        ocrTextDraft = existing?.text.orEmpty()
        ocrNotice = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LoadersTopBar(
                title = document?.title ?: "مستند",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            renameDraft = document?.title.orEmpty()
                            showRenameDialog = true
                        },
                        modifier = Modifier.size(Spacing.touchTarget)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "إعادة تسمية")
                    }
                    IconButton(
                        onClick = { onExport(documentId) },
                        modifier = Modifier
                            .size(Spacing.touchTarget)
                            .testTag("doc_export_button")
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = stringResource(R.string.export))
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                SecondaryButton(
                    text = "إضافة صفحة",
                    icon = Icons.Filled.AddAPhoto,
                    onClick = { onAddPage(documentId) },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.export),
                    icon = Icons.Filled.FileDownload,
                    enabled = pages.isNotEmpty(),
                    onClick = { onExport(documentId) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Document OCR index toggle
            document?.let { doc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md, vertical = Spacing.xxs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "منع فهرسة OCR لهذا المستند",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = doc.ocrDisabled,
                        onCheckedChange = { checked ->
                            scope.launch { container.documentRepository.setOcrDisabled(documentId, checked) }
                        }
                    )
                }
            }

            if (pages.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.AddAPhoto,
                    title = "المستند بلا صفحات",
                    hint = "أضف صفحة جديدة بالكاميرا أو المعرض",
                    actionLabel = stringResource(R.string.start_scan),
                    onAction = { onAddPage(documentId) }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(164.dp),
                    contentPadding = PaddingValues(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(pages, key = { _, p -> p.id }) { idx, page ->
                        DocumentPageTile(
                            index = idx,
                            total = pages.size,
                            page = page,
                            onCrop = { onCropPage(documentId, page.id) },
                            onFilter = { onFilterPage(documentId, page.id) },
                            onErase = { onErasePage(documentId, page.id) },
                            onAnnotate = { onAnnotatePage(documentId, page.id) },
                            onOcr = { ocrSheetPage = page },
                            onRotate = {
                                scope.launch {
                                    container.documentRepository.updatePageRotation(page.id, page.rotation + 90)
                                }
                            },
                            onDuplicate = {
                                scope.launch { container.documentRepository.duplicatePage(page) }
                            },
                            onMoveUp = {
                                if (idx > 0) {
                                    val ids = pages.map { it.id }.toMutableList()
                                    val tmp = ids[idx - 1]; ids[idx - 1] = ids[idx]; ids[idx] = tmp
                                    scope.launch { container.documentRepository.reorderPages(documentId, ids) }
                                }
                            },
                            onMoveDown = {
                                if (idx < pages.lastIndex) {
                                    val ids = pages.map { it.id }.toMutableList()
                                    val tmp = ids[idx + 1]; ids[idx + 1] = ids[idx]; ids[idx] = tmp
                                    scope.launch { container.documentRepository.reorderPages(documentId, ids) }
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    container.documentRepository.deletePage(page)
                                    val res = snackbarHostState.showSnackbar(
                                        message = "تم حذف الصفحة ${idx + 1}",
                                        actionLabel = "تراجع",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        container.documentRepository.restorePage(page)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("إعادة تسمية المستند") },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("الاسم") },
                    singleLine = true
                )
            },
            confirmButton = {
                SelisTextButton(
                    text = stringResource(R.string.save),
                    onClick = {
                        scope.launch { container.documentRepository.renameDocument(documentId, renameDraft) }
                        showRenameDialog = false
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { showRenameDialog = false })
            }
        )
    }

    ocrSheetPage?.let { p ->
        ModalBottomSheet(
            onDismissRequest = { ocrSheetPage = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm)
            ) {
                Text("نص الصفحة (OCR والفهرس العربي)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.xs))
                if (ocrNotice != null) {
                    Text(ocrNotice!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(Spacing.xs))
                }
                // Direction follows the recognised text itself, not the device locale.
                val draftRtl = isRtlText(ocrTextDraft)
                OutlinedTextField(
                    value = ocrTextDraft,
                    onValueChange = { ocrTextDraft = it },
                    label = { Text("النص القابل للبحث والتصدير") },
                    minLines = 5,
                    maxLines = 10,
                    textStyle = LocalTextStyle.current.copy(
                        textDirection = if (draftRtl) TextDirection.Rtl else TextDirection.Ltr,
                        textAlign = if (draftRtl) TextAlign.Right else TextAlign.Left
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    SecondaryButton(
                        text = "استخرج النص",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = PerspectiveWarper.decodeSampled(p.processedPath ?: p.originalPath, 2000)
                                    if (bmp != null) {
                                        val r = container.ocrEngine.recognize(bmp, ocrLang)
                                        bmp.recycle()
                                        r
                                    } else null
                                }
                                if (res == null || res.dataMissing) {
                                    ocrNotice = context.getString(R.string.error_ocr_data_missing)
                                } else {
                                    ocrTextDraft = res.text
                                }
                            }
                        }
                    )
                    SecondaryButton(
                        text = "نسخ الكل",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Selis OCR", ocrTextDraft))
                        }
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    SecondaryButton(
                        text = "مشاركة كنص",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, ocrTextDraft)
                            }
                            context.startActivity(Intent.createChooser(intent, "مشاركة النص"))
                        }
                    )
                    PrimaryButton(
                        text = "حفظ وفهرسة",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            scope.launch {
                                val normalized = normalizeArabic(ocrTextDraft)
                                container.searchRepository.savePageText(
                                    documentId = documentId,
                                    pageId = p.id,
                                    pageIndex = p.index,
                                    rawText = ocrTextDraft,
                                    normalizedText = normalized,
                                    lang = ocrLang.code
                                )
                                container.documentRepository.updatePageOcrStatus(p.id, OcrStatus.DONE)
                                ocrSheetPage = null
                            }
                        }
                    )
                }
                Spacer(Modifier.height(Spacing.md))
            }
        }
    }
}

@Composable
private fun DocumentPageTile(
    index: Int,
    total: Int,
    page: Page,
    onCrop: () -> Unit,
    onFilter: () -> Unit,
    onErase: () -> Unit,
    onAnnotate: () -> Unit,
    onOcr: () -> Unit,
    onRotate: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    LoadersCard {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .clip(MaterialTheme.shapes.small)
        ) {
            AsyncImage(
                model = File(page.processedPath ?: page.originalPath),
                contentDescription = "صفحة ${index + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(Spacing.xxs)
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.xs, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(Spacing.xxs))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onCrop, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.Crop, contentDescription = "قص", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onFilter, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.AutoFixHigh, contentDescription = "فلاتر", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onErase, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.CleaningServices, contentDescription = "مسح", modifier = Modifier.size(20.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onAnnotate, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.Draw, contentDescription = "توقيع وتعليق", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onOcr, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.TextSnippet, contentDescription = "OCR", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onRotate, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.RotateRight, contentDescription = "تدوير", modifier = Modifier.size(20.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onMoveUp, enabled = index > 0, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "تقديم", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onMoveDown, enabled = index < total - 1, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "تأخير", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDuplicate, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "تكرار", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
