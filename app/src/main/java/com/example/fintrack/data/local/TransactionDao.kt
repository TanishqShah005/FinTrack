package com.example.fintrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // ---------------------------------------------------------
    // TRANSACTIONS
    // ---------------------------------------------------------

    @Insert
    suspend fun insertTransaction(
        transaction: TransactionEntity
    )

    @Insert
    suspend fun insertTransactions(
        transactions: List<TransactionEntity>
    )

    @Update
    suspend fun updateTransaction(
        transaction: TransactionEntity
    )

    @Delete
    suspend fun deleteTransaction(
        transaction: TransactionEntity
    )

    @Query(
        """
        SELECT *
        FROM transactions
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT *
        FROM transactions
        WHERE id = :id
        LIMIT 1
        """
    )
    fun getTransactionById(
        id: Long
    ): Flow<TransactionEntity?>

    @Query(
        """
        SELECT *
        FROM transactions
        WHERE type = :type
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun getTransactionsByType(
        type: String
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT *
        FROM transactions
        WHERE category = :category
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun getTransactionsByCategory(
        category: String
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT *
        FROM transactions
        WHERE date >= :startDate
        AND date < :endDate
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun getTransactionsForPeriod(
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>>

    // ---------------------------------------------------------
    // TOTALS
    // ---------------------------------------------------------

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'INCOME'
        """
    )
    fun getTotalIncome(): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'EXPENSE'
        """
    )
    fun getTotalExpenses(): Flow<Long>

    // ---------------------------------------------------------
    // CATEGORY ANALYTICS
    // ---------------------------------------------------------

    @Query(
        """
        SELECT category, COALESCE(SUM(amount), 0) AS total
        FROM transactions
        WHERE type = 'EXPENSE'
        GROUP BY category
        ORDER BY total DESC
        """
    )
    fun getExpenseByCategory(): Flow<List<CategoryTotal>>

    @Query(
        """
        SELECT category, COALESCE(SUM(amount), 0) AS total
        FROM transactions
        WHERE type = 'INCOME'
        GROUP BY category
        ORDER BY total DESC
        """
    )
    fun getIncomeByCategory(): Flow<List<CategoryTotal>>

    // ---------------------------------------------------------
    // MONTHLY ANALYTICS
    // ---------------------------------------------------------

    @Query(
        """
        SELECT
            strftime('%Y-%m', date / 1000, 'unixepoch') AS month,
            COALESCE(SUM(amount), 0) AS total
        FROM transactions
        WHERE type = 'EXPENSE'
        GROUP BY month
        ORDER BY month ASC
        """
    )
    fun getMonthlyExpenses(): Flow<List<MonthlyTotal>>

    @Query(
        """
        SELECT
            strftime('%Y-%m', date / 1000, 'unixepoch') AS month,
            COALESCE(SUM(amount), 0) AS total
        FROM transactions
        WHERE type = 'INCOME'
        GROUP BY month
        ORDER BY month ASC
        """
    )
    fun getMonthlyIncome(): Flow<List<MonthlyTotal>>
}