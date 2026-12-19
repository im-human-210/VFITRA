package com.asharabbas.vfitra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        ScheduleEntity::class,
        WorkoutSessionEntity::class,
        WaterEntryEntity::class,
        MealCompletionEntity::class,
        MeasurementEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun sessionDao(): SessionDao
    abstract fun waterDao(): WaterDao
    abstract fun mealDao(): MealDao
    abstract fun measurementDao(): MeasurementDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vfitra.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
