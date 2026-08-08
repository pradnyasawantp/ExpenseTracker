package com.techmania.expensetracker.util

import android.content.Context
import com.techmania.expensetracker.data.local.BudgetDao
import com.techmania.expensetracker.data.local.TransactionDao
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shared budget-threshold check, called after inserting any DEBIT transaction -
 * whether it came from SMS parsing (SmsProcessingWorker) or manual entry
 * (AddTransactionViewModel). Keeping this in one place avoids the two paths
 * silently drifting apart, which is exactly what happened before this class
 * existed: manual entries never triggered a notification at all.
 */
@Singleton
class BudgetThresholdChecker @Inject constructor(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    @ApplicationContext private val context: Context
) {

    suspend fun checkAndNotify(category: String) {
        val budget = budgetDao.getBudgetFor(category) ?: return

        val monthStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val spentAmount = transactionDao.getCategorySpentBetween(category, monthStart, System.currentTimeMillis())
        val percent = ((spentAmount / budget.monthlyLimit) * 100).toInt()

        // >= 80 (not == 80) so a transaction that jumps straight from 60% to 95%
        // in one shot still triggers the nudge, not just the 100%+ alert.
        if (percent in 80..99 || percent >= 100) {
            BudgetNotifier.notifyBudgetThreshold(context, category, percent, budget.monthlyLimit)
        }
    }
}
