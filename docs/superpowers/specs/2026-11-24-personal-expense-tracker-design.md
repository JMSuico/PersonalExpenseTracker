# Group 2: Personal Expense Tracker — System Design & Architecture Specification

**Date:** 2026-11-24  
**Target Directory:** `C:\Users\provu\Desktop\android\PersonalExpenseTracker`  
**Package / Namespace:** `com.group2.expensetracker`  
**Target Platform:** Android (Java 11, Gradle Kotlin DSL, `minSdk = 29`, `targetSdk = 37`, `compileSdk = 37`)  
**Reference Baseline:** `C:\Users\provu\Desktop\android\Final project system\SQLITE` & `PT FOR ANDROID DEV.pdf`  

---

## 1. Executive Summary & Course Alignment

This specification defines **Personal Expense Tracker (Group 2)** — a standalone, single-user Android application written in Java that manages personal expenses (`Expense ID`, `Expense Name`, `Amount`, `Category`, plus `Expense Date`, `Notes`, and `Is Essential`) using a local **SQLite** database (`SQLiteOpenHelper`, `ContentValues`, `Cursor`) and **SharedPreferences**.

### 1.1 Alignment Matrix with Course Materials & PT Rubric

| Course Source / Requirement | How Applied in Personal Expense Tracker |
|---|---|
| `PT FOR ANDROID DEV.pdf` — Group 2 Required Info | `expenses` table + Model + UI inputs/outputs for `Expense ID`, `Expense Name`, `Amount`, `Category`. |
| `PT FOR ANDROID DEV.pdf` — A. Database Management (20 pts) | `ExpenseDBHelper extends SQLiteOpenHelper` with `onCreate()`, `onUpgrade()`, `getWritableDatabase()`, `getReadableDatabase()`, `ContentValues` inserts/updates, `Cursor` reads closed in `finally`. |
| `PT FOR ANDROID DEV.pdf` — B. Create Functionality | Dedicated `CreateExpenseActivity` + Floating Add Modal in `ReadExpensesActivity`; strict validation (`ExpenseValidator`) + `Toast` feedback; blocks empty/invalid saves. |
| `PT FOR ANDROID DEV.pdf` — C. Read Functionality | `ReadExpensesActivity` with `RecyclerView` + custom `CardView` (`item_expense_card.xml`) + Table toggle (`item_expense_table_row.xml`); auto-reloads in `onResume()`. |
| `PT FOR ANDROID DEV.pdf` — D. Update Functionality | Dedicated `UpdateExpenseActivity` (fetches & pre-fills record by ID or `Spinner` picker) + Floating Edit Modal in `ReadExpensesActivity` (pre-filled from tapped row); saves via `ContentValues`. |
| `PT FOR ANDROID DEV.pdf` — E. Delete Functionality | Dedicated `DeleteExpenseActivity` (fetches & previews record first) + Floating Delete Confirmation Modal (`Yes` / `No`) in `ReadExpensesActivity`; removes via `db.delete(...)` + `Toast`. |
| `PT FOR ANDROID DEV.pdf` — F. Navigation & UI (15 pts) | `MainActivity` Dashboard + explicit `Intent` navigation to separate screens + Modern Fintech Emerald & Slate theme + consistent `Toolbar`, typography, and colors. |
| `local storage.pdf` | `PreferencesHelper` wrapping `getSharedPreferences("ExpenseTrackerPrefs", MODE_PRIVATE)` using `putString`, `putBoolean`, `putInt`, `getString`, `getBoolean`, `getInt`, `apply()`. |
| `activity_lifecycle.pdf` | All 7 lifecycle hooks (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`) explicitly wired: auto-refresh on `onResume()`, form draft auto-save on `onPause()`, debounce handler cleanup on `onStop()`/`onDestroy()`. |
| `android-dev.pdf` & `java for android dev.pdf` | `Toolbar`, `Intent`, `ImageView`, `EditText`, `Spinner` + `ArrayAdapter`, `CheckBox`, `RadioGroup`/`RadioButton`, `Switch`, `Toast`, `->` lambda listeners. |
| `java fundamentals II.pdf` | `Expense` encapsulation (`private` fields + validated getters/setters), Constructors, `ArrayList<Expense>`, `for`/`while` loops (Cursor parsing, KPI totals, category sums), `BaseThemedActivity` inheritance. |

---

## 2. UI Design System (Modern Fintech Emerald & Slate)

### 2.1 Color Tokens (`res/values/colors.xml` & `res/values-night/colors.xml`)

| Token Name | Light Mode (`values`) | Dark Mode (`values-night`) | Purpose |
|---|---|---|---|
| `color_primary` | `#059669` (Emerald 600) | `#10B981` (Emerald 500) | Primary buttons, FAB, active tabs, highlights |
| `color_primary_dark` | `#047857` (Emerald 700) | `#059669` (Emerald 600) | Pressed states, Toolbar accent |
| `color_secondary` | `#0D9488` (Teal 600) | `#14B8A6` (Teal 500) | Secondary actions, sort badges |
| `color_background` | `#F8FAFC` (Slate 50) | `#0F172A` (Slate 900) | Screen background |
| `color_surface` | `#FFFFFF` (White) | `#1E293B` (Slate 800) | CardView, Modals, Table rows |
| `color_surface_variant` | `#F1F5F9` (Slate 100) | `#334155` (Slate 700) | Input backgrounds, Table header, KPI chips |
| `color_text_primary` | `#0F172A` (Slate 900) | `#F8FAFC` (Slate 50) | Headings, Expense Names, Amounts |
| `color_text_secondary` | `#475569` (Slate 600) | `#94A3B8` (Slate 400) | Dates, Notes, subtitles |
| `color_border` | `#E2E8F0` (Slate 200) | `#334155` (Slate 700) | Card strokes, Table row dividers |
| `color_danger` | `#DC2626` (Red 600) | `#EF4444` (Red 500) | Delete icon, Delete confirm button, Over-budget alert |
| `color_warning` | `#D97706` (Amber 600) | `#F59E0B` (Amber 500) | Budget >= 80% warning |

### 2.2 Category Badge Mapping (Deterministic Uniform Helper)

Implemented via `CategoryStyleHelper` (static lookup `Map` — no duplicated `if/else` chains):
- `Food & Dining` -> `#D97706` text / `#FEF3C7` pill
- `Transportation` -> `#2563EB` text / `#DBEAFE` pill
- `Utilities & Bills` -> `#7C3AED` text / `#EDE9FE` pill
- `Shopping` -> `#DB2777` text / `#FCE7F3` pill
- `Health & Medical` -> `#059669` text / `#D1FAE5` pill
- `Entertainment` -> `#EA580C` text / `#FFEDD5` pill
- `Education` -> `#0891B2` text / `#CFFAFE` pill
- `Other` -> `#475569` text / `#E2E8F0` pill

---

## 3. System Modules, Pages, Modals, Controls & Exact Interactions

### 3.1 Screen & Modal Inventory

| Screen / Modal | Class Name | Layout XML | Entry Points |
|---|---|---|---|
| Dashboard Home | `MainActivity` | `activity_main.xml` | Launcher (`MAIN`) |
| Expense Records Manager | `ReadExpensesActivity` | `activity_read_expenses.xml` | Dashboard `btnReadExpenses`, "See All" |
| Add Expense Screen | `CreateExpenseActivity` | `activity_create_expense.xml` | Dashboard `btnCreateExpense` |
| Update Expense Screen | `UpdateExpenseActivity` | `activity_update_expense.xml` | Dashboard `btnUpdateExpense`, Detail modal |
| Delete Expense Screen | `DeleteExpenseActivity` | `activity_delete_expense.xml` | Dashboard `btnDeleteExpense` |
| Preferences & Budget | `SettingsActivity` | `activity_settings.xml` | Dashboard Toolbar Gear icon / `btnSettings` |
| Floating Add/Edit Modal | `ExpenseFormDialog` | `dialog_expense_form.xml` | `+ Add` button or Row `Edit` icon in `ReadExpensesActivity` |
| Floating Delete Modal | `ConfirmDeleteDialog` | `dialog_confirm_delete.xml` | Row `Delete` icon in `ReadExpensesActivity` |
| Floating KPI Breakdown Modal | `KpiBreakdownDialog` | `dialog_kpi_breakdown.xml` | Tapping KPI summary strip in Dashboard or `ReadExpensesActivity` |

---

### 3.2 Detailed Interactive Specification per Module

#### Module 1: `MainActivity` (Dashboard Hub)
- **Visual Structure:**
  1. **Top `Toolbar` (`toolbarMain`):** Title `"Personal Expense Tracker"`, subtitle `"Dashboard"`, right action icon `btnSettings` (`Intent -> SettingsActivity`).
  2. **Welcome Banner (`tvWelcome`, `tvBudgetStatus`):** Reads `username` and `monthly_budget` from `PreferencesHelper`. Example: `"Welcome back, Marvin!"` and `"Monthly Budget: ₱15,000.00"`.
  3. **3-Card KPI Summary Row (Tappable -> opens `KpiBreakdownDialog`):**
     - `cardKpiCount` (`tvKpiTotalCount`): Total Expense Records (`COUNT(*)`).
     - `cardKpiSpent` (`tvKpiTotalSpent`): Total Amount Spent (`SUM(amount)` formatted with currency symbol).
     - `cardKpiCategories` (`tvKpiTopCategory`): Top Spending Category + count of active categories.
  4. **Monthly Budget Progress Card:** `ProgressBar` (`progressBudget`) + `tvBudgetPercent` (`"42% of budget used"`). Turns Amber at >= 80%, Red at >= 100% (shows alert banner if `budget_alert_enabled` is true).
  5. **CRUD Action Menu Grid (Explicit `Intent` Navigation):**
     - `btnCreateExpense`: `"Add Expense"` -> `startActivity(new Intent(this, CreateExpenseActivity.class))`
     - `btnReadExpenses`: `"Manage Expenses"` -> `startActivity(new Intent(this, ReadExpensesActivity.class))`
     - `btnUpdateExpense`: `"Update Expense"` -> `startActivity(new Intent(this, UpdateExpenseActivity.class))`
     - `btnDeleteExpense`: `"Delete Expense"` -> `startActivity(new Intent(this, DeleteExpenseActivity.class))`
  6. **Recent Expenses Preview (`recyclerRecentExpenses`):** Shows the latest 3 records in `CardView` mode + `"View All ->"` button (`Intent -> ReadExpensesActivity`).
- **Lifecycle Behavior:**
  - `onCreate()`: Applies saved theme (`AppCompatDelegate`), sets layout, binds views, sets click listeners.
  - `onResume()`: Reloads `PreferencesHelper` settings + queries `ExpenseDBHelper.getSummary()` and latest 3 expenses so returning from any CRUD screen immediately reflects updated totals.

#### Module 2: `ReadExpensesActivity` (Full Interactive Expense Management Workspace)
This screen implements every rich interaction requested (while preserving dedicated Activities from `MainActivity`):
1. **Top `Toolbar` (`toolbarRead`):** Back arrow (`finish()`), title `"Manage Expenses"`, right action button `btnAddFloating` (`+ Add`).
2. **KPI Summary Strip (`cardStripKpi`):**
   - Displays `tvTotalRecords` (`Total: N`), `tvFilteredAmount` (`Filtered: ₱X,XXX.XX`), and `tvEssentialCount` (`Essential: K`).
   - **Tap interaction:** Clicking the KPI strip opens **`KpiBreakdownDialog`** showing per-category totals, item counts, and % of spending.
3. **Debounced Search Bar (`etSearch`, `btnClearSearch`):**
   - `etSearch` (`EditText` with search icon) attaches a `TextWatcher`.
   - On `afterTextChanged`: cancels any pending `Runnable` on `searchHandler` (`Handler(Looper.getMainLooper())`), toggles visibility of `btnClearSearch`, and schedules `searchHandler.postDelayed(searchRunnable, 300)` (300ms debounce).
   - When the 300ms timer fires: updates `currentFilter.setSearchQuery(query)`, resets `currentFilter.setPage(1)`, and triggers `loadPagedExpenses()`.
   - Clicking `btnClearSearch` clears `etSearch`, cancels pending callback, and immediately reloads page 1.
4. **Filter, Sort & View Mode Controls Bar:**
   - **Category Filter `Spinner` (`spinnerFilterCategory`):** Options: `["All Categories", "Food & Dining", "Transportation", "Utilities & Bills", "Shopping", "Health & Medical", "Entertainment", "Education", "Other"]`. Selecting an item updates `currentFilter.setCategory(...)`, resets `page = 1`, and reloads.
   - **Sort Field `Spinner` (`spinnerSortField`):** Options: `["Date", "Expense Name", "Amount", "Category", "Expense ID"]`. Maps to safe whitelisted SQL column names (`expense_date`, `expense_name`, `amount`, `category`, `id`) — zero SQL injection risk.
   - **Sort Direction Button (`btnSortDirection`):** Toggles `ASC` <-> `DESC`. Displays label `"A-Z ↑"` / `"Z-A ↓"` (or `"Asc ↑"` / `"Desc ↓"` depending on field) and reloads page 1.
   - **Card-to-Table / Table-to-Card Toggle Button (`btnViewModeToggle`):**
     - Toggles `adapter.setViewMode(VIEW_MODE_CARD | VIEW_MODE_TABLE)`.
     - **When `VIEW_MODE_CARD`:** Hides `layoutTableHeader`, renders each item using `item_expense_card.xml` (`CardView` with `#ID` pill, Expense Name, Category pill, Essential badge if checked, Formatted Amount, Date, `btnCardEdit` pencil icon, `btnCardDelete` trash icon).
     - **When `VIEW_MODE_TABLE`:** Reveals `layoutTableHeader` (`ID | Name | Category | Amount | Actions`) above `recyclerExpenses`, renders each item using `item_expense_table_row.xml` (aligned single-line/compact columns with border divider + inline `btnRowEdit` and `btnRowDelete` icon buttons).
5. **Floating Add Expense Modal (`ExpenseFormDialog` — Mode `CREATE`):**
   - Triggered by `+ Add` button (`btnAddFloating` or bottom FAB `fabAddExpense`).
   - Displays a floating `Dialog` card (`dialog_expense_form.xml`) with:
     - Header: `"Add New Expense"` + ID badge `"ID: Auto"`.
     - `etModalName` (`EditText` — required, max 80 chars).
     - `etModalAmount` (`EditText` — `inputType="numberDecimal"`, required, > 0).
     - `spinnerModalCategory` (`Spinner` — required).
     - `etModalDate` (`EditText` clickable, defaults to today `YYYY-MM-DD`, opens `DatePickerDialog`).
     - `etModalNotes` (`EditText` — optional, max 200 chars).
     - `cbModalEssential` (`CheckBox` — `"Mark as Essential Expense"`).
     - Buttons: **`Save`** (`btnModalSave`) and **`Cancel`** (`btnModalCancel`).
   - **Save Flow:** Validates via `ExpenseValidator.validate(...)`. On failure, sets `setError(...)` on offending field + `Toast`. On success, calls `dbHelper.insertExpense(...)` using `ContentValues`, dismisses modal, shows `Toast("Expense saved!")`, and refreshes KPI + paginated list.
6. **Floating Edit Expense Modal (`ExpenseFormDialog` — Mode `EDIT`):**
   - Triggered by clicking the **Edit icon** (`btnCardEdit` / `btnRowEdit`) on any Card or Table row.
   - Fetches fresh record from `dbHelper.getExpenseById(id)` via `Cursor` and pre-fills all modal inputs (`ID: #12` read-only badge, Name, Amount, Category Spinner index, Date, Notes, Essential `CheckBox`).
   - Buttons: **`Save Changes`** (`btnModalSave`) and **`Cancel`** (`btnModalCancel`).
   - **Save Changes Flow:** Validates via `ExpenseValidator.validate(...)`. On success, calls `dbHelper.updateExpense(...)` using `ContentValues` + `WHERE id = ?`, dismisses modal, shows `Toast("Expense updated!")`, and refreshes KPI + current page.
7. **Floating Delete Confirmation Modal (`ConfirmDeleteDialog`):**
   - Triggered by clicking the **Remove/Delete icon** (`btnCardDelete` / `btnRowDelete`) on any Card or Table row.
   - Displays a floating `Dialog` card (`dialog_confirm_delete.xml`) with:
     - Warning icon, title `"Remove Expense?"`, prompt `"Do you want to remove it?"`, and target summary (`"#12 — Coffee — ₱145.00 (Food & Dining)"`).
     - Buttons: **`Yes`** (`btnConfirmYes`, red `#DC2626`) and **`No`** (`btnConfirmNo`, slate outline).
   - **Yes Flow:** Calls `dbHelper.deleteExpense(id)`. If successful, dismisses modal, shows `Toast("Expense deleted!")`, decrements `currentPage` if current page becomes empty (`currentPage > 1`), and refreshes KPI + list.
   - **No Flow:** Dismisses modal without modifying SQLite.
8. **Pagination Footer Bar (`layoutPagination`):**
   - **Page Size `Spinner` (`spinnerPageSize`):** Options `10`, `20`, `30`, `50`, `100` per page. Changing selection updates `currentFilter.setPageSize(size)`, resets `page = 1`, and queries `LIMIT ? OFFSET ?`.
   - **Page Info (`tvPageInfo`):** `"Page 1 of 4 • 1–10 of 35"` (or `"0 results"` when empty).
   - **`btnPrevPage` (`< Prev`) & `btnNextPage` (`Next >`):** Disabled/enabled dynamically based on `currentPage > 1` and `currentPage < totalPages`.

#### Module 3: Dedicated Rubric Screens (Navigable via `Intent` from `MainActivity`)
- **`CreateExpenseActivity` (`activity_create_expense.xml`):**
  - Full-screen form mirroring all fields (`etName`, `etAmount`, `spinnerCategory`, `etDate`, `etNotes`, `cbEssential`), `btnSave`, `btnClear`, and Toolbar Back.
  - Lifecycle draft rule (`activity_lifecycle.pdf`): `onPause()` saves unsaved `etName`, `etAmount`, `etNotes` to `PreferencesHelper`; `onCreate()` restores draft if present; successful save clears the draft.
- **`UpdateExpenseActivity` (`activity_update_expense.xml`):**
  - Supports `Intent` extra `EXTRA_EXPENSE_ID` (if launched from a record) OR manual lookup:
    - `spinnerSelectExpense` (lists `"#ID - Expense Name"` from SQLite so user doesn't have to memorize IDs) + `etExpenseId` + `btnFindById` (`"Load"`).
    - Populates `etName`, `etAmount`, `spinnerCategory`, `etDate`, `etNotes`, `cbEssential` from `dbHelper.getExpenseById(id)` — fixing the reference `SQLITE` gap where fields were blank!
    - `btnUpdate` validates input (including `try/catch NumberFormatException`), updates via `ContentValues`, shows `Toast`.
- **`DeleteExpenseActivity` (`activity_delete_expense.xml`):**
  - Supports `Intent` extra `EXTRA_EXPENSE_ID` OR `spinnerSelectExpense` / `etExpenseId` + `btnLoadPreview`.
  - Displays a read-only `CardView` preview (`cardDeletePreview`) of the target expense (`ID`, `Name`, `Amount`, `Category`, `Date`) before allowing deletion.
  - `btnDelete` opens `ConfirmDeleteDialog` (`"Do you want to remove it? Yes / No"`), executes `dbHelper.deleteExpense(id)`, clears preview, shows `Toast`.
- **`SettingsActivity` (`activity_settings.xml`):**
  - Demonstrates `SharedPreferences` (`local storage.pdf`):
    - `etPrefUsername` (`putString("username", ...)`)
    - `etPrefBudget` (`putString("monthly_budget", ...)`)
    - `spinnerPrefCurrency` (`putString("currency_symbol", ...)`: `₱`, `$`, `€`)
    - `spinnerPrefPageSize` (`putInt("default_page_size", ...)`: `10, 20, 30, 50, 100`)
    - `rgPrefViewMode` (`RadioGroup`: `Card View` vs `Table View` -> `putString("default_view_mode", ...)`)
    - `switchDarkMode` (`Switch` -> `putBoolean("dark_mode", ...)`, calls `AppCompatDelegate.setDefaultNightMode(...)` immediately)
    - `cbBudgetAlert` (`CheckBox` -> `putBoolean("budget_alert_enabled", ...)`)
    - `btnSaveSettings` -> commits via `editor.apply()` + `Toast("Settings saved!")`.

---

## 4. Backend Architecture (Java Package Structure & Responsibilities)

```text
app/src/main/java/com/group2/expensetracker/
├── model/
│   ├── Expense.java              // Encapsulated entity: private fields, constructors, validated getters/setters
│   ├── ExpenseFilter.java        // Query state: searchQuery, category, sortField, sortAsc, page, pageSize
│   ├── ExpenseSummary.java       // Dashboard/KPI aggregates: totalCount, totalAmount, essentialCount, topCategory
│   ├── CategoryBreakdown.java    // Per-category stats: category, count, totalAmount, percentage
│   └── PagedResult.java          // Generic/typed pagination wrapper: items, totalCount, currentPage, totalPages
├── database/
│   ├── ExpenseContract.java      // Table, column, and safe sort-column constants
│   └── ExpenseDBHelper.java      // SQLiteOpenHelper: DDL, indexes, ContentValues CRUD, Cursor paged/aggregate reads
├── storage/
│   └── PreferencesHelper.java    // SharedPreferences wrapper (profile, budget, theme, view defaults, form draft)
├── validation/
│   ├── ExpenseValidator.java     // Pure Java validation for name, amount, category, date, ID parsing
│   └── ValidationResult.java     // Immutable result: valid flag, field key, error message
├── util/
│   ├── CurrencyFormatter.java    // Consistent currency & amount formatting helper
│   └── CategoryStyleHelper.java  // Deterministic map of Category -> badge colors & list of categories
├── adapter/
│   └── ExpenseAdapter.java       // Dual-mode RecyclerView.Adapter (CardView <-> TableRow) + OnExpenseActionListener
└── ui/
    ├── BaseThemedActivity.java   // Shared Toolbar, Edge-to-Edge WindowInsets, and Theme application
    ├── MainActivity.java         // Dashboard Hub
    ├── ReadExpensesActivity.java // Management Workspace (Debounce Search, Filter, Sort, Toggle, Pagination, Modals)
    ├── CreateExpenseActivity.java// Dedicated Create Screen + onPause draft save
    ├── UpdateExpenseActivity.java// Dedicated Update Screen (ID/Spinner lookup + pre-fill)
    ├── DeleteExpenseActivity.java// Dedicated Delete Screen (ID/Spinner lookup + preview + confirm)
    ├── SettingsActivity.java     // SharedPreferences Configuration Screen
    ├── ExpenseFormDialog.java    // Reusable Floating Add / Edit Modal Dialog
    ├── ConfirmDeleteDialog.java  // Reusable Floating "Yes / No" Delete Confirmation Modal
    └── KpiBreakdownDialog.java   // Floating Category Breakdown Modal
```

---

## 5. Database & Local Storage Design

### 5.1 SQLite Schema (`ExpenseTracker.db`, Version `1`)

```sql
CREATE TABLE expenses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    expense_name TEXT NOT NULL,
    amount REAL NOT NULL,
    category TEXT NOT NULL,
    expense_date TEXT NOT NULL,
    notes TEXT DEFAULT '',
    is_essential INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE INDEX idx_expenses_category ON expenses(category);
CREATE INDEX idx_expenses_name ON expenses(expense_name);
CREATE INDEX idx_expenses_date ON expenses(expense_date);
```

- **Why these columns?**
  - `id`, `expense_name`, `amount`, `category` strictly fulfill the 4 required fields from `PT FOR ANDROID DEV.pdf` Group 2.
  - `expense_date` (`YYYY-MM-DD`), `notes`, `is_essential` (`0`/`1`), `created_at`/`updated_at` (epoch ms) enable sorting by Date, filtering, essential expense tracking, and full auditability without extra joins.

### 5.2 `ExpenseDBHelper` Query & Mutation Contracts

| Method | SQLite API | Behavior |
|---|---|---|
| `insertExpense(Expense e)` | `ContentValues` + `db.insert(TABLE_EXPENSES, null, values)` | Inserts row, sets `created_at` & `updated_at`, returns new `long id` (`-1` on failure). |
| `updateExpense(Expense e)` | `ContentValues` + `db.update(TABLE_EXPENSES, values, "id=?", args)` | Updates fields + `updated_at`, returns `boolean` (`rows > 0`). |
| `deleteExpense(int id)` | `db.delete(TABLE_EXPENSES, "id=?", args)` | Deletes row by ID, returns `boolean` (`rows > 0`). |
| `getExpenseById(int id)` | `db.query(...)` -> `Cursor` | Returns `Expense` or `null`; closes `Cursor` in `finally`. |
| `getPagedExpenses(ExpenseFilter f)` | Parameterized `WHERE` + whitelisted `ORDER BY` + `LIMIT ? OFFSET ?` via `Cursor` | Runs `COUNT(*)` for `totalCount` and paged `SELECT` for `items`, returning `PagedResult`. |
| `getSummary()` | `SELECT COUNT(*), COALESCE(SUM(amount), 0), SUM(CASE WHEN is_essential=1 THEN 1 ELSE 0 END) FROM expenses` + top category query | Returns `ExpenseSummary`. |
| `getCategoryBreakdown()` | `SELECT category, COUNT(*), COALESCE(SUM(amount), 0) FROM expenses GROUP BY category ORDER BY SUM(amount) DESC` | Returns `ArrayList<CategoryBreakdown>`. |
| `getRecentExpenses(int limit)` | `SELECT * FROM expenses ORDER BY expense_date DESC, id DESC LIMIT ?` | Returns latest `N` expenses for `MainActivity`. |

### 5.3 `SharedPreferences` Keys (`"ExpenseTrackerPrefs"`, `MODE_PRIVATE`)

| Key | Type | Default | Used In |
|---|---|---|---|
| `username` | `String` | `"User"` | `MainActivity` greeting, `SettingsActivity` |
| `monthly_budget` | `String` (decimal string) | `"10000.00"` | `MainActivity` progress bar, `SettingsActivity` |
| `currency_symbol` | `String` | `"₱"` | `CurrencyFormatter` across all screens |
| `dark_mode` | `boolean` | `false` | `BaseThemedActivity`, `SettingsActivity` |
| `budget_alert_enabled` | `boolean` | `true` | `MainActivity`, `SettingsActivity` |
| `default_page_size` | `int` | `10` | `ReadExpensesActivity`, `SettingsActivity` |
| `default_view_mode` | `String` | `"CARD"` | `ReadExpensesActivity` (`"CARD"` or `"TABLE"`), `SettingsActivity` |
| `draft_name`, `draft_amount`, `draft_category_idx`, `draft_notes`, `draft_has_pending` | `String`/`int`/`boolean` | `""`/`0`/`false` | `CreateExpenseActivity` (`onPause` save / `onCreate` restore) |

---

## 6. End-to-End Flowchains

### Flowchain A: Debounced Search + Filter + Sort + Pagination (`ReadExpensesActivity`)
```text
User types "Coffee" in etSearch
  -> TextWatcher.afterTextChanged()
  -> searchHandler.removeCallbacks(searchRunnable)
  -> searchHandler.postDelayed(searchRunnable, 300ms)
  -> [300ms elapsed] currentFilter.setSearchQuery("Coffee"); currentFilter.setPage(1)
  -> loadPagedExpenses()
       -> dbHelper.getPagedExpenses(currentFilter)
            -> Builds parameterized WHERE (expense_name LIKE ? OR category LIKE ? OR CAST(id AS TEXT) LIKE ?)
               + Category filter (if != "All Categories")
            -> Executes COUNT(*) via Cursor (closed in finally) -> computes totalPages
            -> Clamps currentPage into [1, totalPages]
            -> Executes SELECT ... ORDER BY <whitelisted_col> <ASC|DESC> LIMIT ? OFFSET ? via Cursor
            -> Maps rows into ArrayList<Expense>
       -> dbHelper.getFilteredTotalAmount(currentFilter) -> updates KPI strip
       -> adapter.updateItems(pagedResult.getItems()) -> RecyclerView updates Card or Table rows
       -> updatePaginationControls() -> updates "Page X of Y • A–B of N", enables/disables Prev/Next
```

### Flowchain B: Floating Add / Edit Modal -> SQLite -> Live UI Refresh
```text
User taps "+ Add" (or Row Edit icon) in ReadExpensesActivity
  -> For Edit: dbHelper.getExpenseById(id) loads fresh Expense via Cursor
  -> ExpenseFormDialog.show(...) displays floating rounded Dialog card
  -> User enters/edits Name, Amount, Category, Date, Notes, Essential -> taps "Save"
  -> ExpenseValidator.validate(name, amountText, category, date)
       -> [Invalid] Sets field error + Toast, keeps modal open
       -> [Valid] Builds Expense object (encapsulated setters)
            -> CREATE: dbHelper.insertExpense(expense) [ContentValues -> db.insert]
            -> EDIT:   dbHelper.updateExpense(expense) [ContentValues -> db.update WHERE id=?]
       -> Dismisses Dialog + Toast("Expense saved!" / "Expense updated!")
       -> ReadExpensesActivity.refreshAll() -> reloads KPI summary + current paginated list
```

### Flowchain C: Floating Delete Confirmation -> SQLite -> Page Safe Refresh
```text
User taps Delete icon on Expense Card/Row
  -> ConfirmDeleteDialog.show(expense) displays "Do you want to remove it? [Yes] [No]"
  -> [User taps "No"] Dialog dismisses; DB unchanged
  -> [User taps "Yes"]
       -> dbHelper.deleteExpense(expense.getId()) [db.delete WHERE id=?]
       -> Toast("Expense deleted!")
       -> If page becomes empty & currentPage > 1 -> currentPage--
       -> ReadExpensesActivity.refreshAll() -> reloads KPI summary + paginated list
```

### Flowchain D: Card <-> Table Toggle
```text
User taps btnViewModeToggle in ReadExpensesActivity
  -> Toggles viewMode ("CARD" <-> "TABLE")
  -> layoutTableHeader.setVisibility(TABLE ? VISIBLE : GONE)
  -> adapter.setViewMode(viewMode) -> calls notifyDataSetChanged()
  -> RecyclerView re-binds getItemViewType() -> inflates item_expense_card.xml OR item_expense_table_row.xml
  -> Both layouts share identical Edit/Delete action callbacks via OnExpenseActionListener
```

### Flowchain E: Activity Lifecycle Protection (`onCreate` -> `onResume` / `onPause` -> `onDestroy`)
```text
User navigates MainActivity -> CreateExpenseActivity (types half a form) -> Switches to another app
  -> CreateExpenseActivity.onPause() saves draft_* fields to PreferencesHelper (apply())
  -> User returns -> CreateExpenseActivity.onCreate() / onRestart() preserves input
  -> User saves -> clears draft_* -> presses Back -> returns to MainActivity
  -> MainActivity.onResume() fires -> reloads SQLite KPI totals + recent 3 expenses automatically
  -> ReadExpensesActivity.onStop() / onDestroy() removes pending searchHandler callbacks (zero leaks)
```
