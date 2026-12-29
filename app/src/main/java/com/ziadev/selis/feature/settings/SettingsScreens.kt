package com.ziadev.selis.feature.settings

import android.net.Uri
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadev.selis.BuildConfig
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersChip
import com.ziadev.selis.core.design.component.LoadersListItem
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.OcrLang
import com.ziadev.selis.core.model.PageSize
import com.ziadev.selis.core.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun SettingsRootScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenQuality: () -> Unit,
    onOpenOcr: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenAbout: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = stringResource(R.string.settings_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            LoadersCard {
                LoadersListItem(
                    title = "التخزين والمساحة",
                    subtitle = "حجم المستندات وتفريغ الملفات المؤقتة",
                    leadingIcon = Icons.Filled.Storage,
                    showChevron = true,
                    showDivider = true,
                    onClick = onOpenStorage
                )
                LoadersListItem(
                    title = "الجودة والفلتر الافتراضي",
                    subtitle = "أصلي، ألوان محسّنة، رمادي، أبيض وأسود",
                    leadingIcon = Icons.Filled.Tune,
                    showChevron = true,
                    showDivider = true,
                    onClick = onOpenQuality
                )
                LoadersListItem(
                    title = "التعرف على النص (OCR)",
                    subtitle = "اللغة والفهرسة التلقائية واستيراد tessdata",
                    leadingIcon = Icons.Filled.TextSnippet,
                    showChevron = true,
                    showDivider = true,
                    onClick = onOpenOcr
                )
                LoadersListItem(
                    title = "المظهر والخصوصية",
                    subtitle = "داكن / فاتح / النظام وإخفاء المصغّرات",
                    leadingIcon = Icons.Filled.Palette,
                    showChevron = true,
                    showDivider = true,
                    onClick = onOpenAppearance
                )
                LoadersListItem(
                    title = stringResource(R.string.about_title),
                    subtitle = "النسخة ${BuildConfig.VERSION_NAME} • التراخيص أوفلاين",
                    leadingIcon = Icons.Filled.Info,
                    showChevron = true,
                    onClick = onOpenAbout
                )
            }
            Text(
                text = stringResource(R.string.offline_badge),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun StorageSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var docsBytes by remember { mutableLongStateOf(-1L) }
    var exportsBytes by remember { mutableLongStateOf(0L) }
    var freeBytes by remember { mutableLongStateOf(0L) }
    val warn80 = remember { container.fileStore.isStorageOver80Percent() }

    suspend fun refresh() = withContext(Dispatchers.IO) {
        docsBytes = container.fileStore.documentsSizeBytes()
        exportsBytes = container.fileStore.exportsSizeBytes()
        freeBytes = container.fileStore.freeSpaceBytes()
    }

    LaunchedEffect(Unit) { refresh() }

    fun fmtMb(bytes: Long): String = if (bytes < 0) "جارٍ الحساب..." else "${bytes / (1024 * 1024)} MB"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = "التخزين والمساحة", onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (warn80) {
                LoadersCard {
                    Text(
                        stringResource(R.string.storage_warning),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            LoadersCard {
                LoadersListItem(title = "حجم المستندات", subtitle = fmtMb(docsBytes), showDivider = true)
                LoadersListItem(title = "الملفات المؤقتة (exports)", subtitle = fmtMb(exportsBytes), showDivider = true)
                LoadersListItem(title = "المساحة المتاحة على الجهاز", subtitle = fmtMb(freeBytes))
            }
            SecondaryButton(
                text = "تفريغ الملفات المؤقتة",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) { container.fileStore.clearExportsNow() }
                        refresh()
                    }
                }
            )
        }
    }
}

@Composable
fun QualitySettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val defaultFilter by container.settingsRepository.defaultFilter.collectAsStateWithLifecycle(FilterMode.BLACK_WHITE)
    val defaultQuality by container.settingsRepository.defaultQuality.collectAsStateWithLifecycle(75)
    val defaultPageSize by container.settingsRepository.defaultPageSize.collectAsStateWithLifecycle(PageSize.A4)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = "الجودة والفلتر", onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            LoadersCard {
                Text("الفلتر الافتراضي", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("أصلي", defaultFilter == FilterMode.ORIGINAL, {
                        scope.launch { container.settingsRepository.setDefaultFilter(FilterMode.ORIGINAL) }
                    })
                    LoadersChip("ألوان محسّنة", defaultFilter == FilterMode.ENHANCED_COLOR, {
                        scope.launch { container.settingsRepository.setDefaultFilter(FilterMode.ENHANCED_COLOR) }
                    })
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("رمادي", defaultFilter == FilterMode.GRAYSCALE, {
                        scope.launch { container.settingsRepository.setDefaultFilter(FilterMode.GRAYSCALE) }
                    })
                    LoadersChip("أبيض وأسود", defaultFilter == FilterMode.BLACK_WHITE, {
                        scope.launch { container.settingsRepository.setDefaultFilter(FilterMode.BLACK_WHITE) }
                    })
                }
            }
            LoadersCard {
                Text("جودة التصدير الافتراضية", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("عالية", defaultQuality == 90, {
                        scope.launch { container.settingsRepository.setDefaultQuality(90) }
                    })
                    LoadersChip("متوسطة", defaultQuality == 75, {
                        scope.launch { container.settingsRepository.setDefaultQuality(75) }
                    })
                    LoadersChip("صغيرة", defaultQuality == 55, {
                        scope.launch { container.settingsRepository.setDefaultQuality(55) }
                    })
                }
            }
            LoadersCard {
                Text("مقاس الصفحة الافتراضي", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("A4", defaultPageSize == PageSize.A4, {
                        scope.launch { container.settingsRepository.setDefaultPageSize(PageSize.A4) }
                    })
                    LoadersChip("Letter", defaultPageSize == PageSize.LETTER, {
                        scope.launch { container.settingsRepository.setDefaultPageSize(PageSize.LETTER) }
                    })
                    LoadersChip("الصورة", defaultPageSize == PageSize.IMAGE, {
                        scope.launch { container.settingsRepository.setDefaultPageSize(PageSize.IMAGE) }
                    })
                }
            }
        }
    }
}

