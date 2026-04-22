# Budget Tracker – Android Prototype

A Kotlin + Room Android application for tracking personal expenses.

## Features
- **Login / Register** – local username & password authentication
- **Categories** – create and delete spending categories
- **Add Expense** – date, start/end time, description, category, optional photo (camera or gallery)
- **Expense List** – filter by custom date range; photos displayed inline
- **Category Totals** – total spending per category for any date range
- **Monthly Goals** – set minimum and maximum spending goals; progress shown on Dashboard

## Tech Stack
| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Material Components, ViewBinding |
| Architecture | MVVM (ViewModel + LiveData) |
| Database | Room (SQLite) |
| Async | Kotlin Coroutines |

## Opening in Android Studio
1. Unzip `BudgetTracker.zip`
2. Open Android Studio → **Open an existing project** → select the `BudgetTracker` folder
3. Let Gradle sync finish (requires internet to download dependencies)
4. Run on an emulator (API 26+) or physical device

## Project Structure
```
app/src/main/java/com/budgettracker/
├── data/
│   ├── entity/          User, Category, Expense, MonthlyGoal
│   ├── dao/             Room DAOs
│   ├── repository/      BudgetRepository
│   └── AppDatabase.kt
├── ui/
│   ├── login/           LoginActivity
│   ├── main/            MainActivity
│   ├── dashboard/       DashboardFragment
│   ├── expense/         AddExpenseFragment, ExpenseListFragment, ExpenseAdapter
│   ├── category/        CategoriesFragment, CategoryAdapter
│   └── goals/           GoalsFragment
├── util/
│   └── SessionManager.kt
└── viewmodel/
    └── BudgetViewModel.kt
```

## Notes
- Passwords are stored in plain text (prototype only – hash with BCrypt/Argon2 for production)
- Session persists across app restarts via SharedPreferences
- Photo paths are stored as strings; camera photos saved to app-specific external storage
