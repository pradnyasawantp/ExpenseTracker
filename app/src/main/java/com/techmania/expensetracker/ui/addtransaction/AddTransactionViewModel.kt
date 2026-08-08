package com.techmania.expensetracker.ui.addtransaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.local.TransactionType
import com.techmania.expensetracker.data.repository.TransactionRepository
import com.techmania.expensetracker.util.BudgetThresholdChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SaveResult {
    data object Idle : SaveResult
    data object Success : SaveResult
    data class Error(val messageRes: Int) : SaveResult
}

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val repository: TransactionRepository,
    private val budgetThresholdChecker: BudgetThresholdChecker,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // -1L (the nav_graph default) means "creating a new transaction"
    private val transactionId: Long = savedStateHandle.get<Long>("transactionId") ?: -1L
    val isEditing: Boolean get() = transactionId != -1L

    private val _existingTransaction = MutableStateFlow<Transaction?>(null)
    val existingTransaction = _existingTransaction.asStateFlow()

    private val _saveResult = MutableStateFlow<SaveResult>(SaveResult.Idle)
    val saveResult = _saveResult.asStateFlow()

    init {
        if (isEditing) {
            viewModelScope.launch {
                _existingTransaction.value = repository.getTransactionById(transactionId)
            }
        }
    }

    fun save(amount: Double?, merchant: String, category: String, type: TransactionType) {
        if (amount == null || amount <= 0) {
            _saveResult.value = SaveResult.Error(com.techmania.expensetracker.R.string.add_transaction_error_amount)
            return
        }
        if (category.isBlank()) {
            _saveResult.value = SaveResult.Error(com.techmania.expensetracker.R.string.add_transaction_error_category)
            return
        }

        viewModelScope.launch {
            if (isEditing) {
                val existing = _existingTransaction.value ?: return@launch
                repository.updateTransaction(
                    existing.copy(amount = amount, merchant = merchant, category = category, type = type)
                )
            } else {
                repository.addManualTransaction(
                    Transaction(
                        amount = amount,
                        type = type,
                        merchant = merchant.ifBlank { null },
                        category = category,
                        bankName = null,
                        rawSms = "",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }

            // Manual entries need this too - SMS-sourced transactions aren't the
            // only way a category can cross its budget threshold.
            if (type == TransactionType.DEBIT) {
                budgetThresholdChecker.checkAndNotify(category)
            }

            _saveResult.value = SaveResult.Success
        }
    }

    fun delete() {
        viewModelScope.launch {
            _existingTransaction.value?.let { repository.deleteTransaction(it) }
            _saveResult.value = SaveResult.Success
        }
    }
}
