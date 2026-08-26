package com.example.fintrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budgets",
    indices = [
        Index(
            value = ["year", "month"],
            unique = true
        )
    ]
)
data class BudgetEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val year: Int,

    val month: Int,

    val amount: Long,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
)