package com.example.fintrack.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fintrack.data.local.CategoryTotal
import com.example.fintrack.data.local.MonthlyTotal
import com.example.fintrack.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AnalyticsViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    // ---------------------------------------------------------
    // EXPENSE BY CATEGORY
    // ---------------------------------------------------------

    val expenseByCategory: StateFlow<List<CategoryTotal>> =
        repository.getExpenseByCategory()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ---------------------------------------------------------
    // INCOME BY CATEGORY
    // ---------------------------------------------------------

    val incomeByCategory: StateFlow<List<CategoryTotal>> =
        repository.getIncomeByCategory()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ---------------------------------------------------------
    // MONTHLY EXPENSES
    // ---------------------------------------------------------

    val monthlyExpenses: StateFlow<List<MonthlyTotal>> =
        repository.getMonthlyExpenses()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ---------------------------------------------------------
    // MONTHLY INCOME
    // ---------------------------------------------------------

    val monthlyIncome: StateFlow<List<MonthlyTotal>> =
        repository.getMonthlyIncome()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
}

// ---------------------------------------------------------
// VIEWMODEL FACTORY
// ---------------------------------------------------------

class AnalyticsViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                AnalyticsViewModel::class.java
            )
        ) {
            return AnalyticsViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}