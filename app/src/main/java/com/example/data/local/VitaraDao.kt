package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VitaraDao {
    // Profiles
    @Query("SELECT * FROM profiles LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles LIMIT 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: ProfileEntity)

    @Query("DELETE FROM profiles")
    suspend fun clearProfiles()

    // Daily Plans
    @Query("SELECT * FROM daily_plans ORDER BY planDate DESC, fetchedAtMillis DESC")
    fun observeAllPlans(): Flow<List<DailyPlanEntity>>

    @Query("SELECT * FROM daily_plans WHERE planDate = :planDate ORDER BY fetchedAtMillis DESC LIMIT 1")
    fun observePlanByDate(planDate: String): Flow<DailyPlanEntity?>

    @Query("SELECT * FROM daily_plans WHERE id = :planId LIMIT 1")
    fun observePlanById(planId: String): Flow<DailyPlanEntity?>

    @Query("SELECT * FROM daily_plans WHERE planDate = :planDate ORDER BY fetchedAtMillis DESC LIMIT 1")
    suspend fun getPlanByDate(planDate: String): DailyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: DailyPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlans(plans: List<DailyPlanEntity>)

    @Query("DELETE FROM daily_plans")
    suspend fun clearPlans()

    // Read-only catalog cache
    @Query("SELECT * FROM cultural_foods WHERE id = :id LIMIT 1")
    suspend fun getFoodById(id: String): CulturalFoodEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFood(food: CulturalFoodEntity)

    @Query("DELETE FROM cultural_foods")
    suspend fun clearFoods()

    @Query("SELECT * FROM workouts WHERE id = :id LIMIT 1")
    suspend fun getWorkoutById(id: String): WorkoutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(workout: WorkoutEntity)

    @Query("DELETE FROM workouts")
    suspend fun clearWorkouts()
}
