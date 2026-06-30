package org.jakubsiwiec.expensetracker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.jakubsiwiec.expensetracker.models.Expense
import org.jakubsiwiec.expensetracker.models.ExpenseCategory
import org.jakubsiwiec.expensetracker.models.ExpenseFilter
import org.jakubsiwiec.expensetracker.models.ExpenseSortOption
import java.time.LocalDate
import java.util.UUID

class ExpenseViewModel(
    private val manager: ExpenseManager = ExpenseManager(),
    private val storage: ExpenseStorage = ExpenseStorage()
) {
    private val storedData = storage.loadData()

    private val expenses = mutableStateListOf<Expense>().apply {
        addAll(storedData.expenses)
    }

    var filter by mutableStateOf(ExpenseFilter())
        private set

    var sortOption by mutableStateOf(ExpenseSortOption.DATE_DESC)
        private set

    var formError by mutableStateOf<String?>(null)
        private set

    var monthlyBudget by mutableStateOf(storedData.monthlyBudget)
        private set

    var budgetError by mutableStateOf<String?>(null)
        private set

    val categories: List<ExpenseCategory>
        get() = ExpenseCategory.entries

    val visibleExpenses: List<Expense>
        get() = manager.applyFilterAndSort(expenses, filter, sortOption)

    val totalAmount: Double
        get() = expenses.sumOf { it.amount }

    val currentMonthSpent: Double
        get() {
            val today = LocalDate.now()
            return expenses
                .filter { it.date.year == today.year && it.date.month == today.month }
                .sumOf { it.amount }
        }

    fun addExpense(
        title: String,
        amountText: String,
        category: ExpenseCategory,
        dateText: String,
        note: String
    ): Boolean {
        return when (val result = manager.validate(title, amountText, category, dateText)) {
            is ValidationResult.Invalid -> {
                formError = result.message
                false
            }

            is ValidationResult.Valid -> {
                expenses.add(
                    manager.createExpense(
                        title = result.title,
                        amount = result.amount,
                        category = result.category,
                        date = result.date,
                        note = note
                    )
                )
                saveExpenses()
                formError = null
                true
            }
        }
    }

    fun updateExpense(
        id: UUID,
        title: String,
        amountText: String,
        category: ExpenseCategory,
        dateText: String,
        note: String
    ): Boolean {
        return when (val result = manager.validate(title, amountText, category, dateText)) {
            is ValidationResult.Invalid -> {
                formError = result.message
                false
            }

            is ValidationResult.Valid -> {
                val index = expenses.indexOfFirst { it.id == id }
                if (index >= 0) {
                    expenses[index] = manager.updateExpense(
                        id = id,
                        title = result.title,
                        amount = result.amount,
                        category = result.category,
                        date = result.date,
                        note = note
                    )
                    saveExpenses()
                }
                formError = null
                true
            }
        }
    }

    fun deleteExpense(id: UUID) {
        if (expenses.removeAll { it.id == id }) {
            saveExpenses()
        }
    }

    fun updateMonthlyBudget(amountText: String): Boolean {
        val normalized = amountText.trim().replace(',', '.')
        if (normalized.isBlank()) {
            monthlyBudget = null
            budgetError = null
            saveExpenses()
            return true
        }

        val amount = normalized.toDoubleOrNull()
            ?: return setBudgetError("Budget must be a valid number.")
        if (amount <= 0.0) {
            return setBudgetError("Budget must be greater than 0.")
        }

        monthlyBudget = amount
        budgetError = null
        saveExpenses()
        return true
    }

    fun updateNameFilter(value: String) {
        filter = filter.copy(nameQuery = value)
    }

    fun updateCategoryFilter(value: ExpenseCategory?) {
        filter = filter.copy(category = value)
    }

    fun updateMinAmountFilter(value: String) {
        filter = filter.copy(minAmount = value.replace(',', '.').toDoubleOrNull())
    }

    fun updateMaxAmountFilter(value: String) {
        filter = filter.copy(maxAmount = value.replace(',', '.').toDoubleOrNull())
    }

    fun updateDateFromFilter(value: String) {
        filter = filter.copy(dateFrom = value.toLocalDateOrNull())
    }

    fun updateDateToFilter(value: String) {
        filter = filter.copy(dateTo = value.toLocalDateOrNull())
    }

    fun updateSortOption(value: ExpenseSortOption) {
        sortOption = value
    }

    fun clearFilters() {
        filter = ExpenseFilter()
    }

    private fun String.toLocalDateOrNull() = try {
        if (isBlank()) null else LocalDate.parse(trim())
    } catch (_: Exception) {
        null
    }

    private fun saveExpenses() {
        storage.saveData(expenses, monthlyBudget)
    }

    private fun setBudgetError(message: String): Boolean {
        budgetError = message
        return false
    }
}