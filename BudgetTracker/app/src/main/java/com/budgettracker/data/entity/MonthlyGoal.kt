package com.budgettracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_goals", indices = [androidx.room.Index(value = ["userId","month","year"], unique = true)])
data class MonthlyGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val month: Int,
    val year: Int,
    val minGoal: Double,
    val maxGoal: Double
)
