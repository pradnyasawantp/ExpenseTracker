package com.techmania.expensetracker.data.parser;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class SmsProcessingWorker_AssistedFactory_Impl implements SmsProcessingWorker_AssistedFactory {
  private final SmsProcessingWorker_Factory delegateFactory;

  SmsProcessingWorker_AssistedFactory_Impl(SmsProcessingWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public SmsProcessingWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<SmsProcessingWorker_AssistedFactory> create(
      SmsProcessingWorker_Factory delegateFactory) {
    return InstanceFactory.create(new SmsProcessingWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<SmsProcessingWorker_AssistedFactory> createFactoryProvider(
      SmsProcessingWorker_Factory delegateFactory) {
    return InstanceFactory.create(new SmsProcessingWorker_AssistedFactory_Impl(delegateFactory));
  }
}
