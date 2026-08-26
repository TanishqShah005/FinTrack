package com.example.fintrack.data.repository

import com.example.fintrack.data.local.BudgetDao
import com.example.fintrack.data.local.BudgetEntity
import com.example.fintrack.data.local.TransactionDao
import com.example.fintrack.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow
import com.example.fintrack.data.local.CategoryTotal
import com.example.fintrack.data.local.MonthlyTotal
import com.example.fintrack.data.local.BudgetAlertDao
import com.example.fintrack.data.local.BudgetAlertEntity

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val budgetAlertDao: BudgetAlertDao
) {

    // -----------------------------
    // Transactions
    // -----------------------------

    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactions()
    }

    fun getTransactionById(
        id: Long
    ): Flow<TransactionEntity?> {
        return transactionDao.getTransactionById(id)
    }

    fun getTransactionsByType(
        type: String
    ): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsByType(type)
    }

    fun getTransactionsByCategory(
        category: String
    ): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsByCategory(category)
    }

    fun getTransactionsForPeriod(
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsForPeriod(
            startDate,
            endDate
        )
    }

    fun getTotalIncome(): Flow<Long> {
        return transactionDao.getTotalIncome()
    }

    fun getTotalExpenses(): Flow<Long> {
        return transactionDao.getTotalExpenses()
    }

    // ---------------------------------------------------------
    // Analytics
    // ---------------------------------------------------------

    fun getExpenseByCategory(): Flow<List<CategoryTotal>> {
        return transactionDao.getExpenseByCategory()
    }

    fun getIncomeByCategory(): Flow<List<CategoryTotal>> {
        return transactionDao.getIncomeByCategory()
    }

    fun getMonthlyExpenses(): Flow<List<MonthlyTotal>> {
        return transactionDao.getMonthlyExpenses()
    }

    fun getMonthlyIncome(): Flow<List<MonthlyTotal>> {
        return transactionDao.getMonthlyIncome()
    }

    suspend fun insertTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun insertTransactions(
        transactions: List<TransactionEntity>
    ) {
        transactions.forEach { transaction ->
            transactionDao.insertTransaction(transaction)
        }
    }

    suspend fun updateTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.deleteTransaction(transaction)
    }

    // -----------------------------
    // Budgets
    // -----------------------------

    fun getBudget(
        year: Int,
        month: Int
    ): Flow<BudgetEntity?> {

        return budgetDao.getBudget(
            year = year,
            month = month
        )
    }

    suspend fun saveBudget(
        budget: BudgetEntity
    ) {

        budgetDao.insertBudget(
            budget
        )
    }

    suspend fun updateBudget(
        budget: BudgetEntity
    ) {

        budgetDao.updateBudget(
            budget
        )
    }

    suspend fun deleteBudget(
        budget: BudgetEntity
    ) {

        budgetDao.deleteBudget(
            budget
        )
    }

    suspend fun deleteBudgetForMonth(
        year: Int,
        month: Int
    ) {

        budgetDao.deleteBudgetForMonth(
            year = year,
            month = month
        )
    }

    // -----------------------------
    // Budget Alerts
    // -----------------------------

    fun getBudgetAlertState(
        year: Int,
        month: Int
    ): Flow<BudgetAlertEntity?> {

        return budgetAlertDao.getAlertState(
            year = year,
            month = month
        )
    }

    suspend fun saveBudgetAlertState(
        alert: BudgetAlertEntity
    ) {

        budgetAlertDao.insertOrUpdate(
            alert
        )
    }

    suspend fun resetBudgetAlertState(
        year: Int,
        month: Int
    ) {
        budgetAlertDao.deleteAlertState(
            year = year,
            month = month
        )
    }
}