package com.budgettracker.ui.category

import android.graphics.Color
import android.view.*
import androidx.recyclerview.widget.*
import com.budgettracker.data.entity.Category
import com.budgettracker.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onDelete: (Category) -> Unit
) : ListAdapter<Category, CategoryAdapter.VH>(Diff()) {

    inner class VH(private val b: ItemCategoryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(c: Category) {
            b.tvName.text = c.name
            try { b.vColor.setBackgroundColor(Color.parseColor(c.colorHex)) }
            catch (_: Exception) { b.vColor.setBackgroundColor(Color.GREEN) }
            b.btnDelete.setOnClickListener { onDelete(c) }
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemCategoryBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    class Diff : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(o: Category, n: Category) = o.id == n.id
        override fun areContentsTheSame(o: Category, n: Category) = o == n
    }
}
