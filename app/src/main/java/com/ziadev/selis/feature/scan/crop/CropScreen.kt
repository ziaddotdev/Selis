package com.ziadev.selis.feature.scan.crop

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.LoadingIndicator
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.toMessage
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.DocumentDetector
import com.ziadev.selis.core.imaging.FilterEngine
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.imaging.QuadUtils
import com.ziadev.selis.core.model.AppError
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.model.PointF2
import com.ziadev.selis.core.model.ShadowIntensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun CropScreen(
    container: AppContainer,
    documentId: String,
    pageId: String,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var page by remember { mutableStateOf<Page?>(null) }
    var previewBmp by remember { mutableStateOf<Bitmap?>(null) }
    var quad by remember { mutableStateOf(QuadUtils.DEFAULT_QUAD) }
    var rotation by remember { mutableIntStateOf(0) }
    var activeHandle by remember { mutableIntStateOf(-1) }
    var isProcessing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<AppError?>(null) }
    var viewport by remember { mutableStateOf(IntSize(1, 1)) }

    LaunchedEffect(pageId) {
        withContext(Dispatchers.IO) {
            val p = container.documentRepository.getPageById(pageId) ?: return@withContext
            page = p
            rotation = p.rotation
            val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
            val bmp = PerspectiveWarper.decodeSampled(p.originalPath, 1400)
            previewBmp = bmp
            quad = if (meta.quad != null) {
                QuadUtils.fromFlatList(meta.quad)
            } else {
                bmp?.let { DocumentDetector.detect(it, context) } ?: QuadUtils.DEFAULT_QUAD
            }
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val handleOutline = MaterialTheme.colorScheme.onPrimary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(
                title = "قص وتصحيح المنظور",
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
                if (error != null) {
                    Text(
                        text = error!!.toMessage(context),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(Spacing.xs))
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.auto_crop),
                        icon = Icons.Filled.AutoFixHigh,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val b = previewBmp ?: return@SecondaryButton
                            quad = DocumentDetector.detect(b, context) ?: QuadUtils.DEFAULT_QUAD
                        }
                    )
                    SecondaryButton(
                        text = stringResource(R.string.rotate_90),
                        icon = Icons.Filled.RotateRight,
                        modifier = Modifier.weight(1f),
                        onClick = { rotation = (rotation + 90) % 360 }
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                PrimaryButton(
                    text = stringResource(R.string.done),
                    icon = Icons.Filled.Check,
                    enabled = !isProcessing && previewBmp != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crop_done_button"),
                    onClick = {
                        val p = page ?: return@PrimaryButton
                        scope.launch {
                            isProcessing = true
                            error = null
                            try {
                                withContext(Dispatchers.IO) {
                                    val fullBmp = PerspectiveWarper.decodeSampled(p.originalPath, 2400)
                                        ?: throw IllegalStateException("decode")
                                    val fixedQuad = QuadUtils.fixSelfIntersection(quad)
                                    val warped = PerspectiveWarper.warp(fullBmp, fixedQuad, rotation)
                                    fullBmp.recycle()

                                    val filtered = FilterEngine.applyFilter(
                                        warped,
                                        p.filter,
                                        ShadowIntensity.MEDIUM
                                    )
                                    warped.recycle()

                                    val procFile = container.fileStore.processedFile(documentId, p.index)
                                    FilterEngine.saveJpeg(filtered, procFile, 90)
                                    val thumb = FilterEngine.scaleToMaxSide(filtered, 400)
                                    FilterEngine.saveJpeg(thumb, container.fileStore.thumbFile(documentId, p.index), 78)
                                    if (thumb !== filtered) thumb.recycle()
                                    filtered.recycle()

                                    val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
                                    container.documentRepository.savePageMetadata(
                                        documentId,
                                        p.index,
                                        meta.copy(quad = QuadUtils.toFlatList(fixedQuad))
                                    )
                                    container.documentRepository.updatePageRotation(p.id, rotation)
                                    container.documentRepository.updatePageProcessed(
                                        p.id,
                                        documentId,
                                        p.filter,
                                        procFile.absolutePath
                                    )
                                }
                                onDone()
                            } catch (_: Exception) {
                                error = AppError.WarpFailed
                            } finally {
                                isProcessing = false
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            contentAlignment = Alignment.Center
        ) {
            val bmp = previewBmp
            if (bmp == null) {
                LoadingIndicator(label = "جارٍ تحميل الصفحة...")
            } else {
                val imageBmp = remember(bmp) { bmp.asImageBitmap() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { viewport = it }
                        .pointerInput(quad) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    val idx = quad.indices.minByOrNull { i ->
                                        val px = quad[i].x * viewport.width
                                        val py = quad[i].y * viewport.height
                                        hypot(px - start.x, py - start.y)
                                    } ?: -1
                                    activeHandle = idx
                                },
                                onDragEnd = {
                                    activeHandle = -1
                                    quad = QuadUtils.fixSelfIntersection(quad)
                                },
                                onDragCancel = { activeHandle = -1 },
                                onDrag = { change, _ ->
                                    if (activeHandle in 0..3 && viewport.width > 0 && viewport.height > 0) {
                                        change.consume()
                                        val nx = (change.position.x / viewport.width).coerceIn(0f, 1f)
                                        val ny = (change.position.y / viewport.height).coerceIn(0f, 1f)
                                        quad = quad.toMutableList().also {
                                            it[activeHandle] = PointF2(nx, ny)
                                        }
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawImage(
                            image = imageBmp,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt())
                        )
                        val pts = quad.map { Offset(it.x * size.width, it.y * size.height) }
                        val path = Path().apply {
                            moveTo(pts[0].x, pts[0].y)
                            for (i in 1..3) lineTo(pts[i].x, pts[i].y)
                            close()
                        }
                        drawPath(path, color = primaryColor, style = Stroke(width = 2.5.dp.toPx()))
                        pts.forEachIndexed { idx, pt ->
                            val r = if (idx == activeHandle) 15.dp.toPx() else 12.dp.toPx()
                            drawCircle(color = primaryColor, radius = r, center = pt)
                            drawCircle(color = handleOutline, radius = r, center = pt, style = Stroke(width = 2.dp.toPx()))
                        }
                    }

                    // 2x circular Magnifier floating ABOVE the active finger
                    if (activeHandle in 0..3) {
                        val pt = quad[activeHandle]
                        val pxX = pt.x * viewport.width
                        val pxY = pt.y * viewport.height
                        val magPx = with(density) { 96.dp.toPx() }
                        val offsetX = (pxX - magPx / 2f).coerceIn(0f, (viewport.width - magPx).coerceAtLeast(0f))
                        val offsetY = (pxY - magPx - 36f).coerceAtLeast(0f)

                        MagnifierLens(
                            bitmap = imageBmp,
                            normalizedCenter = pt,
                            borderColor = primaryColor,
                            modifier = Modifier.offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        )
                    }
                }
            }

            if (isProcessing) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(label = "جارٍ تصحيح المنظور...")
                }
            }
        }
    }
}

