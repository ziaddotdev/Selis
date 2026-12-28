package com.ziadev.selis.core.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ziadev.selis.core.model.FilterMode
import com.ziadev.selis.core.model.OcrLang
import com.ziadev.selis.core.model.PageSize
import com.ziadev.selis.core.model.ScanMode
import com.ziadev.selis.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.selisDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_FILTER = stringPreferencesKey("default_filter")
        val DEFAULT_QUALITY = intPreferencesKey("default_quality")
        val DEFAULT_PAGE_SIZE = stringPreferencesKey("default_page_size")
        val OCR_LANG = stringPreferencesKey("ocr_lang")
        val AUTO_INDEX_OCR = booleanPreferencesKey("auto_index_ocr")
        val START_NUMBER = intPreferencesKey("start_number")
        val ARABIC_NUMERALS = booleanPreferencesKey("arabic_numerals")
        val HIDE_RECENTS_THUMB = booleanPreferencesKey("hide_recents")
        val AUTO_EXPORT_URI = stringPreferencesKey("auto_export_uri")
        val TESSDATA_VERSION = intPreferencesKey("tessdata_version")
        val ACTIVE_SESSION_DOC_ID = stringPreferencesKey("active_session_doc_id")
        val SCAN_MODE = stringPreferencesKey("scan_mode")
        val BOOK_RTL_ORDER = booleanPreferencesKey("book_rtl_order")
        val AUTO_CAPTURE_STABILITY = booleanPreferencesKey("auto_capture_stability")
    }

    val themeMode: Flow<ThemeMode> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK
    }

    val defaultFilter: Flow<FilterMode> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_FILTER]?.let { runCatching { FilterMode.valueOf(it) }.getOrNull() } ?: FilterMode.BLACK_WHITE
    }

    val defaultQuality: Flow<Int> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_QUALITY] ?: 75
    }

    val defaultPageSize: Flow<PageSize> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_PAGE_SIZE]?.let { runCatching { PageSize.valueOf(it) }.getOrNull() } ?: PageSize.A4
    }

    val ocrLang: Flow<OcrLang> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.OCR_LANG]?.let { code -> OcrLang.entries.find { it.code == code } } ?: OcrLang.ARABIC_ENGLISH
    }

    val autoIndexOcr: Flow<Boolean> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.AUTO_INDEX_OCR] ?: true
    }

    val startNumber: Flow<Int> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.START_NUMBER] ?: 1
    }

    val arabicNumerals: Flow<Boolean> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.ARABIC_NUMERALS] ?: false
    }

    val hideRecentsThumb: Flow<Boolean> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.HIDE_RECENTS_THUMB] ?: false
    }

    val autoExportUri: Flow<String?> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.AUTO_EXPORT_URI]
    }

    val activeSessionDocumentId: Flow<String?> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_SESSION_DOC_ID]
    }

    val scanMode: Flow<ScanMode> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.SCAN_MODE]?.let { runCatching { ScanMode.valueOf(it) }.getOrNull() } ?: ScanMode.SINGLE
    }

    val bookRtlOrder: Flow<Boolean> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.BOOK_RTL_ORDER] ?: true
    }

    val autoCaptureStability: Flow<Boolean> = context.selisDataStore.data.map { prefs ->
        prefs[Keys.AUTO_CAPTURE_STABILITY] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.selisDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDefaultFilter(mode: FilterMode) {
        context.selisDataStore.edit { it[Keys.DEFAULT_FILTER] = mode.name }
    }

    suspend fun setDefaultQuality(quality: Int) {
        context.selisDataStore.edit { it[Keys.DEFAULT_QUALITY] = quality }
    }

    suspend fun setDefaultPageSize(size: PageSize) {
        context.selisDataStore.edit { it[Keys.DEFAULT_PAGE_SIZE] = size.name }
    }

    suspend fun setOcrLang(lang: OcrLang) {
        context.selisDataStore.edit { it[Keys.OCR_LANG] = lang.code }
    }

    suspend fun setAutoIndexOcr(enabled: Boolean) {
        context.selisDataStore.edit { it[Keys.AUTO_INDEX_OCR] = enabled }
    }

    suspend fun setStartNumber(start: Int) {
        context.selisDataStore.edit { it[Keys.START_NUMBER] = start.coerceAtLeast(1) }
    }

    suspend fun setArabicNumerals(enabled: Boolean) {
        context.selisDataStore.edit { it[Keys.ARABIC_NUMERALS] = enabled }
    }

    suspend fun setHideRecentsThumb(hide: Boolean) {
        context.selisDataStore.edit { it[Keys.HIDE_RECENTS_THUMB] = hide }
    }

    suspend fun setAutoExportUri(uri: String?) {
        context.selisDataStore.edit {
            if (uri == null) it.remove(Keys.AUTO_EXPORT_URI) else it[Keys.AUTO_EXPORT_URI] = uri
        }
    }

    suspend fun setActiveSessionDocumentId(docId: String?) {
        context.selisDataStore.edit {
            if (docId == null) it.remove(Keys.ACTIVE_SESSION_DOC_ID) else it[Keys.ACTIVE_SESSION_DOC_ID] = docId
        }
    }

    suspend fun setScanMode(mode: ScanMode) {
        context.selisDataStore.edit { it[Keys.SCAN_MODE] = mode.name }
    }

    suspend fun setBookRtlOrder(rtl: Boolean) {
        context.selisDataStore.edit { it[Keys.BOOK_RTL_ORDER] = rtl }
    }

    suspend fun setAutoCaptureStability(enabled: Boolean) {
        context.selisDataStore.edit { it[Keys.AUTO_CAPTURE_STABILITY] = enabled }
    }
}
