package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        DailyPlanEntity::class,
        CulturalFoodEntity::class,
        WorkoutEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class VitaraDatabase : RoomDatabase() {
    abstract fun vitaraDao(): VitaraDao

    companion object {
        @Volatile
        private var INSTANCE: VitaraDatabase? = null

        fun getInstance(context: Context): VitaraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitaraDatabase::class.java,
                    "vitara_health.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
