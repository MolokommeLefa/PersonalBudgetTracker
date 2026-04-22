package com.budgettracker.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.budgettracker.data.AppDatabase
import com.budgettracker.data.dao.CategoryTotal
import com.budgettracker.data.entity.*
import com.budgettracker.data.repository.BudgetRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BudgetViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = BudgetRepository(AppDatabase.get(app))
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Auth
    private val _authResult = MutableLiveData<Pair<Boolean, String?>>()
    val authResult: LiveData<Pair<Boolean, String?>> = _authResult
    private val _loggedUser = MutableLiveData<User?>()
    val loggedUser: LiveData<User?> = _loggedUser

    private var uid: Int = -1

    fun initUserId(id: Int) { uid = id }

    fun login(username: String, password: String) = viewModelScope.launch {
        val u = repo.login(username, password)
        if (u != null) { uid = u.id; _loggedUser.postValue(u); _authResult.postValue(Pair(true, null)) }
        else _authResult.postValue(Pair(false, "Invalid username or password"))
    }

    fun register(username: String, password: String) = viewModelScope.launch {
        if (repo.userByName(username) != null) {
            _authResult.postValue(Pair(false, "Username already taken")); return@launch
        }
        val id = repo.register(User(username = username, password = password))
        uid = id.toInt()
        _loggedUser.postValue(User(id = uid, username = username, password = password))
        _authResult.postValue(Pair(true, null))
    }

    fun getUserId() = uid

    // Categories
    fun categoriesLive(): LiveData<List<Category>> = repo.categoriesLive(uid)

    fun addCategory(name: String, color: String = "#4CAF50") = viewModelScope.launch {
        repo.addCategory(Category(userId = uid, name = name, colorHex = color))
    }
    fun deleteCategory(c: Category) = viewModelScope.launch { repo.removeCategory(c) }
    suspend fun categoriesSync(): List<Category> = repo.categoriesSync(uid)

    // Expenses — switchMap keeps only one active observer
    private val _period = MutableLiveData<Pair<String, String>>()
    val expenses: LiveData<List<Expense>> = _period.switchMap { (s, e) ->
        repo.expensesInPeriod(uid, s, e)
    }

    fun setPeriod(start: String, end: String) { _period.value = Pair(start, end) }

    fun defaultPeriod() {
        val now = LocalDate.now()
        setPeriod(now.withDayOfMonth(1).format(fmt), now.format(fmt))
    }

    fun addExpense(e: Expense) = viewModelScope.launch { repo.addExpense(e) }
    fun deleteExpense(e: Expense) = viewModelScope.launch { repo.removeExpense(e) }

    // Dashboard
    private val _monthTotal = MutableLiveData<Double>()
    val monthTotal: LiveData<Double> = _monthTotal

    private val _goal = MutableLiveData<MonthlyGoal?>()
    val currentGoal: LiveData<MonthlyGoal?> = _goal

    private val _categoryTotals = MutableLiveData<List<CategoryTotal>>()
    val categoryTotals: LiveData<List<CategoryTotal>> = _categoryTotals

    fun loadDashboard() = viewModelScope.launch {
        val now = LocalDate.now()
        val s = now.withDayOfMonth(1).format(fmt)
        val e = now.withDayOfMonth(now.lengthOfMonth()).format(fmt)
        _monthTotal.postValue(repo.periodTotal(uid, s, e) ?: 0.0)
        _goal.postValue(repo.getGoal(uid, now.monthValue, now.year))
        _categoryTotals.postValue(repo.categoryTotals(uid, s, e))
    }

    fun loadCategoryTotals(start: String, end: String) = viewModelScope.launch {
        _categoryTotals.postValue(repo.categoryTotals(uid, start, end))
    }

    fun saveGoal(month: Int, year: Int, min: Double, max: Double) = viewModelScope.launch {
        repo.saveGoal(MonthlyGoal(userId = uid, month = month, year = year, minGoal = min, maxGoal = max))
        loadDashboard()
    }
}
