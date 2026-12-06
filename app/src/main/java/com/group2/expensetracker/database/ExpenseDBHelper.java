package com.group2.expensetracker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.group2.expensetracker.model.CategoryBreakdown;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.model.ExpenseFilter;
import com.group2.expensetracker.model.ExpenseSummary;
import com.group2.expensetracker.model.PagedResult;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper managing the expenses table, indexes, ContentValues mutations,
 * and parameterized paged/aggregate queries.
 */
public class ExpenseDBHelper extends SQLiteOpenHelper {

    private static final String ALL_CATEGORIES = "All Categories";
    private static final String EMPTY_TOP_CATEGORY = "None";

    /**
     * Lightweight projection for expense lookup dropdowns (defers notes and timestamp columns).
     */
    public static final class ExpenseLookupItem {
        private final int id;
        private final String name;
        private final double amount;

        public ExpenseLookupItem(int id, String name, double amount) {
            this.id = id;
            this.name = name;
            this.amount = amount;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getAmount() {
            return amount;
        }
    }

    public ExpenseDBHelper(Context context) {
        super(context, ExpenseContract.DB_NAME, null, ExpenseContract.DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSql = "CREATE TABLE " + ExpenseContract.TABLE_EXPENSES + " ("
                + ExpenseContract.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ExpenseContract.COL_NAME + " TEXT NOT NULL, "
                + ExpenseContract.COL_AMOUNT + " REAL NOT NULL, "
                + ExpenseContract.COL_CATEGORY + " TEXT NOT NULL, "
                + ExpenseContract.COL_DATE + " TEXT NOT NULL, "
                + ExpenseContract.COL_NOTES + " TEXT DEFAULT '', "
                + ExpenseContract.COL_ESSENTIAL + " INTEGER NOT NULL DEFAULT 0, "
                + ExpenseContract.COL_CREATED_AT + " INTEGER NOT NULL, "
                + ExpenseContract.COL_UPDATED_AT + " INTEGER NOT NULL"
                + ")";
        db.execSQL(createTableSql);

        db.execSQL("CREATE INDEX " + ExpenseContract.IDX_CATEGORY
                + " ON " + ExpenseContract.TABLE_EXPENSES + "(" + ExpenseContract.COL_CATEGORY + ")");
        db.execSQL("CREATE INDEX " + ExpenseContract.IDX_NAME
                + " ON " + ExpenseContract.TABLE_EXPENSES + "(" + ExpenseContract.COL_NAME + ")");
        db.execSQL("CREATE INDEX " + ExpenseContract.IDX_DATE
                + " ON " + ExpenseContract.TABLE_EXPENSES + "(" + ExpenseContract.COL_DATE + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + ExpenseContract.TABLE_EXPENSES);
        onCreate(db);
    }

    /**
     * Inserts a new expense record using ContentValues.
     *
     * @param expense Expense entity to persist
     * @return Newly generated row ID, or -1 if insertion fails
     */
    public long insertExpense(Expense expense) {
        if (expense == null) {
            return -1L;
        }
        long now = System.currentTimeMillis();
        long createdAt = expense.getCreatedAt() > 0L ? expense.getCreatedAt() : now;
        long updatedAt = expense.getUpdatedAt() > 0L ? expense.getUpdatedAt() : now;

        ContentValues values = buildCommonContentValues(expense, updatedAt);
        values.put(ExpenseContract.COL_CREATED_AT, createdAt);

        SQLiteDatabase db = getWritableDatabase();
        return db.insert(ExpenseContract.TABLE_EXPENSES, null, values);
    }

    /**
     * Updates an existing expense record identified by its ID using ContentValues.
     *
     * @param expense Expense entity containing updated values and valid positive ID
     * @return true if at least one row was updated
     */
    public boolean updateExpense(Expense expense) {
        if (expense == null || expense.getId() <= 0) {
            return false;
        }
        ContentValues values = buildCommonContentValues(expense, System.currentTimeMillis());

        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(
                ExpenseContract.TABLE_EXPENSES,
                values,
                ExpenseContract.COL_ID + "=?",
                new String[]{String.valueOf(expense.getId())}
        );
        return rows > 0;
    }

    /**
     * Deletes an expense record by ID.
     *
     * @param id Expense primary key ID
     * @return true if a row was deleted
     */
    public boolean deleteExpense(int id) {
        if (id <= 0) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                ExpenseContract.TABLE_EXPENSES,
                ExpenseContract.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    /**
     * Fetches a single expense record by ID.
     *
     * @param id Expense primary key ID
     * @return Matching Expense or null if not found
     */
    public Expense getExpenseById(int id) {
        if (id <= 0) {
            return null;
        }
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                ExpenseContract.TABLE_EXPENSES,
                null,
                ExpenseContract.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return mapCursorToExpense(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    /**
     * Retrieves all expense records ordered by expense date descending, then ID descending.
     *
     * @return List of all persisted expenses
     */
    public List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String orderBy = ExpenseContract.COL_DATE + " DESC, " + ExpenseContract.COL_ID + " DESC";
        Cursor cursor = db.query(
                ExpenseContract.TABLE_EXPENSES,
                null,
                null,
                null,
                null,
                null,
                orderBy
        );
        try {
            while (cursor.moveToNext()) {
                expenses.add(mapCursorToExpense(cursor));
            }
        } finally {
            cursor.close();
        }
        return expenses;
    }

    /**
     * Retrieves lightweight lookup projections (id, name, amount) bounded by {@code limit},
     * deferring heavy notes and audit columns for selector dropdowns.
     */
    public List<ExpenseLookupItem> getExpenseLookupItems(int limit) {
        List<ExpenseLookupItem> items = new ArrayList<>();
        if (limit <= 0) {
            return items;
        }
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + ExpenseContract.COL_ID + ", "
                + ExpenseContract.COL_NAME + ", "
                + ExpenseContract.COL_AMOUNT
                + " FROM " + ExpenseContract.TABLE_EXPENSES
                + " ORDER BY " + ExpenseContract.COL_DATE + " DESC, " + ExpenseContract.COL_ID + " DESC"
                + " LIMIT ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(limit)});
        try {
            while (cursor.moveToNext()) {
                items.add(new ExpenseLookupItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2)
                ));
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    /**
     * Executes a parameterized filtered, sorted, and paginated query over expenses.
     * Clamps currentPage into [1, totalPages].
     *
     * @param filter Query criteria (search query, category, sort field/direction, page, pageSize)
     * @return PagedResult containing page items, total matching count, clamped page, and page size
     */
    public PagedResult getPagedExpenses(ExpenseFilter filter) {
        ExpenseFilter effectiveFilter = filter != null ? filter : new ExpenseFilter();
        List<String> whereArgs = new ArrayList<>();
        String whereClause = buildWhereClause(effectiveFilter, whereArgs);

        SQLiteDatabase db = getReadableDatabase();
        int totalCount = 0;
        String countSql = "SELECT COUNT(*) FROM " + ExpenseContract.TABLE_EXPENSES + whereClause;
        Cursor countCursor = db.rawQuery(countSql, whereArgs.toArray(new String[0]));
        try {
            if (countCursor.moveToFirst()) {
                totalCount = countCursor.getInt(0);
            }
        } finally {
            countCursor.close();
        }

        int pageSize = Math.max(1, effectiveFilter.getPageSize());
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / pageSize));
        int currentPage = Math.max(1, Math.min(effectiveFilter.getPage(), totalPages));
        int offset = (currentPage - 1) * pageSize;

        List<Expense> items = new ArrayList<>();
        if (totalCount == 0) {
            return new PagedResult(items, 0, currentPage, pageSize);
        }

        String orderByColumn = ExpenseContract.resolveOrderByColumn(effectiveFilter.getSortField());
        String direction = effectiveFilter.isSortAscending() ? "ASC" : "DESC";
        String orderByClause = ExpenseContract.COL_ID.equals(orderByColumn)
                ? orderByColumn + " " + direction
                : orderByColumn + " " + direction + ", " + ExpenseContract.COL_ID + " " + direction;

        List<String> queryArgs = new ArrayList<>(whereArgs);
        queryArgs.add(String.valueOf(pageSize));
        queryArgs.add(String.valueOf(offset));

        String dataSql = "SELECT * FROM " + ExpenseContract.TABLE_EXPENSES
                + whereClause
                + " ORDER BY " + orderByClause
                + " LIMIT ? OFFSET ?";

        Cursor dataCursor = db.rawQuery(dataSql, queryArgs.toArray(new String[0]));
        try {
            while (dataCursor.moveToNext()) {
                items.add(mapCursorToExpense(dataCursor));
            }
        } finally {
            dataCursor.close();
        }

        return new PagedResult(items, totalCount, currentPage, pageSize);
    }

    /**
     * Computes the total amount of expenses matching the supplied filter.
     *
     * @param filter Active filter criteria
     * @return Sum of matching amounts, or 0.0 when no records match
     */
    public double getFilteredTotalAmount(ExpenseFilter filter) {
        List<String> args = new ArrayList<>();
        String whereClause = buildWhereClause(filter, args);
        String sql = "SELECT COALESCE(SUM(" + ExpenseContract.COL_AMOUNT + "), 0) FROM "
                + ExpenseContract.TABLE_EXPENSES + whereClause;

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args.toArray(new String[0]));
        try {
            if (cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
            return 0.0;
        } finally {
            cursor.close();
        }
    }

    /**
     * Counts how many expenses matching the supplied filter are marked as essential.
     *
     * @param filter Active filter criteria
     * @return Count of matching essential expenses
     */
    public int getFilteredEssentialCount(ExpenseFilter filter) {
        List<String> args = new ArrayList<>();
        String whereClause = buildWhereClause(filter, args);
        String sql = "SELECT COALESCE(SUM(CASE WHEN " + ExpenseContract.COL_ESSENTIAL
                + " = 1 THEN 1 ELSE 0 END), 0) FROM "
                + ExpenseContract.TABLE_EXPENSES + whereClause;

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args.toArray(new String[0]));
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } finally {
            cursor.close();
        }
    }

