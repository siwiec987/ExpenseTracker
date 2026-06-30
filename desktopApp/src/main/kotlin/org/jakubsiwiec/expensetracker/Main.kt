package org.jakubsiwiec.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import org.jakubsiwiec.expensetracker.models.Expense
import org.jakubsiwiec.expensetracker.models.ExpenseCategory
import org.jakubsiwiec.expensetracker.models.ExpenseSortOption
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private val AppBackground = Color(0xFFF4F6F8)
private val Primary = Color(0xFF156C68)
private val Accent = Color(0xFFB85C38)
private val TextMuted = Color(0xFF667085)
private val Danger = Color(0xFFB42318)
private val CardShape = RoundedCornerShape(15.dp)
private val DateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Expense Tracker",
        state = WindowState(size = DpSize(1200.dp, 800.dp))
    ) {
        ExpenseTrackerApp()
    }
}

@Composable
@Preview
fun ExpenseTrackerApp() {
    val viewModel = remember { ExpenseViewModel() }
    var editedExpense by remember { mutableStateOf<Expense?>(null) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Primary,
            secondary = Accent,
            background = AppBackground,
            surface = Color.White,
            error = Danger
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = AppBackground) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                val wideLayout = maxWidth >= 940.dp

                if (wideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        LeftPanel(
                            viewModel = viewModel,
                            editedExpense = editedExpense,
                            onFinishedEditing = { editedExpense = null },
                            scrollContent = true,
                            modifier = Modifier
                                .width(360.dp)
                                .fillMaxHeight()
                        )
                        ExpenseListPanel(
                            viewModel = viewModel,
                            onEdit = { editedExpense = it },
                            scrollList = true,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        LeftPanel(
                            viewModel = viewModel,
                            editedExpense = editedExpense,
                            onFinishedEditing = { editedExpense = null },
                            scrollContent = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ExpenseListPanel(
                            viewModel = viewModel,
                            onEdit = { editedExpense = it },
                            scrollList = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeftPanel(
    viewModel: ExpenseViewModel,
    editedExpense: Expense?,
    onFinishedEditing: () -> Unit,
    scrollContent: Boolean,
    modifier: Modifier = Modifier
) {
    val panelModifier = if (scrollContent) {
        modifier.verticalScroll(rememberScrollState())
    } else {
        modifier
    }

    Column(modifier = panelModifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Header()
        TotalSection(total = viewModel.totalAmount)
        BudgetSection(viewModel = viewModel)
        ExpenseForm(
            viewModel = viewModel,
            editedExpense = editedExpense,
            onFinishedEditing = onFinishedEditing
        )
    }
}

@Composable
private fun Header() {
    Column {
        Text(
            text = "Expense Tracker",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2939)
        )
        Text(
            text = "Track expenses, filter history, and edit entries quickly.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}

@Composable
private fun TotalSection(total: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF102A43))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Total expenses", color = Color(0xFFD9E2EC), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = formatMoney(total),
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BudgetSection(viewModel: ExpenseViewModel) {
    var budgetText by remember { mutableStateOf(viewModel.monthlyBudget?.toString().orEmpty()) }
    var isEditingBudget by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.monthlyBudget) {
        if (!isEditingBudget) {
            budgetText = viewModel.monthlyBudget?.toString().orEmpty()
        }
    }

    val budget = viewModel.monthlyBudget
    val spent = viewModel.currentMonthSpent
    val isOverBudget = budget != null && spent > budget
    val progress = if (budget == null) {
        0f
    } else {
        (spent / budget).coerceIn(0.0, 1.0).toFloat()
    }
    val budgetDescription = when {
        viewModel.budgetError != null -> viewModel.budgetError.orEmpty()
        budget == null -> "No monthly budget set."
        isOverBudget -> "Budget exceeded: spent ${formatMoney(spent)} of ${formatMoney(budget)}."
        else -> "Spent: ${formatMoney(spent)} of ${formatMoney(budget)}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Monthly budget",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (isEditingBudget) {
                    TextButton(
                        onClick = {
                            if (viewModel.updateMonthlyBudget(budgetText)) {
                                isEditingBudget = false
                            }
                        }
                    ) {
                        Text("Save")
                    }
                    TextButton(
                        onClick = {
                            budgetText = viewModel.monthlyBudget?.toString().orEmpty()
                            isEditingBudget = false
                        }
                    ) {
                        Text("Cancel")
                    }
                } else {
                    TextButton(
                        onClick = {
                            budgetText = viewModel.monthlyBudget?.toString().orEmpty()
                            isEditingBudget = true
                        }
                    ) {
                        Text(if (budget == null) "Set" else "Edit")
                    }
                }
            }

            if (isEditingBudget) {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Budget amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = if (isOverBudget) Danger else Primary
            )

            Text(
                text = budgetDescription,
                color = if (isOverBudget || viewModel.budgetError != null) Danger else TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ExpenseForm(
    viewModel: ExpenseViewModel,
    editedExpense: Expense?,
    onFinishedEditing: () -> Unit
) {
    var editingId by remember { mutableStateOf<UUID?>(null) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var date by remember { mutableStateOf(LocalDate.now().format(DateFormatter)) }
    var note by remember { mutableStateOf("") }

    fun clearForm() {
        editingId = null
        title = ""
        amount = ""
        category = ExpenseCategory.FOOD
        date = LocalDate.now().format(DateFormatter)
        note = ""
        onFinishedEditing()
    }

    LaunchedEffect(editedExpense?.id) {
        editedExpense?.let { expense ->
            editingId = expense.id
            title = expense.title
            amount = expense.amount.toString()
            category = expense.category
            date = expense.date.format(DateFormatter)
            note = expense.note.orEmpty()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingId == null) "Add expense" else "Edit expense",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Expense name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            CategoryDropdown(
                label = "Category",
                selected = category,
                options = viewModel.categories,
                onSelected = { selectedCategory ->
                    selectedCategory?.let { category = it }
                }
            )
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Optional note") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            viewModel.formError?.let {
                Text(text = it, color = Danger, style = MaterialTheme.typography.bodyMedium)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val saved = editingId?.let { id ->
                            viewModel.updateExpense(id, title, amount, category, date, note)
                        } ?: viewModel.addExpense(title, amount, category, date, note)

                        if (saved) clearForm()
                    }
                ) {
                    Text(if (editingId == null) "Add" else "Save")
                }

                if (editingId != null) {
                    OutlinedButton(onClick = { clearForm() }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseListPanel(
    viewModel: ExpenseViewModel,
    onEdit: (Expense) -> Unit,
    scrollList: Boolean,
    modifier: Modifier = Modifier
) {
    val expenses = viewModel.visibleExpenses

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FiltersSection(viewModel)

        ExpenseSummarySection(expenses)

        if (expenses.isEmpty()) {
            EmptyState()
        } else {
            val listModifier = if (scrollList) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Column(
                modifier = listModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                expenses.forEach { expense ->
                    ExpenseRow(
                        expense = expense,
                        onEdit = { onEdit(expense) },
                        onDelete = { viewModel.deleteExpense(expense.id) }
                    )
                }
            }
        }
    }
}

private data class VisibleExpenseStats(
    val totalAmount: Double,
    val mostExpensive: Expense?,
    val topCategory: ExpenseCategory?,
    val topCategoryAmount: Double
)

private fun calculateVisibleStats(expenses: List<Expense>): VisibleExpenseStats {
    val categoryTotals = expenses
        .groupBy { it.category }
        .mapValues { (_, categoryExpenses) -> categoryExpenses.sumOf { it.amount } }
    val topCategory = categoryTotals.maxByOrNull { it.value }

    return VisibleExpenseStats(
        totalAmount = expenses.sumOf { it.amount },
        mostExpensive = expenses.maxByOrNull { it.amount },
        topCategory = topCategory?.key,
        topCategoryAmount = topCategory?.value ?: 0.0
    )
}

@Composable
private fun ExpenseSummarySection(expenses: List<Expense>) {
    val stats = calculateVisibleStats(expenses)
    val visibleText = "${expenses.size} ${if (expenses.size == 1) "item" else "items"}"
    val mostExpensiveText = stats.mostExpensive?.let { "${it.title} (${formatMoney(it.amount)})" } ?: "-"
    val topCategoryText = stats.topCategory?.let { "${it.label} (${formatMoney(stats.topCategoryAmount)})" } ?: "-"

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val compactStats = maxWidth < 760.dp

        if (compactStats) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Expenses",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                SummaryInlineStat(label = "Visible", value = visibleText)
                SummaryInlineStat(label = "Total", value = formatMoney(stats.totalAmount))
                SummaryInlineStat(label = "Highest", value = mostExpensiveText)
                SummaryInlineStat(label = "Top category", value = topCategoryText)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Expenses",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                SummaryInlineStat(label = "Visible", value = visibleText)
                SummaryInlineStat(label = "Total", value = formatMoney(stats.totalAmount))
                SummaryInlineStat(
                    label = "Highest",
                    value = mostExpensiveText,
                    modifier = Modifier.weight(1f, fill = false)
                )
                SummaryInlineStat(
                    label = "Top category",
                    value = topCategoryText,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }
}

@Composable
private fun SummaryInlineStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FiltersSection(viewModel: ExpenseViewModel) {
    var minAmount by remember { mutableStateOf("") }
    var maxAmount by remember { mutableStateOf("") }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            val compactFilters = maxWidth < 720.dp

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showAdvancedFilters = !showAdvancedFilters }) {
                        Text(if (showAdvancedFilters) "Hide filters" else "More filters")
                    }
                    TextButton(
                        onClick = {
                            minAmount = ""
                            maxAmount = ""
                            dateFrom = ""
                            dateTo = ""
                            showAdvancedFilters = false
                            viewModel.clearFilters()
                        }
                    ) {
                        Text("Clear")
                    }
                }

                if (compactFilters) {
                    OutlinedTextField(
                        value = viewModel.filter.nameQuery,
                        onValueChange = viewModel::updateNameFilter,
                        label = { Text("Search by name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        CategoryDropdown(
                            label = "Category",
                            selected = viewModel.filter.category,
                            options = listOf(null) + viewModel.categories,
                            onSelected = viewModel::updateCategoryFilter,
                            modifier = Modifier.weight(1f)
                        )
                        SortDropdown(
                            selected = viewModel.sortOption,
                            onSelected = viewModel::updateSortOption,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = viewModel.filter.nameQuery,
                            onValueChange = viewModel::updateNameFilter,
                            label = { Text("Search by name") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        CategoryDropdown(
                            label = "Category",
                            selected = viewModel.filter.category,
                            options = listOf(null) + viewModel.categories,
                            onSelected = viewModel::updateCategoryFilter,
                            modifier = Modifier.weight(1f)
                        )
                        SortDropdown(
                            selected = viewModel.sortOption,
                            onSelected = viewModel::updateSortOption,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }

                if (showAdvancedFilters) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = minAmount,
                            onValueChange = {
                                minAmount = it
                                viewModel.updateMinAmountFilter(it)
                            },
                            label = { Text("Min amount") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxAmount,
                            onValueChange = {
                                maxAmount = it
                                viewModel.updateMaxAmountFilter(it)
                            },
                            label = { Text("Max amount") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = dateFrom,
                            onValueChange = {
                                dateFrom = it
                                viewModel.updateDateFromFilter(it)
                            },
                            label = { Text("From date") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dateTo,
                            onValueChange = {
                                dateTo = it
                                viewModel.updateDateToFilter(it)
                            },
                            label = { Text("To date") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            val compactRow = maxWidth < 560.dp

            if (compactRow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ExpenseRowDetails(expense = expense, modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatMoney(expense.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        TextButton(onClick = onEdit) {
                            Text("Edit")
                        }
                        TextButton(onClick = onDelete) {
                            Text("Delete", color = Danger)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ExpenseRowDetails(expense = expense, modifier = Modifier.weight(1f))
                    Text(
                        text = formatMoney(expense.amount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )
                    TextButton(onClick = onEdit) {
                        Text("Edit")
                    }
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = Danger)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRowDetails(
    expense: Expense,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = expense.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${expense.category.label} • ${expense.date.format(DateFormatter)}",
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        expense.note?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = it,
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color.White, CardShape),
        contentAlignment = Alignment.Center
    ) {
        Text("No expenses", color = TextMuted, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun CategoryDropdown(
    label: String,
    selected: ExpenseCategory?,
    options: List<ExpenseCategory?>,
    onSelected: (ExpenseCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "$label: ${selected?.label ?: "All"}",
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option?.label ?: "All") },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SortDropdown(
    selected: ExpenseSortOption,
    onSelected: (ExpenseSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Sort: ${selected.label}",
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ExpenseSortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun formatMoney(value: Double): String {
    return NumberFormat.getCurrencyInstance(Locale.US).format(value)
}
