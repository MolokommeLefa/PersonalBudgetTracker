package com.budgettracker.ui.dashboard

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.budgettracker.databinding.FragmentDashboardBinding
import com.budgettracker.ui.expense.AddExpenseFragment
import com.budgettracker.ui.main.MainActivity
import com.budgettracker.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DashboardFragment : Fragment() {

    private var _b: FragmentDashboardBinding? = null
    private val b get() = _b!!
    private val vm: BudgetViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentDashboardBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        val now = LocalDate.now()
        b.tvMonth.text = now.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        vm.loadDashboard()

        vm.monthTotal.observe(viewLifecycleOwner) { total ->
            b.tvTotalSpent.text = "R %.2f".format(total)
            val goal = vm.currentGoal.value
            if (goal != null && goal.maxGoal > 0) {
                val pct = (total / goal.maxGoal * 100).toInt().coerceIn(0, 100)
                b.progressBudget.progress = pct
                b.tvProgressLabel.text = "$pct% of budget used"
            }
        }

        vm.currentGoal.observe(viewLifecycleOwner) { goal ->
            if (goal != null) {
                b.tvGoalMin.text = "Min: R %.2f".format(goal.minGoal)
                b.tvGoalMax.text = "Max: R %.2f".format(goal.maxGoal)
                b.progressBudget.max = 100
            } else {
                b.tvGoalMin.text = "Min: Not set"
                b.tvGoalMax.text = "Max: Not set"
            }
        }

        vm.categoryTotals.observe(viewLifecycleOwner) { totals ->
            b.tvCategoryBreakdown.text = if (totals.isEmpty()) "No expenses this month"
            else totals.joinToString("\n") { "Category #${it.categoryId}: R %.2f".format(it.total) }
        }

        b.fabAdd.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(AddExpenseFragment(), addToBackStack = true)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
