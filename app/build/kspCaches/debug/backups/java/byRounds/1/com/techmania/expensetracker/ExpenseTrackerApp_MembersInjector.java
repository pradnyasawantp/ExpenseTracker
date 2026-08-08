package com.techmania.expensetracker;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ExpenseTrackerApp_MembersInjector implements MembersInjector<ExpenseTrackerApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public ExpenseTrackerApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<ExpenseTrackerApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new ExpenseTrackerApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(ExpenseTrackerApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.techmania.expensetracker.ExpenseTrackerApp.workerFactory")
  public static void injectWorkerFactory(ExpenseTrackerApp instance,
      HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
