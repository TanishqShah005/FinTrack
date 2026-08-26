package com.example.fintrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "transactions")
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val amount: Long,

    val type: String,

    val category: String,

    val description: String = "",

    val date: Long,

    val createdAt: Long = System.currentTimeMillis()
)