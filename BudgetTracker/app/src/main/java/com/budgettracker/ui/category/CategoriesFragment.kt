package com.budgettracker.ui.category

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.budgettracker.databinding.FragmentCategoriesBinding
import com.budgettracker.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class CategoriesFragment : Fragment() {

    private var _b: FragmentCategoriesBinding? = null
    private val b get() = _b!!
    private val vm: BudgetViewModel by activityViewModels()
    private lateinit var adapter: CategoryAdapter

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private var startDate = LocalDate.now().withDayOfMonth(1).format(fmt)
    private var endDate = LocalDate.now().format(fmt)

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentCategoriesBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)

        adapter = CategoryAdapter { cat ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete '${cat.name}'?")
                .setMessage("This will not delete associated expenses.")
                .setPositiveButton("Delete") { _, _ -> vm.deleteCategory(cat) }
                .setNegativeButton("Cancel", null).show()
        }
        b.rvCategories.layoutManager = LinearLayoutManager(requireContext())
        b.rvCategories.adapter = adapter

        vm.categoriesLive().observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        // Category totals section
        updateDateLabels()
        vm.loadCategoryTotals(startDate, endDate)

        vm.categoryTotals.observe(viewLifecycleOwner) { totals ->
            b.tvTotals.text = if (totals.isEmpty()) "No data for this period"
            else totals.joinToString("\n") { "Category #${it.categoryId}: R %.2f".format(it.total) }
        }

        b.btnTotalsStart.setOnClickListener { pickDate(true) }
        b.btnTotalsEnd.setOnClickListener { pickDate(false) }
        b.btnApplyTotals.setOnClickListener { vm.loadCategoryTotals(startDate, endDate) }
        b.fabAdd.setOnClickListener { showAddDialog() }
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
        b.tvTotalsStart.text = "From: $startDate"
        b.tvTotalsEnd.text = "To:   $endDate"
    }

    private fun showAddDialog() {
        val et = EditText(requireContext()).apply { hint = "Category name" }
        AlertDialog.Builder(requireContext())
            .setTitle("New Category")
            .setView(et)
            .setPositiveButton("Add") { _, _ ->
                val name = et.text.toString().trim()
                if (name.isNotEmpty()) vm.addCategory(name)
                else Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
