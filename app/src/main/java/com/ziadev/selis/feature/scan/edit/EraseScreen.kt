package com.ziadev.selis.feature.scan.edit

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.ziadev.selis.core.design.component.SelisTextButton
import com.ziadev.selis.core.design.theme.SelisCanvasColors
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.FingerDetector
import com.ziadev.selis.core.imaging.MaskRenderer
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.EraseStroke
import com.ziadev.selis.core.model.Page
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EraseScreen(
    container: AppContainer,
    documentId: String,
    pageId: String,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<Page?>(null) }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var isHealMode by remember { mutableStateOf(false) }
    var brushSize by remember { mutableFloatStateOf(28f) }
    val strokes = remember { mutableStateListOf<EraseStroke>() }
    var activePoints by remember { mutableStateOf<List<Float>>(emptyList()) }
    var fingerRegions by remember { mutableStateOf<List<FingerDetector.Region>>(emptyList()) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(pageId) {
        withContext(Dispatchers.IO) {
            val p = container.documentRepository.getPageById(pageId) ?: return@withContext
            page = p
            val src = PerspectiveWarper.decodeSampled(p.processedPath ?: p.originalPath, 1400)
            bmp = src
            if (src != null) {
                fingerRegions = FingerDetector.detectEdgeDarkRegions(src)
            }
        }
    }

    val errorColor = MaterialTheme.colorScheme.error

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(
                title = "المسح والترميم",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        enabled = strokes.isNotEmpty()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(R.string.undo))
                    }
                    SelisTextButton(
                        text = "مسح الكل",
                        onClick = { strokes.clear() }
                    )
                }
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
                if (fingerRegions.isNotEmpty()) {
                    Text(
                        text = "تم اكتشاف ظلال أو أصابع عند الحافة — مرّر الفرشاة لمسحها",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(Spacing.xs))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip(
                        label = "مسح أبيض",
                        selected = !isHealMode,
                        onClick = { isHealMode = false }
                    )
                    LoadersChip(
                        label = "ترميم",
                        selected = isHealMode,
                        onClick = { isHealMode = true }
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip(label = "صغير", selected = brushSize == 12f, onClick = { brushSize = 12f })
                    LoadersChip(label = "متوسط", selected = brushSize == 28f, onClick = { brushSize = 28f })
                    LoadersChip(label = "كبير", selected = brushSize == 48f, onClick = { brushSize = 48f })
                }
                Spacer(Modifier.height(Spacing.sm))
                PrimaryButton(
                    text = "حفظ القناع",
                    icon = Icons.Filled.Check,
                    enabled = !isSaving && bmp != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("erase_save_button"),
                    onClick = {
                        val p = page ?: return@PrimaryButton
                        val currentBmp = bmp ?: return@PrimaryButton
                        scope.launch {
                            isSaving = true
                            withContext(Dispatchers.IO) {
                                val maskFile = container.fileStore.maskFile(documentId, p.index)
                                if (strokes.isEmpty()) {
                                    maskFile.delete()
                                    container.documentRepository.updatePageMask(p.id, null)
                                } else {
                                    MaskRenderer.renderMaskToPng(
                                        currentBmp.width,
                                        currentBmp.height,
                                        strokes.toList(),
                                        maskFile
                                    )
                                    container.documentRepository.updatePageMask(p.id, maskFile.absolutePath)
                                }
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
            val b = bmp
            if (b == null) {
                LoadingIndicator(label = "جارٍ تحميل الصفحة...")
            } else {
                val imgBmp = remember(b) { b.asImageBitmap() }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(brushSize, isHealMode) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    activePoints = listOf(
                                        (start.x / size.width).coerceIn(0f, 1f),
                                        (start.y / size.height).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (activePoints.size >= 2) {
                                        strokes.add(EraseStroke(activePoints, brushSize, isHealMode))
                                    }
                                    activePoints = emptyList()
                                },
                                onDragCancel = { activePoints = emptyList() },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints = activePoints + listOf(
                                        (change.position.x / size.width).coerceIn(0f, 1f),
                                        (change.position.y / size.height).coerceIn(0f, 1f)
                                    )
                                }
                            )
                        }
                ) {
                    drawImage(imgBmp, dstSize = IntSize(size.width.toInt(), size.height.toInt()))

                    // Show edge finger suggestion indicators
                    fingerRegions.forEach { r ->
                        drawRect(
                            color = errorColor.copy(alpha = 0.25f),
                            topLeft = androidx.compose.ui.geometry.Offset(r.left * size.width, r.top * size.height),
                            size = androidx.compose.ui.geometry.Size(
                                (r.right - r.left) * size.width,
                                (r.bottom - r.top) * size.height
                            )
                        )
                    }

                    // Render non-destructive stroke preview
                    val all = if (activePoints.size >= 2) {
                        strokes + EraseStroke(activePoints, brushSize, isHealMode)
                    } else {
                        strokes
                    }
                    all.forEach { st ->
                        if (st.points.size < 4) return@forEach
                        val path = Path().apply {
                            moveTo(st.points[0] * size.width, st.points[1] * size.height)
                            var i = 2
                            while (i + 1 < st.points.size) {
                                lineTo(st.points[i] * size.width, st.points[i + 1] * size.height)
                                i += 2
                            }
                        }
                        drawPath(
                            path = path,
                            color = SelisCanvasColors.PaperWhite.copy(alpha = if (st.isHeal) 0.72f else 0.95f),
                            style = Stroke(
                                width = st.radiusPx * 1.3f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}
