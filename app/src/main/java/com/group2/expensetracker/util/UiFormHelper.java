package com.group2.expensetracker.util;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.group2.expensetracker.R;
import com.group2.expensetracker.database.ExpenseDBHelper;
import com.group2.expensetracker.validation.ValidationResult;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shared UI helpers for spinners, ISO date picking, validation field errors, and category pills.
 */
public final class UiFormHelper {

    private UiFormHelper() {
    }

    /**
     * Populates a category {@link Spinner} using {@link CategoryStyleHelper#getCategories()}.
     */
    public static ArrayAdapter<String> setupCategorySpinner(
            @NonNull Context context,
            @NonNull Spinner spinner
    ) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                CategoryStyleHelper.getCategories()
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        return adapter;
    }

    /**
     * Selects the matching string item in a {@link Spinner} if present.
     */
    public static void selectSpinnerValue(
            @NonNull Spinner spinner,
            @NonNull ArrayAdapter<String> adapter,
            @Nullable String targetValue
    ) {
        if (targetValue == null) {
            return;
        }
        for (int i = 0; i < adapter.getCount(); i++) {
            if (targetValue.equals(adapter.getItem(i))) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    /**
     * Populates a lightweight expense lookup {@link Spinner} and returns the matched index (0 if none).
     */
    public static int populateExpenseLookupSpinner(
            @NonNull Context context,
            @NonNull Spinner spinner,
            @NonNull List<ExpenseDBHelper.ExpenseLookupItem> expenses,
            @Nullable String currencySymbol,
            int targetExpenseId
    ) {
        List<String> labels = new ArrayList<>(expenses.size() + 1);
        labels.add(context.getString(R.string.select_expense_hint));

        int matchPosition = 0;
        for (int i = 0; i < expenses.size(); i++) {
            ExpenseDBHelper.ExpenseLookupItem item = expenses.get(i);
            labels.add(String.format(
                    Locale.US,
                    "#%d - %s (%s)",
                    item.getId(),
                    item.getName(),
                    CurrencyFormatter.format(currencySymbol, item.getAmount())
            ));
            if (item.getId() == targetExpenseId) {
                matchPosition = i + 1;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(matchPosition);
        return matchPosition;
    }

    /**
     * Synchronizes a lookup {@link Spinner} selection to the row matching {@code expenseId}.
     */
    public static void syncExpenseSpinnerSelection(
            @NonNull Spinner spinner,
            @NonNull List<ExpenseDBHelper.ExpenseLookupItem> expenses,
            int expenseId
    ) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == expenseId) {
                spinner.setSelection(i + 1);
                return;
            }
        }
        spinner.setSelection(0);
    }

    /**
     * Opens a {@link DatePickerDialog} seeded from {@code targetField} (or today) and writes ISO yyyy-MM-dd.
     */
    public static void openDatePicker(@NonNull Context context, @NonNull EditText targetField) {
        LocalDate initialDate = parseDateOrToday(targetField.getText().toString().trim());
        DatePickerDialog picker = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    targetField.setText(String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            dayOfMonth
                    ));
                    targetField.setError(null);
                },
                initialDate.getYear(),
                initialDate.getMonthValue() - 1,
                initialDate.getDayOfMonth()
        );
        picker.show();
    }

    /**
     * Parses an ISO yyyy-MM-dd date string or falls back to today's local date.
     */
    public static LocalDate parseDateOrToday(@Nullable String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(dateStr.trim());
        } catch (DateTimeParseException ignored) {
            return LocalDate.now();
        }
    }

    /**
     * Attaches the validation error to the matching form input field and focuses it.
     */
    public static void applyFormFieldError(
            @NonNull ValidationResult validation,
            @NonNull EditText etName,
            @NonNull EditText etAmount,
            @NonNull EditText etDate
    ) {
        String key = validation.getFieldKey();
        String msg = validation.getErrorMessage();
        if ("name".equals(key)) {
            etName.setError(msg);
            etName.requestFocus();
        } else if ("amount".equals(key)) {
            etAmount.setError(msg);
            etAmount.requestFocus();
        } else if ("date".equals(key)) {
            etDate.setError(msg);
            etDate.requestFocus();
        }
    }

    /**
     * Applies deterministic category text color and rounded pill background tint to {@code pill}.
     */
    public static void applyCategoryPill(@NonNull TextView pill, @Nullable String category) {
        Context context = pill.getContext();
        String label = (category == null || category.trim().isEmpty()) ? "Other" : category;
        CategoryStyleHelper.CategoryStyle style = CategoryStyleHelper.getStyle(label);

        pill.setText(label);
        pill.setTextColor(ContextCompat.getColor(context, style.getTextColorRes()));

        Drawable bg = ContextCompat.getDrawable(context, R.drawable.bg_pill_rounded);
        if (bg != null) {
            // Mutate drawable so each category pill retains its own tint across recycled rows.
            Drawable mutated = DrawableCompat.wrap(bg.mutate());
            DrawableCompat.setTint(mutated, ContextCompat.getColor(context, style.getBgColorRes()));
            pill.setBackground(mutated);
        }
    }
}
