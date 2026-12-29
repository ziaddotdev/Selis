package com.ziadev.selis.feature.scan.edit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.LoadingIndicator
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.SelisTextButton
import com.ziadev.selis.core.design.theme.SelisCanvasColors
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.model.Annotation
import com.ziadev.selis.core.model.DrawAnnotation
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.model.SignatureAnnotation
import com.ziadev.selis.core.model.TextAnnotation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private enum class AnnotationTool { DRAW, TEXT, SIGNATURE }

@Composable
fun AnnotateScreen(
    container: AppContainer,
    documentId: String,
    pageId: String,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<Page?>(null) }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var activeTool by remember { mutableStateOf(AnnotationTool.DRAW) }
    val annotations = remember { mutableStateListOf<Annotation>() }
    var activeDraw by remember { mutableStateOf<List<Float>>(emptyList()) }
    var showTextDialog by remember { mutableStateOf(false) }
    var textDraft by remember { mutableStateOf("") }
    var showSignaturePad by remember { mutableStateOf(false) }

    val savedSignatures by container.signatureRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    LaunchedEffect(pageId) {
        withContext(Dispatchers.IO) {
            val p = container.documentRepository.getPageById(pageId) ?: return@withContext
            page = p
            val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
            annotations.clear()
            annotations.addAll(meta.annotations)
            bmp = PerspectiveWarper.decodeSampled(p.processedPath ?: p.originalPath, 1400)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val inkColor = MaterialTheme.colorScheme.onBackground

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(
                title = "التعليقات والتوقيع",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { if (annotations.isNotEmpty()) annotations.removeAt(annotations.lastIndex) },
                        enabled = annotations.isNotEmpty()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(R.string.undo))
                    }
                }
            )
        },
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .navigationBarsPadding()
                    .padding(Spacing.md)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip(
                        label = "رسم",
                        icon = Icons.Filled.Draw,
                        selected = activeTool == AnnotationTool.DRAW,
                        onClick = { activeTool = AnnotationTool.DRAW }
                    )
                    LoadersChip(
                        label = "نص",
                        icon = Icons.Filled.TextFields,
                        selected = activeTool == AnnotationTool.TEXT,
                        onClick = {
                            activeTool = AnnotationTool.TEXT
                            showTextDialog = true
                        }
                    )
                    LoadersChip(
                        label = "توقيع",
                        icon = Icons.Filled.Gesture,
                        selected = activeTool == AnnotationTool.SIGNATURE,
                        onClick = {
                            activeTool = AnnotationTool.SIGNATURE
                            showSignaturePad = true
                        }
                    )
                }

                if (activeTool == AnnotationTool.SIGNATURE && savedSignatures.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.xs))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        items(savedSignatures, key = { it.id }) { sig ->
                            Box(
                                Modifier
                                    .size(width = 88.dp, height = 48.dp)
                                    .background(SelisCanvasColors.PaperWhite, MaterialTheme.shapes.small)
                                    .border(Spacing.hairline, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                                    .pointerInput(sig.id) {
                                        detectDragGestures { _, _ -> }
                                    }
                            ) {
                                AsyncImage(
                                    model = File(sig.path),
                                    contentDescription = "توقيع محفوظ",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(Spacing.xxs)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Spacing.xxs))
                    SecondaryButton(
                        text = "إدراج آخر توقيع",
                        onClick = {
                            val sig = savedSignatures.first()
                            annotations.add(
                                SignatureAnnotation(
                                    id = UUID.randomUUID().toString(),
                                    x = 0.55f,
                                    y = 0.72f,
                                    width = 0.3f,
                                    path = sig.path
                                )
                            )
                        }
                    )
                }

                Spacer(Modifier.height(Spacing.sm))
                PrimaryButton(
                    text = stringResource(R.string.save),
                    icon = Icons.Filled.Check,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("annotate_save_button"),
                    onClick = {
                        val p = page ?: return@PrimaryButton
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val meta = container.documentRepository.loadPageMetadata(documentId, p.index)
                                container.documentRepository.savePageMetadata(
                                    documentId,
                                    p.index,
                                    meta.copy(annotations = annotations.toList())
                                )
                            }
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
                        .pointerInput(activeTool) {
                            if (activeTool != AnnotationTool.DRAW) return@pointerInput
                            detectDragGestures(
                                onDragStart = { start ->
                                    activeDraw = listOf(
                                        (start.x / size.width).coerceIn(0f, 1f),
                                        (start.y / size.height).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (activeDraw.size >= 4) {
                                        annotations.add(
                                            DrawAnnotation(
                                                id = UUID.randomUUID().toString(),
                                                x = activeDraw[0],
                                                y = activeDraw[1],
                                                points = activeDraw,
                                                strokeWidth = 5f,
                                                colorRole = "primary"
                                            )
                                        )
                                    }
                                    activeDraw = emptyList()
                                },
                                onDragCancel = { activeDraw = emptyList() },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activeDraw = activeDraw + listOf(
                                        (change.position.x / size.width).coerceIn(0f, 1f),
                                        (change.position.y / size.height).coerceIn(0f, 1f)
                                    )
                                }
                            )
                        }
                ) {
                    drawImage(imgBmp, dstSize = IntSize(size.width.toInt(), size.height.toInt()))

                    annotations.forEach { a ->
                        when (a) {
                            is DrawAnnotation -> {
                                if (a.points.size < 4) return@forEach
                                val path = Path().apply {
                                    moveTo(a.points[0] * size.width, a.points[1] * size.height)
                                    var i = 2
                                    while (i + 1 < a.points.size) {
                                        lineTo(a.points[i] * size.width, a.points[i + 1] * size.height)
                                        i += 2
                                    }
                                }
                                val col = when (a.colorRole) {
                                    "error" -> errorColor
                                    "onSurface" -> inkColor
                                    else -> primaryColor
                                }
                                drawPath(path, col, style = Stroke(a.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                            is SignatureAnnotation -> {
                                val f = File(a.path)
                                if (f.exists()) {
                                    val sb = BitmapFactory.decodeFile(a.path)
                                    if (sb != null) {
                                        val w = (a.width * size.width).toInt()
                                        val h = (w * sb.height.toFloat() / sb.width.coerceAtLeast(1)).toInt()
                                        drawImage(
                                            image = sb.asImageBitmap(),
                                            dstOffset = IntOffset((a.x * size.width).toInt(), (a.y * size.height).toInt()),
                                            dstSize = IntSize(w, h)
                                        )
                                        sb.recycle()
                                    }
                                }
                            }
                            is TextAnnotation -> {
                                drawCircle(primaryColor, radius = 8.dp.toPx(), center = Offset(a.x * size.width, a.y * size.height))
                            }
                        }
                    }

                    if (activeDraw.size >= 4) {
                        val path = Path().apply {
                            moveTo(activeDraw[0] * size.width, activeDraw[1] * size.height)
                            var i = 2
                            while (i + 1 < activeDraw.size) {
                                lineTo(activeDraw[i] * size.width, activeDraw[i + 1] * size.height)
                                i += 2
                            }
                        }
                        drawPath(path, primaryColor, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("إضافة تعليق نصي") },
            text = {
                OutlinedTextField(
                    value = textDraft,
                    onValueChange = { textDraft = it },
                    label = { Text("النص") },
                    singleLine = true
                )
            },
            confirmButton = {
                SelisTextButton(
                    text = "إضافة",
                    onClick = {
                        if (textDraft.isNotBlank()) {
                            annotations.add(
                                TextAnnotation(
                                    id = UUID.randomUUID().toString(),
                                    x = 0.2f,
                                    y = 0.3f,
                                    text = textDraft.trim(),
                                    sizeSp = 22f,
                                    colorRole = "onSurface"
                                )
                            )
                        }
                        textDraft = ""
                        showTextDialog = false
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { showTextDialog = false })
            }
        )
    }

    if (showSignaturePad) {
        val sigStrokes = remember { mutableStateListOf<List<Offset>>() }
        var curStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
        var canvasW by remember { mutableStateOf(1f) }
        var canvasH by remember { mutableStateOf(1f) }

        AlertDialog(
            onDismissRequest = { showSignaturePad = false },
            title = { Text("ارسم توقيعك") },
            text = {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(SelisCanvasColors.PaperWhite, MaterialTheme.shapes.small)
                        .border(Spacing.hairline, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    canvasW = size.width.toFloat().coerceAtLeast(1f)
                                    canvasH = size.height.toFloat().coerceAtLeast(1f)
                                    curStroke = listOf(start)
                                },
                                onDragEnd = {
                                    if (curStroke.size >= 2) sigStrokes.add(curStroke)
                                    curStroke = emptyList()
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    curStroke = curStroke + change.position
                                }
                            )
                        }
                ) {
                    val all = if (curStroke.size >= 2) sigStrokes + listOf(curStroke) else sigStrokes
                    all.forEach { pts ->
                        if (pts.size < 2) return@forEach
                        val path = Path().apply {
                            moveTo(pts[0].x, pts[0].y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, SelisCanvasColors.ScrimBlack, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            },
            confirmButton = {
                SelisTextButton(
                    text = stringResource(R.string.save),
                    onClick = {
                        if (sigStrokes.isNotEmpty()) {
                            scope.launch {
                                val (id, file) = container.signatureRepository.newSignatureFile()
                                withContext(Dispatchers.IO) {
                                    val sb = Bitmap.createBitmap(600, 260, Bitmap.Config.ARGB_8888)
                                    val c = AndroidCanvas(sb)
                                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                        color = android.graphics.Color.BLACK
                                        style = Paint.Style.STROKE
                                        strokeWidth = 7f
                                        strokeCap = Paint.Cap.ROUND
                                        strokeJoin = Paint.Join.ROUND
                                    }
                                    sigStrokes.forEach { pts ->
                                        if (pts.size < 2) return@forEach
                                        val ap = AndroidPath()
                                        ap.moveTo(pts[0].x / canvasW * 600f, pts[0].y / canvasH * 260f)
                                        pts.drop(1).forEach {
                                            ap.lineTo(it.x / canvasW * 600f, it.y / canvasH * 260f)
                                        }
                                        c.drawPath(ap, p)
                                    }
                                    file.outputStream().use { sb.compress(Bitmap.CompressFormat.PNG, 100, it) }
                                    sb.recycle()
                                    container.signatureRepository.addSignature(id, file.absolutePath)
                                }
                                annotations.add(
                                    SignatureAnnotation(
                                        id = UUID.randomUUID().toString(),
                                        x = 0.55f,
                                        y = 0.72f,
                                        width = 0.32f,
                                        path = file.absolutePath
                                    )
                                )
                                showSignaturePad = false
                            }
                        } else {
                            showSignaturePad = false
                        }
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { showSignaturePad = false })
            }
        )
    }
}
