package com.example.fintrack.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fintrack.data.local.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedTextField

@Composable
fun TransactionHistoryScreen(
    viewModel: TransactionViewModel,
    onBack: () -> Unit,
    onEdit: (TransactionEntity) -> Unit
) {
    val transactions by viewModel.transactions.collectAsState()

    var selectedFilter by remember {
        mutableStateOf("ALL")
    }

    var selectedCategory by remember {
        mutableStateOf("ALL")
    }

    var selectedSort by remember {
        mutableStateOf("NEWEST")
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var showCategoryMenu by remember {
        mutableStateOf(false)
    }

    var showSortMenu by remember {
        mutableStateOf(false)
    }

    var transactionToDelete by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    var selectedTransaction by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    val availableCategories = transactions
        .filter {
            selectedFilter == "ALL" ||
                    it.type == selectedFilter
        }
        .map {
            it.category
        }
        .distinct()
        .sorted()

    /*
     * Reset category if it is no longer available
     * after changing the transaction type filter.
     */
    if (
        selectedCategory != "ALL" &&
        selectedCategory !in availableCategories
    ) {
        selectedCategory = "ALL"
    }

    /*
     * STEP 1: Filter by transaction type.
     */
    val typeFilteredTransactions =
        when (selectedFilter) {

            "INCOME" -> {
                transactions.filter {
                    it.type == "INCOME"
                }
            }

            "EXPENSE" -> {
                transactions.filter {
                    it.type == "EXPENSE"
                }
            }

            else -> {
                transactions
            }
        }

    /*
     * STEP 2: Filter by category.
     */
    val categoryFilteredTransactions =
        if (selectedCategory == "ALL") {

            typeFilteredTransactions

        } else {

            typeFilteredTransactions.filter {
                it.category == selectedCategory
            }
        }

    /*
     * STEP 3: Search by category or description.
     */
    val searchFilteredTransactions =
        if (searchQuery.isBlank()) {

            categoryFilteredTransactions

        } else {

            val query = searchQuery.trim()

            categoryFilteredTransactions.filter { transaction ->

                transaction.category.contains(
                    other = query,
                    ignoreCase = true
                ) ||
                        transaction.description.contains(
                            other = query,
                            ignoreCase = true
                        )
            }
        }

    /*
     * STEP 4: Sort the final result.
     */
    val filteredTransactions =
        when (selectedSort) {

            "OLDEST" -> {

                searchFilteredTransactions.sortedWith(
                    compareBy<TransactionEntity> {
                        it.date
                    }.thenBy {
                        it.createdAt
                    }
                )
            }

            "HIGHEST" -> {

                searchFilteredTransactions.sortedWith(
                    compareByDescending<TransactionEntity> {
                        it.amount
                    }.thenByDescending {
                        it.date
                    }
                )
            }

            "LOWEST" -> {

                searchFilteredTransactions.sortedWith(
                    compareBy<TransactionEntity> {
                        it.amount
                    }.thenByDescending {
                        it.date
                    }
                )
            }

            else -> {

                searchFilteredTransactions.sortedWith(
                    compareByDescending<TransactionEntity> {
                        it.date
                    }.thenByDescending {
                        it.createdAt
                    }
                )
            }
        }

    val hasCustomSelection =
        selectedFilter != "ALL" ||
                selectedCategory != "ALL" ||
                selectedSort != "NEWEST" ||
                searchQuery.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        /*
         * HEADER
         */
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack
            ) {
                Text(
                    text = "← Back",
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier.padding(end = 25.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        /*
         * SUMMARY
         */
        if (transactions.isNotEmpty()) {

            TransactionSummaryStrip(
                transactions = transactions
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }

        /*
         * FILTER SECTION
         */
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "☷",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Filter & sort",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            /*
                SEARCH FILTERS
             */

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                label = {
                    Text("Search transactions")
                },
                placeholder = {
                    Text("Category or description")
                }
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            /*
             * TYPE FILTERS
             */
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {

                Row(
                    modifier = Modifier.padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    HistoryFilterButton(
                        text = "All",
                        selected = selectedFilter == "ALL",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedFilter = "ALL"
                        }
                    )

                    HistoryFilterButton(
                        text = "Income",
                        selected = selectedFilter == "INCOME",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedFilter = "INCOME"
                        }
                    )

                    HistoryFilterButton(
                        text = "Expense",
                        selected = selectedFilter == "EXPENSE",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedFilter = "EXPENSE"
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            /*
             * CATEGORY + SORT
             */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Box(
                    modifier = Modifier.weight(1f)
                ) {

                    OutlinedButton(
                        onClick = {
                            showCategoryMenu = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp
                        )
                    ) {

                        Text(
                            text =
                                if (selectedCategory == "ALL") {
                                    "Category"
                                } else {
                                    selectedCategory
                                },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = {
                            showCategoryMenu = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("All Categories")
                            },
                            onClick = {
                                selectedCategory = "ALL"
                                showCategoryMenu = false
                            }
                        )

                        availableCategories.forEach { category ->

                            DropdownMenuItem(
                                text = {
                                    Text(category)
                                },
                                onClick = {
                                    selectedCategory = category
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f)
                ) {

                    OutlinedButton(
                        onClick = {
                            showSortMenu = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp
                        )
                    ) {

                        Text(
                            text = "↕",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text(
                            text = when (selectedSort) {
                                "OLDEST" -> "Oldest"
                                "HIGHEST" -> "Highest"
                                "LOWEST" -> "Lowest"
                                else -> "Newest"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = {
                            showSortMenu = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Newest first")
                            },
                            onClick = {
                                selectedSort = "NEWEST"
                                showSortMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Oldest first")
                            },
                            onClick = {
                                selectedSort = "OLDEST"
                                showSortMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Highest amount")
                            },
                            onClick = {
                                selectedSort = "HIGHEST"
                                showSortMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Lowest amount")
                            },
                            onClick = {
                                selectedSort = "LOWEST"
                                showSortMenu = false
                            }
                        )
                    }
                }
            }

            /*
             * CLEAR FILTERS
             */
            if (hasCustomSelection) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    TextButton(
                        onClick = {
                            selectedFilter = "ALL"
                            selectedCategory = "ALL"
                            selectedSort = "NEWEST"
                            searchQuery = ""
                        }
                    ) {

                        Text(
                            text = "Clear filters",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            /*
             * RESULT COUNT
             */
            if (transactions.isNotEmpty()) {

                Text(
                    text = if (
                        filteredTransactions.size == 1
                    ) {
                        "1 result"
                    } else {
                        "${filteredTransactions.size} results"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        /*
         * CONTENT
         */
        if (filteredTransactions.isEmpty()) {

            EmptyHistoryCard(
                selectedFilter = selectedFilter,
                selectedCategory = selectedCategory,
                hasTransactions = transactions.isNotEmpty()
            )

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 4.dp,
                    bottom = 32.dp
                )
            ) {

                items(
                    items = filteredTransactions,
                    key = {
                        it.id
                    }
                ) { transaction ->

                    TransactionHistoryItem(
                        transaction = transaction,

                        onClick = {
                            selectedTransaction = transaction
                        },

                        onEdit = {
                            onEdit(transaction)
                        },

                        onDelete = {
                            transactionToDelete = transaction
                        }
                    )
                }
            }
        }
    }

    /*
     * DELETE CONFIRMATION
     */
    transactionToDelete?.let { transaction ->

        AlertDialog(
            onDismissRequest = {
                transactionToDelete = null
            },
            title = {
                Text(
                    text = "Delete transaction?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text =
                        "This transaction will be permanently removed. " +
                                "Your budget and analytics will be recalculated."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteTransaction(
                            transaction
                        )

                        transactionToDelete = null
                    }
                ) {

                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        transactionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    selectedTransaction?.let { transaction ->

        TransactionDetailDialog(
            transaction = transaction,

            onDismiss = {
                selectedTransaction = null
            },

            onEdit = {
                selectedTransaction = null
                onEdit(transaction)
            },

            onDelete = {
                selectedTransaction = null
                transactionToDelete = transaction
            }
        )
    }
}

@Composable
private fun TransactionSummaryStrip(
    transactions: List<TransactionEntity>
) {
    val income = transactions
        .filter {
            it.type == "INCOME"
        }
        .sumOf {
            it.amount
        }

    val expenses = transactions
        .filter {
            it.type == "EXPENSE"
        }
        .sumOf {
            it.amount
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        SummaryMiniCard(
            title = "Income",
            value = formatAmount(income),
            modifier = Modifier.weight(1f),
            positive = true
        )

        SummaryMiniCard(
            title = "Expenses",
            value = formatAmount(expenses),
            modifier = Modifier.weight(1f),
            positive = false
        )
    }
}

@Composable
private fun SummaryMiniCard(
    title: String,
    value: String,
    modifier: Modifier,
    positive: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                if (positive) {
                    Color(0xFFDAF3DC)
                } else {
                    Color(0xFFF5DEE0)
                }
        )
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 12.dp
            )
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HistoryFilterButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (selected) {

        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(13.dp),
            contentPadding = PaddingValues(
                horizontal = 8.dp,
                vertical = 8.dp
            )
        ) {

            Text(
                text = text,
                maxLines = 1,
                fontWeight = FontWeight.SemiBold
            )
        }

    } else {

        TextButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(13.dp),
            contentPadding = PaddingValues(
                horizontal = 8.dp,
                vertical = 8.dp
            )
        ) {

            Text(
                text = text,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransactionHistoryItem(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == "INCOME"

    var showMenu by remember {
        mutableStateOf(false)
    }

    val amountColor =
        if (isIncome) {
            Color(0xFF2E7D32)
        } else {
            Color(0xFFC62828)
        }

    val badgeColor =
        if (isIncome) {
            Color(0xFFE8F5E9)
        } else {
            Color(0xFFFFEBEE)
        }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    top = 10.dp,
                    bottom = 10.dp,
                    end = 6.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = badgeColor
                )
            ) {

                Text(
                    text = transaction.category
                        .take(1)
                        .uppercase(),

                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 8.dp
                    ),

                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = formatTransactionDate(
                            transaction.date
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (transaction.description.isNotBlank()) {

                        Text(
                            text = " • ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = transaction.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = if (isIncome) {
                    "+${formatAmount(transaction.amount)}"
                } else {
                    "-${formatAmount(transaction.amount)}"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Box {

                TextButton(
                    onClick = {
                        showMenu = true
                    },
                    contentPadding = PaddingValues(
                        horizontal = 4.dp,
                        vertical = 4.dp
                    )
                ) {
                    Text(
                        text = "⋮",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = {
                        showMenu = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Edit")
                        },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun TransactionDetailDialog(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == "INCOME"

    val amountColor =
        if (isIncome) {
            Color(0xFF2E7D32)
        } else {
            MaterialTheme.colorScheme.error
        }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = transaction.category,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Income / Expense
                Text(
                    text = if (isIncome) {
                        "Income"
                    } else {
                        "Expense"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = amountColor,
                    fontWeight = FontWeight.SemiBold
                )

                // Amount
                Text(
                    text = if (isIncome) {
                        "+${formatAmount(transaction.amount)}"
                    } else {
                        "-${formatAmount(transaction.amount)}"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )

                // Date
                DetailRow(
                    label = "Date",
                    value = formatTransactionDate(
                        transaction.date
                    )
                )

                // Description
                DetailRow(
                    label = "Description",
                    value = transaction.description.ifBlank {
                        "No description"
                    }
                )
            }
        },

        confirmButton = {

            TextButton(
                onClick = onEdit
            ) {
                Text(
                    text = "Edit",
                    fontWeight = FontWeight.SemiBold
                )
            }
        },

        dismissButton = {

            Row {

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Column {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyHistoryCard(
    selectedFilter: String,
    selectedCategory: String,
    hasTransactions: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {

            Text(
                text = "₹",
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = when {

                selectedCategory != "ALL" ->
                    "No transactions in $selectedCategory"

                selectedFilter == "INCOME" ->
                    "No income transactions"

                selectedFilter == "EXPENSE" ->
                    "No expense transactions"

                else ->
                    "No transactions yet"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = when {

                !hasTransactions ->
                    "Start tracking your money by adding your first transaction."

                else ->
                    "Try changing your filters or clear them to see more transactions."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatAmount(
    amountInPaise: Long
): String {
    val amount = amountInPaise / 100.0

    return String.format(
        Locale.getDefault(),
        "₹%.2f",
        amount
    )
}

private fun formatTransactionDate(
    timestamp: Long
): String {
    return SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(
        Date(timestamp)
    )
}
