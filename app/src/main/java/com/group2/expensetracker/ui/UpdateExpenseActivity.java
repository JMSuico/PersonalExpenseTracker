package com.group2.expensetracker.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import com.google.android.material.button.MaterialButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.database.ExpenseDBHelper;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.util.UiFormHelper;
import com.group2.expensetracker.validation.ExpenseValidator;
import com.group2.expensetracker.validation.ValidationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Dedicated screen for looking up an expense by ID or Spinner and pre-filling fields to update it.
 */
public class UpdateExpenseActivity extends BaseThemedActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";
    private static final int LOOKUP_LIMIT = 200;

    private Spinner spinnerUpdateSelect;
    private EditText etUpdateId;
    private MaterialButton btnUpdateLoad;
    private EditText etUpdateName;
    private EditText etUpdateAmount;
    private Spinner spinnerUpdateCategory;
    private EditText etUpdateDate;
    private EditText etUpdateNotes;
    private CheckBox cbUpdateEssential;
    private MaterialButton btnUpdateSave;

    private ArrayAdapter<String> categoryAdapter;
    private final List<ExpenseDBHelper.ExpenseLookupItem> spinnerExpenses = new ArrayList<>();
    private int lastSyncedExpenseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_expense);
        applyEdgeToEdge(findViewById(R.id.main));

        setupToolbar(findViewById(R.id.toolbarUpdate), getString(R.string.update_expense_title), true);

        bindViews();
        categoryAdapter = UiFormHelper.setupCategorySpinner(this, spinnerUpdateCategory);
        setupListeners();
        refreshExpenseSpinner(-1);

        int extraId = getIntent().getIntExtra(EXTRA_EXPENSE_ID, -1);
        if (extraId > 0) {
            loadExpenseById(extraId);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshExpenseSpinner(lastSyncedExpenseId);
    }

    private void bindViews() {
        spinnerUpdateSelect = findViewById(R.id.spinnerUpdateSelect);
        etUpdateId = findViewById(R.id.etUpdateId);
        btnUpdateLoad = findViewById(R.id.btnUpdateLoad);
        etUpdateName = findViewById(R.id.etUpdateName);
        etUpdateAmount = findViewById(R.id.etUpdateAmount);
        spinnerUpdateCategory = findViewById(R.id.spinnerUpdateCategory);
        etUpdateDate = findViewById(R.id.etUpdateDate);
        etUpdateNotes = findViewById(R.id.etUpdateNotes);
        cbUpdateEssential = findViewById(R.id.cbUpdateEssential);
        btnUpdateSave = findViewById(R.id.btnUpdateSave);
    }

    private void setupListeners() {
        spinnerUpdateSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position <= 0 || position - 1 >= spinnerExpenses.size()) {
                    return;
                }
                ExpenseDBHelper.ExpenseLookupItem chosen = spinnerExpenses.get(position - 1);
                if (chosen.getId() != lastSyncedExpenseId) {
                    loadExpenseById(chosen.getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnUpdateLoad.setOnClickListener(v -> {
            etUpdateId.setError(null);
            int id = ExpenseValidator.parsePositiveId(etUpdateId.getText().toString());
            if (id <= 0) {
                etUpdateId.setError(getString(R.string.msg_select_or_enter_id));
                etUpdateId.requestFocus();
                showToast(getString(R.string.msg_select_or_enter_id));
                return;
            }
            hideKeyboard(btnUpdateLoad);
            loadExpenseById(id);
        });

        etUpdateDate.setOnClickListener(v -> UiFormHelper.openDatePicker(this, etUpdateDate));
        btnUpdateSave.setOnClickListener(v -> attemptUpdate());
    }

    private void refreshExpenseSpinner(int targetExpenseId) {
        spinnerExpenses.clear();
        spinnerExpenses.addAll(dbHelper.getExpenseLookupItems(LOOKUP_LIMIT));
        int matchPosition = UiFormHelper.populateExpenseLookupSpinner(
                this,
                spinnerUpdateSelect,
                spinnerExpenses,
                prefsHelper.getCurrencySymbol(),
                targetExpenseId
        );
        lastSyncedExpenseId = matchPosition > 0 ? targetExpenseId : -1;
    }

    private void loadExpenseById(int id) {
        Expense expense = dbHelper.getExpenseById(id);
        if (expense == null) {
            lastSyncedExpenseId = -1;
            clearFormFields();
            showToast(getString(R.string.msg_expense_not_found));
            return;
        }

        lastSyncedExpenseId = expense.getId();
        etUpdateId.setText(String.valueOf(expense.getId()));
        etUpdateId.setError(null);
        etUpdateName.setText(expense.getName());
        etUpdateAmount.setText(CurrencyFormatter.formatPlainDecimal(expense.getAmount()));
        UiFormHelper.selectSpinnerValue(spinnerUpdateCategory, categoryAdapter, expense.getCategory());
        etUpdateDate.setText(expense.getExpenseDate());
        etUpdateNotes.setText(expense.getNotes());
        cbUpdateEssential.setChecked(expense.isEssential());

        etUpdateName.setError(null);
        etUpdateAmount.setError(null);
        etUpdateDate.setError(null);

        UiFormHelper.syncExpenseSpinnerSelection(spinnerUpdateSelect, spinnerExpenses, expense.getId());
    }

    private void attemptUpdate() {
        etUpdateId.setError(null);
        etUpdateName.setError(null);
        etUpdateAmount.setError(null);
        etUpdateDate.setError(null);

        int id = ExpenseValidator.parsePositiveId(etUpdateId.getText().toString());
        if (id <= 0) {
            etUpdateId.setError(getString(R.string.msg_select_or_enter_id));
            etUpdateId.requestFocus();
            showToast(getString(R.string.msg_select_or_enter_id));
            return;
        }

        String name = etUpdateName.getText().toString().trim();
        String amountStr = etUpdateAmount.getText().toString().trim();
        Object selectedCategory = spinnerUpdateCategory.getSelectedItem();
        String category = selectedCategory == null ? "" : selectedCategory.toString();
        String dateStr = etUpdateDate.getText().toString().trim();
        String notes = etUpdateNotes.getText().toString().trim();
        boolean essential = cbUpdateEssential.isChecked();

        ValidationResult validation = ExpenseValidator.validateForm(name, amountStr, category, dateStr);
        if (!validation.isValid()) {
            UiFormHelper.applyFormFieldError(validation, etUpdateName, etUpdateAmount, etUpdateDate);
            showToast(validation.getErrorMessage());
            return;
        }

        Expense existing = dbHelper.getExpenseById(id);
        if (existing == null) {
            showToast(getString(R.string.msg_expense_not_found));
            return;
        }

        double parsedAmount = ExpenseValidator.parsePositiveAmount(amountStr);
        Expense updated = new Expense(
                id,
                name,
                parsedAmount,
                category,
                dateStr,
                notes,
                essential,
                existing.getCreatedAt(),
                System.currentTimeMillis()
        );

        if (dbHelper.updateExpense(updated)) {
            hideKeyboard(btnUpdateSave);
            showToast(getString(R.string.msg_expense_updated));
            refreshExpenseSpinner(id);
        } else {
            showToast(getString(R.string.msg_expense_not_found));
        }
    }

    private void clearFormFields() {
        etUpdateName.setText("");
        etUpdateAmount.setText("");
        if (categoryAdapter.getCount() > 0) {
            spinnerUpdateCategory.setSelection(0);
        }
        etUpdateDate.setText("");
        etUpdateNotes.setText("");
        cbUpdateEssential.setChecked(false);
    }
}
