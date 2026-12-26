package com.example.nutrilens.data.remote

import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.data.local.WeightLogEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

data class CloudBackupSnapshot(
    val profile: UserProfileEntity?,
    val foodLogs: List<FoodLogEntity>,
    val weightLogs: List<WeightLogEntity>,
    val exerciseByDate: Map<String, Int>,
    val waterByDate: Map<String, Int>
)

/**
 * Handles Firebase Authentication and per-user Cloud Firestore sync under `/users/{uid}/`.
 * Offline-first: local Room & DataStore remain the primary source of truth.
 */
class FirebaseSyncService {
    private val auth: FirebaseAuth = Firebase.auth
    private val db: FirebaseFirestore = Firebase.firestore

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            result.user ?: error("Sign-in succeeded but no user was returned")
        }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            result.user ?: error("Account created but no user was returned")
        }

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        runCatching {
            auth.sendPasswordResetEmail(email.trim()).await()
        }

    fun signOut() {
        auth.signOut()
    }

    suspend fun syncToCloud(
        profile: UserProfileEntity,
        foodLogs: List<FoodLogEntity>,
        weightLogs: List<WeightLogEntity>,
        exerciseByDate: Map<String, Int>,
        todayDateIso: String,
        todayWaterMl: Int
    ): Result<String> = runCatching {
        val user = auth.currentUser ?: error("Please sign in first to sync.")
        val userRef = db.collection("users").document(user.uid)
        val now = System.currentTimeMillis()

        // 1. User profile
        val profileData = mapOf(
            "name" to profile.name.trim().ifBlank { "Friend" }.take(100),
            "age" to profile.age.coerceIn(10, 120),
            "gender" to if (profile.gender == "FEMALE") "FEMALE" else "MALE",
            "heightCm" to profile.heightCm.coerceIn(100.0, 260.0),
            "weightKg" to profile.weightKg.coerceIn(25.0, 350.0),
            "activityLevel" to profile.activityLevel,
            "goalType" to profile.goalType,
            "dailyCalorieGoal" to profile.dailyCalorieGoal.coerceIn(800, 10000),
            "proteinGoalG" to profile.proteinGoalG,
            "carbsGoalG" to profile.carbsGoalG,
            "fatGoalG" to profile.fatGoalG,
            "waterGoalMl" to profile.waterGoalMl.coerceIn(500, 10000),
            "updatedAt" to now
        )
        userRef.set(profileData, SetOptions.merge()).await()

        // 2. Food logs (batched cleanly)
        val foodCol = userRef.collection("foodLogs")
        val batch = db.batch()
        foodLogs.take(400).forEach { log ->
            val docId = "f_${log.date}_${log.id}"
            batch.set(
                foodCol.document(docId),
                mapOf(
                    "date" to log.date.take(10),
                    "mealType" to log.mealType,
                    "name" to log.name.trim().ifBlank { "Food item" }.take(200),
                    "grams" to log.grams.coerceIn(0.0, 10000.0),
                    "kcalPer100g" to log.kcalPer100g.coerceIn(0.0, 1000.0),
                    "proteinPer100g" to log.proteinPer100g.coerceIn(0.0, 100.0),
                    "carbsPer100g" to log.carbsPer100g.coerceIn(0.0, 100.0),
                    "fatPer100g" to log.fatPer100g.coerceIn(0.0, 100.0),
                    "fiberPer100g" to log.fiberPer100g.coerceIn(0.0, 100.0),
                    "updatedAt" to now
                )
            )
        }

        // 3. Today's water log
        batch.set(
            userRef.collection("waterLogs").document(todayDateIso),
            mapOf(
                "date" to todayDateIso.take(10),
                "totalMl" to todayWaterMl.coerceIn(0, 20000),
                "updatedAt" to now
            )
        )

        // 4. Weight logs
        val weightCol = userRef.collection("weightLogs")
        weightLogs.take(60).forEach { w ->
            val docId = "w_${w.date}_${abs(w.id)}"
            batch.set(
                weightCol.document(docId),
                mapOf(
                    "date" to w.date.take(10),
                    "weightKg" to w.weightKg.coerceIn(25.0, 350.0),
                    "note" to w.note.take(200),
                    "updatedAt" to now
                )
            )
        }

        // 5. Exercise calories burned
        val exCol = userRef.collection("exerciseLogs")
        exerciseByDate.entries.take(30).forEach { (date, kcal) ->
            batch.set(
                exCol.document(date),
                mapOf(
                    "date" to date.take(10),
                    "burnedKcal" to kcal.coerceIn(0, 10000),
                    "updatedAt" to now
                )
            )
        }

        batch.commit().await()
        "Synced ${foodLogs.size} meals, ${weightLogs.size} weight entries & profile to cloud."
    }

    suspend fun pullFromCloud(): Result<CloudBackupSnapshot> = runCatching {
        val user = auth.currentUser ?: error("Please sign in first to restore.")
        val userRef = db.collection("users").document(user.uid)

        val profileSnap = userRef.get().await()
        val profile = if (profileSnap.exists()) {
            UserProfileEntity(
                id = 1,
                name = profileSnap.getString("name") ?: "Friend",
                age = (profileSnap.getLong("age") ?: 25L).toInt(),
                gender = profileSnap.getString("gender") ?: "MALE",
                heightCm = profileSnap.getDouble("heightCm") ?: 172.0,
                weightKg = profileSnap.getDouble("weightKg") ?: 70.0,
                activityLevel = profileSnap.getString("activityLevel") ?: "MODERATE",
                goalType = profileSnap.getString("goalType") ?: "MAINTAIN",
                dailyCalorieGoal = (profileSnap.getLong("dailyCalorieGoal") ?: 2200L).toInt(),
                proteinGoalG = profileSnap.getDouble("proteinGoalG") ?: 138.0,
                carbsGoalG = profileSnap.getDouble("carbsGoalG") ?: 248.0,
                fatGoalG = profileSnap.getDouble("fatGoalG") ?: 73.0,
                waterGoalMl = (profileSnap.getLong("waterGoalMl") ?: 2500L).toInt()
            )
        } else null

        val foodLogs = userRef.collection("foodLogs").get().await().documents.mapNotNull { doc ->
            val date = doc.getString("date") ?: return@mapNotNull null
            val name = doc.getString("name") ?: return@mapNotNull null
            FoodLogEntity(
                id = 0,
                date = date,
                mealType = doc.getString("mealType") ?: "LUNCH",
                name = name,
                grams = doc.getDouble("grams") ?: 100.0,
                kcalPer100g = doc.getDouble("kcalPer100g") ?: 0.0,
                proteinPer100g = doc.getDouble("proteinPer100g") ?: 0.0,
                carbsPer100g = doc.getDouble("carbsPer100g") ?: 0.0,
                fatPer100g = doc.getDouble("fatPer100g") ?: 0.0,
                fiberPer100g = doc.getDouble("fiberPer100g") ?: 0.0
            )
        }

        val weightLogs = userRef.collection("weightLogs").get().await().documents.mapNotNull { doc ->
            val date = doc.getString("date") ?: return@mapNotNull null
            WeightLogEntity(
                id = 0,
                date = date,
                weightKg = doc.getDouble("weightKg") ?: return@mapNotNull null,
                note = doc.getString("note") ?: ""
            )
        }

        val exerciseByDate = userRef.collection("exerciseLogs").get().await().documents.mapNotNull { doc ->
            val date = doc.getString("date") ?: doc.id
            val burned = doc.getLong("burnedKcal")?.toInt() ?: return@mapNotNull null
            date to burned
        }.toMap()

        val waterByDate = userRef.collection("waterLogs").get().await().documents.mapNotNull { doc ->
            val date = doc.getString("date") ?: doc.id
            val ml = doc.getLong("totalMl")?.toInt() ?: return@mapNotNull null
            date to ml
        }.toMap()

        CloudBackupSnapshot(
            profile = profile,
            foodLogs = foodLogs,
            weightLogs = weightLogs,
            exerciseByDate = exerciseByDate,
            waterByDate = waterByDate
        )
    }
}
