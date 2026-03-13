package com.inventario.religioso.data.repository;

import com.inventario.religioso.data.dao.CategoryDao;
import com.inventario.religioso.data.dao.ProductDao;
import com.inventario.religioso.data.dao.StockMovementDao;
import com.inventario.religioso.utils.AppPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class InventarioRepository_Factory implements Factory<InventarioRepository> {
  private final Provider<ProductDao> productDaoProvider;

  private final Provider<StockMovementDao> movementDaoProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<AppPreferences> prefsProvider;

  public InventarioRepository_Factory(Provider<ProductDao> productDaoProvider,
      Provider<StockMovementDao> movementDaoProvider, Provider<CategoryDao> categoryDaoProvider,
      Provider<AppPreferences> prefsProvider) {
    this.productDaoProvider = productDaoProvider;
    this.movementDaoProvider = movementDaoProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.prefsProvider = prefsProvider;
  }

  @Override
  public InventarioRepository get() {
    return newInstance(productDaoProvider.get(), movementDaoProvider.get(), categoryDaoProvider.get(), prefsProvider.get());
  }

  public static InventarioRepository_Factory create(Provider<ProductDao> productDaoProvider,
      Provider<StockMovementDao> movementDaoProvider, Provider<CategoryDao> categoryDaoProvider,
      Provider<AppPreferences> prefsProvider) {
    return new InventarioRepository_Factory(productDaoProvider, movementDaoProvider, categoryDaoProvider, prefsProvider);
  }

  public static InventarioRepository newInstance(ProductDao productDao,
      StockMovementDao movementDao, CategoryDao categoryDao, AppPreferences prefs) {
    return new InventarioRepository(productDao, movementDao, categoryDao, prefs);
  }
}
