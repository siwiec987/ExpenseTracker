package org.jakubsiwiec.expensetracker.models

import java.time.LocalDate

data class ExpenseFilter(
    val nameQuery: String = "",
    val category: ExpenseCategory? = null,
    val minAmount: Double? = null,
    val maxAmount: Double? = null,
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null
)
