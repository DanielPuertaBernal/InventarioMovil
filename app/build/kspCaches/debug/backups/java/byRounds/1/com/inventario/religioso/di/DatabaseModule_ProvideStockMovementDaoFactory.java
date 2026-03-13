package com.inventario.religioso.di;

import com.inventario.religioso.data.dao.StockMovementDao;
import com.inventario.religioso.data.database.InventarioDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideStockMovementDaoFactory implements Factory<StockMovementDao> {
  private final Provider<InventarioDatabase> dbProvider;

  public DatabaseModule_ProvideStockMovementDaoFactory(Provider<InventarioDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public StockMovementDao get() {
    return provideStockMovementDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideStockMovementDaoFactory create(
      Provider<InventarioDatabase> dbProvider) {
    return new DatabaseModule_ProvideStockMovementDaoFactory(dbProvider);
  }

  public static StockMovementDao provideStockMovementDao(InventarioDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideStockMovementDao(db));
  }
}
