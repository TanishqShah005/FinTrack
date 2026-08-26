package com.example.fintrack.ui.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fintrack.data.local.TransactionEntity
import com.example.fintrack.ui.insights.FinancialInsight
import com.example.fintrack.ui.insights.FinancialInsightType
import com.example.fintrack.ui.insights.FinancialInsightsEngine
import com.example.fintrack.ui.transaction.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: TransactionViewModel,
    onAddTransaction: () -> Unit,
    onViewTransactions: () -> Unit,
    onViewAnalytics: () -> Unit,
    onViewBudget: () -> Unit,
    onViewDataBackup: () -> Unit
) {

    /*
     * ----------------------------------------------------------
     * COLORS
     * ----------------------------------------------------------
     */

    val incomeBackground = Color(0xFFE8F5E9)
    val incomeText = Color(0xFF1B5E20)

    val expenseBackground = Color(0xFFFFEBEE)
    val expenseText = Color(0xFFB71C1C)

    val insightBackground = Color(0xFFFFF3E0)
    val insightText = Color(0xFFE65100)


    /*
     * ----------------------------------------------------------
     * DATA
     * ----------------------------------------------------------
     */

    val transactions by
    viewModel.transactions.collectAsState()

    val totalIncome by
    viewModel.totalIncome.collectAsState()

    val totalExpenses by
    viewModel.totalExpenses.collectAsState()

    val balance by
    viewModel.balance.collectAsState()

    val transactionCount by
    viewModel.transactionCount.collectAsState()

    val topExpenseCategory by
    viewModel.topExpenseCategory.collectAsState()

    val expenseByCategory by
    viewModel.expenseByCategory.collectAsState()


    /*
     * ----------------------------------------------------------
     * CURRENT MONTH DATA
     * ----------------------------------------------------------
     */

    val currentMonthIncome by
    viewModel.currentMonthIncome.collectAsState()

    val currentMonthExpenses by
    viewModel.currentMonthExpenses.collectAsState()

    val currentMonthBalance by
    viewModel.currentMonthBalance.collectAsState()

    val currentMonthTransactionCount by
    viewModel.currentMonthTransactionCount.collectAsState()

    val currentMonthTopExpenseCategory by
    viewModel.currentMonthTopExpenseCategory.collectAsState()

    val currentMonthExpenseByCategory by
    viewModel.currentMonthExpenseByCategory.collectAsState()


    /*
     * ----------------------------------------------------------
     * DASHBOARD
     * ----------------------------------------------------------
     */

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    text = "+",
                    style =
                        MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

    ) { paddingValues ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 100.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            /*
             * --------------------------------------------------
             * HEADER
             * --------------------------------------------------
             */

            item {

                DashboardHeader(
                    transactionCount = transactionCount
                )
            }


            /*
             * --------------------------------------------------
             * BALANCE
             * --------------------------------------------------
             */

            item {

                BalanceCard(
                    balance = balance,
                    income = totalIncome,
                    expenses = totalExpenses,
                    incomeBackground = incomeBackground,
                    incomeText = incomeText,
                    expenseBackground = expenseBackground,
                    expenseText = expenseText
                )
            }


            /*
             * --------------------------------------------------
             * THIS MONTH
             * --------------------------------------------------
             */

            item {

                ThisMonthCard(
                    income = currentMonthIncome,
                    expenses = currentMonthExpenses,
                    balance = currentMonthBalance,
                    transactionCount =
                        currentMonthTransactionCount
                )
            }


            /*
             * --------------------------------------------------
             * QUICK INSIGHTS
             * --------------------------------------------------
             */

            item {

                QuickInsightsCard(

                    topCategory =
                        currentMonthTopExpenseCategory
                            ?: topExpenseCategory,

                    topCategoryAmount =

                        if (
                            currentMonthTopExpenseCategory != null
                        ) {

                            currentMonthExpenseByCategory[
                                currentMonthTopExpenseCategory
                            ] ?: 0L

                        } else {

                            topExpenseCategory?.let {

                                expenseByCategory[it] ?: 0L

                            } ?: 0L
                        },

                    monthlyIncome =
                        currentMonthIncome,

                    monthlyExpenses =
                        currentMonthExpenses,

                    insightBackground =
                        insightBackground,

                    insightText =
                        insightText
                )
            }


            /*
             * --------------------------------------------------
             * FINANCIAL INSIGHTS
             * --------------------------------------------------
             */

            item {

                FinancialInsightsCard(
                    transactions = transactions,
                    currentMonthIncome =
                        currentMonthIncome,
                    currentMonthExpenses =
                        currentMonthExpenses,
                    currentMonthBalance =
                        currentMonthBalance
                )
            }


            /*
             * --------------------------------------------------
             * ACTIONS
             * --------------------------------------------------
             */

            item {

                DashboardActions(
                    onViewAnalytics =
                        onViewAnalytics,

                    onViewBudget =
                        onViewBudget,

                )
            }


            /*
             * --------------------------------------------------
             * RECENT ACTIVITY
             * --------------------------------------------------
             */

            item {

                RecentActivityHeader(
                    hasTransactions =
                        transactions.isNotEmpty(),

                    onViewTransactions =
                        onViewTransactions
                )
            }


            /*
             * --------------------------------------------------
             * TRANSACTIONS
             * --------------------------------------------------
             */

            if (transactions.isEmpty()) {

                item {

                    EmptyTransactionCard(
                        onAddTransaction =
                            onAddTransaction
                    )
                }

            } else {

                items(
                    items = transactions.take(5),
                    key = {
                        it.id
                    }
                ) { transaction ->

                    RecentTransactionCard(
                        transaction = transaction,

                        incomeBackground =
                            incomeBackground,

                        incomeText =
                            incomeText,

                        expenseBackground =
                            expenseBackground,

                        expenseText =
                            expenseText
                    )
                }
            }

            item {

                DataBackupAction(
                    onClick = onViewDataBackup
                )
            }
        }
    }
}


