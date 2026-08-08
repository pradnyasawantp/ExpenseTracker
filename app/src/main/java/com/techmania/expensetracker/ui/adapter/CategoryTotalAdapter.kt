package com.techmania.expensetracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.techmania.expensetracker.data.local.CategoryTotal
import com.techmania.expensetracker.databinding.ItemCategoryTotalBinding
import com.techmania.expensetracker.ui.common.CategoryVisuals
import java.text.NumberFormat
import java.util.Locale

/**
 * Displays each category's spend + share of total. [grandTotal] must be updated
 * (via [submitList] overload below) whenever the underlying data changes so
 * percentages stay correct.
 */
class CategoryTotalAdapter : ListAdapter<CategoryTotal, CategoryTotalAdapter.ViewHolder>(DIFF) {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    private var grandTotal: Double = 0.0

    fun submitList(items: List<CategoryTotal>, grandTotal: Double) {
        this.grandTotal = grandTotal.coerceAtLeast(0.01)
        submitList(items.sortedByDescending { it.total })
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryTotalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), grandTotal)
    }

    inner class ViewHolder(private val binding: ItemCategoryTotalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CategoryTotal, grandTotal: Double) {
            binding.textCategory.text = item.category
            val percent = (item.total / grandTotal * 100).toInt()
            binding.textAmount.text = "${currencyFormat.format(item.total)} ($percent%)"

            // Tint the shape drawable at runtime rather than baking one drawable per color
            binding.viewColorDot.background.setTint(CategoryVisuals.colorFor(item.category))
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CategoryTotal>() {
            override fun areItemsTheSame(oldItem: CategoryTotal, newItem: CategoryTotal) =
                oldItem.category == newItem.category

            override fun areContentsTheSame(oldItem: CategoryTotal, newItem: CategoryTotal) =
                oldItem == newItem
        }
    }
}
