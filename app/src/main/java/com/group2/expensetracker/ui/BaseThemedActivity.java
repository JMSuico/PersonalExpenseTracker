package com.group2.expensetracker.ui;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.group2.expensetracker.database.ExpenseDBHelper;
import com.group2.expensetracker.model.CategoryBreakdown;
import com.group2.expensetracker.model.ExpenseSummary;
import com.group2.expensetracker.storage.PreferencesHelper;

import java.util.List;

/**
 * Shared base activity providing theme synchronization, edge-to-edge system bar insets,
 * toolbar configuration, toast helpers, dialog tracking, and lifecycle-managed DB/prefs access.
 */
public abstract class BaseThemedActivity extends AppCompatActivity {

    protected PreferencesHelper prefsHelper;
    protected ExpenseDBHelper dbHelper;
    private Dialog activeDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        prefsHelper = new PreferencesHelper(this);
        applyThemeFromPreferences();
        super.onCreate(savedInstanceState);
        dbHelper = new ExpenseDBHelper(this);
    }

    @Override
    protected void onDestroy() {
        dismissActiveDialog();
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    /**
     * Tracks a floating dialog so it is safely dismissed before {@link #onDestroy()} or replacement.
     */
    protected void trackDialog(@Nullable Dialog dialog) {
        dismissActiveDialog();
        activeDialog = dialog;
    }

    /**
     * Dismisses the currently tracked dialog if still showing.
     */
    protected void dismissActiveDialog() {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = null;
    }

    /**
     * Opens the category spending breakdown dialog populated from SQLite aggregates.
     */
    protected void openKpiBreakdownDialog() {
        ExpenseSummary summary = dbHelper.getSummary();
        List<CategoryBreakdown> breakdown = dbHelper.getCategoryBreakdown();
        trackDialog(KpiBreakdownDialog.show(
                this,
                breakdown,
                prefsHelper.getCurrencySymbol(),
                summary.getTotalCount(),
                summary.getTotalAmount()
        ));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /**
     * Synchronizes {@link AppCompatDelegate} night mode with the stored dark mode preference.
     */
    protected void applyThemeFromPreferences() {
        if (prefsHelper == null) {
            prefsHelper = new PreferencesHelper(this);
        }
        int desiredMode = prefsHelper.isDarkMode()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO;
        if (AppCompatDelegate.getDefaultNightMode() != desiredMode) {
            AppCompatDelegate.setDefaultNightMode(desiredMode);
        }
    }

    /**
     * Enables edge-to-edge rendering and pads {@code rootView} to stay clear of system bars.
     *
     * @param rootView root container of the activity layout
     */
    protected void applyEdgeToEdge(View rootView) {
        WindowCompat.enableEdgeToEdge(getWindow());
        if (rootView == null) {
            return;
        }
        final int initialLeft = rootView.getPaddingLeft();
        final int initialTop = rootView.getPaddingTop();
        final int initialRight = rootView.getPaddingRight();
        final int initialBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(
                    initialLeft + insets.left,
                    initialTop + insets.top,
                    initialRight + insets.right,
                    initialBottom + insets.bottom
            );
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }

    /**
     * Binds the provided {@link Toolbar} as the support action bar with title and optional back navigation.
     *
     * @param toolbar  toolbar instance in the current layout
     * @param title    title text to display
     * @param showBack {@code true} to show a back arrow that finishes the activity
     */
    protected void setupToolbar(Toolbar toolbar, String title, boolean showBack) {
        if (toolbar == null) {
            return;
        }
        if (title != null) {
            toolbar.setTitle(title);
        }
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            if (title != null) {
                actionBar.setTitle(title);
            }
            actionBar.setDisplayHomeAsUpEnabled(showBack);
            actionBar.setDisplayShowHomeEnabled(showBack);
        }
        if (showBack) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    /**
     * Displays a short {@link Toast} when the message is non-blank.
     *
     * @param message message text to show
     */
    protected void showToast(String message) {
        if (message != null && !message.trim().isEmpty()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Dismisses the soft keyboard associated with {@code view} or the currently focused view.
     *
     * @param view anchor view, or {@code null} to fall back to current focus
     */
    protected void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) {
            return;
        }
        View target = view != null ? view : getCurrentFocus();
        IBinder token = target != null ? target.getWindowToken() : getWindow().getDecorView().getWindowToken();
        if (token != null) {
            imm.hideSoftInputFromWindow(token, 0);
        }
    }
}