/*
 * ============================================================
 * FINANCIAL INSIGHTS
 * ============================================================
 */

@Composable
private fun FinancialInsightsCard(
    transactions: List<TransactionEntity>,
    currentMonthIncome: Long,
    currentMonthExpenses: Long,
    currentMonthBalance: Long
) {

    val insights =
        FinancialInsightsEngine.generateInsights(
            transactions = transactions,
            currentMonthIncome = currentMonthIncome,
            currentMonthExpenses = currentMonthExpenses,
            currentMonthBalance = currentMonthBalance
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            /*
             * HEADER
             */

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "💡",
                        style =
                            MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Column {

                    Text(
                        text = "Financial Insights",
                        style =
                            MaterialTheme.typography.titleLarge,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        text =
                            "Deeper observations from your spending",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            /*
             * INSIGHTS
             */

            insights.forEachIndexed { index, insight ->

                FinancialInsightRow(
                    insight = insight
                )

                if (index < insights.lastIndex) {

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    HorizontalDivider()

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun FinancialInsightRow(
    insight: FinancialInsight
) {

    val backgroundColor =
        when (insight.type) {

            FinancialInsightType.POSITIVE ->
                Color(0xFFE8F5E9)

            FinancialInsightType.WARNING ->
                Color(0xFFFFEBEE)

            FinancialInsightType.INFO ->
                Color(0xFFE3F2FD)
        }


    val accentColor =
        when (insight.type) {

            FinancialInsightType.POSITIVE ->
                Color(0xFF2E7D32)

            FinancialInsightType.WARNING ->
                Color(0xFFC62828)

            FinancialInsightType.INFO ->
                Color(0xFF1565C0)
        }


    val icon =
        when (insight.type) {

            FinancialInsightType.POSITIVE ->
                "✓"

            FinancialInsightType.WARNING ->
                "!"

            FinancialInsightType.INFO ->
                "i"
        }


    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text = icon,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(
            modifier = Modifier.width(10.dp)
        )


        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = insight.title,
                style =
                    MaterialTheme.typography.titleSmall,
                fontWeight =
                    FontWeight.Bold,
                color = accentColor
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = insight.message,
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme
                        .onSurfaceVariant
            )
        }
    }
}


/*
 * ============================================================
 * HEADER
 * ============================================================
 */

@Composable
private fun DashboardHeader(
    transactionCount: Int
) {

    Column {

        Text(
            text = "FinTrack",

            style =
                MaterialTheme.typography.headlineMedium,

            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "Your money, at a glance",

            style =
                MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Surface(

            shape =
                RoundedCornerShape(50.dp),

            color =
                MaterialTheme.colorScheme
                    .primaryContainer
        ) {

            Text(
                text =
                    "$transactionCount transactions tracked",

                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),

                style =
                    MaterialTheme.typography.labelMedium,

                fontWeight =
                    FontWeight.Medium
            )
        }
    }
}


/*
 * ============================================================
 * BALANCE CARD
 * ============================================================
 */

@Composable
private fun BalanceCard(
    balance: Long,
    income: Long,
    expenses: Long,
    incomeBackground: Color,
    incomeText: Color,
    expenseBackground: Color,
    expenseText: Color
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(26.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme
                    .primaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(22.dp)
        ) {

            Text(
                text = "TOTAL BALANCE",

                style =
                    MaterialTheme.typography.labelMedium,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text =
                    formatAmount(balance),

                style =
                    MaterialTheme.typography.headlineLarge,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                BalanceMiniStat(

                    label = "Income",

                    value =
                        formatAmount(income),

                    modifier =
                        Modifier.weight(1f),

                    backgroundColor =
                        incomeBackground,

                    textColor =
                        incomeText
                )

                BalanceMiniStat(

                    label = "Expenses",

                    value =
                        formatAmount(expenses),

                    modifier =
                        Modifier.weight(1f),

                    backgroundColor =
                        expenseBackground,

                    textColor =
                        expenseText
                )
            }
        }
    }
}


/*
 * ============================================================
 * BALANCE MINI STAT
 * ============================================================
 */

@Composable
private fun BalanceMiniStat(
    label: String,
    value: String,
    modifier: Modifier,
    backgroundColor: Color,
    textColor: Color
) {

    Surface(

        modifier = modifier,

        shape =
            RoundedCornerShape(16.dp),

        color =
            backgroundColor
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = label,

                style =
                    MaterialTheme.typography.labelSmall,

                color =
                    textColor,

                fontWeight =
                    FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = value,

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.Bold,

                color =
                    textColor
            )
        }
    }
}


