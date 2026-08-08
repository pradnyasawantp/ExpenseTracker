package com.techmania.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.techmania.expensetracker.data.local.AppDatabase
import com.techmania.expensetracker.data.local.BudgetDao
import com.techmania.expensetracker.data.local.CategoryRuleDao
import com.techmania.expensetracker.data.local.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "expense_tracker.db")
            .fallbackToDestructiveMigration() // fine for MVP; write real migrations before v2
            .build()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideCategoryRuleDao(db: AppDatabase): CategoryRuleDao = db.categoryRuleDao()
}
