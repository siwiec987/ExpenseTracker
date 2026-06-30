package org.jakubsiwiec.expensetracker

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import org.jakubsiwiec.expensetracker.models.Expense
import org.jakubsiwiec.expensetracker.models.ExpenseCategory
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.util.UUID

class ExpenseStorage(
    private val filePath: Path = Path.of("expenses.json")
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun loadData(): ExpenseAppData {
        if (!Files.exists(filePath)) {
            return ExpenseAppData()
        }

        return runCatching {
            val content = Files.readString(filePath)
            when (val root = json.parseToJsonElement(content)) {
                is JsonArray -> ExpenseAppData(
                    expenses = json.decodeFromJsonElement<List<ExpenseDto>>(root).mapNotNull { it.toExpenseOrNull() }
                )

                is JsonObject -> {
                    val data = json.decodeFromJsonElement<ExpenseAppDataDto>(root)
                    ExpenseAppData(
                        expenses = data.expenses.mapNotNull { it.toExpenseOrNull() },
                        monthlyBudget = data.monthlyBudget?.takeIf { it > 0.0 }
                    )
                }

                else -> ExpenseAppData()
            }
        }.getOrDefault(ExpenseAppData())
    }

    fun saveData(expenses: List<Expense>, monthlyBudget: Double?) {
        runCatching {
            val parent = filePath.parent
            if (parent != null) {
                Files.createDirectories(parent)
            }

            val content = json.encodeToString(
                ExpenseAppDataDto(
                    monthlyBudget = monthlyBudget,
                    expenses = expenses.map { it.toDto() }
                )
            )
            Files.writeString(filePath, content)
        }
    }
}

data class ExpenseAppData(
    val expenses: List<Expense> = emptyList(),
    val monthlyBudget: Double? = null
)

@Serializable
private data class ExpenseAppDataDto(
    val monthlyBudget: Double? = null,
    val expenses: List<ExpenseDto> = emptyList()
)

@Serializable
private data class ExpenseDto(
    val id: String,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: String,
    val note: String? = null
)

private fun Expense.toDto(): ExpenseDto = ExpenseDto(
    id = id.toString(),
    title = title,
    amount = amount,
    category = category,
    date = date.toString(),
    note = note
)

private fun ExpenseDto.toExpenseOrNull(): Expense? {
    return runCatching {
        Expense(
            id = UUID.fromString(id),
            title = title,
            amount = amount,
            category = category,
            date = LocalDate.parse(date),
            note = note
        )
    }.getOrNull()
}
