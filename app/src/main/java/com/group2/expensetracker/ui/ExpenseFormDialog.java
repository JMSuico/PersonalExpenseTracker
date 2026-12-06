package com.group2.expensetracker.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.group2.expensetracker.R;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.util.UiFormHelper;
import com.group2.expensetracker.validation.ExpenseValidator;
import com.group2.expensetracker.validation.ValidationResult;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Reusable floating modal dialog for creating a new expense or editing an existing expense.
 */
public final class ExpenseFormDialog {

    /**
     * Callback invoked after the user submits a validated expense form.
     */
    public interface OnExpenseSavedListener {
        void onExpenseSaved(Expense expense);
    }

    private ExpenseFormDialog() {
    }

    /**
     * Displays the floating form dialog in Create mode (defaults date to today).
     */
    public static Dialog showCreate(@NonNull Context context, @Nullable OnExpenseSavedListener listener) {
        return showInternal(context, null, listener);
    }

    /**
     * Displays the floating form dialog in Edit mode pre-filled with {@code existing}.
     */
    public static Dialog showEdit(
            @NonNull Context context,
            @NonNull Expense existing,
            @Nullable OnExpenseSavedListener listener
    ) {
        return showInternal(context, existing, listener);
    }

    private static Dialog showInternal(
            @NonNull Context context,
            @Nullable Expense existing,
            @Nullable OnExpenseSavedListener listener
    ) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_expense_form);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.92f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvTitle = dialog.findViewById(R.id.tvModalTitle);
        TextView tvIdBadge = dialog.findViewById(R.id.tvModalIdBadge);
        EditText etName = dialog.findViewById(R.id.etModalName);
        EditText etAmount = dialog.findViewById(R.id.etModalAmount);
        Spinner spinnerCategory = dialog.findViewById(R.id.spinnerModalCategory);
        EditText etDate = dialog.findViewById(R.id.etModalDate);
        EditText etNotes = dialog.findViewById(R.id.etModalNotes);
        CheckBox cbEssential = dialog.findViewById(R.id.cbModalEssential);
        Button btnCancel = dialog.findViewById(R.id.btnModalCancel);
        Button btnSave = dialog.findViewById(R.id.btnModalSave);

        ArrayAdapter<String> categoryAdapter = UiFormHelper.setupCategorySpinner(context, spinnerCategory);

        if (existing == null) {
            tvTitle.setText(R.string.dialog_add_title);
            tvIdBadge.setText(R.string.dialog_id_auto);
            btnSave.setText(R.string.action_save);
            etDate.setText(LocalDate.now().toString());
        } else {
            tvTitle.setText(R.string.dialog_edit_title);
            tvIdBadge.setText(String.format(Locale.US, "ID: #%d", existing.getId()));
            btnSave.setText(R.string.action_save_changes);
            etName.setText(existing.getName());
            etAmount.setText(CurrencyFormatter.formatPlainDecimal(existing.getAmount()));
            UiFormHelper.selectSpinnerValue(spinnerCategory, categoryAdapter, existing.getCategory());
            etDate.setText(existing.getExpenseDate());
            etNotes.setText(existing.getNotes());
            cbEssential.setChecked(existing.isEssential());
        }

        etDate.setOnClickListener(v -> UiFormHelper.openDatePicker(context, etDate));
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            etName.setError(null);
            etAmount.setError(null);
            etDate.setError(null);

            String name = etName.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            Object selectedCategory = spinnerCategory.getSelectedItem();
            String category = selectedCategory == null ? "" : selectedCategory.toString();
            String dateStr = etDate.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            boolean essential = cbEssential.isChecked();

            ValidationResult validation = ExpenseValidator.validateForm(name, amountStr, category, dateStr);
            if (!validation.isValid()) {
                UiFormHelper.applyFormFieldError(validation, etName, etAmount, etDate);
                Toast.makeText(context, validation.getErrorMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            double parsedAmount = ExpenseValidator.parsePositiveAmount(amountStr);
            Expense resultExpense;
            if (existing == null) {
                resultExpense = new Expense(name, parsedAmount, category, dateStr, notes, essential);
            } else {
                resultExpense = new Expense(
                        existing.getId(),
                        name,
                        parsedAmount,
                        category,
                        dateStr,
                        notes,
                        essential,
                        existing.getCreatedAt(),
                        System.currentTimeMillis()
                );
            }

            dialog.dismiss();
            if (listener != null) {
                listener.onExpenseSaved(resultExpense);
            }
        });

        dialog.show();
        return dialog;
    }
}