@Composable
fun OcrSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ocrLang by container.settingsRepository.ocrLang.collectAsStateWithLifecycle(OcrLang.ARABIC_ENGLISH)
    val autoIndex by container.settingsRepository.autoIndexOcr.collectAsStateWithLifecycle(true)
    var statusNote by remember { mutableStateOf<String?>(null) }

    val importTrainedData = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val dest = File(container.fileStore.tessdataDir(), "ara.traineddata")
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                statusNote = "تم حفظ ملف اللغة محليًا داخل الجهاز"
            }.onFailure {
                statusNote = "تعذّر استيراد ملف اللغة"
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = "إعدادات OCR", onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            LoadersCard {
                Text("اللغة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("عربي", ocrLang == OcrLang.ARABIC, {
                        scope.launch { container.settingsRepository.setOcrLang(OcrLang.ARABIC) }
                    })
                    LoadersChip("إنجليزي", ocrLang == OcrLang.ENGLISH, {
                        scope.launch { container.settingsRepository.setOcrLang(OcrLang.ENGLISH) }
                    })
                    LoadersChip("عربي + إنجليزي", ocrLang == OcrLang.ARABIC_ENGLISH, {
                        scope.launch { container.settingsRepository.setOcrLang(OcrLang.ARABIC_ENGLISH) }
                    })
                }
                Spacer(Modifier.height(Spacing.md))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الفهرسة التلقائية للنص", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = autoIndex,
                        onCheckedChange = { scope.launch { container.settingsRepository.setAutoIndexOcr(it) } }
                    )
                }
            }
            SecondaryButton(
                text = "استيراد ملف ara.traineddata محليًا",
                modifier = Modifier.fillMaxWidth(),
                onClick = { importTrainedData.launch(arrayOf("*/*")) }
            )
            if (statusNote != null) {
                Text(statusNote!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun AppearanceSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val themeMode by container.settingsRepository.themeMode.collectAsStateWithLifecycle(ThemeMode.DARK)
    val hideRecents by container.settingsRepository.hideRecentsThumb.collectAsStateWithLifecycle(false)
    val bookRtl by container.settingsRepository.bookRtlOrder.collectAsStateWithLifecycle(true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = "المظهر والخصوصية", onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            LoadersCard {
                Text("السمة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    LoadersChip("داكن", themeMode == ThemeMode.DARK, {
                        scope.launch { container.settingsRepository.setThemeMode(ThemeMode.DARK) }
                    })
                    LoadersChip("فاتح", themeMode == ThemeMode.LIGHT, {
                        scope.launch { container.settingsRepository.setThemeMode(ThemeMode.LIGHT) }
                    })
                    LoadersChip("النظام", themeMode == ThemeMode.SYSTEM, {
                        scope.launch { container.settingsRepository.setThemeMode(ThemeMode.SYSTEM) }
                    })
                }
            }
            LoadersCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("إخفاء المصغّرات في Recents", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "يمنع ظهور المستندات في لقطات الشاشة ومبدل التطبيقات",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = hideRecents,
                        onCheckedChange = { scope.launch { container.settingsRepository.setHideRecentsThumb(it) } }
                    )
                }
                Spacer(Modifier.height(Spacing.sm))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("ترتيب صفحات الكتاب من اليمين", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "في وضع الكتاب، الصفحة اليمنى تُحفظ أولًا",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = bookRtl,
                        onCheckedChange = { scope.launch { container.settingsRepository.setBookRtlOrder(it) } }
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var noticeText by remember { mutableStateOf("") }
    var licenseText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        noticeText = withContext(Dispatchers.IO) {
            runCatching { context.assets.open("NOTICE.md").bufferedReader().use { it.readText() } }
                .getOrDefault("Selis offline notices")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { LoadersTopBar(title = stringResource(R.string.about_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            LoadersCard {
                Text("Selis — ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.xxs))
                Text(stringResource(R.string.offline_badge), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                SecondaryButton(
                    text = "Apache-2.0",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        licenseText = runCatching {
                            context.assets.open("licenses/Apache-2.0.txt").bufferedReader().use { it.readText() }
                        }.getOrNull()
                    }
                )
                SecondaryButton(
                    text = "OFL 1.1",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        licenseText = runCatching {
                            context.assets.open("licenses/OFL.txt").bufferedReader().use { it.readText() }
                        }.getOrNull()
                    }
                )
            }
            LoadersCard {
                Text(
                    text = licenseText ?: noticeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
