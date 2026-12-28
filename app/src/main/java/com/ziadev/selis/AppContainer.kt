package com.ziadev.selis

import android.content.Context
import androidx.room.Room
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.ziadev.selis.core.data.file.FileStore
import com.ziadev.selis.core.data.local.Migrations
import com.ziadev.selis.core.data.local.SelisDatabase
import com.ziadev.selis.core.data.repo.DocumentRepository
import com.ziadev.selis.core.data.repo.FolderRepository
import com.ziadev.selis.core.data.repo.SearchRepository
import com.ziadev.selis.core.data.repo.SignatureRepository
import com.ziadev.selis.core.data.settings.SettingsRepository
import com.ziadev.selis.core.ocr.LocalOcrEngine
import com.ziadev.selis.core.ocr.OcrEngine

/** Manual Dependency Injection container — zero Hilt/Koin bloat */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: SelisDatabase by lazy {
        Room.databaseBuilder(appContext, SelisDatabase::class.java, "app.db")
            .addMigrations(*Migrations.ALL)
            .build()
    }

    val fileStore by lazy { FileStore(appContext) }
    val documentRepository by lazy {
        DocumentRepository(database, database.documentDao(), database.pageDao(), database.pageTextDao(), fileStore)
    }
    val folderRepository by lazy { FolderRepository(database.folderDao(), database.documentDao(), fileStore) }
    val searchRepository by lazy { SearchRepository(database.pageTextDao(), fileStore) }
    val signatureRepository by lazy { SignatureRepository(database.signatureDao(), fileStore) }
    val settingsRepository by lazy { SettingsRepository(appContext) }
    val ocrEngine: OcrEngine by lazy { LocalOcrEngine(appContext) }

    init {
        runCatching { PDFBoxResourceLoader.init(appContext) }
    }
}
