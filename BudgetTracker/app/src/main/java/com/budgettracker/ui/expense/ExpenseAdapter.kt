package com.budgettracker.ui.expense

import android.net.Uri
import android.view.*
import androidx.recyclerview.widget.*
import com.budgettracker.data.entity.Expense
import com.budgettracker.databinding.ItemExpenseBinding
import java.io.File

class ExpenseAdapter(
    private val onDelete: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.VH>(Diff()) {

    inner class VH(private val b: ItemExpenseBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(e: Expense) {
            b.tvDesc.text = e.description
            b.tvAmount.text = "R %.2f".format(e.amount)
            b.tvDate.text = e.date
            b.tvTime.text = "${e.startTime} – ${e.endTime}"
            b.btnDelete.setOnClickListener { onDelete(e) }

            if (e.photoPath != null) {
                try {
                    val uri = if (e.photoPath.startsWith("content://")) Uri.parse(e.photoPath)
                              else Uri.fromFile(File(e.photoPath))
                    b.ivPhoto.setImageURI(uri)
                    b.ivPhoto.visibility = View.VISIBLE
                } catch (_: Exception) { b.ivPhoto.visibility = View.GONE }
            } else b.ivPhoto.visibility = View.GONE
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemExpenseBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    class Diff : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(o: Expense, n: Expense) = o.id == n.id
        override fun areContentsTheSame(o: Expense, n: Expense) = o == n
    }
}
