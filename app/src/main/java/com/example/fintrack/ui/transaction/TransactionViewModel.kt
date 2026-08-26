package com.example.fintrack.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fintrack.data.local.TransactionEntity
import com.example.fintrack.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import android.net.Uri
import com.example.fintrack.data.backup.BackupManager
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    // --------------------------------------------------
    // TRANSACTIONS
    // --------------------------------------------------

    val transactions: StateFlow<List<TransactionEntity>> =
        repository.getAllTransactions()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val totalIncome: StateFlow<Long> =
        repository.getTotalIncome()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val totalExpenses: StateFlow<Long> =
        repository.getTotalExpenses()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val balance: StateFlow<Long> =
        combine(
            totalIncome,
            totalExpenses
        ) { income, expenses ->
            income - expenses
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    // --------------------------------------------------
    // ALL-TIME ANALYTICS
    // --------------------------------------------------

    val expenseByCategory: StateFlow<Map<String, Long>> =
        transactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val incomeByCategory: StateFlow<Map<String, Long>> =
        transactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val transactionCount: StateFlow<Int> =
        transactions
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )

    val topExpenseCategory: StateFlow<String?> =
        expenseByCategory
            .map { categoryMap ->
                categoryMap
                    .maxByOrNull { it.value }
                    ?.key
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    // --------------------------------------------------
    // CURRENT MONTH ANALYTICS
    // --------------------------------------------------

    private fun isInCurrentMonth(
        timestamp: Long
    ): Boolean {

        val transactionCalendar =
            Calendar.getInstance().apply {
                timeInMillis = timestamp
            }

        val currentCalendar =
            Calendar.getInstance()

        return transactionCalendar.get(Calendar.YEAR) ==
                currentCalendar.get(Calendar.YEAR) &&
                transactionCalendar.get(Calendar.MONTH) ==
                currentCalendar.get(Calendar.MONTH)
    }

    val currentMonthTransactions: StateFlow<List<TransactionEntity>> =
        transactions
            .map { transactionList ->
                transactionList.filter {
                    isInCurrentMonth(it.date)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val currentMonthIncome: StateFlow<Long> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val currentMonthExpenses: StateFlow<Long> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0L
            )

    val currentMonthBalance: StateFlow<Long> =
        combine(
            currentMonthIncome,
            currentMonthExpenses
        ) { income, expenses ->
            income - expenses
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val currentMonthTransactionCount: StateFlow<Int> =
        currentMonthTransactions
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )

    val currentMonthExpenseByCategory: StateFlow<Map<String, Long>> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val currentMonthIncomeByCategory: StateFlow<Map<String, Long>> =
        currentMonthTransactions
            .map { transactionList ->
                transactionList
                    .filter { it.type == "INCOME" }
                    .groupBy { it.category }
                    .mapValues { (_, categoryTransactions) ->
                        categoryTransactions.sumOf { it.amount }
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )

    val currentMonthTopExpenseCategory: StateFlow<String?> =
        currentMonthExpenseByCategory
            .map { categoryMap ->
                categoryMap
                    .maxByOrNull { it.value }
                    ?.key
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    // --------------------------------------------------
    // TRANSACTION OPERATIONS
    // --------------------------------------------------

    fun addTransaction(
        amount: Long,
        type: String,
        category: String,
        description: String,
        date: Long
    ) {

        viewModelScope.launch {

            val transaction =
                TransactionEntity(
                    amount = amount,
                    type = type,
                    category = category,
                    description = description,
                    date = date
                )

            repository.insertTransaction(
                transaction
            )
        }
    }

    private val _transactionToEdit =
        MutableStateFlow<TransactionEntity?>(null)

    val transactionToEdit: StateFlow<TransactionEntity?> =
        _transactionToEdit

    fun loadTransactionForEdit(
        id: Long
    ) {

        viewModelScope.launch {

            repository
                .getTransactionById(id)
                .collect { transaction ->

                    _transactionToEdit.value =
                        transaction
                }
        }
    }

    fun clearTransactionForEdit() {
        _transactionToEdit.value = null
    }

    fun updateTransaction(
        transaction: TransactionEntity
    ) {

        viewModelScope.launch {
            repository.updateTransaction(
                transaction
            )
        }
    }

    fun deleteTransaction(
        transaction: TransactionEntity
    ) {

        viewModelScope.launch {
            repository.deleteTransaction(
                transaction
            )
        }
    }

// --------------------------------------------------
// DATA BACKUP / RESTORE / CSV EXPORT
// --------------------------------------------------

    fun exportBackup(
        context: Context,
        uri: Uri,
        onResult: (Result<Unit>) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val transactionList =
                    transactions.value

                val root =
                    JSONObject()

                root.put(
                    "format",
                    "FinTrack Backup"
                )

                root.put(
                    "version",
                    1
                )

                root.put(
                    "exportedAt",
                    System.currentTimeMillis()
                )

                val transactionsArray =
                    JSONArray()

                transactionList.forEach { transaction ->

                    val json =
                        JSONObject()

                    json.put(
                        "id",
                        transaction.id
                    )

                    json.put(
                        "amount",
                        transaction.amount
                    )

                    json.put(
                        "type",
                        transaction.type
                    )

                    json.put(
                        "category",
                        transaction.category
                    )

                    json.put(
                        "description",
                        transaction.description
                    )

                    json.put(
                        "date",
                        transaction.date
                    )

                    json.put(
                        "createdAt",
                        transaction.createdAt
                    )

                    transactionsArray.put(
                        json
                    )
                }

                root.put(
                    "transactions",
                    transactionsArray
                )

                context.contentResolver
                    .openOutputStream(uri)
                    ?.use { outputStream ->

                        outputStream.write(
                            root
                                .toString(2)
                                .toByteArray(
                                    Charsets.UTF_8
                                )
                        )
                    }
                    ?: throw IllegalStateException(
                        "Unable to open backup file"
                    )

                onResult(
                    Result.success(Unit)
                )

            } catch (error: Exception) {

                onResult(
                    Result.failure(error)
                )
            }
        }
    }


    fun restoreBackup(
        context: Context,
        uri: Uri,
        onResult: (Result<Int>) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val jsonText =
                    context.contentResolver
                        .openInputStream(uri)
                        ?.use { inputStream ->

                            BufferedReader(
                                InputStreamReader(
                                    inputStream,
                                    Charsets.UTF_8
                                )
                            ).use { reader ->

                                reader.readText()
                            }

                        }
                        ?: throw IllegalStateException(
                            "Unable to read backup file"
                        )


                val root =
                    JSONObject(jsonText)


                /*
                 * Validate backup format
                 */

                val format =
                    root.optString("format")

                if (format != "FinTrack Backup") {

                    throw IllegalArgumentException(
                        "This file is not a valid FinTrack backup."
                    )
                }


                val transactionsArray =
                    root.optJSONArray(
                        "transactions"
                    )
                        ?: throw IllegalArgumentException(
                            "Backup contains no transactions."
                        )


                val restoredTransactions =
                    mutableListOf<TransactionEntity>()


                for (
                index in
                0 until transactionsArray.length()
                ) {

                    val json =
                        transactionsArray
                            .getJSONObject(index)


                    val transaction =
                        TransactionEntity(

                            /*
                             * Do not restore the old
                             * primary key.
                             *
                             * Room will generate a
                             * new ID.
                             */

                            id = 0,

                            amount =
                                json.getLong(
                                    "amount"
                                ),

                            type =
                                json.getString(
                                    "type"
                                ),

                            category =
                                json.getString(
                                    "category"
                                ),

                            description =
                                json.optString(
                                    "description",
                                    ""
                                ),

                            date =
                                json.getLong(
                                    "date"
                                ),

                            createdAt =
                                json.optLong(
                                    "createdAt",
                                    System.currentTimeMillis()
                                )
                        )


                    restoredTransactions.add(
                        transaction
                    )
                }


                if (
                    restoredTransactions.isNotEmpty()
                ) {

                    repository.insertTransactions(
                        restoredTransactions
                    )
                }


                onResult(
                    Result.success(
                        restoredTransactions.size
                    )
                )

            } catch (error: Exception) {

                onResult(
                    Result.failure(error)
                )
            }
        }
    }


    fun exportCsv(
        context: Context,
        uri: Uri,
        onResult: (Result<Unit>) -> Unit
    ) {

        viewModelScope.launch {

            try {

                val transactionList =
                    transactions.value


                val csv =
                    StringBuilder()


                /*
                 * Header
                 */

                csv.append(
                    "Date,Type,Category,Description,Amount\n"
                )


                transactionList.forEach { transaction ->

                    val date =
                        java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            Locale.getDefault()
                        ).format(
                            java.util.Date(
                                transaction.date
                            )
                        )


                    val type =
                        transaction.type


                    val category =
                        escapeCsvValue(
                            transaction.category
                        )


                    val description =
                        escapeCsvValue(
                            transaction.description
                        )


                    /*
                     * Keep amount in the original
                     * smallest-unit representation.
                     *
                     * Example:
                     * 12500 -> ₹125.00
                     */

                    val amount =
                        "%.2f".format(
                            Locale.US,
                            transaction.amount / 100.0
                        )


                    csv.append(
                        "$date," +
                                "$type," +
                                "$category," +
                                "$description," +
                                "$amount\n"
                    )
                }


                context.contentResolver
                    .openOutputStream(uri)
                    ?.use { outputStream ->

                        outputStream.write(
                            csv
                                .toString()
                                .toByteArray(
                                    Charsets.UTF_8
                                )
                        )
                    }
                    ?: throw IllegalStateException(
                        "Unable to open CSV file"
                    )


                onResult(
                    Result.success(Unit)
                )

            } catch (error: Exception) {

                onResult(
                    Result.failure(error)
                )
            }
        }
    }


    private fun escapeCsvValue(
        value: String
    ): String {

        if (
            value.contains(",") ||
            value.contains("\"") ||
            value.contains("\n") ||
            value.contains("\r")
        ) {

            return "\"" +
                    value.replace(
                        "\"",
                        "\"\""
                    ) +
                    "\""
        }

        return value
    }
}

// --------------------------------------------------
// VIEWMODEL FACTORY
// --------------------------------------------------

class TransactionViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                TransactionViewModel::class.java
            )
        ) {

            return TransactionViewModel(
                repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}