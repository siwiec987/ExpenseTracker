package org.jakubsiwiec.expensetracker

import org.jakubsiwiec.expensetracker.models.Expense
import org.jakubsiwiec.expensetracker.models.ExpenseCategory
import org.jakubsiwiec.expensetracker.models.ExpenseFilter
import org.jakubsiwiec.expensetracker.models.ExpenseSortOption
import java.time.LocalDate
import java.util.UUID

class ExpenseManager {
    fun validate(
        title: String,
        amountText: String,
        category: ExpenseCategory,
        dateText: String
    ): ValidationResult {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isBlank()) {
            return ValidationResult.Invalid("Expense name cannot be empty.")
        }

        val amount = amountText.replace(',', '.').toDoubleOrNull()
            ?: return ValidationResult.Invalid("Amount must be a valid number.")
        if (amount <= 0.0) {
            return ValidationResult.Invalid("Amount must be greater than 0.")
        }

        val date = try {
            LocalDate.parse(dateText.trim())
        } catch (_: Exception) {
            return ValidationResult.Invalid("Date must use the YYYY-MM-DD format.")
        }

        return ValidationResult.Valid(
            title = trimmedTitle,
            amount = amount,
            category = category,
            date = date
        )
    }

    fun createExpense(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        date: LocalDate,
        note: String
    ): Expense = Expense(
        title = title,
        amount = amount,
        category = category,
        date = date,
        note = note.trim().takeIf { it.isNotBlank() }
    )

    fun updateExpense(
        id: UUID,
        title: String,
        amount: Double,
        category: ExpenseCategory,
        date: LocalDate,
        note: String
    ): Expense = Expense(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        note = note.trim().takeIf { it.isNotBlank() }
    )

    fun applyFilterAndSort(
        expenses: List<Expense>,
        filter: ExpenseFilter,
        sortOption: ExpenseSortOption
    ): List<Expense> {
        val filtered = expenses.filter { expense ->
            val matchesName = filter.nameQuery.isBlank() ||
                expense.title.contains(filter.nameQuery.trim(), ignoreCase = true)
            val matchesCategory = filter.category?.let { expense.category == it } ?: true
            val matchesMinAmount = filter.minAmount?.let { expense.amount >= it } ?: true
            val matchesMaxAmount = filter.maxAmount?.let { expense.amount <= it } ?: true
            val matchesDateFrom = filter.dateFrom?.let { !expense.date.isBefore(it) } ?: true
            val matchesDateTo = filter.dateTo?.let { !expense.date.isAfter(it) } ?: true

            matchesName &&
                matchesCategory &&
                matchesMinAmount &&
                matchesMaxAmount &&
                matchesDateFrom &&
                matchesDateTo
        }

        return when (sortOption) {
            ExpenseSortOption.DATE_DESC -> filtered.sortedByDescending { it.date }
            ExpenseSortOption.DATE_ASC -> filtered.sortedBy { it.date }
            ExpenseSortOption.NAME_ASC -> filtered.sortedBy { it.title.lowercase() }
            ExpenseSortOption.NAME_DESC -> filtered.sortedByDescending { it.title.lowercase() }
            ExpenseSortOption.AMOUNT_DESC -> filtered.sortedByDescending { it.amount }
            ExpenseSortOption.AMOUNT_ASC -> filtered.sortedBy { it.amount }
        }
    }
}

sealed class ValidationResult {
    data class Valid(
        val title: String,
        val amount: Double,
        val category: ExpenseCategory,
        val date: LocalDate
    ) : ValidationResult()

    data class Invalid(val message: String) : ValidationResult()
}
