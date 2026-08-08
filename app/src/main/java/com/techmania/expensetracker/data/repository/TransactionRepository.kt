package com.techmania.expensetracker.data.repository

import com.techmania.expensetracker.data.local.Budget
import com.techmania.expensetracker.data.local.BudgetDao
import com.techmania.expensetracker.data.local.CategoryTotal
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.local.TransactionDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()

    fun getTransactionsBetween(start: Long, end: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsBetween(start, end)

    fun getCategoryTotalsBetween(start: Long, end: Long): Flow<List<CategoryTotal>> =
        transactionDao.getCategoryTotalsBetween(start, end)

    fun getTotalSpentBetween(start: Long, end: Long): Flow<Double> =
        transactionDao.getTotalSpentBetween(start, end)

    suspend fun addManualTransaction(transaction: Transaction) =
        transactionDao.insert(transaction.copy(isManual = true))

    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getById(id)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.delete(transaction)

    fun getAllBudgets(): Flow<List<Budget>> = budgetDao.getAllBudgets()

    suspend fun setBudget(category: String, limit: Double) =
        budgetDao.upsert(Budget(category, limit))

    suspend fun getBudgetFor(category: String): Budget? = budgetDao.getBudgetFor(category)
}
