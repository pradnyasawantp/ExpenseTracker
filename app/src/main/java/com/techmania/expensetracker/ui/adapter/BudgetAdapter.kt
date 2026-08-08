package com.techmania.expensetracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.techmania.expensetracker.R
import com.techmania.expensetracker.databinding.ItemBudgetBinding
import java.text.NumberFormat
import java.util.Locale

data class BudgetRow(
    val category: String,
    val limit: Double,
    val spent: Double
)

class BudgetAdapter(
    private val onClick: (BudgetRow) -> Unit
) : ListAdapter<BudgetRow, BudgetAdapter.ViewHolder>(DIFF) {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBudgetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemBudgetBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(row: BudgetRow) {
            val context = binding.root.context
            binding.textCategory.text = row.category
            binding.textSpentOfLimit.text = context.getString(
                R.string.budget_spent_of_limit,
                currencyFormat.format(row.spent),
                currencyFormat.format(row.limit)
            )

            val percent = if (row.limit > 0) (row.spent / row.limit * 100).toInt() else 0
            binding.progressBudget.progress = percent.coerceIn(0, 100)

            // Turn the bar red once they've crossed the limit, amber past 80%
            val tintColorRes = when {
                percent >= 100 -> R.color.expense_red
                percent >= 80 -> R.color.utilities_amber
                else -> R.color.primary
            }
            binding.progressBudget.progressTintList =
                ContextCompat.getColorStateList(context, tintColorRes)

            binding.root.setOnClickListener { onClick(row) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<BudgetRow>() {
            override fun areItemsTheSame(oldItem: BudgetRow, newItem: BudgetRow) =
                oldItem.category == newItem.category

            override fun areContentsTheSame(oldItem: BudgetRow, newItem: BudgetRow) =
                oldItem == newItem
        }
    }
}
