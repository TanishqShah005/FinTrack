package com.example.fintrack.data.backup

import com.example.fintrack.data.local.TransactionEntity
import kotlinx.serialization.Serializable

@Serializable
data class FinTrackBackup(
    val version: Int = 1,
    val app: String = "FinTrack",
    val createdAt: Long = System.currentTimeMillis(),
    val transactions: List<TransactionEntity>
)