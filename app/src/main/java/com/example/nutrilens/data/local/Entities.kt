package com.example.nutrilens.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_logs")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealType: String,
    val name: String,
    val grams: Double,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val photoPath: String? = null
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weightKg: Double,
    val note: String = ""
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Friend",
    val age: Int = 25,
    val gender: String = "MALE",
    val heightCm: Double = 172.0,
    val weightKg: Double = 70.0,
    val activityLevel: String = "MODERATE",
    val goalType: String = "MAINTAIN",
    val dailyCalorieGoal: Int = 2200,
    val proteinGoalG: Double = 138.0,
    val carbsGoalG: Double = 248.0,
    val fatGoalG: Double = 73.0,
    val waterGoalMl: Int = 2500
)
