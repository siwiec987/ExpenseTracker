package org.jakubsiwiec.expensetracker.models

import java.time.LocalDate
import java.util.UUID

data class Expense(
    val id: UUID = UUID.randomUUID(),
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: LocalDate,
    val note: String? = null
)

enum class ExpenseCategory(val label: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    BILLS("Bills"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health"),
    OTHER("Other")
}
