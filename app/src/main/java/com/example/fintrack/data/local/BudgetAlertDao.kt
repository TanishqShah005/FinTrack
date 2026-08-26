package com.example.fintrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetAlertDao {

    @Query(
        """
        SELECT * FROM budget_alerts
        WHERE year = :year AND month = :month
        LIMIT 1
        """
    )
    fun getAlertState(
        year: Int,
        month: Int
    ): Flow<BudgetAlertEntity?>

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertOrUpdate(
        alert: BudgetAlertEntity
    )

    @Query(
        """
    DELETE FROM budget_alerts
    WHERE year = :year AND month = :month
    """
    )
    suspend fun deleteAlertState(
        year: Int,
        month: Int
    )
}