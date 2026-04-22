package com.budgettracker.ui.expense

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.budgettracker.databinding.FragmentExpenseListBinding
import com.budgettracker.ui.main.MainActivity
import com.budgettracker.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class ExpenseListFragment : Fragment() {

    private var _b: FragmentExpenseListBinding? = null
    private val b get() = _b!!
    private val vm: BudgetViewModel by activityViewModels()
    private lateinit var adapter: ExpenseAdapter

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private var startDate = LocalDate.now().withDayOfMonth(1).format(fmt)
    private var endDate = LocalDate.now().format(fmt)

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentExpenseListBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)

        adapter = ExpenseAdapter { vm.deleteExpense(it) }
        b.rvExpenses.layoutManager = LinearLayoutManager(requireContext())
        b.rvExpenses.adapter = adapter

        updateDateLabels()
        vm.setPeriod(startDate, endDate)

        vm.expenses.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            b.tvCount.text = "${list.size} expense(s) — Total: R %.2f".format(list.sumOf { it.amount })
        }

        b.btnStartDate.setOnClickListener { pickDate(true) }
        b.btnEndDate.setOnClickListener { pickDate(false) }
        b.btnFilter.setOnClickListener { vm.setPeriod(startDate, endDate) }
        b.fabAdd.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(AddExpenseFragment(), addToBackStack = true)
        }
    }

    private fun pickDate(isStart: Boolean) {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            val date = "%04d-%02d-%02d".format(y, m + 1, d)
            if (isStart) startDate = date else endDate = date
            updateDateLabels()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun updateDateLabels() {
        b.tvStartDate.text = "From: $startDate"
        b.tvEndDate.text = "To:   $endDate"
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
