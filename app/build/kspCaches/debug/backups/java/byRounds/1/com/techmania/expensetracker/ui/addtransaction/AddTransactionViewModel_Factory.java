package com.techmania.expensetracker.ui.addtransaction;

import androidx.lifecycle.SavedStateHandle;
import com.techmania.expensetracker.data.repository.TransactionRepository;
import com.techmania.expensetracker.util.BudgetThresholdChecker;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class AddTransactionViewModel_Factory implements Factory<AddTransactionViewModel> {
  private final Provider<TransactionRepository> repositoryProvider;

  private final Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public AddTransactionViewModel_Factory(Provider<TransactionRepository> repositoryProvider,
      Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.budgetThresholdCheckerProvider = budgetThresholdCheckerProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public AddTransactionViewModel get() {
    return newInstance(repositoryProvider.get(), budgetThresholdCheckerProvider.get(), savedStateHandleProvider.get());
  }

  public static AddTransactionViewModel_Factory create(
      Provider<TransactionRepository> repositoryProvider,
      Provider<BudgetThresholdChecker> budgetThresholdCheckerProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new AddTransactionViewModel_Factory(repositoryProvider, budgetThresholdCheckerProvider, savedStateHandleProvider);
  }

  public static AddTransactionViewModel newInstance(TransactionRepository repository,
      BudgetThresholdChecker budgetThresholdChecker, SavedStateHandle savedStateHandle) {
    return new AddTransactionViewModel(repository, budgetThresholdChecker, savedStateHandle);
  }
}
