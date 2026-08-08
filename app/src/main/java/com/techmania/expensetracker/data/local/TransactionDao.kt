package com.techmania.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("""
        SELECT * FROM transactions 
        WHERE timestamp BETWEEN :startMillis AND :endMillis 
        ORDER BY timestamp DESC
    """)
    fun getTransactionsBetween(startMillis: Long, endMillis: Long): Flow<List<Transaction>>

    @Query("""
        SELECT category, SUM(amount) as total FROM transactions 
        WHERE type = 'DEBIT' AND timestamp BETWEEN :startMillis AND :endMillis 
        GROUP BY category
    """)
    fun getCategoryTotalsBetween(startMillis: Long, endMillis: Long): Flow<List<CategoryTotal>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = 'DEBIT' AND timestamp BETWEEN :startMillis AND :endMillis
    """)
    fun getTotalSpentBetween(startMillis: Long, endMillis: Long): Flow<Double>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = 'DEBIT' AND category = :category AND timestamp BETWEEN :startMillis AND :endMillis
    """)
    suspend fun getCategorySpentBetween(category: String, startMillis: Long, endMillis: Long): Double

    // Used to avoid re-inserting the same SMS if the parser runs twice
    @Query("SELECT COUNT(*) FROM transactions WHERE rawSms = :rawSms")
    suspend fun existsByRawSms(rawSms: String): Int

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Transaction?
}

data class CategoryTotal(
    val category: String,
    val total: Double
)
