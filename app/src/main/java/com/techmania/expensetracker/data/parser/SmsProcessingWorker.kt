package com.techmania.expensetracker.data.parser

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.techmania.expensetracker.data.local.CategoryRuleDao
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.local.TransactionDao
import com.techmania.expensetracker.data.local.TransactionType
import com.techmania.expensetracker.util.BudgetThresholdChecker
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SmsProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val transactionDao: TransactionDao,
    private val categoryRuleDao: CategoryRuleDao,
    private val budgetThresholdChecker: BudgetThresholdChecker
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sender = inputData.getString("sender") ?: return Result.failure()
        val body = inputData.getString("body") ?: return Result.failure()
        val timestamp = inputData.getLong("timestamp", System.currentTimeMillis())

        // Avoid duplicate entries if this SMS was already processed
        if (transactionDao.existsByRawSms(body) > 0) return Result.success()

        val parsed = SmsParser.parse(sender, body) ?: return Result.success() // not a txn SMS, ignore

        val userRules = categoryRuleDao.getAllRules()
        val category = Categorizer.categorize(parsed.merchant, userRules)

        transactionDao.insert(
            Transaction(
                amount = parsed.amount,
                type = parsed.type,
                merchant = parsed.merchant,
                category = category,
                bankName = parsed.bankName,
                rawSms = body,
                timestamp = timestamp,
                isManual = false
            )
        )

        if (parsed.type == TransactionType.DEBIT) {
            budgetThresholdChecker.checkAndNotify(category)
        }

        return Result.success()
    }
}