    /**
     * Computes overall dashboard KPI aggregates across all persisted expenses.
     *
     * @return ExpenseSummary containing totals, essential count, top category, and active category count
     */
    public ExpenseSummary getSummary() {
        SQLiteDatabase db = getReadableDatabase();
        int totalCount = 0;
        double totalAmount = 0.0;
        int essentialCount = 0;
        int activeCategoriesCount = 0;
        String topCategory = EMPTY_TOP_CATEGORY;

        String summarySql = "SELECT COUNT(*), "
                + "COALESCE(SUM(" + ExpenseContract.COL_AMOUNT + "), 0), "
                + "COALESCE(SUM(CASE WHEN " + ExpenseContract.COL_ESSENTIAL + " = 1 THEN 1 ELSE 0 END), 0), "
                + "COUNT(DISTINCT " + ExpenseContract.COL_CATEGORY + ") "
                + "FROM " + ExpenseContract.TABLE_EXPENSES;

        Cursor summaryCursor = db.rawQuery(summarySql, null);
        try {
            if (summaryCursor.moveToFirst()) {
                totalCount = summaryCursor.getInt(0);
                totalAmount = summaryCursor.getDouble(1);
                essentialCount = summaryCursor.getInt(2);
                activeCategoriesCount = summaryCursor.getInt(3);
            }
        } finally {
            summaryCursor.close();
        }

        if (totalCount > 0) {
            String topCategorySql = "SELECT " + ExpenseContract.COL_CATEGORY
                    + " FROM " + ExpenseContract.TABLE_EXPENSES
                    + " GROUP BY " + ExpenseContract.COL_CATEGORY
                    + " ORDER BY SUM(" + ExpenseContract.COL_AMOUNT + ") DESC, "
                    + ExpenseContract.COL_CATEGORY + " ASC LIMIT 1";
            Cursor topCursor = db.rawQuery(topCategorySql, null);
            try {
                if (topCursor.moveToFirst()) {
                    topCategory = topCursor.getString(0);
                }
            } finally {
                topCursor.close();
            }
        }

        return new ExpenseSummary(totalCount, totalAmount, essentialCount, topCategory, activeCategoriesCount);
    }

