package com.example.fintrack.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fintrack.data.local.TransactionEntity
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import java.util.Calendar
import androidx.compose.foundation.layout.size


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    transaction: TransactionEntity? = null,
    onSave: (
        amount: Long,
        type: String,
        category: String,
        description: String,
        date: Long
    ) -> Unit,
    onUpdate: (
        transaction: TransactionEntity
    ) -> Unit = {},
    onBack: () -> Unit = {}
) {

    val isEditMode = transaction != null

    var type by remember(transaction) {
        mutableStateOf(transaction?.type ?: "EXPENSE")
    }

    var amountText by remember(transaction) {
        mutableStateOf(
            transaction?.let {
                BigDecimal(it.amount)
                    .movePointLeft(2)
                    .stripTrailingZeros()
                    .toPlainString()
            } ?: ""
        )
    }

    var category by remember(transaction) {
        mutableStateOf(transaction?.category ?: "")
    }

    var description by remember(transaction) {
        mutableStateOf(transaction?.description ?: "")
    }

    var selectedDate by remember(transaction) {
        mutableLongStateOf(
            transaction?.date ?: System.currentTimeMillis()
        )
    }

    var showCategoryMenu by remember {
        mutableStateOf(false)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val expenseCategories = listOf(
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Entertainment",
        "Health",
        "Education",
        "Rent",
        "Travel",
        "Other"
    )

    val incomeCategories = listOf(
        "Salary",
        "Freelance",
        "Business",
        "Investment",
        "Interest",
        "Refund",
        "Gift",
        "Pocket Money",
        "Other"
    )

    val categories = if (type == "INCOME") {
        incomeCategories
    } else {
        expenseCategories
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        // Header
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

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (isEditMode) {
                    "Edit Transaction"
                } else {
                    "Add Transaction"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Intro
        Text(
            text = if (isEditMode) {
                "Update your transaction"
            } else {
                "Track your money"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isEditMode) {
                "Make changes to the transaction details below."
            } else {
                "Add the details of your income or expense."
            },
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Transaction Type
        Text(
            text = "Transaction Type",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                TypeSelector(
                    text = "Expense",
                    selected = type == "EXPENSE",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        type = "EXPENSE"
                        category = ""
                        showCategoryMenu = false
                        errorMessage = null
                    }
                )

                TypeSelector(
                    text = "Income",
                    selected = type == "INCOME",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        type = "INCOME"
                        category = ""
                        showCategoryMenu = false
                        errorMessage = null
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Amount
        Text(
            text = "Amount",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = {
                amountText = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Enter amount")
            },
            prefix = {
                Text(
                    text = "₹ ",
                    fontWeight = FontWeight.Bold
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Spacer(modifier = Modifier.height(10.dp))

        // Category
        Text(
            text = "Category",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
            expanded = showCategoryMenu,
            onExpandedChange = {
                showCategoryMenu = !showCategoryMenu
            }
        ) {

            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                label = {
                    Text("Category")
                },
                placeholder = {
                    Text("Select category")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = showCategoryMenu
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            ExposedDropdownMenu(
                expanded = showCategoryMenu,
                onDismissRequest = {
                    showCategoryMenu = false
                }
            ) {

                categories.forEach { item ->

                    DropdownMenuItem(
                        text = {
                            Text(item)
                        },
                        onClick = {
                            category = item
                            showCategoryMenu = false
                            errorMessage = null
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Description
        Text(
            text = "Description",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                errorMessage = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            label = {
                Text("What was this for?")
            },
            placeholder = {
                Text("e.g. Lunch with friends")
            },
            minLines = 4,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Date
        Text(
            text = "Date",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            onClick = {
                showDatePicker = true
            }
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = formatDate(selectedDate),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Transaction date",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "📅",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Error
        errorMessage?.let { message ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {

                Text(
                    text = message,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Save button
        Button(
            onClick = {

                val amountInPaise = parseAmountToPaise(amountText)

                when {

                    amountInPaise == null || amountInPaise <= 0 -> {
                        errorMessage = "Please enter a valid amount."
                    }

                    category.isEmpty() -> {
                        errorMessage = "Please select a category."
                    }

                    else -> {

                        if (transaction != null) {

                            onUpdate(
                                transaction.copy(
                                    amount = amountInPaise,
                                    type = type,
                                    category = category,
                                    description = description.trim(),
                                    date = selectedDate
                                )
                            )

                        } else {

                            onSave(
                                amountInPaise,
                                type,
                                category,
                                description.trim(),
                                selectedDate
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {

            Text(
                text = if (isEditMode) {
                    "Save Changes"
                } else {
                    "Add Transaction"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (type == "INCOME") {
                "Income will be added to your balance."
            } else {
                "Expense will be deducted from your balance."
            },
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }

    // Date picker
    if (showDatePicker) {

        CompactDatePickerDialog(
            selectedDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = {
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun TypeSelector(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }

    val textColor =
        if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .then(
                Modifier
            ),
        contentAlignment = Alignment.Center
    ) {

        TextButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {

            Text(
                text = text,
                color = textColor,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactDatePickerDialog(
    selectedDate: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {

    val selectedCalendar = remember(selectedDate) {
        Calendar.getInstance().apply {
            timeInMillis = selectedDate
        }
    }

    var displayedMonth by remember(selectedDate) {
        mutableStateOf(
            Calendar.getInstance().apply {
                timeInMillis = selectedDate
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }

    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {

        Card(
            modifier = Modifier
                .width(340.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = SimpleDateFormat(
                            "MMMM yyyy",
                            Locale.getDefault()
                        ).format(displayedMonth.time),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        TextButton(
                            onClick = {
                                displayedMonth =
                                    (displayedMonth.clone() as Calendar).apply {
                                        add(Calendar.MONTH, -1)
                                    }
                            }
                        ) {
                            Text(
                                text = "‹",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        TextButton(
                            onClick = {
                                displayedMonth =
                                    (displayedMonth.clone() as Calendar).apply {
                                        add(Calendar.MONTH, 1)
                                    }
                            }
                        ) {
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    listOf(
                        "S",
                        "M",
                        "T",
                        "W",
                        "T",
                        "F",
                        "S"
                    ).forEach { day ->

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                val firstDayOfMonth =
                    displayedMonth.get(Calendar.DAY_OF_WEEK) - 1

                val daysInMonth =
                    displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

                val totalCells =
                    ((firstDayOfMonth + daysInMonth + 6) / 7) * 7

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    for (week in 0 until totalCells / 7) {

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            for (dayOfWeek in 0..6) {

                                val cellIndex =
                                    week * 7 + dayOfWeek

                                val dayNumber =
                                    cellIndex - firstDayOfMonth + 1

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {

                                    if (
                                        dayNumber in 1..daysInMonth
                                    ) {

                                        val dayCalendar =
                                            displayedMonth.clone() as Calendar

                                        dayCalendar.set(
                                            Calendar.DAY_OF_MONTH,
                                            dayNumber
                                        )

                                        val isSelected =
                                            dayCalendar.get(Calendar.YEAR) ==
                                                    selectedCalendar.get(Calendar.YEAR) &&
                                                    dayCalendar.get(Calendar.MONTH) ==
                                                    selectedCalendar.get(Calendar.MONTH) &&
                                                    dayCalendar.get(Calendar.DAY_OF_MONTH) ==
                                                    selectedCalendar.get(Calendar.DAY_OF_MONTH)

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(
                                                    RoundedCornerShape(50)
                                                )
                                                .background(
                                                    if (isSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(
                                                            alpha = 0f
                                                        )
                                                    }
                                                )
                                                .clickable {
                                                    onDateSelected(
                                                        dayCalendar.timeInMillis
                                                    )
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {

                                            Text(
                                                text = dayNumber.toString(),
                                                color =
                                                    if (isSelected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                fontWeight =
                                                    if (isSelected) {
                                                        FontWeight.Bold
                                                    } else {
                                                        FontWeight.Normal
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

private fun parseAmountToPaise(
    amount: String
): Long? {

    return try {

        BigDecimal(amount.trim())
            .movePointRight(2)
            .longValueExact()

    } catch (_: Exception) {
        null
    }
}

private fun formatDate(
    timestamp: Long
): String {

    return SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date(timestamp))
}