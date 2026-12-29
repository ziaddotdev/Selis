package com.ziadev.selis.feature.scan.edit

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.LoadingIndicator
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.FilterEngine
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.model.ShadowIntensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FilterEditScreen(
    container: AppContainer,
    documentId: String,
    pageId: String,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<Page?>(null) }
    var baseBmp by remember { mutableStateOf<Bitmap?>(null) }
    var filteredBmp by remember { mutableStateOf<Bitmap?>(null) }
    var selectedFilter by remember { mutableStateOf(FilterMode.BLACK_WHITE) }
    var shadowIntensity by remember { mutableStateOf(ShadowIntensity.MEDIUM) }
    var contrastLevel by remember { mutableFloatStateOf(1.0f) }
    var splitRatio by remember { mutableFloatStateOf(1.0f) } // 1 = show full filtered, drag left to reveal original
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(pageId) {
        withContext(Dispatchers.IO) {
            val p = container.documentRepository.getPageById(pageId) ?: return@withContext
            page = p
            selectedFilter = p.filter
            val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
            shadowIntensity = runCatching { ShadowIntensity.valueOf(meta.shadowIntensity) }
                .getOrDefault(ShadowIntensity.MEDIUM)
            contrastLevel = meta.contrastLevel
            val src = p.processedPath ?: p.originalPath
            baseBmp = PerspectiveWarper.decodeSampled(p.originalPath, 1200)
                ?: PerspectiveWarper.decodeSampled(src, 1200)
        }
    }

    LaunchedEffect(baseBmp, selectedFilter, shadowIntensity, contrastLevel) {
        val base = baseBmp ?: return@LaunchedEffect
        filteredBmp = withContext(Dispatchers.Default) {
            FilterEngine.applyFilter(base, selectedFilter, shadowIntensity, contrastLevel)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(
                title = "المعالجة وإزالة الظل",
                onBack = onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .navigationBarsPadding()
                    .padding(Spacing.md)
            ) {
                // 4 filter mode chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    val modes = listOf(
                        FilterMode.ORIGINAL to "أصلي",
                        FilterMode.ENHANCED_COLOR to "ألوان محسّنة",
                        FilterMode.GRAYSCALE to "رمادي",
                        FilterMode.BLACK_WHITE to "أبيض وأسود"
                    )
                    items(modes) { (mode, label) ->
                        LoadersChip(
                            label = label,
                            selected = selectedFilter == mode,
                            onClick = { selectedFilter = mode }
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.sm))

                Text("إزالة الظل", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(Spacing.xxs))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    val levels = listOf(
                        ShadowIntensity.OFF to "مغلق",
                        ShadowIntensity.LIGHT to "خفيف",
                        ShadowIntensity.MEDIUM to "متوسط",
                        ShadowIntensity.STRONG to "قوي"
                    )
                    items(levels) { (lvl, label) ->
                        LoadersChip(
                            label = label,
                            selected = shadowIntensity == lvl,
                            onClick = { shadowIntensity = lvl }
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.xs))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("التباين", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = contrastLevel,
                        onValueChange = { contrastLevel = it },
                        valueRange = 0.7f..1.6f,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = Spacing.sm)
                    )
                }

                PrimaryButton(
                    text = stringResource(R.string.done),
                    icon = Icons.Filled.Check,
                    enabled = !isSaving && page != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("filter_save_button"),
                    onClick = {
                        val p = page ?: return@PrimaryButton
                        scope.launch {
                            isSaving = true
                            withContext(Dispatchers.IO) {
                                val src = PerspectiveWarper.decodeSampled(p.originalPath, 2400) ?: return@withContext
                                val rotated = if (p.rotation != 0) PerspectiveWarper.rotateBitmap(src, p.rotation) else src
                                val result = FilterEngine.applyFilter(rotated, selectedFilter, shadowIntensity, contrastLevel)
                                val outFile = container.fileStore.processedFile(documentId, p.index)
                                FilterEngine.saveJpeg(result, outFile, 90)
                                val thumb = FilterEngine.scaleToMaxSide(result, 400)
                                FilterEngine.saveJpeg(thumb, container.fileStore.thumbFile(documentId, p.index), 78)
                                if (thumb !== result) thumb.recycle()
                                result.recycle()
                                rotated.recycle()

                                val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
                                container.documentRepository.savePageMetadata(
                                    documentId,
                                    p.index,
                                    meta.copy(
                                        shadowIntensity = shadowIntensity.name,
                                        contrastLevel = contrastLevel
                                    )
                                )
                                container.documentRepository.updatePageProcessed(
                                    p.id,
                                    documentId,
                                    selectedFilter,
                                    outFile.absolutePath
                                )
                            }
                            isSaving = false
                            onDone()
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            contentAlignment = Alignment.Center
        ) {
            val orig = baseBmp
            val filt = filteredBmp
            if (orig == null || filt == null) {
                LoadingIndicator(label = "جارٍ تجهيز المعاينة...")
            } else {
                val origImg = remember(orig) { orig.asImageBitmap() }
                val filtImg = remember(filt) { filt.asImageBitmap() }
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "اسحب أفقيًا لمقارنة قبل وبعد",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    splitRatio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val dst = IntSize(size.width.toInt(), size.height.toInt())
                            drawImage(origImg, dstSize = dst)
                            val dividerX = size.width * splitRatio
                            clipPath(Path().apply { addRect(Rect(0f, 0f, dividerX, size.height)) }) {
                                drawImage(filtImg, dstSize = dst)
                            }
                            if (splitRatio in 0.02f..0.98f) {
                                drawLine(
                                    color = primaryColor,
                                    start = Offset(dividerX, 0f),
                                    end = Offset(dividerX, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
