package com.techmania.expensetracker.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techmania.expensetracker.data.repository.TransactionRepository
import com.techmania.expensetracker.ui.adapter.BudgetRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val monthStart: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

    val budgetRows = combine(
        repository.getAllBudgets(),
        repository.getCategoryTotalsBetween(monthStart, System.currentTimeMillis())
    ) { budgets, categoryTotals ->
        val spentByCategory = categoryTotals.associate { it.category to it.total }
        budgets.map { budget ->
            BudgetRow(
                category = budget.category,
                limit = budget.monthlyLimit,
                spent = spentByCategory[budget.category] ?: 0.0
            )
        }.sortedByDescending { if (it.limit > 0) it.spent / it.limit else 0.0 }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun saveBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.setBudget(category, limit)
        }
    }
}
