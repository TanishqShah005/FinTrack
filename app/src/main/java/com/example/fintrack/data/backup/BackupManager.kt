package com.example.fintrack.data.backup

import android.content.Context
import android.net.Uri
import com.example.fintrack.data.local.TransactionEntity
import kotlinx.serialization.json.Json

class BackupManager(
    private val context: Context
) {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    suspend fun exportBackup(
        uri: Uri,
        transactions: List<TransactionEntity>
    ): Result<Unit> {

        return runCatching {

            val backup = FinTrackBackup(
                transactions = transactions
            )

            val jsonString =
                json.encodeToString(
                    FinTrackBackup.serializer(),
                    backup
                )

            context.contentResolver
                .openOutputStream(uri)
                ?.use { outputStream ->

                    outputStream.write(
                        jsonString.toByteArray(
                            Charsets.UTF_8
                        )
                    )
                }
                ?: error(
                    "Unable to open backup file"
                )
        }
    }
}