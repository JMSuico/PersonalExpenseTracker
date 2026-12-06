package com.group2.expensetracker.database;

import java.util.Map;

/**
 * Schema constants and safe sort-column whitelist for the SQLite expenses database.
 */
public final class ExpenseContract {

    public static final String DB_NAME = "ExpenseTracker.db";
    public static final int DB_VERSION = 1;
    public static final String TABLE_EXPENSES = "expenses";

    public static final String COL_ID = "id";
    public static final String COL_NAME = "expense_name";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "expense_date";
    public static final String COL_NOTES = "notes";
    public static final String COL_ESSENTIAL = "is_essential";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_UPDATED_AT = "updated_at";

    public static final String IDX_CATEGORY = "idx_expenses_category";
    public static final String IDX_NAME = "idx_expenses_name";
    public static final String IDX_DATE = "idx_expenses_date";

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "Date", COL_DATE,
            "Expense Name", COL_NAME,
            "Amount", COL_AMOUNT,
            "Category", COL_CATEGORY,
            "Expense ID", COL_ID
    );

    private ExpenseContract() {
    }

    /**
     * Maps a UI sort field label to a whitelisted SQLite column name to prevent SQL injection.
     *
     * @param sortField UI label such as "Date", "Expense Name", "Amount", "Category", or "Expense ID"
     * @return Whitelisted SQLite column name, defaulting to {@link #COL_DATE}
     */
    public static String resolveOrderByColumn(String sortField) {
        if (sortField == null) {
            return COL_DATE;
        }
        return SORT_COLUMN_MAP.getOrDefault(sortField.trim(), COL_DATE);
    }
}
