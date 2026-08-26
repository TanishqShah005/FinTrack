package com.example.fintrack.ui.analytics

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.example.fintrack.data.local.CategoryTotal
import com.example.fintrack.data.local.MonthlyTotal
import java.math.BigDecimal
import java.util.Locale
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBack: () -> Unit
) {
    val expenseByCategory by
    viewModel.expenseByCategory.collectAsState()

    val incomeByCategory by
    viewModel.incomeByCategory.collectAsState()

    val monthlyExpenses by
    viewModel.monthlyExpenses.collectAsState()

    val monthlyIncome by
    viewModel.monthlyIncome.collectAsState()

    val totalExpenses =
        expenseByCategory.sumOf { it.total }

    val totalIncome =
        incomeByCategory.sumOf { it.total }

    val netBalance =
        totalIncome - totalExpenses

    val topExpense =
        expenseByCategory
            .maxByOrNull { it.total }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp),

        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = 32.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // ---------------------------------------------------------
        // HEADER
        // ---------------------------------------------------------

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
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

                Text(
                    text = "Analytics",
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.width(16.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Financial Overview",
                style =
                    MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    "See where your money goes and how your finances are changing.",
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------------------------------------------------------
        // SUMMARY
        // ---------------------------------------------------------

        item {

            AnalyticsSummaryCard(
                income = totalIncome,
                expenses = totalExpenses,
                balance = netBalance
            )
        }

        // ---------------------------------------------------------
        // TOP SPENDING
        // ---------------------------------------------------------

        item {

            TopSpendingCard(
                category = topExpense?.category,
                amount = topExpense?.total ?: 0L
            )
        }

        // ---------------------------------------------------------
        // EXPENSE BREAKDOWN
        // ---------------------------------------------------------

        item {

            AnalyticsSectionCard(
                title = "Expense Breakdown",
                subtitle = "Where your money is going"
            ) {

                if (expenseByCategory.isEmpty()) {

                    AnalyticsEmptyState(
                        text =
                            "Add some expenses to see your spending breakdown."
                    )

                } else {

                    ExpenseDonutChart(
                        items = expenseByCategory
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    CategoryBars(
                        items = expenseByCategory,
                        total = totalExpenses,
                        positive = false
                    )
                }
            }
        }

        // ---------------------------------------------------------
        // INCOME BREAKDOWN
        // ---------------------------------------------------------

        item {

            AnalyticsSectionCard(
                title = "Income Breakdown",
                subtitle = "Where your income comes from"
            ) {

                if (incomeByCategory.isEmpty()) {

                    AnalyticsEmptyState(
                        text =
                            "Add some income to see your income breakdown."
                    )

                } else {

                    CategoryBars(
                        items = incomeByCategory,
                        total = totalIncome,
                        positive = true
                    )
                }
            }
        }

        // ---------------------------------------------------------
// HISTORICAL TRENDS
// ---------------------------------------------------------

        item {

            AnalyticsSectionCard(
                title = "Historical Trends",
                subtitle = "Income vs expenses over the last 6 months"
            ) {

                if (
                    monthlyIncome.isEmpty() &&
                    monthlyExpenses.isEmpty()
                ) {

                    AnalyticsEmptyState(
                        text =
                            "Add transactions across multiple months to see your financial trends."
                    )

                } else {

                    MonthlyIncomeExpenseChart(
                        monthlyIncome = monthlyIncome,
                        monthlyExpenses = monthlyExpenses
                    )
                }
            }
        }

        // ---------------------------------------------------------
        // TREND INSIGHT
        // ---------------------------------------------------------

        item {

            TrendInsightCard(
                monthlyIncome = monthlyIncome,
                monthlyExpenses = monthlyExpenses
            )
        }
    }
}


// =============================================================
// SUMMARY CARD
// =============================================================

@Composable
private fun AnalyticsSummaryCard(
    income: Long,
    expenses: Long,
    balance: Long
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "NET POSITION",
                style =
                    MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = formatAmount(balance),
                style =
                    MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                SummaryMetric(
                    label = "Income",
                    amount = income,
                    positive = true,
                    modifier = Modifier.weight(1f)
                )

                SummaryMetric(
                    label = "Expenses",
                    amount = expenses,
                    positive = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}


@Composable
private fun SummaryMetric(
    label: String,
    amount: Long,
    positive: Boolean,
    modifier: Modifier
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(
            alpha = 0.65f
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = label,
                style =
                    MaterialTheme.typography.labelSmall
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = formatAmount(amount),
                style =
                    MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color =
                    if (positive) {
                        Color(0xFF2E7D32)
                    } else {
                        MaterialTheme.colorScheme.error
                    }
            )
        }
    }
}