/*
 * ============================================================
 * THIS MONTH
 * ============================================================
 */

@Composable
private fun ThisMonthCard(
    income: Long,
    expenses: Long,
    balance: Long,
    transactionCount: Int
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(22.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        text = "This Month",

                        style =
                            MaterialTheme.typography
                                .titleLarge,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        text =
                            "Current financial pulse",

                        style =
                            MaterialTheme.typography
                                .bodySmall
                    )
                }

                Surface(

                    shape =
                        RoundedCornerShape(12.dp),

                    color =
                        MaterialTheme.colorScheme
                            .secondaryContainer
                ) {

                    Text(
                        text =
                            "$transactionCount txns",

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),

                        style =
                            MaterialTheme.typography
                                .labelMedium,

                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            MonthMetric(
                label = "Income",
                amount = income
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            MonthMetric(
                label = "Expenses",
                amount = expenses
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Net balance",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text =
                        formatAmount(balance),

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
}


/*
 * ============================================================
 * MONTH METRIC
 * ============================================================
 */

@Composable
private fun MonthMetric(
    label: String,
    amount: Long
) {

    Row(

        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = label,

            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            text =
                formatAmount(amount),

            style =
                MaterialTheme.typography.bodyLarge,

            fontWeight =
                FontWeight.SemiBold
        )
    }
}


/*
 * ============================================================
 * QUICK INSIGHTS
 * ============================================================
 */

@Composable
private fun QuickInsightsCard(
    topCategory: String?,
    topCategoryAmount: Long,
    monthlyIncome: Long,
    monthlyExpenses: Long,
    insightBackground: Color,
    insightText: Color
) {

    val spendingRatio: Float =

        if (monthlyIncome > 0L) {

            monthlyExpenses.toFloat() /
                    monthlyIncome.toFloat()

        } else {

            0f
        }


    val spendingPercentage =
        (spendingRatio * 100f).toInt()


    val spendingMessage =

        when {

            monthlyIncome <= 0L ->
                "Add income to unlock spending insights."

            spendingPercentage >= 100 ->
                "Expenses have reached your monthly income."

            spendingPercentage >= 80 ->
                "Most of this month's income is already spent."

            spendingPercentage >= 50 ->
                "More than half of this month's income is spent."

            else ->
                "Spending is currently below half of income."
        }


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(22.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    insightBackground
            )
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(
                text = "Quick Insights",

                style =
                    MaterialTheme.typography
                        .titleLarge,

                fontWeight =
                    FontWeight.Bold,

                color =
                    insightText
            )

            Text(
                text =
                    "What your numbers are telling you",

                style =
                    MaterialTheme.typography.bodySmall
            )

            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )


            InsightBlock(

                title =
                    "Largest spending area",

                value =
                    topCategory
                        ?: "No expenses yet",

                supportingText =

                    if (topCategory != null) {

                        formatAmount(
                            topCategoryAmount
                        )

                    } else {

                        "Start tracking expenses"
                    },

                accentColor =
                    insightText
            )


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            InsightBlock(

                title =
                    "Income used for spending",

                value =

                    if (monthlyIncome > 0L) {

                        "$spendingPercentage%"

                    } else {

                        "—"
                    },

                supportingText =
                    spendingMessage,

                accentColor =
                    insightText
            )
        }
    }
}


/*
 * ============================================================
 * INSIGHT BLOCK
 * ============================================================
 */

