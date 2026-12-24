package com.example.nutrilens.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NutriLensDao {

    // Food logs
    @Query("SELECT * FROM food_logs WHERE date = :date ORDER BY id DESC")
    fun observeFoodLogsForDate(date: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC, id DESC")
    fun observeFoodLogsInRange(startDate: String, endDate: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs ORDER BY date DESC, id DESC")
    fun observeAllFoodLogs(): Flow<List<FoodLogEntity>>

    @Query("SELECT DISTINCT date FROM food_logs ORDER BY date DESC")
    fun observeLoggedDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLogs(logs: List<FoodLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(log: FoodLogEntity): Long

    @Update
    suspend fun updateFoodLog(log: FoodLogEntity)

    @Delete
    suspend fun deleteFoodLog(log: FoodLogEntity)

    // Water logs
    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE date = :date")
    fun observeWaterTotalForDate(date: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = (SELECT id FROM water_logs WHERE date = :date ORDER BY id DESC LIMIT 1)")
    suspend fun deleteLastWaterLogForDate(date: String)

    // Weight logs
    @Query("SELECT * FROM weight_logs ORDER BY date ASC, id ASC")
    fun observeAllWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Delete
    suspend fun deleteWeightLog(log: WeightLogEntity)

    // User profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // Clear all
    @Query("DELETE FROM food_logs")
    suspend fun clearFoodLogs()

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()

    @Query("DELETE FROM weight_logs")
    suspend fun clearWeightLogs()

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()
}
