package com.ziadev.selis.feature.library.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.EmptyState
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.LoadingIndicator
import com.ziadev.selis.core.design.component.SelisTextButton
import com.ziadev.selis.core.design.theme.BrandDisplayFont
import com.ziadev.selis.core.design.theme.PillShape
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.FilterEngine
import com.ziadev.selis.core.model.Document
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.Folder
import com.ziadev.selis.core.pdf.PdfTools
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FILTER_ALL = "__ALL__"
private const val FILTER_RECENT = "__RECENT__"
private const val FILTER_UNFILED = "__UNFILED__"

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    onOpenCamera: (String?) -> Unit,
    onOpenDocument: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenExport: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allDocs by container.documentRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val folders by container.folderRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val defaultFilter by container.settingsRepository.defaultFilter.collectAsStateWithLifecycle(FilterMode.BLACK_WHITE)
    val activeSessionId by container.settingsRepository.activeSessionDocumentId.collectAsStateWithLifecycle(null)

    var selectedFolderKey by remember { mutableStateOf(FILTER_ALL) }
    val selectedDocIds = remember { mutableStateListOf<String>() }
    var isImporting by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var showMoveDialog by remember { mutableStateOf(false) }
    var folderToDelete by remember { mutableStateOf<Pair<Folder, Int>?>(null) }

    val displayedDocs = remember(allDocs, selectedFolderKey) {
        when (selectedFolderKey) {
            FILTER_ALL -> allDocs
            FILTER_RECENT -> allDocs.take(12)
            FILTER_UNFILED -> allDocs.filter { it.folderId == null }
            else -> allDocs.filter { it.folderId == selectedFolderKey }
        }
    }

    // Zero-permission Android Photo Picker
    val importImagesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            isImporting = true
            try {
                val doc = container.documentRepository.createDocument()
                withContext(Dispatchers.IO) {
                    uris.forEachIndexed { i, uri ->
                        val dest = container.fileStore.originalFile(doc.id, i)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (dest.exists() && dest.length() > 0) {
                            container.documentRepository.addPage(doc.id, dest.absolutePath, filter = defaultFilter)
                        }
                    }
                }
                onOpenDocument(doc.id)
            } catch (_: Exception) {
                snackbarHostState.showSnackbar(context.getString(R.string.error_file_corrupt))
            } finally {
                isImporting = false
            }
        }
    }

    // Zero-permission SAF PDF Import
    val importPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isImporting = true
            val tempPdf = File(container.fileStore.exportsDir(), "import_${System.currentTimeMillis()}.pdf")
            try {
                val doc = container.documentRepository.createDocument()
                val importedCount = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        tempPdf.outputStream().use { output -> input.copyTo(output) }
                    }
                    PdfTools.importPdfPages(tempPdf) { idx, bmp ->
                        val dest = container.fileStore.originalFile(doc.id, idx)
                        FilterEngine.saveJpeg(bmp, dest, 90)
                        kotlinx.coroutines.runBlocking {
                            container.documentRepository.addPage(doc.id, dest.absolutePath, filter = FilterMode.ORIGINAL)
                        }
                    }
                }
                if (importedCount > 0) {
                    snackbarHostState.showSnackbar(context.getString(R.string.import_pdf_notice))
                    onOpenDocument(doc.id)
                } else {
                    container.documentRepository.permanentlyDelete(doc.id)
                    snackbarHostState.showSnackbar(context.getString(R.string.error_pdf_unsupported))
                }
            } catch (_: Exception) {
                snackbarHostState.showSnackbar(context.getString(R.string.error_pdf_unsupported))
            } finally {
                tempPdf.delete()
                isImporting = false
            }
        }
    }

    val isMultiSelect = selectedDocIds.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (isMultiSelect) {
                LoadersTopBar(
                    title = "تم تحديد ${selectedDocIds.size}",
                    onBack = { selectedDocIds.clear() }
                )
            } else {
                LoadersTopBar(
                    title = "Selis",
                    isBrandWordmark = true,
                    actions = {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(Spacing.touchTarget)
                                .testTag("home_search_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = "بحث")
                        }
                        IconButton(
                            onClick = onOpenTrash,
                            modifier = Modifier
                                .size(Spacing.touchTarget)
                                .testTag("home_trash_button")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.trash_title))
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(Spacing.touchTarget)
                                .testTag("home_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isMultiSelect) {
                FloatingActionButton(
                    onClick = { onOpenCamera(activeSessionId) },
                    shape = PillShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier.testTag("home_scan_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = stringResource(R.string.start_scan))
                        Spacer(Modifier.width(Spacing.xs))
                        Text(stringResource(R.string.start_scan), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
        bottomBar = {
            if (isMultiSelect) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(Spacing.hairline, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SelisTextButton(
                            text = "نقل",
                            onClick = { showMoveDialog = true }
                        )
                        SelisTextButton(
                            text = "تصدير",
                            onClick = {
                                val firstId = selectedDocIds.firstOrNull() ?: return@SelisTextButton
                                selectedDocIds.clear()
                                onOpenExport(firstId)
                            }
                        )
                        SelisTextButton(
                            text = "حذف",
                            isDestructive = true,
                            onClick = {
                                val ids = selectedDocIds.toList()
                                selectedDocIds.clear()
                                scope.launch {
                                    ids.forEach { container.documentRepository.softDelete(it) }
                                    val res = snackbarHostState.showSnackbar(
                                        message = "تم نقل ${ids.size} إلى السلة",
                                        actionLabel = "تراجع",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        ids.forEach { container.documentRepository.restore(it) }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Quick import bar & offline privacy pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoadersChip(
                    label = stringResource(R.string.import_images),
                    selected = false,
                    icon = Icons.Outlined.PhotoLibrary,
                    onClick = {
                        importImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                LoadersChip(
                    label = stringResource(R.string.import_pdf),
                    selected = false,
                    icon = Icons.Filled.PictureAsPdf,
                    onClick = { importPdfLauncher.launch(arrayOf("application/pdf")) }
                )
                LoadersChip(
                    label = "مجلد",
                    selected = false,
                    icon = Icons.Filled.CreateNewFolder,
                    onClick = { showNewFolderDialog = true }
                )
            }

            // System & user folders row
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                modifier = Modifier.padding(bottom = Spacing.xs)
            ) {
                item {
                    LoadersChip(
                        label = stringResource(R.string.folder_all),
                        selected = selectedFolderKey == FILTER_ALL,
                        onClick = { selectedFolderKey = FILTER_ALL }
                    )
                }
                item {
                    LoadersChip(
                        label = stringResource(R.string.folder_recent),
                        selected = selectedFolderKey == FILTER_RECENT,
                        onClick = { selectedFolderKey = FILTER_RECENT }
                    )
                }
                item {
                    LoadersChip(
                        label = stringResource(R.string.folder_unfiled),
                        selected = selectedFolderKey == FILTER_UNFILED,
                        onClick = { selectedFolderKey = FILTER_UNFILED }
                    )
                }
                items(folders, key = { it.id }) { folder ->
                    LoadersChip(
                        label = folder.name,
                        selected = selectedFolderKey == folder.id,
                        icon = Icons.Filled.FolderOpen,
                        onClick = { selectedFolderKey = folder.id }
                    )
                }
            }

            if (activeSessionId != null) {
                Surface(
                    onClick = { onOpenCamera(activeSessionId) },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(Spacing.hairline, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md, vertical = Spacing.xxs)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "لديك جلسة تصوير غير محفوظة",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "متابعة",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (isImporting) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(label = "جارٍ الاستيراد محليًا...")
                }
            } else if (displayedDocs.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Description,
                    title = stringResource(R.string.empty_documents),
                    hint = stringResource(R.string.empty_documents_hint),
                    actionLabel = stringResource(R.string.start_scan),
                    onAction = { onOpenCamera(activeSessionId) },
                    secondaryActionLabel = stringResource(R.string.import_images),
                    onSecondaryAction = {
                        importImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(156.dp),
                    contentPadding = PaddingValues(
                        start = Spacing.md,
                        end = Spacing.md,
                        top = Spacing.xs,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedDocs, key = { it.id }) { doc ->
                        val selected = selectedDocIds.contains(doc.id)
                        DocumentCard(
                            document = doc,
                            selected = selected,
                            onClick = {
                                if (isMultiSelect) {
                                    if (selected) selectedDocIds.remove(doc.id) else selectedDocIds.add(doc.id)
                                } else {
                                    onOpenDocument(doc.id)
                                }
                            },
                            onLongClick = {
                                if (!selected) selectedDocIds.add(doc.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text(stringResource(R.string.folder_new)) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("اسم المجلد") },
                    singleLine = true
                )
            },
            confirmButton = {
                SelisTextButton(
                    text = stringResource(R.string.save),
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            scope.launch {
                                val f = container.folderRepository.createFolder(newFolderName.trim())
                                selectedFolderKey = f.id
                            }
                        }
                        newFolderName = ""
                        showNewFolderDialog = false
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { showNewFolderDialog = false })
            }
        )
    }

    if (showMoveDialog) {
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text("نقل إلى مجلد") },
            text = {
                Column {
                    SelisTextButton(
                        text = stringResource(R.string.folder_unfiled),
                        onClick = {
                            val ids = selectedDocIds.toList()
                            selectedDocIds.clear()
                            showMoveDialog = false
                            scope.launch { container.documentRepository.moveToFolder(ids, null) }
                        }
                    )
                    folders.forEach { folder ->
                        SelisTextButton(
                            text = folder.name,
                            onClick = {
                                val ids = selectedDocIds.toList()
                                selectedDocIds.clear()
                                showMoveDialog = false
                                scope.launch { container.documentRepository.moveToFolder(ids, folder.id) }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { showMoveDialog = false })
            }
        )
    }

    folderToDelete?.let { (folder, count) ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text("حذف المجلد") },
            text = { Text("فيه $count مستندات، ستُنقل إلى غير مصنّف. هل تكمل؟") },
            confirmButton = {
                SelisTextButton(
                    text = "حذف",
                    isDestructive = true,
                    onClick = {
                        scope.launch {
                            container.folderRepository.deleteFolderUnfilingDocuments(folder.id)
                            selectedFolderKey = FILTER_ALL
                        }
                        folderToDelete = null
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { folderToDelete = null })
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentCard(
    document: Document,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val dateStr = remember(document.updatedAt) {
        SimpleDateFormat("d MMM yyyy", Locale("ar")).format(Date(document.updatedAt))
    }
    val border = BorderStroke(
        width = if (selected) 2.dp else Spacing.hairline,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
    Card(
        shape = MaterialTheme.shapes.large,
        border = border,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("doc_card_${document.id}")
    ) {
        Column(Modifier.padding(Spacing.sm)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                val cover = document.coverPath
                if (cover != null && File(cover).exists()) {
                    AsyncImage(
                        model = File(cover),
                        contentDescription = document.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center)
                    )
                }
                if (selected) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "محدد",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(Spacing.xs)
                    )
                }
                Surface(
                    shape = PillShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(Spacing.xs)
                ) {
                    Text(
                        text = "${document.pageCount} ص",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = Spacing.xs, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = document.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = dateStr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
