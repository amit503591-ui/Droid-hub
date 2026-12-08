package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ApkPackage
import com.example.data.model.DownloadLogEntity
import com.example.data.model.SyncSourceEntity

@Database(
    entities = [
        ApkPackage::class,
        SyncSourceEntity::class,
        DownloadLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DroidHubDatabase : RoomDatabase() {
    abstract fun dao(): DroidHubDao

    companion object {
        @Volatile
        private var INSTANCE: DroidHubDatabase? = null

        fun getInstance(context: Context): DroidHubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DroidHubDatabase::class.java,
                    "droidhub_store.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
