package com.group2.expensetracker.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.adapter.ExpenseAdapter;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.model.ExpenseSummary;
import com.group2.expensetracker.util.CurrencyFormatter;

import java.util.List;

/**
 * Dashboard home screen presenting greeting, budget progress, tappable KPI cards,
 * explicit navigation to CRUD activities, and a preview of the 3 most recent expenses.
 */
public class MainActivity extends BaseThemedActivity {

    private static final int RECENT_PREVIEW_LIMIT = 3;
    private static final double WARNING_THRESHOLD_PERCENT = 80.0;
    private static final double EXCEEDED_THRESHOLD_PERCENT = 100.0;

    private TextView tvWelcome;
    private TextView tvBudgetSummary;
    private TextView tvKpiTotalCount;
    private TextView tvKpiTotalSpent;
    private TextView tvKpiTopCategory;
    private TextView tvKpiActiveCategories;
    private ProgressBar progressBudget;
    private TextView tvBudgetPercent;
    private TextView tvBudgetSpentDetail;
    private TextView tvBudgetAlert;
    private TextView tvRecentEmpty;
    private ExpenseAdapter recentAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applyEdgeToEdge(findViewById(R.id.main));

        Toolbar toolbarMain = findViewById(R.id.toolbarMain);
        setupToolbar(toolbarMain, getString(R.string.app_name), false);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(getString(R.string.dashboard_subtitle));
        }

        bindViews();
        setupRecycler();
        wireListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeFromPreferences();
        refreshDashboard();
    }

    private void bindViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvBudgetSummary = findViewById(R.id.tvBudgetSummary);
        tvKpiTotalCount = findViewById(R.id.tvKpiTotalCount);
        tvKpiTotalSpent = findViewById(R.id.tvKpiTotalSpent);
        tvKpiTopCategory = findViewById(R.id.tvKpiTopCategory);
        tvKpiActiveCategories = findViewById(R.id.tvKpiActiveCategories);
        progressBudget = findViewById(R.id.progressBudget);
        tvBudgetPercent = findViewById(R.id.tvBudgetPercent);
        tvBudgetSpentDetail = findViewById(R.id.tvBudgetSpentDetail);
        tvBudgetAlert = findViewById(R.id.tvBudgetAlert);
        tvRecentEmpty = findViewById(R.id.tvRecentEmpty);
    }

    private void setupRecycler() {
        RecyclerView recyclerRecentExpenses = findViewById(R.id.recyclerRecentExpenses);
        recyclerRecentExpenses.setLayoutManager(new LinearLayoutManager(this));
        recentAdapter = new ExpenseAdapter(null, prefsHelper.getCurrencySymbol(), null);
        recyclerRecentExpenses.setAdapter(recentAdapter);
    }

    private void wireListeners() {
        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class))
        );

        View.OnClickListener kpiClickListener = v -> openKpiBreakdownDialog();
        CardView cardKpiCount = findViewById(R.id.cardKpiCount);
        CardView cardKpiSpent = findViewById(R.id.cardKpiSpent);
        CardView cardKpiCategories = findViewById(R.id.cardKpiCategories);
        cardKpiCount.setOnClickListener(kpiClickListener);
        cardKpiSpent.setOnClickListener(kpiClickListener);
        cardKpiCategories.setOnClickListener(kpiClickListener);

        MaterialButton btnCreateExpense = findViewById(R.id.btnCreateExpense);
        MaterialButton btnReadExpenses = findViewById(R.id.btnReadExpenses);
        MaterialButton btnUpdateExpense = findViewById(R.id.btnUpdateExpense);
        MaterialButton btnDeleteExpense = findViewById(R.id.btnDeleteExpense);
        MaterialButton btnViewAll = findViewById(R.id.btnViewAll);

        btnCreateExpense.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreateExpenseActivity.class))
        );
        btnReadExpenses.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReadExpensesActivity.class))
        );
        btnUpdateExpense.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, UpdateExpenseActivity.class))
        );
        btnDeleteExpense.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DeleteExpenseActivity.class))
        );
        btnViewAll.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReadExpensesActivity.class))
        );
    }

    private void refreshDashboard() {
        String username = prefsHelper.getUsername();
        String currencySymbol = prefsHelper.getCurrencySymbol();
        double monthlyBudget = prefsHelper.getMonthlyBudgetValue();
        boolean budgetAlertEnabled = prefsHelper.isBudgetAlertEnabled();

        tvWelcome.setText(getString(R.string.welcome_back_format, username));
        tvBudgetSummary.setText(getString(
                R.string.monthly_budget_format,
                CurrencyFormatter.format(currencySymbol, monthlyBudget)
        ));

        ExpenseSummary summary = dbHelper.getSummary();
        tvKpiTotalCount.setText(String.valueOf(summary.getTotalCount()));
        tvKpiTotalSpent.setText(CurrencyFormatter.format(currencySymbol, summary.getTotalAmount()));
        tvKpiTopCategory.setText(summary.getTopCategory());
        int activeCategories = summary.getActiveCategoriesCount();
        tvKpiActiveCategories.setText(
                activeCategories == 1
                        ? getString(R.string.categories_count_single)
                        : getString(R.string.categories_count_plural, activeCategories)
        );

        updateBudgetProgress(summary.getTotalAmount(), monthlyBudget, currencySymbol, budgetAlertEnabled);

        List<Expense> recentExpenses = dbHelper.getRecentExpenses(RECENT_PREVIEW_LIMIT);
        recentAdapter.updateData(recentExpenses, currencySymbol);
        tvRecentEmpty.setVisibility(recentExpenses.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateBudgetProgress(
            double totalSpent,
            double monthlyBudget,
            String currencySymbol,
            boolean alertEnabled
    ) {
        double rawPercent = monthlyBudget > 0.0 ? (totalSpent / monthlyBudget) * 100.0 : 0.0;
        int clampedProgress = Math.max(0, Math.min(100, (int) Math.round(rawPercent)));
        int displayPercent = Math.max(0, (int) Math.round(rawPercent));

        progressBudget.setProgress(clampedProgress);
        tvBudgetPercent.setText(getString(R.string.budget_used_format, displayPercent));
        tvBudgetSpentDetail.setText(getString(
                R.string.budget_spent_detail_format,
                CurrencyFormatter.format(currencySymbol, totalSpent),
                CurrencyFormatter.format(currencySymbol, monthlyBudget)
        ));

        int tintColorRes;
        if (rawPercent >= EXCEEDED_THRESHOLD_PERCENT) {
            tintColorRes = R.color.color_danger;
        } else if (rawPercent >= WARNING_THRESHOLD_PERCENT) {
            tintColorRes = R.color.color_warning;
        } else {
            tintColorRes = R.color.color_primary;
        }
        progressBudget.setProgressTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, tintColorRes))
        );

        if (alertEnabled && rawPercent >= EXCEEDED_THRESHOLD_PERCENT) {
            tvBudgetAlert.setText(R.string.budget_alert_exceeded);
            tvBudgetAlert.setTextColor(ContextCompat.getColor(this, R.color.color_danger));
            tvBudgetAlert.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_danger_soft))
            );
            tvBudgetAlert.setVisibility(View.VISIBLE);
        } else if (alertEnabled && rawPercent >= WARNING_THRESHOLD_PERCENT) {
            tvBudgetAlert.setText(R.string.budget_alert_warning);
            tvBudgetAlert.setTextColor(ContextCompat.getColor(this, R.color.color_warning));
            tvBudgetAlert.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_warning_soft))
            );
            tvBudgetAlert.setVisibility(View.VISIBLE);
        } else {
            tvBudgetAlert.setVisibility(View.GONE);
        }
    }
}
