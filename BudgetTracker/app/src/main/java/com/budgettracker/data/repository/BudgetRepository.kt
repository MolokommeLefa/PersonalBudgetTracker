package com.budgettracker.data.repository

import androidx.lifecycle.LiveData
import com.budgettracker.data.AppDatabase
import com.budgettracker.data.dao.CategoryTotal
import com.budgettracker.data.entity.*

class BudgetRepository(private val db: AppDatabase) {
    // User
    suspend fun register(u: User): Long = db.userDao().insert(u)
    suspend fun login(username: String, password: String): User? = db.userDao().login(username, password)
    suspend fun userByName(username: String): User? = db.userDao().getUserByUsername(username)

    // Category
    suspend fun addCategory(c: Category): Long = db.categoryDao().insert(c)
    suspend fun removeCategory(c: Category) = db.categoryDao().delete(c)
    fun categoriesLive(uid: Int): LiveData<List<Category>> = db.categoryDao().getCategoriesForUser(uid)
    suspend fun categoriesSync(uid: Int): List<Category> = db.categoryDao().getCategoriesSync(uid)

    // Expense
    suspend fun addExpense(e: Expense): Long = db.expenseDao().insert(e)
    suspend fun removeExpense(e: Expense) = db.expenseDao().delete(e)
    fun expensesInPeriod(uid: Int, s: String, e: String): LiveData<List<Expense>> =
        db.expenseDao().getInPeriod(uid, s, e)
    suspend fun categoryTotals(uid: Int, s: String, e: String): List<CategoryTotal> =
        db.expenseDao().totalByCategory(uid, s, e)
    suspend fun periodTotal(uid: Int, s: String, e: String): Double? =
        db.expenseDao().totalForPeriod(uid, s, e)

    // Goals
    suspend fun saveGoal(g: MonthlyGoal) = db.monthlyGoalDao().upsert(g)
    suspend fun getGoal(uid: Int, m: Int, y: Int): MonthlyGoal? = db.monthlyGoalDao().get(uid, m, y)
}