    /**
     * Computes per-category count, total amount, and share percentage ordered by spend descending.
     *
     * @return List of CategoryBreakdown items
     */
    public List<CategoryBreakdown> getCategoryBreakdown() {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + ExpenseContract.COL_CATEGORY + ", "
                + "COUNT(*), "
                + "COALESCE(SUM(" + ExpenseContract.COL_AMOUNT + "), 0) AS total_amount "
                + "FROM " + ExpenseContract.TABLE_EXPENSES
                + " GROUP BY " + ExpenseContract.COL_CATEGORY
                + " ORDER BY total_amount DESC, " + ExpenseContract.COL_CATEGORY + " ASC";

        List<String> categories = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        List<Double> amounts = new ArrayList<>();
        double grandTotal = 0.0;

        Cursor cursor = db.rawQuery(sql, null);
        try {
            while (cursor.moveToNext()) {
                String category = cursor.getString(0);
                int count = cursor.getInt(1);
                double amount = cursor.getDouble(2);
                categories.add(category);
                counts.add(count);
                amounts.add(amount);
                grandTotal += amount;
            }
        } finally {
            cursor.close();
        }

        List<CategoryBreakdown> breakdowns = new ArrayList<>(categories.size());
        for (int i = 0; i < categories.size(); i++) {
            double amount = amounts.get(i);
            double percentage = grandTotal > 0.0 ? (amount / grandTotal) * 100.0 : 0.0;
            breakdowns.add(new CategoryBreakdown(categories.get(i), counts.get(i), amount, percentage));
        }
        return breakdowns;
    }

