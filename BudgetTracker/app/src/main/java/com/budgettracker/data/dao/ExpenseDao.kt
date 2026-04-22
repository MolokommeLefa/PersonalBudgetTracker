package com.budgettracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.budgettracker.data.entity.Expense

data class CategoryTotal(val categoryId: Int, val total: Double)

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense): Long

    @Delete
    suspend fun delete(expense: Expense)

    @Query("""SELECT * FROM expenses WHERE userId = :userId
               AND date BETWEEN :start AND :end
               ORDER BY date DESC, startTime DESC""")
    fun getInPeriod(userId: Int, start: String, end: String): LiveData<List<Expense>>

    @Query("""SELECT categoryId, SUM(amount) as total FROM expenses
               WHERE userId = :userId AND date BETWEEN :start AND :end
               GROUP BY categoryId""")
    suspend fun totalByCategory(userId: Int, start: String, end: String): List<CategoryTotal>

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND date BETWEEN :start AND :end")
    suspend fun totalForPeriod(userId: Int, start: String, end: String): Double?
}
