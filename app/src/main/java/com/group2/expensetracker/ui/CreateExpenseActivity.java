package com.group2.expensetracker.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import com.google.android.material.button.MaterialButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.UiFormHelper;
import com.group2.expensetracker.validation.ExpenseValidator;
import com.group2.expensetracker.validation.ValidationResult;

import java.time.LocalDate;

/**
 * Dedicated screen for creating and persisting new expense records with onPause draft preservation.
 */
public class CreateExpenseActivity extends BaseThemedActivity {

    private EditText etCreateName;
    private EditText etCreateAmount;
    private Spinner spinnerCreateCategory;
    private EditText etCreateDate;
    private EditText etCreateNotes;
    private CheckBox cbCreateEssential;
    private MaterialButton btnCreateSave;
    private MaterialButton btnCreateClear;

    private ArrayAdapter<String> categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_expense);
        applyEdgeToEdge(findViewById(R.id.main));

        setupToolbar(findViewById(R.id.toolbarCreate), getString(R.string.create_expense_title), true);

        bindViews();
        categoryAdapter = UiFormHelper.setupCategorySpinner(this, spinnerCreateCategory);
        etCreateDate.setText(LocalDate.now().toString());
        if (savedInstanceState == null) {
            restoreDraftIfPresent();
        }
        setupListeners();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (hasAnyUnsavedInput()) {
            prefsHelper.saveDraft(
                    etCreateName.getText().toString(),
                    etCreateAmount.getText().toString(),
                    spinnerCreateCategory.getSelectedItemPosition(),
                    etCreateNotes.getText().toString(),
                    cbCreateEssential.isChecked()
            );
        } else {
            prefsHelper.clearDraft();
        }
    }

    private void bindViews() {
        etCreateName = findViewById(R.id.etCreateName);
        etCreateAmount = findViewById(R.id.etCreateAmount);
        spinnerCreateCategory = findViewById(R.id.spinnerCreateCategory);
        etCreateDate = findViewById(R.id.etCreateDate);
        etCreateNotes = findViewById(R.id.etCreateNotes);
        cbCreateEssential = findViewById(R.id.cbCreateEssential);
        btnCreateSave = findViewById(R.id.btnCreateSave);
        btnCreateClear = findViewById(R.id.btnCreateClear);
    }

    private void restoreDraftIfPresent() {
        if (!prefsHelper.hasPendingDraft()) {
            return;
        }
        etCreateName.setText(prefsHelper.getDraftName());
        etCreateAmount.setText(prefsHelper.getDraftAmount());
        int categoryCount = categoryAdapter.getCount();
        if (categoryCount > 0) {
            int safeIndex = Math.max(0, Math.min(prefsHelper.getDraftCategoryIndex(), categoryCount - 1));
            spinnerCreateCategory.setSelection(safeIndex);
        }
        etCreateNotes.setText(prefsHelper.getDraftNotes());
        cbCreateEssential.setChecked(prefsHelper.isDraftEssential());
        showToast(getString(R.string.msg_draft_restored));
    }

    private void setupListeners() {
        etCreateDate.setOnClickListener(v -> UiFormHelper.openDatePicker(this, etCreateDate));
        btnCreateSave.setOnClickListener(v -> attemptSave());
        btnCreateClear.setOnClickListener(v -> {
            prefsHelper.clearDraft();
            clearFormFields();
            hideKeyboard(btnCreateClear);
        });
    }

    private void attemptSave() {
        etCreateName.setError(null);
        etCreateAmount.setError(null);
        etCreateDate.setError(null);

        String name = etCreateName.getText().toString().trim();
        String amountStr = etCreateAmount.getText().toString().trim();
        Object selectedCategory = spinnerCreateCategory.getSelectedItem();
        String category = selectedCategory == null ? "" : selectedCategory.toString();
        String dateStr = etCreateDate.getText().toString().trim();
        String notes = etCreateNotes.getText().toString().trim();
        boolean essential = cbCreateEssential.isChecked();

        ValidationResult validation = ExpenseValidator.validateForm(name, amountStr, category, dateStr);
        if (!validation.isValid()) {
            UiFormHelper.applyFormFieldError(validation, etCreateName, etCreateAmount, etCreateDate);
            showToast(validation.getErrorMessage());
            return;
        }

        double parsedAmount = ExpenseValidator.parsePositiveAmount(amountStr);
        Expense expense = new Expense(name, parsedAmount, category, dateStr, notes, essential);
        long insertedId = dbHelper.insertExpense(expense);
        if (insertedId > 0) {
            prefsHelper.clearDraft();
            clearFormFields();
            hideKeyboard(btnCreateSave);
            showToast(getString(R.string.msg_expense_saved));
        }
    }

    private void clearFormFields() {
        etCreateName.setText("");
        etCreateAmount.setText("");
        if (categoryAdapter.getCount() > 0) {
            spinnerCreateCategory.setSelection(0);
        }
        etCreateDate.setText(LocalDate.now().toString());
        etCreateNotes.setText("");
        cbCreateEssential.setChecked(false);
        etCreateName.setError(null);
        etCreateAmount.setError(null);
        etCreateDate.setError(null);
    }

    private boolean hasAnyUnsavedInput() {
        return !etCreateName.getText().toString().trim().isEmpty()
                || !etCreateAmount.getText().toString().trim().isEmpty()
                || !etCreateNotes.getText().toString().trim().isEmpty()
                || cbCreateEssential.isChecked()
                || spinnerCreateCategory.getSelectedItemPosition() > 0;
    }
}
