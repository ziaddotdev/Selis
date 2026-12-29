package com.ziadev.selis.feature.scan.session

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
import com.ziadev.selis.core.design.theme.PillShape
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.model.Page
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SessionReviewScreen(
    container: AppContainer,
    documentId: String,
    onBack: () -> Unit,
    onAddPage: () -> Unit,
    onCropPage: (String) -> Unit,
    onSavedToDocument: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val pages by container.documentRepository.observePages(documentId).collectAsStateWithLifecycle(emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LoadersTopBar(
                title = "مراجعة الجلسة (${pages.size})",
                onBack = onBack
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
                    onClick = onAddPage,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "حفظ المستند",
                    icon = Icons.Filled.Check,
                    enabled = pages.isNotEmpty(),
                    onClick = {
                        scope.launch {
                            container.settingsRepository.setActiveSessionDocumentId(null)
                            // Index the saved pages in the background so library search can find them.
                            container.ocrIndexer.indexDocumentInBackground(documentId)
                            onSavedToDocument(documentId)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("session_save_button")
                )
            }
        }
    ) { innerPadding ->
        if (pages.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.AddAPhoto,
                title = "لا توجد صفحات في الجلسة",
                hint = "أضف أول صفحة لتبدأ المستند",
                actionLabel = stringResource(R.string.start_scan),
                onAction = onAddPage,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(148.dp),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                itemsIndexed(pages, key = { _, p -> p.id }) { idx, page ->
                    SessionPageCard(
                        index = idx,
                        page = page,
                        onCrop = { onCropPage(page.id) },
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

@Composable
private fun SessionPageCard(
    index: Int,
    page: Page,
    onCrop: () -> Unit,
    onDelete: () -> Unit
) {
    LoadersCard(onClick = onCrop) {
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
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCrop, modifier = Modifier.size(Spacing.touchTarget)) {
                Icon(Icons.Filled.Crop, contentDescription = "قص", modifier = Modifier.size(20.dp))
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
