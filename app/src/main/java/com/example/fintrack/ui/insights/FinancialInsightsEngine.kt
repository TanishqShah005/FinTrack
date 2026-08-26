package com.example.fintrack.ui.insights

import com.example.fintrack.data.local.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
                    title = "Start your financial journey",
                    message =
                        "Add your first income or expense to start receiving personalized financial insights.",
                    type = FinancialInsightType.INFO
                )
            )
        }

        val insights = mutableListOf<FinancialInsight>()

        /*
         * ---------------------------------------------------------
         * SPENDING VS INCOME
         * ---------------------------------------------------------
         */

        if (currentMonthIncome > 0L) {

            val spendingPercentage =
                (
                        currentMonthExpenses.toDouble() /
                                currentMonthIncome.toDouble()
                                * 100
                        ).toInt()

            when {

                spendingPercentage >= 100 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Spending exceeds income",
                            message =
                                "Your expenses have reached or exceeded your income this month. Consider reviewing your largest spending areas.",
                            type = FinancialInsightType.WARNING
                        )
                    )
                }

                spendingPercentage >= 80 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Most income is already spent",
                            message =
                                "You've used $spendingPercentage% of this month's income. Keep an eye on upcoming expenses.",
                            type = FinancialInsightType.WARNING
                        )
                    )
                }

                spendingPercentage <= 50 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Healthy spending level",
                            message =
                                "You're currently using only $spendingPercentage% of your income for expenses this month.",
                            type = FinancialInsightType.POSITIVE
                        )
                    )
                }
            }
        }

        /*
         * ---------------------------------------------------------
         * SAVINGS
         * ---------------------------------------------------------
         */

        if (currentMonthIncome > 0L &&
            currentMonthBalance > 0L
        ) {

            val savingsPercentage =
                (
                        currentMonthBalance.toDouble() /
                                currentMonthIncome.toDouble()
                                * 100
                        ).toInt()

            if (savingsPercentage >= 20) {

                insights.add(
                    FinancialInsight(
                        title = "Good savings progress",
                        message =
                            "You've retained approximately $savingsPercentage% of your income this month.",
                        type = FinancialInsightType.POSITIVE
                    )
                )
            }
        }

        /*
         * ---------------------------------------------------------
         * LARGEST EXPENSE CATEGORY
         * ---------------------------------------------------------
         */

        val currentMonthExpensesByCategory =
            transactions
                .filter {
                    it.type != "INCOME" &&
                            isCurrentMonth(it.date)
                }
                .groupBy {
                    it.category
                }
                .mapValues { (_, categoryTransactions) ->
                    categoryTransactions.sumOf {
                        it.amount
                    }
                }

        val largestCategory =
            currentMonthExpensesByCategory
                .maxByOrNull {
                    it.value
                }

        if (largestCategory != null) {

            val categoryName =
                largestCategory.key

            val categoryAmount =
                largestCategory.value

            if (currentMonthExpenses > 0L) {

                val categoryPercentage =
                    (
                            categoryAmount.toDouble() /
                                    currentMonthExpenses.toDouble()
                                    * 100
                            ).toInt()

                insights.add(
                    FinancialInsight(
                        title = "Largest spending area",
                        message =
                            "$categoryName accounts for approximately $categoryPercentage% of your expenses this month.",
                        type = FinancialInsightType.INFO
                    )
                )
            }
        }

        /*
         * ---------------------------------------------------------
         * MONTH-TO-MONTH SPENDING TREND
         * ---------------------------------------------------------
         */

        val currentMonthKey =
            getMonthKey(
                System.currentTimeMillis()
            )

        val previousMonthKey =
            getPreviousMonthKey()

        val currentMonthExpenseTotal =
            transactions
                .filter {
                    it.type != "INCOME" &&
                            getMonthKey(it.date) == currentMonthKey
                }
                .sumOf {
                    it.amount
                }

        val previousMonthExpenseTotal =
            transactions
                .filter {
                    it.type != "INCOME" &&
                            getMonthKey(it.date) == previousMonthKey
                }
                .sumOf {
                    it.amount
                }

        if (previousMonthExpenseTotal > 0L) {

            val changePercentage =
                (
                        (
                                currentMonthExpenseTotal -
                                        previousMonthExpenseTotal
                                ).toDouble() /
                                previousMonthExpenseTotal.toDouble()
                                * 100
                        ).toInt()

            when {

                changePercentage >= 20 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Spending is rising",
                            message =
                                "Your spending is $changePercentage% higher than last month.",
                            type = FinancialInsightType.WARNING
                        )
                    )
                }

                changePercentage <= -20 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Spending is improving",
                            message =
                                "Your spending is ${-changePercentage}% lower than last month. Nice progress.",
                            type = FinancialInsightType.POSITIVE
                        )
                    )
                }
            }
        }

        /*
         * ---------------------------------------------------------
         * MONTH-TO-MONTH INCOME TREND
         * ---------------------------------------------------------
         */

        val currentMonthIncomeTotal =
            transactions
                .filter {
                    it.type == "INCOME" &&
                            getMonthKey(it.date) == currentMonthKey
                }
                .sumOf {
                    it.amount
                }

        val previousMonthIncomeTotal =
            transactions
                .filter {
                    it.type == "INCOME" &&
                            getMonthKey(it.date) == previousMonthKey
                }
                .sumOf {
                    it.amount
                }

        if (previousMonthIncomeTotal > 0L) {

            val incomeChangePercentage =
                (
                        (
                                currentMonthIncomeTotal -
                                        previousMonthIncomeTotal
                                ).toDouble() /
                                previousMonthIncomeTotal.toDouble()
                                * 100
                        ).toInt()

            when {

                incomeChangePercentage >= 20 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Income is growing",
                            message =
                                "Your income is $incomeChangePercentage% higher than last month.",
                            type = FinancialInsightType.POSITIVE
                        )
                    )
                }

                incomeChangePercentage <= -20 -> {

                    insights.add(
                        FinancialInsight(
                            title = "Income has decreased",
                            message =
                                "Your income is ${-incomeChangePercentage}% lower than last month.",
                            type = FinancialInsightType.WARNING
                        )
                    )
                }
            }
        }

        /*
         * ---------------------------------------------------------
         * FALLBACK
         * ---------------------------------------------------------
         */

        if (insights.isEmpty()) {

            insights.add(
                FinancialInsight(
                    title = "Keep tracking",
                    message =
                        "Continue recording your transactions. FinTrack will reveal more meaningful patterns as your history grows.",
                    type = FinancialInsightType.INFO
                )
            )
        }

        /*
         * ---------------------------------------------------------
         * LIMIT RESULTS
         *
         * Don't overwhelm the user.
         * ---------------------------------------------------------
         */

        return prioritizeInsights(insights)
            .take(3)
    }


    private fun prioritizeInsights(
        insights: List<FinancialInsight>
    ): List<FinancialInsight> {

        val priority =
            mapOf(
                FinancialInsightType.WARNING to 0,
                FinancialInsightType.POSITIVE to 1,
                FinancialInsightType.INFO to 2
            )

        return insights.sortedBy {
            priority[it.type] ?: 3
        }
    }


    private fun isCurrentMonth(
        timestamp: Long
    ): Boolean {

        return getMonthKey(timestamp) ==
                getMonthKey(
                    System.currentTimeMillis()
                )
    }


    private fun getMonthKey(
        timestamp: Long
    ): String {

        return SimpleDateFormat(
            "yyyy-MM",
            Locale.getDefault()
        ).format(
            Date(timestamp)
        )
    }


    private fun getPreviousMonthKey(): String {

        val calendar =
            Calendar.getInstance()

        calendar.add(
            Calendar.MONTH,
            -1
        )

        return getMonthKey(
            calendar.timeInMillis
        )
    }
}