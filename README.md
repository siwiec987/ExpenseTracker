# Expense Tracker

Expense Tracker is a desktop application created for **Modern Programming Languages** course.

The application allows users to record, browse, filter, and analyze personal expenses. It is designed as a complete desktop application with persistent local storage, filtering, statistics and budget tracking.

## Tech Stack

- Kotlin/JVM
- Compose Desktop
- Material 3
- Gradle
- Local JSON storage

## Main Features

- Add expenses with:
  - title,
  - amount,
  - category,
  - date,
  - optional note.
- Edit and delete existing expenses.
- Display all expenses in a readable list.
- Filter expenses by:
  - name,
  - category,
  - amount range,
  - date range.
- Sort expenses by:
  - date,
  - name,
  - amount.
- Display statistics for currently visible expenses:
  - item count,
  - total amount,
  - highest expense,
  - top spending category.
- Set and persist a monthly budget.
- Show current month budget usage with a progress indicator.

## Data Storage

Application data is stored locally in `expenses.json`.

The file contains:

- saved expenses,
- monthly budget value.

The app uses `kotlinx.serialization` for JSON serialization and deserialization. Missing files and corrupted JSON are handled safely.

## Architecture

The project separates responsibilities into several focused files:

- `models/` – expense model, categories, filters and sorting options.
- `ExpenseManager.kt` – validation, creation, update, filtering, and sorting logic.
- `ExpenseStorage.kt` – local JSON persistence.
- `ExpenseViewModel.kt` – application state and operations exposed to the UI.
- `Main.kt` – Compose Desktop UI and application entry point.

## Running the Application

Run the desktop app with:

```bash
./gradlew :desktopApp:run
```

Build the project with:

```bash
./gradlew :desktopApp:build
```
