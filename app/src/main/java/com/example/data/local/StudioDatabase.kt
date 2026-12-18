package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppProfileEntity
import com.example.data.model.IconPackEntity
import com.example.data.model.SoundPackEntity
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
        WindowsPresetEntity::class,
        SoundPackEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE theme_packages ADD COLUMN glassBlurIntensity REAL NOT NULL DEFAULT 0.55")
                db.execSQL("ALTER TABLE theme_packages ADD COLUMN glassOpacity REAL NOT NULL DEFAULT 0.72")
                db.execSQL("ALTER TABLE theme_packages ADD COLUMN soundPackId TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sound_packs (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        creator TEXT NOT NULL,
                        synthPreset TEXT NOT NULL,
                        pitchMultiplier REAL NOT NULL,
                        decaySpeed REAL NOT NULL,
                        notificationPath TEXT NOT NULL,
                        notificationSource TEXT NOT NULL,
                        ringtonePath TEXT NOT NULL,
                        ringtoneSource TEXT NOT NULL,
                        uiClickPath TEXT NOT NULL,
                        uiClickSource TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "universal_theme_studio.db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
