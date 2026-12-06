# Group 2: Personal Expense Tracker — Implementation & Agent-Calling Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (and `/agent-calling` wave orchestration) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the standalone Java + SQLite Android application **Personal Expense Tracker (Group 2)** at `C:\Users\provu\Desktop\android\PersonalExpenseTracker` satisfying 100% of `PT FOR ANDROID DEV.pdf`, all six course PDFs, and the full interactive UI/Backend/Database specification.

**Architecture:** Clean layered Android Java architecture (`model`, `database`, `storage`, `validation`, `util`, `adapter`, `ui`) mirroring the reference `SQLITE` Gradle Kotlin DSL setup (`minSdk = 29`, `targetSdk = 37`, `JavaVersion.VERSION_11`) while upgrading CRUD safety, lifecycle handling, `SharedPreferences` persistence, dual Card/Table `RecyclerView`, 300ms debounced search, sort/filter, SQLite `LIMIT/OFFSET` pagination, and floating Add/Edit/Delete/KPI dialogs.

**Tech Stack:** Java 11, Android SDK (`compileSdk = 37`, `minSdk = 29`, `targetSdk = 37`), Gradle Kotlin DSL (`AGP 9.5.1`), `androidx.recyclerview:recyclerview:1.3.2`, `androidx.cardview`, `com.google.android.material:material:1.14.0`, `androidx.constraintlayout:constraintlayout:2.2.2`, `androidx.appcompat:appcompat:1.8.0`, SQLite (`SQLiteOpenHelper`, `ContentValues`, `Cursor`), `SharedPreferences`, JUnit 4 (`junit:4.13.2`), Espresso (`espresso-core:3.7.0`).

