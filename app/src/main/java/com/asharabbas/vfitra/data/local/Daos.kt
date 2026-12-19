package com.asharabbas.vfitra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile WHERE id = 1")
    fun observe(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun getOnce(): ProfileEntity?

    @Upsert
    suspend fun upsert(entity: ProfileEntity)

    @Query("DELETE FROM profile")
    suspend fun clear()
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule ORDER BY dayOfWeek ASC")
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedule ORDER BY dayOfWeek ASC")
    suspend fun getAllOnce(): List<ScheduleEntity>

    @Upsert
    suspend fun upsertAll(items: List<ScheduleEntity>)

    @Query("DELETE FROM schedule")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<ScheduleEntity>) {
        clear()
        upsertAll(items)
    }
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY completedAt DESC")
    suspend fun getAllOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WorkoutSessionEntity): Long

    @Query("DELETE FROM sessions")
    suspend fun clear()
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries WHERE epochDay = :day ORDER BY timestamp DESC")
    fun observeForDay(day: Long): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries WHERE epochDay = :day ORDER BY timestamp DESC LIMIT 1")
    suspend fun lastForDay(day: Long): WaterEntryEntity?

    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<WaterEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaterEntryEntity): Long

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM water_entries")
    suspend fun clear()
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_completions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MealCompletionEntity>>

    @Query("SELECT * FROM meal_completions WHERE epochDay = :day")
    fun observeForDay(day: Long): Flow<List<MealCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MealCompletionEntity): Long

    @Query("DELETE FROM meal_completions WHERE epochDay = :day AND slot = :slot")
    suspend fun delete(day: Long, slot: String)

    @Query("DELETE FROM meal_completions")
    suspend fun clear()
}

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY epochDay DESC, id DESC")
    fun observeAll(): Flow<List<MeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MeasurementEntity): Long

    @Query("DELETE FROM measurements WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM measurements")
    suspend fun clear()
}
