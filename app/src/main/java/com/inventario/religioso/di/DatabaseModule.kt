package com.inventario.religioso.di

import android.content.Context
import com.inventario.religioso.data.dao.CategoryDao
import com.inventario.religioso.data.dao.ProductDao
import com.inventario.religioso.data.dao.StockMovementDao
import com.inventario.religioso.data.database.InventarioDatabase
import com.inventario.religioso.utils.AppPreferences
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
    fun provideDatabase(@ApplicationContext context: Context): InventarioDatabase =
        InventarioDatabase.getDatabase(context)

    @Provides
    fun provideProductDao(db: InventarioDatabase): ProductDao = db.productDao()

    @Provides
    fun provideStockMovementDao(db: InventarioDatabase): StockMovementDao = db.stockMovementDao()

    @Provides
    fun provideCategoryDao(db: InventarioDatabase): CategoryDao = db.categoryDao()

    @Provides
    @Singleton
    fun provideAppPreferences(@ApplicationContext context: Context): AppPreferences =
        AppPreferences(context)
}