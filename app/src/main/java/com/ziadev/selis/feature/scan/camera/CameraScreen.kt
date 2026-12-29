package com.ziadev.selis.feature.scan.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.EmptyState
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadingIndicator
import com.ziadev.selis.core.design.component.PrimaryButton
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.toMessage
import com.ziadev.selis.core.design.theme.Motion
import com.ziadev.selis.core.design.theme.PillShape
import com.ziadev.selis.core.design.theme.SelisCanvasColors
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.design.theme.rememberReduceMotion
import com.ziadev.selis.core.imaging.DocumentDetector
import com.ziadev.selis.core.imaging.FilterEngine
import com.ziadev.selis.core.imaging.PerspectiveWarper
import com.ziadev.selis.core.imaging.QuadUtils
import com.ziadev.selis.core.model.AppError
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.Page
import com.ziadev.selis.core.model.PageMetadata
import com.ziadev.selis.core.model.PointF2
import com.ziadev.selis.core.model.ScanMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    container: AppContainer,
    initialDocumentId: String?,
    onBack: () -> Unit,
    onReviewSession: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (!granted) permissionDeniedOnce = true
    }

    val scanMode by container.settingsRepository.scanMode.collectAsStateWithLifecycle(ScanMode.SINGLE)
    val bookRtl by container.settingsRepository.bookRtlOrder.collectAsStateWithLifecycle(true)
    val autoCapture by container.settingsRepository.autoCaptureStability.collectAsStateWithLifecycle(false)
    val defaultFilter by container.settingsRepository.defaultFilter.collectAsStateWithLifecycle(FilterMode.BLACK_WHITE)

    var sessionDocId by remember { mutableStateOf(initialDocumentId) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_AUTO) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<AppError?>(null) }
    var detectedQuad by remember { mutableStateOf<List<PointF2>?>(null) }
    var idCardFrontPath by remember { mutableStateOf<String?>(null) }
    var stabilityStartMs by remember { mutableLongStateOf(0L) }
    var countdownSeconds by remember { mutableIntStateOf(0) }
    var prevLuma by remember { mutableStateOf<IntArray?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var lastAnalysisMs by remember { mutableLongStateOf(0L) }
    val storageWarning = remember { container.fileStore.isStorageOver80Percent() }

    val sessionPages: List<Page> by (
        sessionDocId?.let { container.documentRepository.observePages(it) }
            ?: kotlinx.coroutines.flow.flowOf(emptyList())
        ).collectAsStateWithLifecycle(emptyList())

    suspend fun ensureSessionDocument(): String {
        val current = sessionDocId
        if (current != null) return current
        val doc = container.documentRepository.createDocument()
        sessionDocId = doc.id
        container.settingsRepository.setActiveSessionDocumentId(doc.id)
        return doc.id
    }

    suspend fun saveCapturedFile(file: File) {
        if (container.fileStore.freeSpaceBytes() < 20L * 1024 * 1024) {
            cameraError = AppError.OutOfSpace
            return
        }
        val docId = ensureSessionDocument()
        withContext(Dispatchers.IO) {
            val exifTag = PerspectiveWarper.readExifTag(file.absolutePath)
            val baseIdx = container.documentRepository.getPages(docId).size
            when (scanMode) {
                ScanMode.SINGLE -> {
                    val origFile = container.fileStore.originalFile(docId, baseIdx)
                    if (file.absolutePath != origFile.absolutePath) file.copyTo(origFile, overwrite = true)
                    val bmp = PerspectiveWarper.decodeSampled(origFile.absolutePath, 1800)
                    val quad = bmp?.let { DocumentDetector.detect(it, context) }
                    if (bmp != null) {
                        val thumb = FilterEngine.scaleToMaxSide(bmp, 400)
                        FilterEngine.saveJpeg(thumb, container.fileStore.thumbFile(docId, baseIdx), 75)
                        if (thumb !== bmp) thumb.recycle()
                        bmp.recycle()
                    }
                    container.documentRepository.savePageMetadata(
                        docId,
                        baseIdx,
                        PageMetadata(
                            exifOrientation = exifTag,
                            quad = quad?.let { QuadUtils.toFlatList(it) }
                        )
                    )
                    container.documentRepository.addPage(
                        documentId = docId,
                        originalPath = origFile.absolutePath,
                        filter = defaultFilter
                    )
                }
                ScanMode.BOOK -> {
                    val bmp = PerspectiveWarper.decodeSampled(file.absolutePath, 2000)
                    if (bmp != null) {
                        val gutter = DocumentDetector.detectBookGutterNormalized(bmp)
                        val (first, second) = PerspectiveWarper.splitBookSpread(bmp, gutter, bookRtl)
                        val f1 = container.fileStore.originalFile(docId, baseIdx)
                        val f2 = container.fileStore.originalFile(docId, baseIdx + 1)
                        FilterEngine.saveJpeg(first, f1, 90)
                        FilterEngine.saveJpeg(second, f2, 90)
                        FilterEngine.saveJpeg(FilterEngine.scaleToMaxSide(first, 400), container.fileStore.thumbFile(docId, baseIdx), 75)
                        FilterEngine.saveJpeg(FilterEngine.scaleToMaxSide(second, 400), container.fileStore.thumbFile(docId, baseIdx + 1), 75)
                        first.recycle(); second.recycle(); bmp.recycle()
                        container.documentRepository.addPage(docId, f1.absolutePath, filter = defaultFilter)
                        container.documentRepository.addPage(docId, f2.absolutePath, filter = defaultFilter)
                    }
                }
                ScanMode.ID_CARD -> {
                    val existingFront = idCardFrontPath
                    if (existingFront == null) {
                        val frontFile = File(container.fileStore.exportsDir(), "id_front_${System.currentTimeMillis()}.jpg")
                        file.copyTo(frontFile, overwrite = true)
                        idCardFrontPath = frontFile.absolutePath
                    } else {
                        val frontBmp = PerspectiveWarper.decodeSampled(existingFront, 1200)
                        val backBmp = PerspectiveWarper.decodeSampled(file.absolutePath, 1200)
                        if (frontBmp != null && backBmp != null) {
                            val combined = FilterEngine.combineIdCardSides(frontBmp, backBmp, onA4 = true)
                            val dest = container.fileStore.originalFile(docId, baseIdx)
                            FilterEngine.saveJpeg(combined, dest, 92)
                            FilterEngine.saveJpeg(FilterEngine.scaleToMaxSide(combined, 400), container.fileStore.thumbFile(docId, baseIdx), 75)
                            combined.recycle(); frontBmp.recycle(); backBmp.recycle()
                            container.documentRepository.addPage(docId, dest.absolutePath, filter = FilterMode.ENHANCED_COLOR)
                        }
                        File(existingFront).delete()
                        idCardFrontPath = null
                    }
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            isCapturing = true
            try {
                val docId = ensureSessionDocument()
                withContext(Dispatchers.IO) {
                    uris.forEach { uri ->
                        val idx = container.documentRepository.getPages(docId).size
                        val dest = container.fileStore.originalFile(docId, idx)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (dest.exists() && dest.length() > 0) {
                            container.documentRepository.addPage(
                                documentId = docId,
                                originalPath = dest.absolutePath,
                                filter = defaultFilter
                            )
                        }
                    }
                }
                onReviewSession(docId)
            } catch (_: Exception) {
                cameraError = AppError.FileCorrupt
            } finally {
                isCapturing = false
            }
        }
    }

    fun triggerCapture() {
        val capture = imageCaptureRef ?: return
        if (isCapturing) return
        isCapturing = true
        cameraError = null
        val tempFile = File(container.fileStore.exportsDir(), "cap_${System.currentTimeMillis()}.jpg")
        val opts = ImageCapture.OutputFileOptions.Builder(tempFile).build()
        capture.flashMode = flashMode
        capture.takePicture(
            opts,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    scope.launch {
                        try {
                            saveCapturedFile(tempFile)
                        } catch (_: Exception) {
                            cameraError = AppError.FileCorrupt
                        } finally {
                            tempFile.delete()
                            isCapturing = false
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    tempFile.delete()
                    cameraError = AppError.CameraBusy
                    isCapturing = false
                }
            }
        )
    }

    // Auto-capture countdown ticker
    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            delay(1000L)
            if (countdownSeconds == 1) {
                countdownSeconds = 0
                triggerCapture()
            } else {
                countdownSeconds -= 1
            }
        }
    }

    if (!hasPermission) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            EmptyState(
                icon = Icons.Filled.CameraAlt,
                title = stringResource(R.string.camera_permission_title),
                hint = stringResource(R.string.camera_permission_hint),
                actionLabel = if (permissionDeniedOnce) {
                    stringResource(R.string.open_settings)
                } else {
                    stringResource(R.string.grant_permission)
                },
                onAction = {
                    if (permissionDeniedOnce) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                secondaryActionLabel = stringResource(R.string.import_images),
                onSecondaryAction = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(Spacing.xs)
                    .size(Spacing.touchTarget)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
        }
        return
    }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val animDuration = Motion.duration(Motion.FAST_MS, reduceMotion)
    val q = detectedQuad
    val animPoints = q?.map { pt ->
        val ax by animateFloatAsState(pt.x, tween(animDuration), label = "qx")
        val ay by animateFloatAsState(pt.y, tween(animDuration), label = "qy")
        Offset(ax, ay)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(SelisCanvasColors.ScrimBlack)
    ) {
        if (cameraError == null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener({
                        try {
                            val provider = providerFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val imageCapture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                                .setFlashMode(flashMode)
                                .build()
                            imageCaptureRef = imageCapture

                            val analysis = ImageAnalysis.Builder()
                                .setTargetResolution(Size(480, 480))
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                .build()

                            analysis.setAnalyzer(analysisExecutor) { proxy ->
                                try {
                                    val now = SystemClock.elapsedRealtime()
                                    if (now - lastAnalysisMs < 250L) return@setAnalyzer
                                    lastAnalysisMs = now
                                    val bmp = proxy.toBitmap()
                                    val detected = DocumentDetector.detect(bmp, context)
                                    detectedQuad = detected
                                    if (autoCapture && detected != null) {
                                        val curr = DocumentDetector.downsampleLuma(bmp)
                                        val diff = DocumentDetector.frameDifference(prevLuma, curr)
                                        prevLuma = curr
                                        if (diff < 8f) {
                                            if (stabilityStartMs == 0L) stabilityStartMs = now
                                            else if (now - stabilityStartMs >= 700L && countdownSeconds == 0 && !isCapturing) {
                                                countdownSeconds = 3
                                                stabilityStartMs = 0L
                                            }
                                        } else {
                                            stabilityStartMs = 0L
                                            countdownSeconds = 0
                                        }
                                    } else {
                                        stabilityStartMs = 0L
                                        if (countdownSeconds > 0) countdownSeconds = 0
                                    }
                                    bmp.recycle()
                                } catch (_: Exception) {
                                } finally {
                                    proxy.close()
                                }
                            }

                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture,
                                analysis
                            )
                        } catch (_: Exception) {
                            cameraError = AppError.CameraBusy
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )
        }

        // Live yellow boundary quad overlay OR ID card guide frame
        Canvas(Modifier.fillMaxSize()) {
            if (scanMode == ScanMode.ID_CARD) {
                val frameW = size.width * 0.84f
                val frameH = frameW / QuadUtils.ID_CARD_RATIO
                val left = (size.width - frameW) / 2f
                val top = (size.height - frameH) / 2f
                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(frameW, frameH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f),
                    style = Stroke(width = 3.dp.toPx())
                )
            } else if (animPoints != null && animPoints.size == 4) {
                val path = Path().apply {
                    moveTo(animPoints[0].x * size.width, animPoints[0].y * size.height)
                    for (i in 1..3) {
                        lineTo(animPoints[i].x * size.width, animPoints[i].y * size.height)
                    }
                    close()
                }
                drawPath(path, color = primaryColor, style = Stroke(width = 2.5.dp.toPx()))
                animPoints.forEach { p ->
                    drawCircle(
                        color = primaryColor,
                        radius = 6.dp.toPx(),
                        center = Offset(p.x * size.width, p.y * size.height)
                    )
                }
            }
        }

        // Top translucent bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(SelisCanvasColors.ScrimBlack.copy(alpha = 0.45f))
                .statusBarsPadding()
                .padding(horizontal = Spacing.xs, vertical = Spacing.xs)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(Spacing.touchTarget)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = SelisCanvasColors.DarkOverlayInk
                    )
                }

                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_OFF
                            else -> ImageCapture.FLASH_MODE_AUTO
                        }
                    },
                    modifier = Modifier.size(Spacing.touchTarget)
                ) {
                    val icon = when (flashMode) {
                        ImageCapture.FLASH_MODE_ON -> Icons.Filled.FlashOn
                        ImageCapture.FLASH_MODE_OFF -> Icons.Filled.FlashOff
                        else -> Icons.Filled.FlashAuto
                    }
                    Icon(icon, contentDescription = "الفلاش", tint = SelisCanvasColors.DarkOverlayInk)
                }

                IconButton(
                    onClick = {
                        scope.launch {
                            container.settingsRepository.setAutoCaptureStability(!autoCapture)
                        }
                    },
                    modifier = Modifier.size(Spacing.touchTarget)
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = "تصوير تلقائي",
                        tint = if (autoCapture) primaryColor else SelisCanvasColors.DarkOverlayInk
                    )
                }
            }

            // Mode selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs, vertical = Spacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterHorizontally)
            ) {
                LoadersChip(
                    label = "صفحة",
                    selected = scanMode == ScanMode.SINGLE,
                    onClick = { scope.launch { container.settingsRepository.setScanMode(ScanMode.SINGLE) } }
                )
                LoadersChip(
                    label = "كتاب",
                    selected = scanMode == ScanMode.BOOK,
                    icon = Icons.Filled.MenuBook,
                    onClick = { scope.launch { container.settingsRepository.setScanMode(ScanMode.BOOK) } }
                )
                LoadersChip(
                    label = "بطاقة",
                    selected = scanMode == ScanMode.ID_CARD,
                    icon = Icons.Filled.CreditCard,
                    onClick = { scope.launch { container.settingsRepository.setScanMode(ScanMode.ID_CARD) } }
                )
            }

            if (storageWarning) {
                Text(
                    text = stringResource(R.string.storage_warning),
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = Spacing.xxs)
                )
            }
        }

        // Center guidance / error card / countdown
        if (cameraError != null) {
            LoadersCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(Spacing.lg)
            ) {
                Text(
                    text = cameraError!!.toMessage(context),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    PrimaryButton(
                        text = stringResource(R.string.retry),
                        onClick = { cameraError = null }
                    )
                    SecondaryButton(
                        text = stringResource(R.string.import_images),
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                }
            }
        } else if (countdownSeconds > 0) {
            Surface(
                shape = CircleShape,
                color = primaryColor,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = countdownSeconds.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        } else if (scanMode == ScanMode.ID_CARD) {
            Surface(
                shape = PillShape,
                color = SelisCanvasColors.ScrimBlack.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 240.dp)
            ) {
                Text(
                    text = if (idCardFrontPath == null) "صوّر الوجه الأول للبطاقة" else "صوّر الوجه الثاني للبطاقة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SelisCanvasColors.DarkOverlayInk,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                )
            }
        } else if (detectedQuad == null && !isCapturing) {
            Surface(
                shape = PillShape,
                color = SelisCanvasColors.ScrimBlack.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 176.dp)
            ) {
                Text(
                    text = stringResource(R.string.detect_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = SelisCanvasColors.DarkOverlayInk,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                )
            }
        }

        if (isCapturing) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SelisCanvasColors.ScrimBlack.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(Modifier.padding(Spacing.lg)) {
                    LoadingIndicator(label = "جارٍ الحفظ...")
                }
            }
        }

        // Bottom thumbnail strip + shutter + done
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(SelisCanvasColors.ScrimBlack.copy(alpha = 0.68f))
                .navigationBarsPadding()
                .padding(bottom = Spacing.md, top = Spacing.xs)
        ) {
            if (sessionPages.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(sessionPages, key = { it.id }) { p ->
                        val displayPath = p.processedPath ?: p.originalPath
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 56.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .border(Spacing.hairline, primaryColor, MaterialTheme.shapes.extraSmall)
                                .clickable { sessionDocId?.let(onReviewSession) }
                        ) {
                            AsyncImage(
                                model = File(displayPath),
                                contentDescription = "صفحة ${p.index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.xs))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery import (Photo Picker - zero permission!)
                IconButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .size(Spacing.touchTarget)
                        .testTag("camera_import_button")
                ) {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = stringResource(R.string.import_images),
                        tint = SelisCanvasColors.DarkOverlayInk
                    )
                }

                // Shutter 72dp circle
                Surface(
                    onClick = { triggerCapture() },
                    shape = CircleShape,
                    color = primaryColor,
                    modifier = Modifier
                        .size(72.dp)
                        .border(3.dp, SelisCanvasColors.DarkOverlayInk, CircleShape)
                        .testTag("camera_shutter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.CameraAlt,
                            contentDescription = stringResource(R.string.start_scan),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Done / Review session button with page count
                Surface(
                    onClick = { sessionDocId?.let(onReviewSession) },
                    enabled = sessionPages.isNotEmpty(),
                    shape = PillShape,
                    color = if (sessionPages.isNotEmpty()) primaryColor else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .size(width = 76.dp, height = Spacing.touchTarget)
                        .testTag("camera_done_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "خلاص",
                            tint = if (sessionPages.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(Spacing.xxs))
                        Text(
                            text = sessionPages.size.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sessionPages.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
