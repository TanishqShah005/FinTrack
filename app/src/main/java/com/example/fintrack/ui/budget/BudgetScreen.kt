package com.example.fintrack.ui.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel,
    onBack: () -> Unit
) {

    val budget by viewModel.budget.collectAsState()

    val spent by viewModel.currentMonthExpenses.collectAsState()

    val remaining by viewModel.remainingBudget.collectAsState()

    val progress by viewModel.spendingProgress.collectAsState()

    val status by viewModel.budgetStatus.collectAsState()

    var showBudgetDialog by remember {
        mutableStateOf(false)
    }

    val monthName = SimpleDateFormat(
        "MMMM yyyy",
        Locale.getDefault()
    ).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // ---------------------------------------------------------
        // HEADER
        // ---------------------------------------------------------

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack
            ) {
                Text("← Back")
            }

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "Budget",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // ---------------------------------------------------------
        // INTRO
        // ---------------------------------------------------------

        Text(
            text = "Monthly Budget",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = monthName,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // ---------------------------------------------------------
        // NO BUDGET
        // ---------------------------------------------------------

        if (budget == null) {

            NoBudgetCard(
                onSetBudget = {
                    showBudgetDialog = true
                }
            )

        } else {

            // -----------------------------------------------------
            // BUDGET OVERVIEW
            // -----------------------------------------------------

            BudgetOverviewCard(
                budget = budget!!.amount,
                spent = spent,
                remaining = remaining,
                progress = progress,
                status = status
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // -----------------------------------------------------
            // ACTIONS
            // -----------------------------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Button(
                    onClick = {
                        showBudgetDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit Budget")
                }

                TextButton(
                    onClick = {
                        viewModel.deleteBudget()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Remove",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------
    // BUDGET INPUT DIALOG
    // -------------------------------------------------------------

    if (showBudgetDialog) {

        BudgetInputDialog(
            initialAmount = budget?.amount ?: 0L,

            onDismiss = {
                showBudgetDialog = false
            },

            onSave = { amount ->

                viewModel.saveBudget(
                    amount
                )

                showBudgetDialog = false
            }
        )
    }
}


// =================================================================
// NO BUDGET CARD
// =================================================================

@Composable
private fun NoBudgetCard(
    onSetBudget: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "No budget set",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Set a monthly spending limit to start tracking your progress.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Button(
                onClick = onSetBudget
            ) {
                Text("Set Monthly Budget")
            }
        }
    }
}


// =================================================================
// BUDGET OVERVIEW
// =================================================================

@Composable
private fun BudgetOverviewCard(
    budget: Long,
    spent: Long,
    remaining: Long,
    progress: Float,
    status: BudgetStatus
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Spending Progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Column {

                    Text(
                        text = "Spent",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = formatAmount(spent),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    horizontalAlignment =
                        Alignment.End
                ) {

                    Text(
                        text = "Budget",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = formatAmount(budget),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = "${(progress * 100).toInt()}% used",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = if (remaining >= 0) {
                    "${formatAmount(remaining)} remaining"
                } else {
                    "${formatAmount(-remaining)} over budget"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color =
                    if (remaining >= 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // -----------------------------------------------------
            // STATUS MESSAGE
            // -----------------------------------------------------

            Text(
                text = when (status) {

                    BudgetStatus.NO_BUDGET ->
                        "Set a budget to start tracking your spending."

                    BudgetStatus.SAFE ->
                        "You're on track with your spending."

                    BudgetStatus.WARNING ->
                        "You're approaching your monthly spending limit."

                    BudgetStatus.DANGER ->
                        "You're very close to exceeding your monthly budget."

                    BudgetStatus.EXCEEDED ->
                        "You have exceeded your monthly budget."
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


// =================================================================
// BUDGET INPUT DIALOG
// =================================================================

@Composable
private fun BudgetInputDialog(
    initialAmount: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {

    var amountText by remember(initialAmount) {

        mutableStateOf(

            if (initialAmount > 0) {

                BigDecimal(initialAmount)
                    .movePointLeft(2)
                    .stripTrailingZeros()
                    .toPlainString()

            } else {
                ""
            }
        )
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(
                text = "Set Monthly Budget",
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            OutlinedTextField(
                value = amountText,

                onValueChange = {
                    amountText = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Budget amount")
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

                shape = RoundedCornerShape(14.dp)
            )
        },

        confirmButton = {

            TextButton(
                onClick = {

                    val amount =
                        parseAmount(amountText)

                    if (
                        amount != null &&
                        amount > 0
                    ) {
                        onSave(amount)
                    }
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}


// =================================================================
// AMOUNT HELPERS
// =================================================================

private fun parseAmount(
    amount: String
): Long? {

    return try {

        BigDecimal(
            amount.trim()
        )
            .movePointRight(2)
            .longValueExact()

    } catch (_: Exception) {

        null
    }
}


private fun formatAmount(
    amountInPaise: Long
): String {

    val amount =
        amountInPaise / 100.0

    return "₹%.2f".format(amount)
}