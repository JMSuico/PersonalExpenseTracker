package com.group2.expensetracker.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.database.ExpenseDBHelper;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.util.UiFormHelper;
import com.group2.expensetracker.validation.ExpenseValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dedicated screen for looking up, previewing, and confirming deletion of an expense record.
 */
public class DeleteExpenseActivity extends BaseThemedActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";
    private static final int LOOKUP_LIMIT = 200;

    private Spinner spinnerDeleteSelect;
    private EditText etDeleteId;
    private MaterialButton btnDeleteLoad;
    private TextView tvDeletePreviewHint;
    private CardView cardDeletePreview;
    private TextView tvDeletePreviewId;
    private TextView tvDeletePreviewEssential;
    private TextView tvDeletePreviewDate;
    private TextView tvDeletePreviewName;
    private TextView tvDeletePreviewAmount;
    private TextView tvDeletePreviewCategory;
    private TextView tvDeletePreviewNotes;
    private MaterialButton btnDeleteExecute;

    private final List<ExpenseDBHelper.ExpenseLookupItem> spinnerExpenses = new ArrayList<>();
    private int lastSyncedExpenseId = -1;
    private Expense loadedExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_expense);
        applyEdgeToEdge(findViewById(R.id.main));

        setupToolbar(findViewById(R.id.toolbarDelete), getString(R.string.delete_expense_title), true);

        bindViews();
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
        if (loadedExpense != null) {
            Expense fresh = dbHelper.getExpenseById(loadedExpense.getId());
            if (fresh != null) {
                loadedExpense = fresh;
                bindPreview(fresh);
            } else {
                clearPreview();
            }
        }
    }

    private void bindViews() {
        spinnerDeleteSelect = findViewById(R.id.spinnerDeleteSelect);
        etDeleteId = findViewById(R.id.etDeleteId);
        btnDeleteLoad = findViewById(R.id.btnDeleteLoad);
        tvDeletePreviewHint = findViewById(R.id.tvDeletePreviewHint);
        cardDeletePreview = findViewById(R.id.cardDeletePreview);
        tvDeletePreviewId = findViewById(R.id.tvDeletePreviewId);
        tvDeletePreviewEssential = findViewById(R.id.tvDeletePreviewEssential);
        tvDeletePreviewDate = findViewById(R.id.tvDeletePreviewDate);
        tvDeletePreviewName = findViewById(R.id.tvDeletePreviewName);
        tvDeletePreviewAmount = findViewById(R.id.tvDeletePreviewAmount);
        tvDeletePreviewCategory = findViewById(R.id.tvDeletePreviewCategory);
        tvDeletePreviewNotes = findViewById(R.id.tvDeletePreviewNotes);
        btnDeleteExecute = findViewById(R.id.btnDeleteExecute);
    }

    private void setupListeners() {
        spinnerDeleteSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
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

        btnDeleteLoad.setOnClickListener(v -> {
            etDeleteId.setError(null);
            int id = ExpenseValidator.parsePositiveId(etDeleteId.getText().toString());
            if (id <= 0) {
                etDeleteId.setError(getString(R.string.msg_select_or_enter_id));
                etDeleteId.requestFocus();
                showToast(getString(R.string.msg_select_or_enter_id));
                return;
            }
            hideKeyboard(btnDeleteLoad);
            loadExpenseById(id);
        });

        btnDeleteExecute.setOnClickListener(v -> attemptDelete());
    }

    private void refreshExpenseSpinner(int targetExpenseId) {
        spinnerExpenses.clear();
        spinnerExpenses.addAll(dbHelper.getExpenseLookupItems(LOOKUP_LIMIT));
        int matchPosition = UiFormHelper.populateExpenseLookupSpinner(
                this,
                spinnerDeleteSelect,
                spinnerExpenses,
                prefsHelper.getCurrencySymbol(),
                targetExpenseId
        );
        lastSyncedExpenseId = matchPosition > 0 ? targetExpenseId : -1;
    }

    private void loadExpenseById(int id) {
        Expense expense = dbHelper.getExpenseById(id);
        if (expense == null) {
            clearPreview();
            showToast(getString(R.string.msg_expense_not_found));
            return;
        }

        loadedExpense = expense;
        lastSyncedExpenseId = expense.getId();
        etDeleteId.setText(String.valueOf(expense.getId()));
        etDeleteId.setError(null);
        bindPreview(expense);
        UiFormHelper.syncExpenseSpinnerSelection(spinnerDeleteSelect, spinnerExpenses, expense.getId());
    }

    private void bindPreview(Expense expense) {
        tvDeletePreviewHint.setVisibility(View.GONE);
        cardDeletePreview.setVisibility(View.VISIBLE);

        tvDeletePreviewId.setText(String.format(Locale.US, "#%d", expense.getId()));
        tvDeletePreviewEssential.setVisibility(expense.isEssential() ? View.VISIBLE : View.GONE);
        tvDeletePreviewDate.setText(expense.getExpenseDate());
        tvDeletePreviewName.setText(expense.getName());
        tvDeletePreviewAmount.setText(
                CurrencyFormatter.format(prefsHelper.getCurrencySymbol(), expense.getAmount())
        );
        UiFormHelper.applyCategoryPill(tvDeletePreviewCategory, expense.getCategory());

        String notes = expense.getNotes();
        if (notes != null && !notes.trim().isEmpty()) {
            tvDeletePreviewNotes.setText(getString(R.string.notes_value_format, notes.trim()));
        } else {
            tvDeletePreviewNotes.setText(R.string.notes_none);
        }
    }

    private void clearPreview() {
        loadedExpense = null;
        lastSyncedExpenseId = -1;
        cardDeletePreview.setVisibility(View.GONE);
        tvDeletePreviewHint.setVisibility(View.VISIBLE);
        spinnerDeleteSelect.setSelection(0);
    }

    private void attemptDelete() {
        etDeleteId.setError(null);
        int id = ExpenseValidator.parsePositiveId(etDeleteId.getText().toString());
        if (id <= 0) {
            etDeleteId.setError(getString(R.string.msg_select_or_enter_id));
            etDeleteId.requestFocus();
            showToast(getString(R.string.msg_select_or_enter_id));
            return;
        }

        Expense target = dbHelper.getExpenseById(id);
        if (target == null) {
            clearPreview();
            showToast(getString(R.string.msg_expense_not_found));
            return;
        }

        loadedExpense = target;
        bindPreview(target);

        trackDialog(ConfirmDeleteDialog.show(this, target, prefsHelper.getCurrencySymbol(), confirmed -> {
            boolean deleted = dbHelper.deleteExpense(confirmed.getId());
            etDeleteId.setText("");
            clearPreview();
            refreshExpenseSpinner(-1);
            hideKeyboard(btnDeleteExecute);
            showToast(getString(deleted ? R.string.msg_expense_deleted : R.string.msg_expense_not_found));
        }));
    }
}
