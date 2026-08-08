package com.techmania.expensetracker.data.parser;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.techmania.expensetracker.data.local.CategoryRuleDao;
import com.techmania.expensetracker.data.local.TransactionDao;
import com.techmania.expensetracker.util.BudgetThresholdChecker;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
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
public final class SmsProcessingWorker_Factory {
  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<CategoryRuleDao> categoryRuleDaoProvider;

  private final Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider;

  public SmsProcessingWorker_Factory(Provider<TransactionDao> transactionDaoProvider,
      Provider<CategoryRuleDao> categoryRuleDaoProvider,
      Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
    this.categoryRuleDaoProvider = categoryRuleDaoProvider;
    this.budgetThresholdCheckerProvider = budgetThresholdCheckerProvider;
  }

  public SmsProcessingWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, transactionDaoProvider.get(), categoryRuleDaoProvider.get(), budgetThresholdCheckerProvider.get());
  }

  public static SmsProcessingWorker_Factory create(Provider<TransactionDao> transactionDaoProvider,
      Provider<CategoryRuleDao> categoryRuleDaoProvider,
      Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider) {
    return new SmsProcessingWorker_Factory(transactionDaoProvider, categoryRuleDaoProvider, budgetThresholdCheckerProvider);
  }

  public static SmsProcessingWorker newInstance(Context context, WorkerParameters params,
      TransactionDao transactionDao, CategoryRuleDao categoryRuleDao,
      BudgetThresholdChecker budgetThresholdChecker) {
    return new SmsProcessingWorker(context, params, transactionDao, categoryRuleDao, budgetThresholdChecker);
  }
}
