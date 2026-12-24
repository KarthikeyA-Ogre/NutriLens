package com.example.nutrilens.data.repository

import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.NutriLensDao
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.data.local.WaterLogEntity
import com.example.nutrilens.data.local.WeightLogEntity
import kotlinx.coroutines.flow.Flow

class NutriLensRepository(private val dao: NutriLensDao) {

    // Food
    fun observeFoodLogsForDate(date: String): Flow<List<FoodLogEntity>> =
        dao.observeFoodLogsForDate(date)

    fun observeFoodLogsInRange(startDate: String, endDate: String): Flow<List<FoodLogEntity>> =
        dao.observeFoodLogsInRange(startDate, endDate)

    fun observeAllFoodLogs(): Flow<List<FoodLogEntity>> =
        dao.observeAllFoodLogs()

    fun observeLoggedDates(): Flow<List<String>> =
        dao.observeLoggedDates()

    suspend fun addFoodLogs(logs: List<FoodLogEntity>) = dao.insertFoodLogs(logs)

    suspend fun addFoodLog(log: FoodLogEntity): Long = dao.insertFoodLog(log)

    suspend fun updateFoodLog(log: FoodLogEntity) = dao.updateFoodLog(log)

    suspend fun deleteFoodLog(log: FoodLogEntity) = dao.deleteFoodLog(log)

    // Water
    fun observeWaterTotalForDate(date: String): Flow<Int> =
        dao.observeWaterTotalForDate(date)

    suspend fun addWater(date: String, amountMl: Int) =
        dao.insertWaterLog(WaterLogEntity(date = date, amountMl = amountMl))

    suspend fun undoLastWater(date: String) =
        dao.deleteLastWaterLogForDate(date)

    // Weight
    fun observeAllWeightLogs(): Flow<List<WeightLogEntity>> =
        dao.observeAllWeightLogs()

    suspend fun addWeightLog(date: String, weightKg: Double, note: String = "") =
        dao.insertWeightLog(WeightLogEntity(date = date, weightKg = weightKg, note = note))

    suspend fun deleteWeightLog(log: WeightLogEntity) = dao.deleteWeightLog(log)

    // Profile
    fun observeUserProfile(): Flow<UserProfileEntity?> = dao.observeUserProfile()

    suspend fun saveUserProfile(profile: UserProfileEntity) = dao.upsertUserProfile(profile)

    suspend fun clearAllData() {
        dao.clearFoodLogs()
        dao.clearWaterLogs()
        dao.clearWeightLogs()
        dao.clearUserProfile()
    }
}
