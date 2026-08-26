package com.example.fintrack.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fintrack.data.local.TransactionEntity
import com.example.fintrack.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    // --------------------------------------------------
    // TRANSACTIONS
    // --------------------------------------------------

    val transactions: StateFlow<List<TransactionEntity>> =
        repository.getAllTransactions()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val totalIncome: StateFlow<Long> =
        repository.getTotalIncome()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val totalExpenses: StateFlow<Long> =
        repository.getTotalExpenses()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val balance: StateFlow<Long> =
        combine(
            totalIncome,
            totalExpenses
        ) { income, expenses ->
            income - expenses
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    // --------------------------------------------------
    // ALL-TIME ANALYTICS
    // --------------------------------------------------

    val expenseByCategory: StateFlow<Map<String, Long>> =
        transactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val incomeByCategory: StateFlow<Map<String, Long>> =
        transactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val transactionCount: StateFlow<Int> =
        transactions
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )

    val topExpenseCategory: StateFlow<String?> =
        expenseByCategory
            .map { categoryMap ->
                categoryMap
                    .maxByOrNull { it.value }
                    ?.key
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    // --------------------------------------------------
    // CURRENT MONTH ANALYTICS
    // --------------------------------------------------

    private fun isInCurrentMonth(
        timestamp: Long
    ): Boolean {

        val transactionCalendar =
            Calendar.getInstance().apply {
                timeInMillis = timestamp
            }

        val currentCalendar =
            Calendar.getInstance()

        return transactionCalendar.get(Calendar.YEAR) ==
                currentCalendar.get(Calendar.YEAR) &&
                transactionCalendar.get(Calendar.MONTH) ==
                currentCalendar.get(Calendar.MONTH)
    }

    val currentMonthTransactions: StateFlow<List<TransactionEntity>> =
        transactions
            .map { transactionList ->
                transactionList.filter {
                    isInCurrentMonth(it.date)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val currentMonthIncome: StateFlow<Long> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val currentMonthExpenses: StateFlow<Long> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val currentMonthBalance: StateFlow<Long> =
        combine(
            currentMonthIncome,
            currentMonthExpenses
        ) { income, expenses ->
            income - expenses
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val currentMonthTransactionCount: StateFlow<Int> =
        currentMonthTransactions
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )

    val currentMonthExpenseByCategory: StateFlow<Map<String, Long>> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val currentMonthIncomeByCategory: StateFlow<Map<String, Long>> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val currentMonthTopExpenseCategory: StateFlow<String?> =
        currentMonthExpenseByCategory
            .map { categoryMap ->
                categoryMap
                    .maxByOrNull { it.value }
                    ?.key
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    // --------------------------------------------------
    // TRANSACTION OPERATIONS
    // --------------------------------------------------

    fun addTransaction(
        amount: Long,
        type: String,
        category: String,
        description: String,
        date: Long
    ) {

        viewModelScope.launch {

            val transaction =
                TransactionEntity(
                    amount = amount,
                    type = type,
                    category = category,
                    description = description,
                    date = date
                )

            repository.insertTransaction(
                transaction
            )
        }
    }

    private val _transactionToEdit =
        MutableStateFlow<TransactionEntity?>(null)

    val transactionToEdit: StateFlow<TransactionEntity?> =
        _transactionToEdit

    fun loadTransactionForEdit(
        id: Long
    ) {

        viewModelScope.launch {

            repository
                .getTransactionById(id)
                .collect { transaction ->

                    _transactionToEdit.value =
                        transaction
                }
        }
    }

    fun clearTransactionForEdit() {
        _transactionToEdit.value = null
    }

    fun updateTransaction(
        transaction: TransactionEntity
    ) {

        viewModelScope.launch {
            repository.updateTransaction(
                transaction
            )
        }
    }

    fun deleteTransaction(
        transaction: TransactionEntity
    ) {

        viewModelScope.launch {
            repository.deleteTransaction(
                transaction
            )
        }
    }
}

// --------------------------------------------------
// VIEWMODEL FACTORY
// --------------------------------------------------

class TransactionViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                TransactionViewModel::class.java
            )
        ) {

            return TransactionViewModel(
                repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}