package com.example.fintrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query(
        """
        SELECT * FROM budgets
        WHERE year = :year AND month = :month
        LIMIT 1
        """
    )
    fun getBudget(
        year: Int,
        month: Int
    ): Flow<BudgetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(
        budget: BudgetEntity
    )

    @Update
    suspend fun updateBudget(
        budget: BudgetEntity
    )

    @Delete
    suspend fun deleteBudget(
        budget: BudgetEntity
    )

    @Query(
        """
        DELETE FROM budgets
        WHERE year = :year AND month = :month
        """
    )
    suspend fun deleteBudgetForMonth(
        year: Int,
        month: Int
    )
}