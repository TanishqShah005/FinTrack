package com.example.fintrack

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.fintrack.navigation.FinTrackNavigation
import com.example.fintrack.ui.budget.BudgetViewModel
import com.example.fintrack.ui.budget.BudgetViewModelFactory
import com.example.fintrack.ui.security.AppLockManager
import com.example.fintrack.ui.security.AppLockScreen
import com.example.fintrack.ui.security.BiometricAuthenticator
import com.example.fintrack.ui.theme.FinTrackTheme
import com.example.fintrack.ui.transaction.TransactionViewModel
import com.example.fintrack.ui.transaction.TransactionViewModelFactory
import android.view.WindowManager


class MainActivity : FragmentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // Permission result is handled automatically.
        }

    private lateinit var appLockManager: AppLockManager

    /*
     * Compose-observable state.
     *
     * true  = show AppLockScreen
     * false = show normal FinTrack application
     */
    private var isAppLocked by mutableStateOf(false)

    /*
     * Records the time FinTrack was sent to the background.
     */
    private var lastBackgroundTime = 0L

    private fun updateSecureWindow() {

        if (appLockManager.isAppLockEnabled()) {

            window.addFlags(
                WindowManager.LayoutParams.FLAG_SECURE
            )

        } else {

            window.clearFlags(
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        /*
         * Initialize AppLockManager before Compose starts.
         */
        appLockManager =
            AppLockManager(applicationContext)

        updateSecureWindow()

        /*
         * Read the user's in-app App Lock preference.
         *
         * App Lock is OFF by default.
         */
        isAppLocked =
            appLockManager.isAppLockEnabled()


        /*
         * Notification permission.
         */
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

                if (isAppLocked) {

                    /*
                     * ==================================================
                     * FINTRACK APP LOCK
                     * ==================================================
                     */

                    AppLockScreen(

                        onUnlock = {

                            val authenticator =
                                BiometricAuthenticator(
                                    this@MainActivity
                                )

                            /*
                             * No supported authentication method.
                             *
                             * We do not modify the user's App Lock
                             * preference here.
                             */
                            if (
                                !authenticator.canAuthenticate()
                            ) {

                                /*
                                 * Prevent permanent lockout.
                                 *
                                 * The setting remains enabled, but the
                                 * current session is allowed through.
                                 */
                                isAppLocked = false

                            } else {

                                authenticator.authenticate(

                                    onSuccess = {

                                        /*
                                         * Authentication succeeded.
                                         *
                                         * Only unlock this session.
                                         *
                                         * Do NOT disable App Lock.
                                         */
                                        isAppLocked = false
                                    },

                                    onError = {

                                        /*
                                         * Keep the lock screen visible.
                                         *
                                         * User can retry.
                                         */
                                    }
                                )
                            }
                        }
                    )

                } else {

                    /*
                     * ==================================================
                     * MAIN FINTRACK APPLICATION
                     * ==================================================
                     */

                    val application =
                        application as FinTrackApplication


                    val transactionViewModel:
                            TransactionViewModel =
                        viewModel(
                            factory =
                                TransactionViewModelFactory(
                                    application.transactionRepository
                                )
                        )


                    val budgetViewModel:
                            BudgetViewModel =
                        viewModel(
                            factory =
                                BudgetViewModelFactory(
                                    repository =
                                        application.transactionRepository,

                                    context =
                                        application.applicationContext
                                )
                        )


                    val navController =
                        rememberNavController()


                    FinTrackNavigation(

                        navController =
                            navController,

                        viewModel =
                            transactionViewModel,

                        budgetViewModel =
                            budgetViewModel,

                        repository =
                            application.transactionRepository
                    )
                }
            }
        }
    }


    override fun onStop() {

        super.onStop()

        /*
         * Record the time FinTrack entered the background.
         */
        lastBackgroundTime =
            SystemClock.elapsedRealtime()

        /*
         * Lock ONLY when the user has enabled App Lock
         * from inside FinTrack.
         */
        if (
            appLockManager.isAppLockEnabled()
        ) {

            isAppLocked = true
        }
    }

    override fun onResume() {

        super.onResume()

        if (::appLockManager.isInitialized) {
            updateSecureWindow()
        }
    }
}