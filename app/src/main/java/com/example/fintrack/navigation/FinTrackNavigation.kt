package com.example.fintrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.fintrack.data.repository.TransactionRepository
import com.example.fintrack.ui.budget.BudgetScreen
import com.example.fintrack.ui.budget.BudgetViewModel
import com.example.fintrack.ui.dashboard.DashboardScreen
import com.example.fintrack.ui.transaction.AddTransactionScreen
import com.example.fintrack.ui.transaction.TransactionHistoryScreen
import com.example.fintrack.ui.transaction.TransactionViewModel
import com.example.fintrack.ui.analytics.AnalyticsScreen
import com.example.fintrack.ui.analytics.AnalyticsViewModel
import com.example.fintrack.ui.analytics.AnalyticsViewModelFactory
import com.example.fintrack.ui.backup.DataBackupScreen


object FinTrackRoutes {

    const val DASHBOARD = "dashboard"

    const val ADD_TRANSACTION = "add_transaction"

    const val TRANSACTIONS = "transactions"

    const val BUDGET = "budget"

    const val ANALYTICS = "analytics"

    const val EDIT_TRANSACTION =
        "edit_transaction/{transactionId}"

    const val DATA_BACKUP = "data_backup"


    fun editTransaction(
        transactionId: Long
    ): String {
        return "edit_transaction/$transactionId"
    }
}


@Composable
fun FinTrackNavigation(
    navController: NavHostController,
    viewModel: TransactionViewModel,
    repository: TransactionRepository,
    budgetViewModel: BudgetViewModel
) {

    NavHost(
        navController = navController,
        startDestination = FinTrackRoutes.DASHBOARD
    ) {

        // ---------------------------------------------------------
        // DASHBOARD
        // ---------------------------------------------------------

        composable(
            FinTrackRoutes.DASHBOARD
        ) {

            DashboardScreen(
                viewModel = viewModel,

                onAddTransaction = {
                    navController.navigate(
                        FinTrackRoutes.ADD_TRANSACTION
                    )
                },

                onViewTransactions = {
                    navController.navigate(
                        FinTrackRoutes.TRANSACTIONS
                    )
                },

                onViewAnalytics = {
                    navController.navigate(
                        FinTrackRoutes.ANALYTICS
                    )
                },

                onViewBudget = {
                    navController.navigate(
                        FinTrackRoutes.BUDGET
                    )
                },

                onViewDataBackup = {
                    navController.navigate(
                        FinTrackRoutes.DATA_BACKUP
                    )
                }
            )
        }

        composable(
            FinTrackRoutes.ANALYTICS
        ) {

            val analyticsViewModel: AnalyticsViewModel = viewModel(
                factory = AnalyticsViewModelFactory(
                    repository
                )
            )

            AnalyticsScreen(
                viewModel = analyticsViewModel,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            FinTrackRoutes.DATA_BACKUP
        ) {

            val context =
                androidx.compose.ui.platform.LocalContext.current

            DataBackupScreen(
                viewModel = viewModel,
                context = context,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ---------------------------------------------------------
        // ADD TRANSACTION
        // ---------------------------------------------------------

        composable(
            FinTrackRoutes.ADD_TRANSACTION
        ) {

            AddTransactionScreen(

                onSave = {
                        amount,
                        type,
                        category,
                        description,
                        date ->

                    viewModel.addTransaction(
                        amount = amount,
                        type = type,
                        category = category,
                        description = description,
                        date = date
                    )

                    navController.popBackStack()
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ---------------------------------------------------------
        // TRANSACTION HISTORY
        // ---------------------------------------------------------

        composable(
            FinTrackRoutes.TRANSACTIONS
        ) {

            TransactionHistoryScreen(

                viewModel = viewModel,

                onBack = {
                    navController.popBackStack()
                },

                onEdit = { transaction ->

                    navController.navigate(
                        FinTrackRoutes.editTransaction(
                            transaction.id
                        )
                    )
                }
            )
        }


        // ---------------------------------------------------------
        // BUDGET
        // ---------------------------------------------------------

        composable(
            FinTrackRoutes.BUDGET
        ) {

            BudgetScreen(
                viewModel = budgetViewModel,

                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ---------------------------------------------------------
        // EDIT TRANSACTION
        // ---------------------------------------------------------

        composable(
            route = FinTrackRoutes.EDIT_TRANSACTION,

            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val transactionId =
                backStackEntry.arguments
                    ?.getLong("transactionId")


            if (transactionId != null) {

                LaunchedEffect(transactionId) {

                    viewModel.loadTransactionForEdit(
                        transactionId
                    )
                }


                val transaction by
                viewModel.transactionToEdit.collectAsState()


                if (transaction != null) {

                    AddTransactionScreen(

                        transaction = transaction,

                        onSave = {
                                _, _, _, _, _ ->
                            // Not used in edit mode.
                        },

                        onUpdate = { updatedTransaction ->

                            viewModel.updateTransaction(
                                updatedTransaction
                            )

                            viewModel.clearTransactionForEdit()

                            navController.popBackStack()
                        },

                        onBack = {

                            viewModel.clearTransactionForEdit()

                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}