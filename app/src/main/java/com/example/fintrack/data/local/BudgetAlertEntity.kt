package com.example.fintrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budget_alerts",
    indices = [
        Index(
            value = ["year", "month"],
            unique = true
        )
    ]
)
data class BudgetAlertEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val year: Int,

    val month: Int,

    val alert75Sent: Boolean = false,

    val alert90Sent: Boolean = false,

    val alert100Sent: Boolean = false
)