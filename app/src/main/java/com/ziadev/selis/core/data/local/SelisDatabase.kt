package com.ziadev.selis.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(
    entities = [
        DocumentEntity::class,
        PageEntity::class,
        FolderEntity::class,
        PageTextEntity::class,
        PageTextFts::class,
        SignatureEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SelisDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun pageDao(): PageDao
    abstract fun folderDao(): FolderDao
    abstract fun pageTextDao(): PageTextDao
    abstract fun signatureDao(): SignatureDao
}

object Migrations {
    val ALL: Array<Migration> = emptyArray()
}
