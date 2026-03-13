package com.inventario.religioso.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("inventario_prefs", Context.MODE_PRIVATE)

    var lowStockThreshold: Int
        get() = prefs.getInt("low_stock_threshold", 5)
        set(value) = prefs.edit().putInt("low_stock_threshold", value).apply()
}