@Composable
private fun MagnifierLens(
    bitmap: ImageBitmap,
    normalizedCenter: PointF2,
    borderColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(96.dp)) {
        val zoom = 2f
        val srcW = (bitmap.width / (zoom * 3f)).toInt().coerceAtLeast(20)
        val srcH = (bitmap.height / (zoom * 3f)).toInt().coerceAtLeast(20)
        val cx = (normalizedCenter.x * bitmap.width).toInt()
        val cy = (normalizedCenter.y * bitmap.height).toInt()
        val srcLeft = (cx - srcW / 2).coerceIn(0, (bitmap.width - srcW).coerceAtLeast(0))
        val srcTop = (cy - srcH / 2).coerceIn(0, (bitmap.height - srcH).coerceAtLeast(0))

        clipPath(Path().apply { addOval(Rect(Offset.Zero, Size(size.width, size.height))) }) {
            drawImage(
                image = bitmap,
                srcOffset = IntOffset(srcLeft, srcTop),
                srcSize = IntSize(srcW, srcH),
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        }
        drawCircle(color = borderColor, style = Stroke(width = 3.dp.toPx()))
        // Crosshair
        drawLine(
            color = borderColor,
            start = Offset(size.width / 2f - 10f, size.height / 2f),
            end = Offset(size.width / 2f + 10f, size.height / 2f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = borderColor,
            start = Offset(size.width / 2f, size.height / 2f - 10f),
            end = Offset(size.width / 2f, size.height / 2f + 10f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}
