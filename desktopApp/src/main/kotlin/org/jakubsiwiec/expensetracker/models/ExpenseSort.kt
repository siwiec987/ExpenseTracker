package org.jakubsiwiec.expensetracker.models

enum class ExpenseSortOption(val label: String) {
    DATE_DESC("Date: newest first"),
    DATE_ASC("Date: oldest first"),
    NAME_ASC("Name: A-Z"),
    NAME_DESC("Name: Z-A"),
    AMOUNT_DESC("Amount: highest first"),
    AMOUNT_ASC("Amount: lowest first")
}
