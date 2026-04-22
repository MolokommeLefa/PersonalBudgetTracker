package com.budgettracker.data.dao

import androidx.room.*
import com.budgettracker.data.entity.MonthlyGoal

@Dao
interface MonthlyGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: MonthlyGoal)

    @Query("SELECT * FROM monthly_goals WHERE userId=:uid AND month=:m AND year=:y LIMIT 1")
    suspend fun get(uid: Int, m: Int, y: Int): MonthlyGoal?
}
