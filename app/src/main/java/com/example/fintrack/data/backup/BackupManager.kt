package com.example.fintrack.data.backup

import android.content.Context
import android.net.Uri
import com.example.fintrack.data.local.TransactionEntity
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject


class BackupManager(
    private val context: Context
) {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    /*
     * ============================================================
     * EXPORT
     * ============================================================
     */

    suspend fun exportBackup(
        uri: Uri,
        transactions: List<TransactionEntity>
    ): Result<Unit> {

        return runCatching {

            val backup =
                FinTrackBackup(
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


    /*
     * ============================================================
     * VALIDATE + READ BACKUP
     * ============================================================
     */

    fun readAndValidateBackup(
        uri: Uri
    ): Result<List<TransactionEntity>> {

        return runCatching {

            val jsonString =
                context.contentResolver
                    .openInputStream(uri)
                    ?.use { inputStream ->
                        inputStream
                            .readBytes()
                            .toString(
                                Charsets.UTF_8
                            )
                    }
                    ?: error(
                        "Unable to open backup file"
                    )

            if (jsonString.isBlank()) {
                error(
                    "The selected backup file is empty."
                )
            }

            /*
             * First validate that the file is valid JSON.
             */

            val root =
                json.parseToJsonElement(
                    jsonString
                )

            if (root !is JsonObject) {
                error(
                    "Invalid backup format."
                )
            }

            /*
             * The backup must contain a transactions array.
             */

            val transactionsElement =
                root["transactions"]
                    ?: error(
                        "Backup does not contain transaction data."
                    )

            if (transactionsElement !is kotlinx.serialization.json.JsonArray) {
                error(
                    "Invalid transactions data in backup."
                )
            }

            /*
             * Decode using the official backup model.
             */

            val backup =
                json.decodeFromString(
                    FinTrackBackup.serializer(),
                    jsonString
                )

            /*
             * Empty backups are valid, but inform the caller.
             */

            if (backup.transactions.isEmpty()) {
                return@runCatching emptyList()
            }

            /*
             * Validate every transaction BEFORE anything
             * is written to Room.
             */

            backup.transactions.forEachIndexed { index, transaction ->

                validateTransaction(
                    transaction = transaction,
                    index = index
                )
            }

            /*
             * Reset IDs.
             *
             * Existing Room IDs belong to the current database.
             * Reusing IDs from an external backup can cause
             * collisions or unintended updates.
             */

            backup.transactions.map { transaction ->

                transaction.copy(
                    id = 0L
                )
            }
        }
    }


    /*
     * ============================================================
     * TRANSACTION VALIDATION
     * ============================================================
     */

    private fun validateTransaction(
        transaction: TransactionEntity,
        index: Int
    ) {

        if (transaction.amount <= 0L) {

            error(
                "Invalid amount in transaction ${index + 1}."
            )
        }

        if (
            transaction.type != "INCOME" &&
            transaction.type != "EXPENSE"
        ) {

            error(
                "Invalid transaction type in transaction ${index + 1}."
            )
        }

        if (transaction.category.isBlank()) {

            error(
                "Missing category in transaction ${index + 1}."
            )
        }

        if (transaction.category.length > 200) {

            error(
                "Category is too long in transaction ${index + 1}."
            )
        }

        if (transaction.description.length > 2000) {

            error(
                "Description is too long in transaction ${index + 1}."
            )
        }

        if (transaction.date <= 0L) {

            error(
                "Invalid date in transaction ${index + 1}."
            )
        }

        if (transaction.createdAt <= 0L) {

            error(
                "Invalid creation date in transaction ${index + 1}."
            )
        }
    }
}