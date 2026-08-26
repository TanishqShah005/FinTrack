package com.example.fintrack.ui.insights

import com.example.fintrack.data.local.TransactionEntity
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object FinancialInsightsEngine {

    fun generateInsights(
        transactions: List<TransactionEntity>,
        currentMonthIncome: Long,
        currentMonthExpenses: Long,
        currentMonthBalance: Long
    ): List<FinancialInsight> {

        if (transactions.isEmpty()) {
            return listOf(
                FinancialInsight(
                    type = FinancialInsightType.INFO,
                    title = "Start building your financial picture",
                    message = "Add a few transactions and FinTrack will begin detecting spending patterns, trends and unusual activity.",
                    priority = 20
                )
            )
        }

        val currentMonthTransactions =
            transactions.filter {
                isInCurrentMonth(it.date)
            }

        val previousMonthTransactions =
            transactions.filter {
                isInPreviousMonth(it.date)
            }

        val currentExpenses =
            currentMonthTransactions.filter {
                it.type == "EXPENSE"
            }

        val previousExpenses =
            previousMonthTransactions.filter {
                it.type == "EXPENSE"
            }

        val insights = mutableListOf<FinancialInsight>()


        /*
         * ========================================================
         * 1. SAVINGS POSITION
         * ========================================================
         */

        if (currentMonthIncome > 0L) {

            val savingsRate =
                (
                        currentMonthBalance.toDouble() /
                                currentMonthIncome.toDouble()
                        ) * 100.0

            when {

                savingsRate >= 50.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.POSITIVE,
                        title = "Strong savings position",
                        message =
                            "You are retaining about ${savingsRate.roundToInt()}% of this month's income. Your spending is currently well below your income.",
                        priority = 90
                    )
                }

                savingsRate >= 20.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.POSITIVE,
                        title = "Healthy savings position",
                        message =
                            "You are retaining about ${savingsRate.roundToInt()}% of this month's income. Maintaining this balance can strengthen your financial cushion.",
                        priority = 82
                    )
                }

                savingsRate >= 10.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.INFO,
                        title = "Moderate savings position",
                        message =
                            "About ${savingsRate.roundToInt()}% of this month's income remains after expenses. There is room to gradually improve your savings rate.",
                        priority = 70
                    )
                }

                savingsRate >= 0.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.WARNING,
                        title = "Limited savings this month",
                        message =
                            "Only about ${savingsRate.roundToInt()}% of your income remains after expenses. Reviewing discretionary spending could improve your savings position.",
                        priority = 88
                    )
                }

                else -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.WARNING,
                        title = "Spending exceeds income",
                        message =
                            "Your expenses are ${formatAmount(abs(currentMonthBalance))} higher than your income this month. Reducing discretionary spending could help restore a positive balance.",
                        priority = 120
                    )
                }
            }
        }


        /*
         * ========================================================
         * 2. SPENDING CONCENTRATION
         * ========================================================
         */

        val categoryTotals =
            currentExpenses
                .groupBy {
                    it.category
                }
                .mapValues { (_, items) ->
                    items.sumOf {
                        it.amount
                    }
                }
                .toList()
                .sortedByDescending {
                    it.second
                }

        if (
            categoryTotals.isNotEmpty() &&
            currentMonthExpenses > 0L
        ) {

            val topCategory =
                categoryTotals.first()

            val topPercentage =
                (
                        topCategory.second.toDouble() /
                                currentMonthExpenses.toDouble()
                        ) * 100.0

            if (topPercentage >= 40.0) {

                insights += FinancialInsight(
                    type = FinancialInsightType.INFO,
                    title = "Spending is concentrated",
                    message =
                        "${topCategory.first} accounts for about ${topPercentage.roundToInt()}% of this month's spending. This category has the biggest influence on your overall expenses.",
                    priority = 84
                )
            }

            if (categoryTotals.size >= 2) {

                val topTwoAmount =
                    categoryTotals
                        .take(2)
                        .sumOf {
                            it.second
                        }

                val topTwoPercentage =
                    (
                            topTwoAmount.toDouble() /
                                    currentMonthExpenses.toDouble()
                            ) * 100.0

                if (topTwoPercentage >= 65.0) {

                    insights += FinancialInsight(
                        type = FinancialInsightType.INFO,
                        title = "Two categories dominate spending",
                        message =
                            "${categoryTotals[0].first} and ${categoryTotals[1].first} together account for about ${topTwoPercentage.roundToInt()}% of your spending. These are the most important categories to review.",
                        priority = 80
                    )
                }
            }
        }


        /*
         * ========================================================
         * 3. UNUSUALLY LARGE EXPENSE
         * ========================================================
         */

        if (currentExpenses.size >= 3) {

            val amounts =
                currentExpenses.map {
                    it.amount
                }.sorted()

            val median =
                if (amounts.size % 2 == 0) {

                    (
                            amounts[
                                amounts.size / 2 - 1
                            ] +
                                    amounts[
                                        amounts.size / 2
                                    ]
                            ) / 2.0

                } else {

                    amounts[
                        amounts.size / 2
                    ].toDouble()
                }

            if (median > 0.0) {

                val largestExpense =
                    currentExpenses.maxByOrNull {
                        it.amount
                    }

                if (largestExpense != null) {

                    val multiple =
                        largestExpense.amount.toDouble() /
                                median

                    when {

                        multiple >= 3.0 -> {

                            insights += FinancialInsight(
                                type = FinancialInsightType.WARNING,
                                title = "Unusually large expense",
                                message =
                                    "${largestExpense.category} at ${formatAmount(largestExpense.amount)} is about ${multiple.roundToInt()}× your typical expense this month. Check whether this was a one-time purchase.",
                                priority = 105
                            )
                        }

                        multiple >= 2.0 -> {

                            insights += FinancialInsight(
                                type = FinancialInsightType.INFO,
                                title = "Large expense detected",
                                message =
                                    "${largestExpense.category} at ${formatAmount(largestExpense.amount)} is about ${multiple.roundToInt()}× your typical expense this month.",
                                priority = 72
                            )
                        }
                    }
                }
            }
        }


        /*
         * ========================================================
         * 4. SPENDING TREND
         * ========================================================
         */

        val previousExpenseTotal =
            previousExpenses.sumOf {
                it.amount
            }

        if (previousExpenseTotal > 0L) {

            val change =
                (
                        (
                                currentMonthExpenses -
                                        previousExpenseTotal
                                ).toDouble() /
                                previousExpenseTotal.toDouble()
                        ) * 100.0

            when {

                change >= 30.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.WARNING,
                        title = "Spending is rising sharply",
                        message =
                            "Your expenses are up about ${change.roundToInt()}% compared with last month. Review your largest categories to identify what changed.",
                        priority = 110
                    )
                }

                change >= 15.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.WARNING,
                        title = "Spending is increasing",
                        message =
                            "Your expenses are up about ${change.roundToInt()}% compared with last month. Keeping discretionary spending under control may help.",
                        priority = 92
                    )
                }

                change <= -30.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.POSITIVE,
                        title = "Spending improved significantly",
                        message =
                            "Your expenses are down about ${abs(change).roundToInt()}% compared with last month. That is a meaningful improvement in spending control.",
                        priority = 100
                    )
                }

                change <= -15.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.POSITIVE,
                        title = "Spending is improving",
                        message =
                            "Your expenses are down about ${abs(change).roundToInt()}% compared with last month. Your spending trend is moving in a positive direction.",
                        priority = 88
                    )
                }
            }
        }


        /*
         * ========================================================
         * 5. INCOME TREND
         * ========================================================
         */

        val currentIncomeTotal =
            currentMonthTransactions
                .filter {
                    it.type == "INCOME"
                }
                .sumOf {
                    it.amount
                }

        val previousIncomeTotal =
            previousMonthTransactions
                .filter {
                    it.type == "INCOME"
                }
                .sumOf {
                    it.amount
                }

        if (previousIncomeTotal > 0L) {

            val incomeChange =
                (
                        (
                                currentIncomeTotal -
                                        previousIncomeTotal
                                ).toDouble() /
                                previousIncomeTotal.toDouble()
                        ) * 100.0

            when {

                incomeChange >= 20.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.POSITIVE,
                        title = "Income increased",
                        message =
                            "Your income is up about ${incomeChange.roundToInt()}% compared with last month. Consider directing part of the increase toward savings.",
                        priority = 86
                    )
                }

                incomeChange <= -20.0 -> {

                    insights += FinancialInsight(
                        type = FinancialInsightType.WARNING,
                        title = "Income decreased",
                        message =
                            "Your income is down about ${abs(incomeChange).roundToInt()}% compared with last month. Keeping discretionary spending controlled may help.",
                        priority = 94
                    )
                }
            }
        }


        /*
         * ========================================================
         * 6. CATEGORY BEHAVIOR
         * ========================================================
         */

        val previousCategoryTotals =
            previousExpenses
                .groupBy {
                    it.category
                }
                .mapValues { (_, items) ->
                    items.sumOf {
                        it.amount
                    }
                }

        val categoryChanges =
            categoryTotals.mapNotNull { (category, currentAmount) ->

                val previousAmount =
                    previousCategoryTotals[
                        category
                    ]

                if (
                    previousAmount != null &&
                    previousAmount > 0L
                ) {

                    val change =
                        (
                                (
                                        currentAmount -
                                                previousAmount
                                        ).toDouble() /
                                        previousAmount.toDouble()
                                ) * 100.0

                    Triple(
                        category,
                        currentAmount,
                        change
                    )

                } else {

                    null
                }
            }


        val largestCategoryIncrease =
            categoryChanges
                .filter {
                    it.third >= 30.0
                }
                .maxByOrNull {
                    it.third
                }

        if (largestCategoryIncrease != null) {

            val category =
                largestCategoryIncrease.first

            val change =
                largestCategoryIncrease.third

            insights += FinancialInsight(
                type = FinancialInsightType.WARNING,
                title = "$category spending increased",
                message =
                    "Your $category expenses are up about ${change.roundToInt()}% compared with last month. This category is worth reviewing.",
                priority = 98
            )
        }


        val largestCategoryDecrease =
            categoryChanges
                .filter {
                    it.third <= -30.0
                }
                .minByOrNull {
                    it.third
                }

        if (largestCategoryDecrease != null) {

            val category =
                largestCategoryDecrease.first

            val change =
                abs(
                    largestCategoryDecrease.third
                )

            insights += FinancialInsight(
                type = FinancialInsightType.POSITIVE,
                title = "$category spending improved",
                message =
                    "Your $category expenses are down about ${change.roundToInt()}% compared with last month.",
                priority = 76
            )
        }


        /*
         * ========================================================
         * 7. FREQUENT SMALL EXPENSES
         * ========================================================
         */

        if (currentExpenses.size >= 8) {

            val averageExpense =
                currentExpenses
                    .map {
                        it.amount
                    }
                    .average()

            if (averageExpense > 0.0) {

                val smallExpenses =
                    currentExpenses.filter {
                        it.amount <
                                averageExpense * 0.5
                    }

                if (smallExpenses.size >= 5) {

                    val smallExpenseTotal =
                        smallExpenses.sumOf {
                            it.amount
                        }

                    insights += FinancialInsight(
                        type = FinancialInsightType.INFO,
                        title = "Small expenses are adding up",
                        message =
                            "${smallExpenses.size} smaller purchases together account for ${formatAmount(smallExpenseTotal)} this month. Individually they may seem minor, but together they can have a noticeable impact.",
                        priority = 68
                    )
                }
            }
        }


        /*
         * ========================================================
         * 8. CATEGORY DIVERSIFICATION
         * ========================================================
         */

        if (
            currentMonthExpenses > 0L &&
            categoryTotals.size >= 4
        ) {

            val topCategoryAmount =
                categoryTotals.first().second

            val topPercentage =
                (
                        topCategoryAmount.toDouble() /
                                currentMonthExpenses.toDouble()
                        ) * 100.0

            if (topPercentage < 30.0) {

                insights += FinancialInsight(
                    type = FinancialInsightType.POSITIVE,
                    title = "Spending is well distributed",
                    message =
                        "No single category dominates your expenses. Your spending is currently spread across several categories.",
                    priority = 62
                )
            }
        }


        /*
         * ========================================================
         * FALLBACK
         * ========================================================
         */

        if (insights.isEmpty()) {

            insights += FinancialInsight(
                type = FinancialInsightType.INFO,
                title = "Your finances look steady",
                message =
                    "No major spending changes or unusual patterns were detected. Keep tracking transactions to build a clearer financial history.",
                priority = 30
            )
        }


        /*
         * ========================================================
         * FINAL RANKING
         *
         * Generate many candidates, then select the strongest
         * five.
         * ========================================================
         */

        return insights
            .distinctBy {
                it.title
            }
            .sortedByDescending {
                it.priority
            }
            .take(5)
    }


    /*
     * ============================================================
     * DATE HELPERS
     * ============================================================
     */

    private fun isInCurrentMonth(
        timestamp: Long
    ): Boolean {

        val now =
            Calendar.getInstance()

        val date =
            Calendar.getInstance().apply {
                timeInMillis = timestamp
            }

        return now.get(
            Calendar.YEAR
        ) == date.get(
            Calendar.YEAR
        ) &&
                now.get(
                    Calendar.MONTH
                ) == date.get(
            Calendar.MONTH
        )
    }


    private fun isInPreviousMonth(
        timestamp: Long
    ): Boolean {

        val previous =
            Calendar.getInstance().apply {
                add(
                    Calendar.MONTH,
                    -1
                )
            }

        val date =
            Calendar.getInstance().apply {
                timeInMillis = timestamp
            }

        return previous.get(
            Calendar.YEAR
        ) == date.get(
            Calendar.YEAR
        ) &&
                previous.get(
                    Calendar.MONTH
                ) == date.get(
            Calendar.MONTH
        )
    }


    /*
     * ============================================================
     * AMOUNT FORMAT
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
}