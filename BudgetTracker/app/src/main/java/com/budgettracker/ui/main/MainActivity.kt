package com.budgettracker.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.budgettracker.R
import com.budgettracker.databinding.ActivityMainBinding
import com.budgettracker.ui.category.CategoriesFragment
import com.budgettracker.ui.dashboard.DashboardFragment
import com.budgettracker.ui.expense.ExpenseListFragment
import com.budgettracker.ui.goals.GoalsFragment
import com.budgettracker.ui.login.LoginActivity
import com.budgettracker.util.SessionManager
import com.budgettracker.viewmodel.BudgetViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    val vm: BudgetViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        vm.initUserId(session.userId())
        supportActionBar?.title = "Budget Tracker"

        loadFragment(DashboardFragment())

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard  -> loadFragment(DashboardFragment())
                R.id.nav_expenses   -> loadFragment(ExpenseListFragment())
                R.id.nav_categories -> loadFragment(CategoriesFragment())
                R.id.nav_goals      -> loadFragment(GoalsFragment())
            }
            true
        }
    }

    fun loadFragment(f: Fragment, addToBackStack: Boolean = false) {
        val tx = supportFragmentManager.beginTransaction().replace(R.id.fragment_container, f)
        if (addToBackStack) tx.addToBackStack(null)
        tx.commit()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            session.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
