package com.budgettracker.ui.goals

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.budgettracker.databinding.FragmentGoalsBinding
import com.budgettracker.viewmodel.BudgetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GoalsFragment : Fragment() {

    private var _b: FragmentGoalsBinding? = null
    private val b get() = _b!!
    private val vm: BudgetViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentGoalsBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        val now = LocalDate.now()
        b.tvMonthYear.text = "Goals for ${now.format(DateTimeFormatter.ofPattern("MMMM yyyy"))}"

        vm.loadDashboard()
        vm.currentGoal.observe(viewLifecycleOwner) { goal ->
            if (goal != null) {
                b.etMin.setText("%.2f".format(goal.minGoal))
                b.etMax.setText("%.2f".format(goal.maxGoal))
            }
        }
        vm.monthTotal.observe(viewLifecycleOwner) { t ->
            b.tvSpent.text = "Current month spending: R %.2f".format(t)
        }

        b.btnSave.setOnClickListener {
            val minStr = b.etMin.text.toString().trim()
            val maxStr = b.etMax.text.toString().trim()
            val min = minStr.toDoubleOrNull()
            val max = maxStr.toDoubleOrNull()
            when {
                min == null || max == null -> Toast.makeText(requireContext(), "Enter valid amounts", Toast.LENGTH_SHORT).show()
                min < 0 || max < 0        -> Toast.makeText(requireContext(), "Amounts must be positive", Toast.LENGTH_SHORT).show()
                min > max                 -> Toast.makeText(requireContext(), "Minimum cannot exceed maximum", Toast.LENGTH_SHORT).show()
                else -> {
                    vm.saveGoal(now.monthValue, now.year, min, max)
                    Toast.makeText(requireContext(), "Goals saved!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
