package com.techmania.expensetracker.ui.budget;

import com.techmania.expensetracker.data.repository.TransactionRepository;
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
public final class BudgetViewModel_Factory implements Factory<BudgetViewModel> {
  private final Provider<TransactionRepository> repositoryProvider;

  public BudgetViewModel_Factory(Provider<TransactionRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public BudgetViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static BudgetViewModel_Factory create(Provider<TransactionRepository> repositoryProvider) {
    return new BudgetViewModel_Factory(repositoryProvider);
  }

  public static BudgetViewModel newInstance(TransactionRepository repository) {
    return new BudgetViewModel(repository);
  }
}
