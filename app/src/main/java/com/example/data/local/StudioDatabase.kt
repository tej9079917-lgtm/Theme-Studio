package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppProfileEntity
import com.example.data.model.IconPackEntity
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WidgetPresetEntity
import com.example.data.model.WindowsPresetEntity

@Database(
    entities = [
        ThemePackageEntity::class,
        WallpaperItemEntity::class,
        IconPackEntity::class,
        WidgetPresetEntity::class,
        AppProfileEntity::class,
        WindowsPresetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "universal_theme_studio.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