**Spec:** [2026-11-24-personal-expense-tracker-design.md](file:///C:/Users/provu/Desktop/android/PersonalExpenseTracker/docs/superpowers/specs/2026-11-24-personal-expense-tracker-design.md)

## Global Constraints

- Project root: `C:\Users\provu\Desktop\android\PersonalExpenseTracker` (must be a completely separate Android project from `SQLITE`).
- Package / Namespace: `com.group2.expensetracker`.
- Required Group 2 columns & inputs: `Expense ID` (`id`), `Expense Name` (`expense_name`), `Amount` (`amount`), `Category` (`category`), plus `expense_date`, `notes`, `is_essential`.
- Strict course alignment: Java 11 (no Kotlin source files), `SQLiteOpenHelper` + `ContentValues` + `Cursor` (no Room/ORM replacement), `SharedPreferences` via `apply()`, `RecyclerView` + `CardView`, `Intent` navigation between `MainActivity` and dedicated CRUD/Settings Activities, all 7 lifecycle methods respected where applicable.
- Zero emojis in source code, UI strings, logs, or tests. Zero `.env*` files. Zero stub/dummy fallbacks.
- Every SQLite `Cursor` MUST be closed in a `finally` block. All numeric inputs MUST guard `NumberFormatException`. All SQL `ORDER BY` columns MUST map through a strict whitelist in `ExpenseContract`.

---

## Agent-Calling Wave Plan & Disjoint File Ownership Matrix

| Wave | Subagent Role | Strictly Owned Files | Verification Gate |
|---|---|---|---|
| **Wave 0** | `Project & Build Architect` | `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/*`, `local.properties`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/*`, `app/src/main/res/values-night/*`, `app/src/main/res/drawable/*` | `./gradlew tasks` succeeds; resource & manifest compile check passes |
| **Wave 1** | `TDD & Validation Engineer` | `app/src/test/java/com/group2/expensetracker/ExpenseModelAndValidatorTest.java`, `app/src/test/java/com/group2/expensetracker/CurrencyAndCategoryTest.java` | Red TDD baseline runs (`./gradlew testDebugUnitTest`) and fails on missing implementation classes |
| **Wave 2A** | `Domain & Validation Engineer` | `model/Expense.java`, `model/ExpenseFilter.java`, `model/ExpenseSummary.java`, `model/CategoryBreakdown.java`, `model/PagedResult.java`, `validation/ValidationResult.java`, `validation/ExpenseValidator.java`, `util/CurrencyFormatter.java`, `util/CategoryStyleHelper.java` | `./gradlew testDebugUnitTest` passes 100% |
| **Wave 2B** | `Database & Storage Engineer` | `database/ExpenseContract.java`, `database/ExpenseDBHelper.java`, `storage/PreferencesHelper.java`, `app/src/androidTest/java/com/group2/expensetracker/ExpenseDBHelperTest.java` | `./gradlew compileDebugJavaWithJavac compileDebugAndroidTestJavaWithJavac` passes |
| **Wave 2C** | `RecyclerView & Modal UI Engineer` | `adapter/ExpenseAdapter.java`, `ui/ExpenseFormDialog.java`, `ui/ConfirmDeleteDialog.java`, `ui/KpiBreakdownDialog.java`, `res/layout/item_expense_card.xml`, `res/layout/item_expense_table_row.xml`, `res/layout/dialog_expense_form.xml`, `res/layout/dialog_confirm_delete.xml`, `res/layout/dialog_kpi_breakdown.xml` | `./gradlew compileDebugJavaWithJavac` passes |
| **Wave 3A** | `Dashboard & Settings UI Engineer` | `ui/BaseThemedActivity.java`, `ui/MainActivity.java`, `ui/SettingsActivity.java`, `res/layout/activity_main.xml`, `res/layout/activity_settings.xml` | `./gradlew assembleDebug` passes |
| **Wave 3B** | `CRUD Activities UI Engineer` | `ui/ReadExpensesActivity.java`, `ui/CreateExpenseActivity.java`, `ui/UpdateExpenseActivity.java`, `ui/DeleteExpenseActivity.java`, `res/layout/activity_read_expenses.xml`, `res/layout/activity_create_expense.xml`, `res/layout/activity_update_expense.xml`, `res/layout/activity_delete_expense.xml` | `./gradlew assembleDebug` passes |
| **Wave 4** | `Verification & Refactor Auditor` | Read-only audit + deduplication cleanup if needed | `./gradlew testDebugUnitTest assembleDebug lintDebug` + emulator/device instrumented test if connected |

---

## Bite-Sized Implementation Tasks

### Task 1: Project Scaffold, Gradle Configuration, Theme Palette & Drawable Icons (Wave 0)

**Files:**
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\settings.gradle.kts`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\build.gradle.kts`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\gradle.properties`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\gradle\libs.versions.toml`
- Copy from `SQLITE`: `gradle/wrapper/*`, `gradlew`, `gradlew.bat`, `local.properties`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\build.gradle.kts`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\AndroidManifest.xml`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\res\values\colors.xml`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\res\values-night\colors.xml`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\res\values\strings.xml`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\res\values\themes.xml`
- Create: `C:\Users\provu\Desktop\android\PersonalExpenseTracker\app\src\main\res\values-night\themes.xml`
- Create: Vector drawables in `res/drawable/`: `ic_add.xml`, `ic_edit.xml`, `ic_delete.xml`, `ic_search.xml`, `ic_close.xml`, `ic_settings.xml`, `ic_view_card.xml`, `ic_view_table.xml`, `ic_sort.xml`, `ic_warning.xml`, `bg_pill_rounded.xml`, `bg_dialog_rounded.xml`

**Interfaces:**
- Produces: Gradle project namespace `com.group2.expensetracker`, all theme color tokens (`color_primary`, `color_surface`, `color_background`, `color_text_primary`, `color_text_secondary`, `color_border`, `color_danger`, `color_warning`), string resources, and vector drawables.

- [ ] **Step 1: Initialize Gradle wrapper and root project files**
  Copy `gradle/wrapper/*`, `gradlew`, `gradlew.bat`, and `local.properties` from `C:\Users\provu\Desktop\android\Final project system\SQLITE`, and write `settings.gradle.kts` (`rootProject.name = "PersonalExpenseTracker"`), `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, and `app/build.gradle.kts` (`namespace = "com.group2.expensetracker"`, `applicationId = "com.group2.expensetracker"`, `minSdk = 29`, `targetSdk = 37`, `compileSdk = 37`, `JavaVersion.VERSION_11`, `recyclerview:1.3.2`, `cardview:1.0.0`, `appcompat`, `material`, `constraintlayout`, `junit`, `espresso`).
- [ ] **Step 2: Write `values/colors.xml`, `values-night/colors.xml`, `themes.xml`, `strings.xml`, and vector drawables**
  Define Light & Dark Emerald/Slate palettes from Spec Section 2.1 and clean Material3 `NoActionBar` theme (`Theme.PersonalExpenseTracker`).
- [ ] **Step 3: Write `AndroidManifest.xml`**
  Declare `MainActivity` (`LAUNCHER`), `ReadExpensesActivity`, `CreateExpenseActivity`, `UpdateExpenseActivity`, `DeleteExpenseActivity`, `SettingsActivity` with `android:windowSoftInputMode="adjustResize"`.
- [ ] **Step 4: Verify Gradle configuration**
  Run: `./gradlew tasks --offline` (or `./gradlew tasks`) in `PersonalExpenseTracker`
  Expected: `BUILD SUCCESSFUL` with exit code 0.

---

### Task 2: Domain Models, Validation & Formatters (Wave 1 TDD + Wave 2A)

**Files:**
- Test: `app/src/test/java/com/group2/expensetracker/ExpenseModelAndValidatorTest.java`
- Test: `app/src/test/java/com/group2/expensetracker/CurrencyAndCategoryTest.java`
- Create: `app/src/main/java/com/group2/expensetracker/model/Expense.java`
- Create: `app/src/main/java/com/group2/expensetracker/model/ExpenseFilter.java`
- Create: `app/src/main/java/com/group2/expensetracker/model/ExpenseSummary.java`
- Create: `app/src/main/java/com/group2/expensetracker/model/CategoryBreakdown.java`
- Create: `app/src/main/java/com/group2/expensetracker/model/PagedResult.java`
- Create: `app/src/main/java/com/group2/expensetracker/validation/ValidationResult.java`
- Create: `app/src/main/java/com/group2/expensetracker/validation/ExpenseValidator.java`
- Create: `app/src/main/java/com/group2/expensetracker/util/CurrencyFormatter.java`
- Create: `app/src/main/java/com/group2/expensetracker/util/CategoryStyleHelper.java`

**Interfaces:**
- Produces:
  - `Expense(int id, String name, double amount, String category, String expenseDate, String notes, boolean essential, long createdAt, long updatedAt)` + encapsulated getters/setters (`setAmount` rejects `<= 0` via `IllegalArgumentException`).
  - `ExpenseFilter`: `searchQuery`, `category`, `sortField` (`"Date"`, `"Expense Name"`, `"Amount"`, `"Category"`, `"Expense ID"`), `sortAscending`, `page` (`>= 1`), `pageSize` (`10|20|30|50|100`).
  - `ExpenseValidator.validateForm(String name, String amountStr, String category, String dateStr)` -> `ValidationResult`.
  - `ExpenseValidator.parsePositiveId(String idStr)` -> `int` (or `-1` if invalid).
  - `CurrencyFormatter.format(String symbol, double amount)` -> e.g. `"₱1,250.50"`.
  - `CategoryStyleHelper.getCategories()` & `CategoryStyleHelper.getFilterCategories()` & `CategoryStyleHelper.getStyle(String category)`.

- [ ] **Step 1: Write failing JUnit 4 unit tests (Wave 1)**
  Write `ExpenseModelAndValidatorTest` covering: empty name rejection, blank/zero/negative/non-numeric amount rejection, valid decimal amount acceptance, invalid date format (`YYYY-MM-DD`) rejection, valid `parsePositiveId("12") == 12` and `parsePositiveId("abc") == -1`, and `Expense` setter encapsulation rule (`amount <= 0`). Write `CurrencyAndCategoryTest` covering currency formatting (`₱1,250.50`) and deterministic category badge lookups.
- [ ] **Step 2: Run unit tests to verify failure**
  Run: `./gradlew testDebugUnitTest`
  Expected: FAIL (classes not yet created).
- [ ] **Step 3: Implement `model/*`, `validation/*`, and `util/*` (Wave 2A)**
  Implement all 9 Java classes cleanly with JavaDoc/concise comments and zero duplication.
- [ ] **Step 4: Run unit tests to verify pass**
  Run: `./gradlew testDebugUnitTest`
  Expected: PASS (all unit tests green, exit code 0).

---

### Task 3: SQLite Contract, `ExpenseDBHelper`, `PreferencesHelper` & DB Tests (Wave 2B)

**Files:**
- Create: `app/src/main/java/com/group2/expensetracker/database/ExpenseContract.java`
- Create: `app/src/main/java/com/group2/expensetracker/database/ExpenseDBHelper.java`
- Create: `app/src/main/java/com/group2/expensetracker/storage/PreferencesHelper.java`
- Test: `app/src/androidTest/java/com/group2/expensetracker/ExpenseDBHelperTest.java`

**Interfaces:**
- Consumes: `model/*` from Task 2.
- Produces:
  - `ExpenseDBHelper`: `insertExpense(Expense)`, `updateExpense(Expense)`, `deleteExpense(int id)`, `getExpenseById(int id)`, `getAllExpenseLabels()` (for Update/Delete Spinners), `getPagedExpenses(ExpenseFilter)`, `getFilteredTotalAmount(ExpenseFilter)`, `getSummary()`, `getCategoryBreakdown()`, `getRecentExpenses(int limit)`.
  - `PreferencesHelper`: `getUsername()`, `setUsername(String)`, `getMonthlyBudget()`, `setMonthlyBudget(String)`, `getCurrencySymbol()`, `setCurrencySymbol(String)`, `isDarkMode()`, `setDarkMode(boolean)`, `isBudgetAlertEnabled()`, `setBudgetAlertEnabled(boolean)`, `getDefaultPageSize()`, `setDefaultPageSize(int)`, `getDefaultViewMode()`, `setDefaultViewMode(String)`, `saveDraft(...)`, `getDraft...()`, `clearDraft()`.

- [ ] **Step 1: Write `ExpenseContract.java`**
  Define `DB_NAME = "ExpenseTracker.db"`, `DB_VERSION = 1`, `TABLE_EXPENSES = "expenses"`, all column names, and `resolveOrderByColumn(String sortField)` whitelist map (`"Date" -> "expense_date"`, `"Expense Name" -> "expense_name"`, `"Amount" -> "amount"`, `"Category" -> "category"`, `"Expense ID" -> "id"`).
- [ ] **Step 2: Write `ExpenseDBHelper.java`**
  Extend `SQLiteOpenHelper`. Implement `onCreate` (table + 3 indexes), `onUpgrade`, `ContentValues`-based `insertExpense` & `updateExpense`, `deleteExpense`, and `Cursor`-based reads (every `Cursor` closed in `try/finally`, parameterized `?` bindings for search/filter/limit/offset).
- [ ] **Step 3: Write `PreferencesHelper.java`**
  Wrap `SharedPreferences` (`"ExpenseTrackerPrefs"`, `MODE_PRIVATE`) using `putString`/`putInt`/`putBoolean` + `apply()`.
- [ ] **Step 4: Write `ExpenseDBHelperTest.java` (AndroidJUnit4)**
  Test insert, read by ID, update, delete, search LIKE, category filter, sort ASC/DESC, and `LIMIT/OFFSET` pagination.
- [ ] **Step 5: Verify compilation**
  Run: `./gradlew compileDebugJavaWithJavac compileDebugAndroidTestJavaWithJavac`
  Expected: `BUILD SUCCESSFUL` with exit code 0.

---

### Task 4: Dual-Mode `ExpenseAdapter` & Floating Modal Dialogs (Wave 2C)

**Files:**
- Create: `app/src/main/res/layout/item_expense_card.xml`
- Create: `app/src/main/res/layout/item_expense_table_row.xml`
- Create: `app/src/main/res/layout/dialog_expense_form.xml`
- Create: `app/src/main/res/layout/dialog_confirm_delete.xml`
- Create: `app/src/main/res/layout/dialog_kpi_breakdown.xml`
- Create: `app/src/main/java/com/group2/expensetracker/adapter/ExpenseAdapter.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/ExpenseFormDialog.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/ConfirmDeleteDialog.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/KpiBreakdownDialog.java`

**Interfaces:**
- Consumes: `Expense`, `CategoryBreakdown`, `ExpenseValidator`, `CurrencyFormatter`, `CategoryStyleHelper`.
- Produces:
  - `ExpenseAdapter(List<Expense>, String currencySymbol, OnExpenseActionListener)` with `setViewMode(int mode)` (`VIEW_MODE_CARD = 0`, `VIEW_MODE_TABLE = 1`) and `updateData(List<Expense>, String currencySymbol)`.
  - `OnExpenseActionListener`: `onItemClick(Expense)`, `onEditClick(Expense)`, `onDeleteClick(Expense)`.
  - `ExpenseFormDialog.showCreate(Context, OnExpenseSavedListener)` & `ExpenseFormDialog.showEdit(Context, Expense, OnExpenseSavedListener)`.
  - `ConfirmDeleteDialog.show(Context, Expense, String currencySymbol, OnDeleteConfirmedListener)`.
  - `KpiBreakdownDialog.show(Context, List<CategoryBreakdown>, String currencySymbol, double grandTotal)`.

- [ ] **Step 1: Create `item_expense_card.xml` (`CardView`) and `item_expense_table_row.xml` (tabular row)**
  Ensure both expose matching semantics (`ID`, `Name`, `Category`, `Amount`, `Edit` icon button, `Delete` icon button) with accessible touch targets (`>= 40dp` / `48dp`).
- [ ] **Step 2: Create `dialog_expense_form.xml`, `dialog_confirm_delete.xml`, and `dialog_kpi_breakdown.xml`**
  Build rounded card modal layouts with clear `Save` / `Cancel` and `Yes` / `No` buttons and validation feedback.
- [ ] **Step 3: Implement `ExpenseAdapter.java`, `ExpenseFormDialog.java`, `ConfirmDeleteDialog.java`, and `KpiBreakdownDialog.java`**
  Wire `DatePickerDialog` in `ExpenseFormDialog`, pre-population in Edit mode, and `ExpenseValidator` checks before invoking `OnExpenseSavedListener`.
- [ ] **Step 4: Verify compilation**
  Run: `./gradlew compileDebugJavaWithJavac`
  Expected: `BUILD SUCCESSFUL` with exit code 0.

---

### Task 5: `BaseThemedActivity`, `MainActivity` Dashboard & `SettingsActivity` (Wave 3A)

**Files:**
- Create: `app/src/main/res/layout/activity_main.xml`
- Create: `app/src/main/res/layout/activity_settings.xml`
- Create: `app/src/main/java/com/group2/expensetracker/ui/BaseThemedActivity.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/MainActivity.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/SettingsActivity.java`

**Interfaces:**
- Consumes: `ExpenseDBHelper`, `PreferencesHelper`, `ExpenseAdapter`, `KpiBreakdownDialog`, `CurrencyFormatter`.
- Produces: `MainActivity` dashboard with live KPI cards, budget progress bar, 4 CRUD Intent buttons, Settings Intent button, Recent 3 `RecyclerView`, and `onResume()` auto-refresh; `SettingsActivity` persisting all `SharedPreferences` keys via `apply()`.

- [ ] **Step 1: Create `BaseThemedActivity.java`**
  Apply saved `dark_mode` via `AppCompatDelegate`, configure edge-to-edge `WindowCompat` + `ViewCompat.setOnApplyWindowInsetsListener` (matching `SQLITE/MainActivity.java`), and provide shared `setupToolbar(Toolbar, String title, boolean showBack)`.
- [ ] **Step 2: Create `activity_main.xml` & `MainActivity.java`**
  Implement KPI cards (tappable -> `KpiBreakdownDialog`), Monthly Budget `ProgressBar` + alert check, 4 explicit `Intent` navigation buttons (`CreateExpenseActivity`, `ReadExpensesActivity`, `UpdateExpenseActivity`, `DeleteExpenseActivity`), Settings action, and recent 3 expenses `RecyclerView` refreshed in `onResume()`.
- [ ] **Step 3: Create `activity_settings.xml` & `SettingsActivity.java`**
  Implement `EditText` (`username`, `monthly_budget`), `Spinner` (`currency`, `default_page_size`), `RadioGroup` (`CARD` vs `TABLE`), `Switch` (`dark_mode`), `CheckBox` (`budget_alert_enabled`), and `Save` button using `PreferencesHelper`.
- [ ] **Step 4: Verify compilation**
  Run: `./gradlew compileDebugJavaWithJavac`
  Expected: `BUILD SUCCESSFUL` with exit code 0.

---

### Task 6: Interactive `ReadExpensesActivity` & Dedicated CRUD Activities (Wave 3B)

**Files:**
- Create: `app/src/main/res/layout/activity_read_expenses.xml`
- Create: `app/src/main/res/layout/activity_create_expense.xml`
- Create: `app/src/main/res/layout/activity_update_expense.xml`
- Create: `app/src/main/res/layout/activity_delete_expense.xml`
- Create: `app/src/main/java/com/group2/expensetracker/ui/ReadExpensesActivity.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/CreateExpenseActivity.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/UpdateExpenseActivity.java`
- Create: `app/src/main/java/com/group2/expensetracker/ui/DeleteExpenseActivity.java`

**Interfaces:**
- Consumes: `BaseThemedActivity`, `ExpenseDBHelper`, `PreferencesHelper`, `ExpenseAdapter`, `ExpenseFormDialog`, `ConfirmDeleteDialog`, `KpiBreakdownDialog`, `ExpenseValidator`.
- Produces: Complete `ReadExpensesActivity` (300ms debounced search, Category filter, Sort field + Asc/Desc toggle, Card/Table view toggle, `+ Add` modal, Row Edit/Delete modals, KPI breakdown modal, 10/20/30/50/100 pagination, `onResume()` refresh, `onStop()`/`onDestroy()` handler cleanup) + dedicated `CreateExpenseActivity` (`onPause()` draft persistence), `UpdateExpenseActivity` (ID/Spinner record lookup + pre-fill), and `DeleteExpenseActivity` (ID/Spinner preview + Yes/No confirm).

- [ ] **Step 1: Create `activity_read_expenses.xml` & `ReadExpensesActivity.java`**
  Wire `searchHandler` 300ms debounce, Category/Sort/PageSize `Spinner`s, Asc/Desc toggle, Card/Table toggle + sticky table header, `+ Add` modal, Edit/Delete modals, KPI modal, `Prev`/`Next` pagination, `onResume()` reload, and `onStop()`/`onDestroy()` callback cleanup.
- [ ] **Step 2: Create `activity_create_expense.xml` & `CreateExpenseActivity.java`**
  Wire form validation, `ContentValues` insert, `Toast`, and `onPause()`/`onCreate()` draft preservation in `PreferencesHelper`.
- [ ] **Step 3: Create `activity_update_expense.xml` & `UpdateExpenseActivity.java`**
  Support `EXTRA_EXPENSE_ID` and Spinner/ID lookup, fetch and pre-fill fields via `Cursor`, validate, update via `ContentValues`, and `Toast`.
- [ ] **Step 4: Create `activity_delete_expense.xml` & `DeleteExpenseActivity.java`**
  Support `EXTRA_EXPENSE_ID` and Spinner/ID lookup, display target preview card, open `ConfirmDeleteDialog` (`Yes` / `No`), delete via SQLite, and `Toast`.
- [ ] **Step 5: Build APK & verify**
  Run: `./gradlew assembleDebug`
  Expected: `BUILD SUCCESSFUL` with exit code 0.

---

### Task 7: Final Full Verification & Audit (Wave 4)

- [ ] **Step 1: Run full unit test suite, debug build, and lint**
  Run: `./gradlew testDebugUnitTest assembleDebug lintDebug`
  Expected: All unit tests pass, `assembleDebug` succeeds, zero fatal lint errors.
- [ ] **Step 2: Verify rubric & lifecycle checklist**
  Confirm every requirement in `PT FOR ANDROID DEV.pdf` (Sections A–F) and every interactive control in the Spec maps to compiled, tested code with zero placeholders or unclosed `Cursor` instances.
- [ ] **Step 3: Optional live device/emulator verification**
  If an Android emulator or `adb` device is attached, run `./gradlew connectedDebugAndroidTest` and manually verify interactive flows.
