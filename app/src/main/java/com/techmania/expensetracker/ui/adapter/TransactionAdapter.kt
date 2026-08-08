package com.techmania.expensetracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.techmania.expensetracker.R
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.local.TransactionType
import com.techmania.expensetracker.databinding.ItemTransactionBinding
import com.techmania.expensetracker.ui.common.CategoryVisuals
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val onClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DIFF) {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            val context = binding.root.context

            binding.textMerchant.text = transaction.merchant?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.add_transaction_category_hint)
            binding.textCategory.text = transaction.category

            binding.imageCategoryIcon.setImageResource(CategoryVisuals.iconFor(transaction.category))

            val isDebit = transaction.type == TransactionType.DEBIT
            val sign = if (isDebit) "- " else "+ "
            binding.textAmount.text = sign + currencyFormat.format(transaction.amount)

            val colorRes = if (isDebit) R.color.expense_red else R.color.income_green
            binding.textAmount.setTextColor(ContextCompat.getColor(context, colorRes))

            binding.imageDirection.setImageResource(
                if (isDebit) R.drawable.ic_arrow_downward else R.drawable.ic_arrow_upward
            )
            binding.imageDirection.setColorFilter(ContextCompat.getColor(context, colorRes))

            binding.root.setOnClickListener { onClick(transaction) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) =
                oldItem == newItem
        }
    }
}
