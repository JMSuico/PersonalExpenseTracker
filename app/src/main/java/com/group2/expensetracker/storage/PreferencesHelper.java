package com.group2.expensetracker.storage;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences wrapper managing user profile, budget configuration,
 * theme/display defaults, and unsaved CreateExpenseActivity form drafts.
 */
public class PreferencesHelper {

    public static final String PREF_NAME = "ExpenseTrackerPrefs";
    public static final String VIEW_MODE_CARD = "CARD";
    public static final String VIEW_MODE_TABLE = "TABLE";

    private static final String KEY_USERNAME = "username";
    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";
    private static final String KEY_CURRENCY_SYMBOL = "currency_symbol";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_BUDGET_ALERT_ENABLED = "budget_alert_enabled";
    private static final String KEY_DEFAULT_PAGE_SIZE = "default_page_size";
    private static final String KEY_DEFAULT_VIEW_MODE = "default_view_mode";

    private static final String KEY_DRAFT_NAME = "draft_name";
    private static final String KEY_DRAFT_AMOUNT = "draft_amount";
    private static final String KEY_DRAFT_CATEGORY_INDEX = "draft_category_idx";
    private static final String KEY_DRAFT_NOTES = "draft_notes";
    private static final String KEY_DRAFT_ESSENTIAL = "draft_essential";
    private static final String KEY_DRAFT_HAS_PENDING = "draft_has_pending";

    private static final String DEFAULT_USERNAME = "User";
    private static final String DEFAULT_MONTHLY_BUDGET = "10000.00";
    private static final double DEFAULT_MONTHLY_BUDGET_VALUE = 10000.0;
    private static final String DEFAULT_CURRENCY_SYMBOL = "\u20B1";
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final SharedPreferences prefs;

    public PreferencesHelper(Context context) {
        Context appContext = context.getApplicationContext();
        Context targetContext = appContext != null ? appContext : context;
        this.prefs = targetContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getUsername() {
        String value = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME);
        return (value == null || value.trim().isEmpty()) ? DEFAULT_USERNAME : value;
    }

    public void setUsername(String username) {
        String sanitized = (username == null || username.trim().isEmpty())
                ? DEFAULT_USERNAME
                : username.trim();
        prefs.edit().putString(KEY_USERNAME, sanitized).apply();
    }

    public String getMonthlyBudget() {
        String value = prefs.getString(KEY_MONTHLY_BUDGET, DEFAULT_MONTHLY_BUDGET);
        return (value == null || value.trim().isEmpty()) ? DEFAULT_MONTHLY_BUDGET : value;
    }

    public void setMonthlyBudget(String monthlyBudget) {
        String sanitized = (monthlyBudget == null || monthlyBudget.trim().isEmpty())
                ? DEFAULT_MONTHLY_BUDGET
                : monthlyBudget.trim();
        prefs.edit().putString(KEY_MONTHLY_BUDGET, sanitized).apply();
    }

    /**
     * Parses the stored monthly budget string as a non-negative finite double.
     *
     * @return Parsed monthly budget value, defaulting to 10000.0 if invalid
     */
    public double getMonthlyBudgetValue() {
        try {
            double parsed = Double.parseDouble(getMonthlyBudget().trim());
            return (Double.isFinite(parsed) && parsed >= 0.0) ? parsed : DEFAULT_MONTHLY_BUDGET_VALUE;
        } catch (NumberFormatException e) {
            return DEFAULT_MONTHLY_BUDGET_VALUE;
        }
    }

    public String getCurrencySymbol() {
        String value = prefs.getString(KEY_CURRENCY_SYMBOL, DEFAULT_CURRENCY_SYMBOL);
        return (value == null || value.trim().isEmpty()) ? DEFAULT_CURRENCY_SYMBOL : value;
    }

    public void setCurrencySymbol(String currencySymbol) {
        String sanitized = (currencySymbol == null || currencySymbol.trim().isEmpty())
                ? DEFAULT_CURRENCY_SYMBOL
                : currencySymbol.trim();
        prefs.edit().putString(KEY_CURRENCY_SYMBOL, sanitized).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean darkMode) {
        prefs.edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
    }

    public boolean isBudgetAlertEnabled() {
        return prefs.getBoolean(KEY_BUDGET_ALERT_ENABLED, true);
    }

    public void setBudgetAlertEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BUDGET_ALERT_ENABLED, enabled).apply();
    }

    public int getDefaultPageSize() {
        int size = prefs.getInt(KEY_DEFAULT_PAGE_SIZE, DEFAULT_PAGE_SIZE);
        return size > 0 ? size : DEFAULT_PAGE_SIZE;
    }

    public void setDefaultPageSize(int pageSize) {
        int safeSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;
        prefs.edit().putInt(KEY_DEFAULT_PAGE_SIZE, safeSize).apply();
    }

    public String getDefaultViewMode() {
        String mode = prefs.getString(KEY_DEFAULT_VIEW_MODE, VIEW_MODE_CARD);
        return VIEW_MODE_TABLE.equals(mode) ? VIEW_MODE_TABLE : VIEW_MODE_CARD;
    }

    public void setDefaultViewMode(String viewMode) {
        String safeMode = VIEW_MODE_TABLE.equals(viewMode) ? VIEW_MODE_TABLE : VIEW_MODE_CARD;
        prefs.edit().putString(KEY_DEFAULT_VIEW_MODE, safeMode).apply();
    }

    public void saveDraft(String name, String amount, int categoryIndex, String notes, boolean essential) {
        prefs.edit()
                .putString(KEY_DRAFT_NAME, name != null ? name : "")
                .putString(KEY_DRAFT_AMOUNT, amount != null ? amount : "")
                .putInt(KEY_DRAFT_CATEGORY_INDEX, Math.max(0, categoryIndex))
                .putString(KEY_DRAFT_NOTES, notes != null ? notes : "")
                .putBoolean(KEY_DRAFT_ESSENTIAL, essential)
                .putBoolean(KEY_DRAFT_HAS_PENDING, true)
                .apply();
    }

    public boolean hasPendingDraft() {
        return prefs.getBoolean(KEY_DRAFT_HAS_PENDING, false);
    }

    public String getDraftName() {
        return prefs.getString(KEY_DRAFT_NAME, "");
    }

    public String getDraftAmount() {
        return prefs.getString(KEY_DRAFT_AMOUNT, "");
    }

    public int getDraftCategoryIndex() {
        return prefs.getInt(KEY_DRAFT_CATEGORY_INDEX, 0);
    }

    public String getDraftNotes() {
        return prefs.getString(KEY_DRAFT_NOTES, "");
    }

    public boolean isDraftEssential() {
        return prefs.getBoolean(KEY_DRAFT_ESSENTIAL, false);
    }

    public void clearDraft() {
        prefs.edit()
                .remove(KEY_DRAFT_NAME)
                .remove(KEY_DRAFT_AMOUNT)
                .remove(KEY_DRAFT_CATEGORY_INDEX)
                .remove(KEY_DRAFT_NOTES)
                .remove(KEY_DRAFT_ESSENTIAL)
                .remove(KEY_DRAFT_HAS_PENDING)
                .apply();
    }
}