    /**
     * Returns the most recent expenses ordered by expense date descending, then ID descending.
     *
     * @param limit Maximum number of records to return
     * @return List of up to {@code limit} recent expenses
     */
    public List<Expense> getRecentExpenses(int limit) {
        List<Expense> expenses = new ArrayList<>();
        if (limit <= 0) {
            return expenses;
        }
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + ExpenseContract.TABLE_EXPENSES
                + " ORDER BY " + ExpenseContract.COL_DATE + " DESC, " + ExpenseContract.COL_ID + " DESC"
                + " LIMIT ?";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(limit)});
        try {
            while (cursor.moveToNext()) {
                expenses.add(mapCursorToExpense(cursor));
            }
        } finally {
            cursor.close();
        }
        return expenses;
    }

    /**
     * Builds a parameterized SQL WHERE clause (prefixed with " WHERE " when non-empty)
     * and appends corresponding bind arguments to {@code args}.
     */
    private String buildWhereClause(ExpenseFilter filter, List<String> args) {
        if (filter == null) {
            return "";
        }
        List<String> conditions = new ArrayList<>();

        String searchQuery = filter.getSearchQuery();
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String likePattern = "%" + escapeLikePattern(searchQuery.trim()) + "%";
            conditions.add("(" + ExpenseContract.COL_NAME + " LIKE ? ESCAPE '\\' OR "
                    + ExpenseContract.COL_CATEGORY + " LIKE ? ESCAPE '\\' OR "
                    + ExpenseContract.COL_NOTES + " LIKE ? ESCAPE '\\' OR "
                    + "CAST(" + ExpenseContract.COL_ID + " AS TEXT) LIKE ? ESCAPE '\\')");
            args.add(likePattern);
            args.add(likePattern);
            args.add(likePattern);
            args.add(likePattern);
        }

        String category = filter.getCategory();
        if (category != null && !category.trim().isEmpty()
                && !ALL_CATEGORIES.equalsIgnoreCase(category.trim())) {
            conditions.add(ExpenseContract.COL_CATEGORY + " = ?");
            args.add(category.trim());
        }

        if (conditions.isEmpty()) {
            return "";
        }
        return " WHERE " + String.join(" AND ", conditions);
    }

    private String escapeLikePattern(String raw) {
        return raw.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private ContentValues buildCommonContentValues(Expense expense, long updatedAt) {
        ContentValues values = new ContentValues();
        values.put(ExpenseContract.COL_NAME, expense.getName());
        values.put(ExpenseContract.COL_AMOUNT, expense.getAmount());
        values.put(ExpenseContract.COL_CATEGORY, expense.getCategory());
        values.put(ExpenseContract.COL_DATE, expense.getExpenseDate());
        values.put(ExpenseContract.COL_NOTES, expense.getNotes() != null ? expense.getNotes() : "");
        values.put(ExpenseContract.COL_ESSENTIAL, expense.isEssential() ? 1 : 0);
        values.put(ExpenseContract.COL_UPDATED_AT, updatedAt);
        return values;
    }

    private Expense mapCursorToExpense(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(ExpenseContract.COL_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(ExpenseContract.COL_NAME));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(ExpenseContract.COL_AMOUNT));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(ExpenseContract.COL_CATEGORY));
        String expenseDate = cursor.getString(cursor.getColumnIndexOrThrow(ExpenseContract.COL_DATE));
        String notes = cursor.getString(cursor.getColumnIndexOrThrow(ExpenseContract.COL_NOTES));
        boolean essential = cursor.getInt(cursor.getColumnIndexOrThrow(ExpenseContract.COL_ESSENTIAL)) == 1;
        long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(ExpenseContract.COL_CREATED_AT));
        long updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow(ExpenseContract.COL_UPDATED_AT));

        return new Expense(
                id,
                name,
                amount,
                category,
                expenseDate,
                notes != null ? notes : "",
                essential,
                createdAt,
                updatedAt
        );
    }
}
