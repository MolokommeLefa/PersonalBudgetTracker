package com.budgettracker.data

import android.content.Context
import androidx.room.*
import com.budgettracker.data.dao.*
import com.budgettracker.data.entity.*

@Database(entities = [User::class, Category::class, Expense::class, MonthlyGoal::class],
          version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun monthlyGoalDao(): MonthlyGoalDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "budget_db")
                    .build().also { INSTANCE = it }
            }
    }
}