// =============================================================
// TOP SPENDING
// =============================================================

@Composable
private fun TopSpendingCard(
    category: String?,
    amount: Long
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.errorContainer,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text =
                        category
                            ?.take(1)
                            ?.uppercase()
                            ?: "—",
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Largest Spending Area",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(
                    text =
                        category ?: "No expenses yet",
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow =
                        TextOverflow.Ellipsis
                )
            }

            if (category != null) {

                Text(
                    text = formatAmount(amount),
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color =
                        MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


// =============================================================
// SECTION CARD
// =============================================================

@Composable
private fun AnalyticsSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            content()
        }
    }
}


// =============================================================
// DONUT CHART
// =============================================================

@Composable
private fun ExpenseDonutChart(
    items: List<CategoryTotal>
) {
    val sorted = items.sortedByDescending { it.total }

    val total = sorted.sumOf { it.total }

    if (total <= 0L) return

    val chartItems = sorted.take(6)

    val chartTotal = chartItems.sumOf { it.total }

    val remaining = maxOf(0L, total - chartTotal)

    val colors = listOf(
        Color(0xFFE57373),
        Color(0xFFFFB74D),
        Color(0xFF64B5F6),
        Color(0xFF9575CD),
        Color(0xFF4DB6AC),
        Color(0xFFA1887F)
    )

    val remainingColor =
        MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier.size(150.dp),
            contentAlignment = Alignment.Center
        ) {

            Canvas(
                modifier = Modifier.size(150.dp)
            ) {

                var startAngle = -90f

                chartItems.forEachIndexed { index, item ->

                    val sweep =
                        item.total.toFloat() /
                                total.toFloat() *
                                360f

                    drawArc(
                        color = colors[index % colors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 30f)
                    )

                    startAngle += sweep
                }

                if (remaining > 0L) {

                    val sweep =
                        remaining.toFloat() /
                                total.toFloat() *
                                360f

                    drawArc(
                        color = remainingColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 30f)
                    )
                }
            }

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = formatAmount(total),
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Total",
                    style =
                        MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(
            modifier = Modifier.width(18.dp)
        )

        Column(
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            chartItems.forEachIndexed { index, item ->

                val percentage =
                    item.total * 100 / total

                ChartLegendItem(
                    color =
                        colors[index % colors.size],
                    label = item.category,
                    percentage = percentage.toInt()
                )
            }
        }
    }
}

@Composable
private fun ChartLegendItem(
    color: Color,
    label: String,
    percentage: Int
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    color,
                    RoundedCornerShape(50.dp)
                )
        )

        Spacer(
            modifier = Modifier.width(7.dp)
        )

        Text(
            text = label,
            style =
                MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow =
                TextOverflow.Ellipsis,
            modifier = Modifier.width(82.dp)
        )

        Text(
            text = "$percentage%",
            style =
                MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}




// =============================================================
// CATEGORY BARS
// =============================================================

@Composable
private fun CategoryBars(
    items: List<CategoryTotal>,
    total: Long,
    positive: Boolean
) {

    val sorted =
        items.sortedByDescending { it.total }

    Column(
        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        sorted.forEach { item ->

            val percentage =
                if (total > 0L) {
                    item.total.toFloat() /
                            total.toFloat()
                } else {
                    0f
                }

            Column {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = item.category,
                        style =
                            MaterialTheme.typography.bodyMedium,
                        fontWeight =
                            FontWeight.Medium,
                        maxLines = 1,
                        overflow =
                            TextOverflow.Ellipsis,
                        modifier =
                            Modifier.weight(1f)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(8.dp)
                    )

                    Text(
                        text =
                            formatAmount(item.total),
                        style =
                            MaterialTheme.typography.bodyMedium,
                        fontWeight =
                            FontWeight.SemiBold,
                        color =
                            if (positive) {
                                Color(0xFF2E7D32)
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(
                            MaterialTheme
                                .colorScheme
                                .surfaceVariant,
                            RoundedCornerShape(50.dp)
                        )
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                percentage
                                    .coerceIn(0f, 1f)
                            )
                            .height(7.dp)
                            .background(
                                if (positive) {
                                    Color(0xFF4CAF50)
                                } else {
                                    MaterialTheme
                                        .colorScheme
                                        .error
                                },
                                RoundedCornerShape(50.dp)
                            )
                    )
                }
            }
        }
    }
}


