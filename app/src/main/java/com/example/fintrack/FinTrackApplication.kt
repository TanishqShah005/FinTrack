package com.example.fintrack

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.fintrack.data.local.AppDatabase
import com.example.fintrack.data.repository.TransactionRepository
import com.example.fintrack.ui.budget.BudgetNotificationHelper

class FinTrackApplication : Application() {

    val database by lazy {
        AppDatabase.getDatabase(this)
    }

    val transactionRepository by lazy {
        TransactionRepository(
            transactionDao = database.transactionDao(),
            budgetDao = database.budgetDao(),
            budgetAlertDao = database.budgetAlertDao()
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()

        BudgetNotificationHelper.createNotificationChannel(
            context = this
        )
    }
}