package com.example.fintrack.ui.insights

enum class FinancialInsightType {
    POSITIVE,
    WARNING,
    INFO
}

data class FinancialInsight(
    val title: String,
    val message: String,
    val type: FinancialInsightType
)