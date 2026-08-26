package com.example.fintrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.fintrack.navigation.FinTrackNavigation
import com.example.fintrack.ui.theme.FinTrackTheme
import com.example.fintrack.ui.transaction.TransactionViewModel
import com.example.fintrack.ui.transaction.TransactionViewModelFactory
import android.Manifest
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fintrack.ui.budget.BudgetViewModel
import com.example.fintrack.ui.budget.BudgetViewModelFactory

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // Permission result is handled automatically.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        enableEdgeToEdge()

        setContent {
            FinTrackTheme {

                val application =
                    application as FinTrackApplication

                val transactionViewModel: TransactionViewModel =
                    viewModel(
                        factory = TransactionViewModelFactory(
                            application.transactionRepository
                        )
                    )

                val budgetViewModel: BudgetViewModel = viewModel(
                    factory = BudgetViewModelFactory(
                        repository = application.transactionRepository,
                        context = application.applicationContext
                    )
                )

                val navController =
                    rememberNavController()

                FinTrackNavigation(
                    navController = navController,
                    viewModel = transactionViewModel,
                    budgetViewModel = budgetViewModel,
                    repository = application.transactionRepository
                )
            }
        }
    }
}