@Composable
private fun InsightBlock(
    title: String,
    value: String,
    supportingText: String,
    accentColor: Color
) {

    Column {

        Text(
            text = title,

            style =
                MaterialTheme.typography.labelMedium
        )

        Spacer(
            modifier =
                Modifier.height(3.dp)
        )

        Text(
            text = value,

            style =
                MaterialTheme.typography.titleMedium,

            fontWeight =
                FontWeight.Bold,

            color =
                accentColor
        )

        Spacer(
            modifier =
                Modifier.height(2.dp)
        )

        Text(
            text = supportingText,

            style =
                MaterialTheme.typography.bodySmall
        )
    }
}


/*
 * ============================================================
 * ACTIONS
 * ============================================================
 */

@Composable
private fun DashboardActions(
    onViewAnalytics: () -> Unit,
    onViewBudget: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            ActionCard(
                title = "Analytics",
                subtitle = "Explore trends",
                modifier = Modifier.weight(1f),
                onClick = onViewAnalytics
            )

            ActionCard(
                title = "Budget",
                subtitle = "Manage your limit",
                modifier = Modifier.weight(1f),
                onClick = onViewBudget
            )
        }
    }
}


/*
 * ============================================================
 * ACTION CARD
 * ============================================================
 */

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {

    Card(

        modifier = modifier,

        onClick = onClick,

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
                        .copy(alpha = 0f)
            ),

        border =
            androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            )
    ) {

        Column(
            modifier =
                Modifier.padding(16.dp)
        ) {

            Text(
                text = title,

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(3.dp)
            )

            Text(
                text = subtitle,

                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}


/*
 * ============================================================
 * RECENT ACTIVITY
 * ============================================================
 */

@Composable
private fun RecentActivityHeader(
    hasTransactions: Boolean,
    onViewTransactions: () -> Unit
) {

    Row(

        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Column {

            Text(
                text = "Recent Activity",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold
            )

            Text(
                text =
                    "Your latest transactions",

                style =
                    MaterialTheme.typography.bodySmall
            )
        }

        if (hasTransactions) {

            TextButton(
                onClick =
                    onViewTransactions
            ) {

                Text(
                    text = "View All"
                )
            }
        }
    }
}


/*
 * ============================================================
 * RECENT TRANSACTION
 * ============================================================
 */

@Composable
private fun RecentTransactionCard(
    transaction: TransactionEntity,
    incomeBackground: Color,
    incomeText: Color,
    expenseBackground: Color,
    expenseText: Color
) {

    val isIncome =
        transaction.type == "INCOME"


    val backgroundColor =

        if (isIncome) {

            incomeBackground

        } else {

            expenseBackground
        }


    val accentColor =

        if (isIncome) {

            incomeText

        } else {

            expenseText
        }


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp)
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(

                modifier =
                    Modifier
                        .size(46.dp)
                        .clip(
                            RoundedCornerShape(14.dp)
                        )
                        .background(
                            backgroundColor
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text =
                        transaction.category
                            .take(1)
                            .uppercase(),

                    style =
                        MaterialTheme.typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        accentColor
                )
            }


            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        transaction.category,

                    style =
                        MaterialTheme.typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.SemiBold,

                    maxLines = 1,

                    overflow =
                        TextOverflow.Ellipsis
                )


                Spacer(
                    modifier =
                        Modifier.height(2.dp)
                )


                Text(
                    text = transaction.description.ifBlank {
                        formatTransactionDate(transaction.date)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }


            Spacer(
                modifier =
                    Modifier.width(10.dp)
            )


            Text(
                text =

                    if (isIncome) {

                        "+${formatAmount(transaction.amount)}"

                    } else {

                        "-${formatAmount(transaction.amount)}"
                    },

                style =
                    MaterialTheme.typography
                        .titleMedium,

                fontWeight =
                    FontWeight.Bold,

                color =
                    accentColor
            )
        }
    }
}


/*
 * ============================================================
 * EMPTY STATE
 * ============================================================
 */

@Composable
private fun EmptyTransactionCard(
    onAddTransaction: () -> Unit
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(22.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme
                        .secondaryContainer
            )
    ) {

        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(28.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text =
                    "Your financial story starts here",

                style =
                    MaterialTheme.typography
                        .titleMedium,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Add your first income or expense and FinTrack will start building your overview.",

                style =
                    MaterialTheme.typography
                        .bodyMedium
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            TextButton(
                onClick =
                    onAddTransaction
            ) {

                Text(
                    text =
                        "Add Transaction"
                )
            }
        }
    }
}


/*
 * ============================================================
 * FORMATTING
 * ============================================================
 */

private fun formatAmount(
    amountInPaise: Long
): String {

    val amount =
        amountInPaise / 100.0

    return "₹%.2f".format(
        Locale.getDefault(),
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



/*
 * ============================================================
 * DATA & BACKUP BUTTON
 * ============================================================
 */

@Composable
private fun DataBackupAction(
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Data & Backup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = "Export, backup or restore your data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "›",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}