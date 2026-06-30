package org.jakubsiwiec.expensetracker

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform