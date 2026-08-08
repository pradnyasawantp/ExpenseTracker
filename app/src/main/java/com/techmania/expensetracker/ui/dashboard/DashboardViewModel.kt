package com.techmania.expensetracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techmania.expensetracker.data.local.CategoryTotal
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class DashboardUiState(
    val totalSpentThisMonth: Double = 0.0,
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val monthStart: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

    private val monthEnd: Long
        get() = System.currentTimeMillis()

    val uiState = combine(
        repository.getTotalSpentBetween(monthStart, monthEnd),
        repository.getCategoryTotalsBetween(monthStart, monthEnd),
        repository.getAllTransactions()
    ) { total, categories, allTransactions ->
        DashboardUiState(
            totalSpentThisMonth = total,
            categoryTotals = categories,
            recentTransactions = allTransactions.take(10)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}
