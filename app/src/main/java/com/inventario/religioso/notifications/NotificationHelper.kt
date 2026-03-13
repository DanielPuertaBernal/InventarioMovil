package com.inventario.religioso.notifications

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.inventario.religioso.InventarioApp
import com.inventario.religioso.R
import com.inventario.religioso.data.entities.Product

object NotificationHelper {

    fun showLowStockNotification(context: Context, products: List<Product>) {
        if (products.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) return
        }

        val productNames = products.take(3).joinToString(", ") { it.name }
        val more = if (products.size > 3) " y ${products.size - 3} más..." else ""

        val notification = NotificationCompat.Builder(context, InventarioApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⚠️ Productos con bajo stock (${products.size})")
            .setContentText("$productNames$more")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Los siguientes artículos tienen menos de ${InventarioApp.LOW_STOCK_THRESHOLD} unidades:\n$productNames$more")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
    }
}
