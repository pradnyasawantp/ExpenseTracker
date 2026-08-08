package com.techmania.expensetracker.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class TransactionsFilter(
    val query: String = "",
    val category: String? = null // null = "All"
)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val filter = MutableStateFlow(TransactionsFilter())

    fun setQuery(query: String) {
        filter.value = filter.value.copy(query = query)
    }

    fun setCategory(category: String?) {
        filter.value = filter.value.copy(category = category)
    }

    val transactions = combine(
        repository.getAllTransactions(),
        filter
    ) { all, currentFilter ->
        all.filter { txn ->
            val matchesCategory = currentFilter.category == null || txn.category == currentFilter.category
            val matchesQuery = currentFilter.query.isBlank() ||
                (txn.merchant?.contains(currentFilter.query, ignoreCase = true) == true) ||
                txn.category.contains(currentFilter.query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList<Transaction>()
    )
}
