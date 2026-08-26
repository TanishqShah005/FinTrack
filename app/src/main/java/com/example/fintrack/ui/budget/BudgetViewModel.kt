package com.example.fintrack.ui.budget

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fintrack.data.local.BudgetAlertEntity
import com.example.fintrack.data.local.BudgetEntity
import com.example.fintrack.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class BudgetViewModel(
    private val repository: TransactionRepository,
    private val context: Context
) : ViewModel() {

    private val calendar = Calendar.getInstance()

    private val currentYear =
        calendar.get(Calendar.YEAR)

    // Calendar.MONTH is zero-based.
    // January = 0, December = 11.
    private val currentMonth =
        calendar.get(Calendar.MONTH) + 1

    /*
     * Start of current month
     */
    private val startOfMonth: Long =
        Calendar.getInstance().apply {
            set(
                Calendar.DAY_OF_MONTH,
                1
            )
            set(
                Calendar.HOUR_OF_DAY,
                0
            )
            set(
                Calendar.MINUTE,
                0
            )
            set(
                Calendar.SECOND,
                0
            )
            set(
                Calendar.MILLISECOND,
                0
            )
        }.timeInMillis

    /*
     * Start of next month
     */
    private val startOfNextMonth: Long =
        Calendar.getInstance().apply {
            set(
                Calendar.DAY_OF_MONTH,
                1
            )
            set(
                Calendar.HOUR_OF_DAY,
                0
            )
            set(
                Calendar.MINUTE,
                0
            )
            set(
                Calendar.SECOND,
                0
            )
            set(
                Calendar.MILLISECOND,
                0
            )
            add(
                Calendar.MONTH,
                1
            )
        }.timeInMillis

    /*
     * Current month's budget
     */
    val budget: StateFlow<BudgetEntity?> =
        repository.getBudget(
            year = currentYear,
            month = currentMonth
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    /*
     * Current month's transactions
     */
    private val currentMonthTransactions =
        repository.getTransactionsForPeriod(
            startDate = startOfMonth,
            endDate = startOfNextMonth
        )

    /*
     * Current month's expenses
     *
     * Transaction amounts are stored in paise.
     */
    val currentMonthExpenses: StateFlow<Long> =
        currentMonthTransactions
            .map { transactions ->

                transactions
                    .filter {
                        it.type == "EXPENSE"
                    }
                    .sumOf {
                        it.amount
                    }

            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    /*
     * Budget amount
     */
    val budgetAmount: StateFlow<Long> =
        budget
            .map { budgetEntity ->
                budgetEntity?.amount ?: 0L
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    /*
     * Remaining budget
     *
     * Can become negative when spending exceeds
     * the monthly budget.
     */
    val remainingBudget: StateFlow<Long> =
        combine(
            budgetAmount,
            currentMonthExpenses
        ) { budget, expenses ->

            budget - expenses

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    /*
     * Spending progress
     *
     * 0.0 = no spending
     * 0.5 = 50% spent
     * 1.0 = budget fully used
     *
     * The value is capped at 1.0.
     */
    val spendingProgress: StateFlow<Float> =
        combine(
            budgetAmount,
            currentMonthExpenses
        ) { budget, expenses ->

            if (budget <= 0L) {
                0f
            } else {
                (expenses.toFloat() / budget.toFloat())
                    .coerceIn(0f, 1f)
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0f
        )

    /*
     * Budget status
     */
    val budgetStatus: StateFlow<BudgetStatus> =
        combine(
            budgetAmount,
            currentMonthExpenses
        ) { budget, expenses ->

            when {

                budget <= 0L ->
                    BudgetStatus.NO_BUDGET

                expenses > budget ->
                    BudgetStatus.EXCEEDED

                expenses >= budget * 0.90 ->
                    BudgetStatus.DANGER

                expenses >= budget * 0.75 ->
                    BudgetStatus.WARNING

                else ->
                    BudgetStatus.SAFE
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BudgetStatus.NO_BUDGET
        )

    /*
 * Persistent alert state for the current month.
 */
    private val budgetAlertState =
        repository.getBudgetAlertState(
            year = currentYear,
            month = currentMonth
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    /*
     * Observe budget spending and manage threshold alerts.
     *
     * A threshold is considered "sent" only while the current
     * spending remains at or above that threshold.
     *
     * If spending falls below a threshold, that threshold is
     * reset and can trigger again when crossed later.
     */
    private fun observeBudgetAlerts() {

        viewModelScope.launch {

            combine(
                budgetAmount,
                currentMonthExpenses
            ) { budget, expenses ->
                Pair(budget, expenses)
            }.collect { (budget, expenses) ->

                if (budget <= 0L) {
                    return@collect
                }

                val percentage =
                    (expenses.toDouble() / budget.toDouble()) * 100.0

                val existingState =
                    budgetAlertState.value
                        ?: BudgetAlertEntity(
                            year = currentYear,
                            month = currentMonth
                        )

                var updatedState = existingState

                /*
                 * -------------------------------------------------
                 * RESET THRESHOLDS WHEN SPENDING FALLS BELOW THEM
                 * -------------------------------------------------
                 */

                if (percentage < 75.0) {

                    updatedState =
                        updatedState.copy(
                            alert75Sent = false,
                            alert90Sent = false,
                            alert100Sent = false
                        )

                } else if (percentage < 90.0) {

                    updatedState =
                        updatedState.copy(
                            alert90Sent = false,
                            alert100Sent = false
                        )

                } else if (percentage < 100.0) {

                    updatedState =
                        updatedState.copy(
                            alert100Sent = false
                        )
                }

                /*
                 * Save reset state if anything changed.
                 */
                if (updatedState != existingState) {

                    repository.saveBudgetAlertState(
                        updatedState
                    )
                }

                /*
                 * -------------------------------------------------
                 * SEND ALERTS WHEN THRESHOLDS ARE CROSSED
                 * -------------------------------------------------
                 */

                when {

                    percentage >= 100.0 &&
                            !updatedState.alert100Sent -> {

                        BudgetNotificationHelper.showBudgetAlert(
                            context = context,
                            threshold = 100
                        )

                        updatedState =
                            updatedState.copy(
                                alert75Sent = true,
                                alert90Sent = true,
                                alert100Sent = true
                            )

                        repository.saveBudgetAlertState(
                            updatedState
                        )
                    }

                    percentage >= 90.0 &&
                            !updatedState.alert90Sent -> {

                        BudgetNotificationHelper.showBudgetAlert(
                            context = context,
                            threshold = 90
                        )

                        updatedState =
                            updatedState.copy(
                                alert75Sent = true,
                                alert90Sent = true
                            )

                        repository.saveBudgetAlertState(
                            updatedState
                        )
                    }

                    percentage >= 75.0 &&
                            !updatedState.alert75Sent -> {

                        BudgetNotificationHelper.showBudgetAlert(
                            context = context,
                            threshold = 75
                        )

                        updatedState =
                            updatedState.copy(
                                alert75Sent = true
                            )

                        repository.saveBudgetAlertState(
                            updatedState
                        )
                    }
                }
            }
        }
    }

    init {
        observeBudgetAlerts()
    }

    /*
     * Save or update the current month's budget.
     */
    fun saveBudget(
        amount: Long
    ) {

        if (amount <= 0L) {
            return
        }

        val existingBudget =
            budget.value

        viewModelScope.launch {

            if (existingBudget == null) {

                repository.saveBudget(
                    BudgetEntity(
                        year = currentYear,
                        month = currentMonth,
                        amount = amount
                    )
                )

            } else {

                repository.updateBudget(
                    existingBudget.copy(
                        amount = amount,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }

            repository.resetBudgetAlertState(
                year = currentYear,
                month = currentMonth
            )
        }
    }

    /*
     * Delete the current month's budget.
     */
    fun deleteBudget() {

        viewModelScope.launch {

            repository.deleteBudgetForMonth(
                year = currentYear,
                month = currentMonth
            )
        }
    }
}

enum class BudgetStatus {

    NO_BUDGET,

    SAFE,

    WARNING,

    DANGER,

    EXCEEDED
}

class BudgetViewModelFactory(
    private val repository: TransactionRepository,
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                BudgetViewModel::class.java
            )
        ) {
            return BudgetViewModel(
                repository = repository,
                context = context
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}