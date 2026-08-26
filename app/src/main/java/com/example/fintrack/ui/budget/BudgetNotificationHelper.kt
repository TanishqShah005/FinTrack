package com.example.fintrack.ui.budget

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.fintrack.R

object BudgetNotificationHelper {

    private const val CHANNEL_ID = "budget_alerts"
    private const val CHANNEL_NAME = "Budget Alerts"
    private const val CHANNEL_DESCRIPTION =
        "Notifications about monthly budget spending"

    private const val NOTIFICATION_ID_BASE = 5000

    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannel(
        context: Context
    ) {

        val notificationManager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        notificationManager.createNotificationChannel(channel)
    }

    fun showBudgetAlert(
        context: Context,
        threshold: Int
    ) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val notificationId =
            NOTIFICATION_ID_BASE + threshold

        val title: String
        val message: String

        when (threshold) {

            75 -> {
                title = "Budget Warning"
                message =
                    "You've used 75% of your monthly budget. Keep an eye on your spending."
            }

            90 -> {
                title = "Budget Alert"
                message =
                    "You've used 90% of your monthly budget. You're very close to your limit."
            }

            100 -> {
                title = "Budget Exceeded"
                message =
                    "You've reached or exceeded your monthly budget."
            }

            else -> return
        }

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )
                .setPriority(
                    NotificationCompat.PRIORITY_DEFAULT
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                notificationId,
                notification
            )
    }
}