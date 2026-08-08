package com.techmania.expensetracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { DEBIT, CREDIT }

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val merchant: String?,
    val category: String,
    val bankName: String?,
    val rawSms: String,
    val timestamp: Long,
    val isManual: Boolean = false
)
