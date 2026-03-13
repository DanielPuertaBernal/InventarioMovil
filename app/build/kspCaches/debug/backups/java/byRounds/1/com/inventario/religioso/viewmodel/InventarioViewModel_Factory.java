package com.inventario.religioso.viewmodel;

import com.inventario.religioso.data.repository.InventarioRepository;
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
public final class InventarioViewModel_Factory implements Factory<InventarioViewModel> {
  private final Provider<InventarioRepository> repositoryProvider;

  public InventarioViewModel_Factory(Provider<InventarioRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public InventarioViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static InventarioViewModel_Factory create(
      Provider<InventarioRepository> repositoryProvider) {
    return new InventarioViewModel_Factory(repositoryProvider);
  }

  public static InventarioViewModel newInstance(InventarioRepository repository) {
    return new InventarioViewModel(repository);
  }
}