// =============================================================
// MONTHLY INCOME VS EXPENSE CHART
// =============================================================

@Composable
private fun MonthlyIncomeExpenseChart(
    monthlyIncome: List<MonthlyTotal>,
    monthlyExpenses: List<MonthlyTotal>
) {

    /*
     * Combine months from both datasets.
     * Only the latest 6 months are displayed.
     */
    val months =
        (
                monthlyIncome.map { it.month } +
                        monthlyExpenses.map { it.month }
                )
            .distinct()
            .sorted()
            .takeLast(6)

    if (months.isEmpty()) {
        AnalyticsEmptyState(
            text = "Not enough data to show a trend yet."
        )
        return
    }

    val incomeMap =
        monthlyIncome.associateBy { it.month }

    val expenseMap =
        monthlyExpenses.associateBy { it.month }

    val maximum =
        months.maxOfOrNull { month ->

            maxOf(
                incomeMap[month]?.total ?: 0L,
                expenseMap[month]?.total ?: 0L
            )

        } ?: 1L

    /*
     * Legend
     */

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(18.dp)
    ) {

        TrendLegend(
            color = Color(0xFF4CAF50),
            label = "Income"
        )

        TrendLegend(
            color = MaterialTheme.colorScheme.error,
            label = "Expenses"
        )
    }

    Spacer(
        modifier = Modifier.height(18.dp)
    )

    /*
     * Chart
     */

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        horizontalArrangement =
            Arrangement.spacedBy(8.dp),
        verticalAlignment =
            Alignment.Bottom
    ) {

        months.forEach { month ->

            val income =
                incomeMap[month]?.total ?: 0L

            val expense =
                expenseMap[month]?.total ?: 0L

            val incomeFraction =
                if (maximum > 0L) {
                    income.toFloat() /
                            maximum.toFloat()
                } else {
                    0f
                }

            val expenseFraction =
                if (maximum > 0L) {
                    expense.toFloat() /
                            maximum.toFloat()
                } else {
                    0f
                }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {

                    // -------------------------------------------------
                    // INCOME BAR
                    // -------------------------------------------------

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {

                        if (income > 0L) {

                            Text(
                                text = formatCompactAmount(income),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(
                                    max(
                                        4.dp,
                                        105.dp * incomeFraction
                                    )
                                )
                                .background(
                                    Color(0xFF4CAF50),
                                    RoundedCornerShape(
                                        topStart = 6.dp,
                                        topEnd = 6.dp
                                    )
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    // -------------------------------------------------
                    // EXPENSE BAR
                    // -------------------------------------------------

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {

                        if (expense > 0L) {

                            Text(
                                text = formatCompactAmount(expense),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(
                                    max(
                                        4.dp,
                                        105.dp * expenseFraction
                                    )
                                )
                                .background(
                                    MaterialTheme.colorScheme.error,
                                    RoundedCornerShape(
                                        topStart = 6.dp,
                                        topEnd = 6.dp
                                    )
                                )
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                Text(
                    text = formatMonthLabel(month),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Spacer(
        modifier =
            Modifier.height(12.dp)
    )

    HorizontalDivider()

    Spacer(
        modifier =
            Modifier.height(10.dp)
    )

    Text(
        text =
            "Compare the height of the bars to see how income and spending change month to month.",
        style =
            MaterialTheme.typography.bodySmall,
        color =
            MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun TrendLegend(
    color: Color,
    label: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    color,
                    RoundedCornerShape(50.dp)
                )
        )

        Spacer(
            modifier =
                Modifier.width(6.dp)
        )

        Text(
            text = label,
            style =
                MaterialTheme.typography.labelMedium
        )
    }
}

private fun formatMonthLabel(
    month: String
): String {

    return when {

        month.length > 7 &&
                month[4] == '-' -> {

            month.substring(5)
        }

        else -> month
    }
}


// =============================================================
// TREND INSIGHT
// =============================================================

@Composable
private fun TrendInsightCard(
    monthlyIncome: List<MonthlyTotal>,
    monthlyExpenses: List<MonthlyTotal>
) {
    val latestIncome =
        monthlyIncome.lastOrNull()?.total ?: 0L

    val previousIncome =
        monthlyIncome
            .dropLast(1)
            .lastOrNull()
            ?.total ?: 0L

    val latestExpense =
        monthlyExpenses.lastOrNull()?.total ?: 0L

    val previousExpense =
        monthlyExpenses
            .dropLast(1)
            .lastOrNull()
            ?.total ?: 0L

    val hasIncomeTrend =
        monthlyIncome.size >= 2 &&
                previousIncome > 0L

    val hasExpenseTrend =
        monthlyExpenses.size >= 2 &&
                previousExpense > 0L

    val incomeChangePercent =
        if (hasIncomeTrend) {
            ((latestIncome - previousIncome)
                .toDouble() /
                    previousIncome.toDouble() *
                    100)
                .toInt()
        } else {
            0
        }

    val expenseChangePercent =
        if (hasExpenseTrend) {
            ((latestExpense - previousExpense)
                .toDouble() /
                    previousExpense.toDouble() *
                    100)
                .toInt()
        } else {
            0
        }

    val message: String
    val title: String

    when {

        !hasIncomeTrend && !hasExpenseTrend -> {
            title = "Keep tracking"
            message =
                "Add transactions across multiple months to unlock meaningful financial trends."
        }

        hasExpenseTrend &&
                expenseChangePercent > 0 -> {

            title = "Spending is rising"

            message =
                "Your spending is $expenseChangePercent% higher than the previous month. Keep an eye on your larger expenses."
        }

        hasExpenseTrend &&
                expenseChangePercent < 0 -> {

            title = "Spending is improving"

            message =
                "Your spending is ${-expenseChangePercent}% lower than the previous month. Nice progress."
        }

        hasIncomeTrend &&
                incomeChangePercent > 0 -> {

            title = "Income is growing"

            message =
                "Your income is $incomeChangePercent% higher than the previous month."
        }

        hasIncomeTrend &&
                incomeChangePercent < 0 -> {

            title = "Income is lower"

            message =
                "Your income is ${-incomeChangePercent}% lower than the previous month."
        }

        latestExpense > latestIncome &&
                latestIncome > 0L -> {

            title = "Spending exceeds income"

            message =
                "Your latest recorded monthly expenses are higher than your income."
        }

        else -> {

            title = "Financial trend"

            message =
                "Your finances are being tracked. Keep recording transactions to reveal stronger patterns."
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "↗",
                    style =
                        MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = "Trend Insight",
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = message,
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =============================================================
// EMPTY STATE
// =============================================================

@Composable
private fun AnalyticsEmptyState(
    text: String
) {

    Text(
        text = text,
        style =
            MaterialTheme.typography.bodyMedium,
        color =
            MaterialTheme.colorScheme.onSurfaceVariant
    )
}


// =============================================================
// FORMATTING
// =============================================================

private fun formatAmount(
    amountInPaise: Long
): String {

    return BigDecimal(amountInPaise)
        .movePointLeft(2)
        .setScale(2)
        .toPlainString()
        .let {
            "₹$it"
        }
}


private fun formatCompactAmount(
    amountInPaise: Long
): String {

    val amount =
        amountInPaise / 100.0

    return when {

        amount >= 10000000 ->
            "₹%.1fCr".format(
                Locale.getDefault(),
                amount / 10000000
            )

        amount >= 100000 ->
            "₹%.1fL".format(
                Locale.getDefault(),
                amount / 100000
            )

        amount >= 1000 ->
            "₹%.1fK".format(
                Locale.getDefault(),
                amount / 1000
            )

        else ->
            "₹%.0f".format(
                Locale.getDefault(),
                amount
            )
    }
}