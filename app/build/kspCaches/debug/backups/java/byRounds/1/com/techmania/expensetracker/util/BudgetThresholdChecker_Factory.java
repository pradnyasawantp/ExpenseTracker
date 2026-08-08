package com.techmania.expensetracker.util;

import android.content.Context;
import com.techmania.expensetracker.data.local.BudgetDao;
import com.techmania.expensetracker.data.local.TransactionDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class BudgetThresholdChecker_Factory implements Factory<BudgetThresholdChecker> {
  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<BudgetDao> budgetDaoProvider;

  private final Provider<Context> contextProvider;

  public BudgetThresholdChecker_Factory(Provider<TransactionDao> transactionDaoProvider,
      Provider<BudgetDao> budgetDaoProvider, Provider<Context> contextProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
    this.budgetDaoProvider = budgetDaoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public BudgetThresholdChecker get() {
    return newInstance(transactionDaoProvider.get(), budgetDaoProvider.get(), contextProvider.get());
  }

  public static BudgetThresholdChecker_Factory create(
      Provider<TransactionDao> transactionDaoProvider, Provider<BudgetDao> budgetDaoProvider,
      Provider<Context> contextProvider) {
    return new BudgetThresholdChecker_Factory(transactionDaoProvider, budgetDaoProvider, contextProvider);
  }

  public static BudgetThresholdChecker newInstance(TransactionDao transactionDao,
      BudgetDao budgetDao, Context context) {
    return new BudgetThresholdChecker(transactionDao, budgetDao, context);
  }
}
