package com.group2.expensetracker.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.storage.PreferencesHelper;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.validation.ExpenseValidator;

/**
 * Preferences and budget configuration screen backed by {@link PreferencesHelper}.
 */
public class SettingsActivity extends BaseThemedActivity {

    private static final String[] CURRENCY_OPTIONS = {"\u20B1", "$", "\u20AC"};
    private static final String[] PAGE_SIZE_OPTIONS = {"10", "20", "30", "50", "100"};

    private EditText etPrefUsername;
    private EditText etPrefBudget;
    private Spinner spinnerPrefCurrency;
    private Spinner spinnerPrefPageSize;
    private RadioGroup rgPrefViewMode;
    private RadioButton rbViewCard;
    private RadioButton rbViewTable;
    private SwitchCompat switchDarkMode;
    private CheckBox cbBudgetAlert;
    private MaterialButton btnSaveSettings;

    private boolean isPopulatingViews;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        applyEdgeToEdge(findViewById(R.id.main));

        Toolbar toolbarSettings = findViewById(R.id.toolbarSettings);
        setupToolbar(toolbarSettings, getString(R.string.settings_title), true);

        bindViews();
        setupSpinners();
        if (savedInstanceState == null) {
            loadPreferencesIntoViews();
        } else {
            isPopulatingViews = true;
            switchDarkMode.setChecked(prefsHelper.isDarkMode());
            isPopulatingViews = false;
        }
        wireListeners();
    }

    private void bindViews() {
        etPrefUsername = findViewById(R.id.etPrefUsername);
        etPrefBudget = findViewById(R.id.etPrefBudget);
        spinnerPrefCurrency = findViewById(R.id.spinnerPrefCurrency);
        spinnerPrefPageSize = findViewById(R.id.spinnerPrefPageSize);
        rgPrefViewMode = findViewById(R.id.rgPrefViewMode);
        rbViewCard = findViewById(R.id.rbViewCard);
        rbViewTable = findViewById(R.id.rbViewTable);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        cbBudgetAlert = findViewById(R.id.cbBudgetAlert);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);
    }

    private void setupSpinners() {
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CURRENCY_OPTIONS
        );
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrefCurrency.setAdapter(currencyAdapter);

        ArrayAdapter<String> pageSizeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                PAGE_SIZE_OPTIONS
        );
        pageSizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrefPageSize.setAdapter(pageSizeAdapter);
    }

    private void loadPreferencesIntoViews() {
        isPopulatingViews = true;

        etPrefUsername.setText(prefsHelper.getUsername());
        etPrefBudget.setText(CurrencyFormatter.formatPlainDecimal(prefsHelper.getMonthlyBudgetValue()));

        spinnerPrefCurrency.setSelection(findIndex(CURRENCY_OPTIONS, prefsHelper.getCurrencySymbol()));
        spinnerPrefPageSize.setSelection(
                findIndex(PAGE_SIZE_OPTIONS, String.valueOf(prefsHelper.getDefaultPageSize()))
        );

        if (PreferencesHelper.VIEW_MODE_TABLE.equals(prefsHelper.getDefaultViewMode())) {
            rgPrefViewMode.check(rbViewTable.getId());
        } else {
            rgPrefViewMode.check(rbViewCard.getId());
        }

        switchDarkMode.setChecked(prefsHelper.isDarkMode());
        cbBudgetAlert.setChecked(prefsHelper.isBudgetAlertEnabled());

        isPopulatingViews = false;
    }

    private void wireListeners() {
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isPopulatingViews) {
                return;
            }
            prefsHelper.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        btnSaveSettings.setOnClickListener(v -> saveSettings());
    }

    private void saveSettings() {
        String username = etPrefUsername.getText().toString().trim();
        if (username.isEmpty()) {
            String msg = getString(R.string.error_display_name_required);
            etPrefUsername.setError(msg);
            etPrefUsername.requestFocus();
            showToast(msg);
            return;
        }
        etPrefUsername.setError(null);

        String budgetRaw = etPrefBudget.getText().toString().trim();
        double parsedBudget = ExpenseValidator.parsePositiveAmount(budgetRaw);
        if (parsedBudget <= 0.0) {
            String msg = getString(R.string.error_monthly_budget_positive);
            etPrefBudget.setError(msg);
            etPrefBudget.requestFocus();
            showToast(msg);
            return;
        }
        etPrefBudget.setError(null);

        String selectedCurrency = (String) spinnerPrefCurrency.getSelectedItem();
        int selectedPageSize = parsePageSize((String) spinnerPrefPageSize.getSelectedItem());
        String selectedViewMode = rgPrefViewMode.getCheckedRadioButtonId() == rbViewTable.getId()
                ? PreferencesHelper.VIEW_MODE_TABLE
                : PreferencesHelper.VIEW_MODE_CARD;

        prefsHelper.setUsername(username);
        prefsHelper.setMonthlyBudget(CurrencyFormatter.formatPlainDecimal(parsedBudget));
        prefsHelper.setCurrencySymbol(selectedCurrency);
        prefsHelper.setDefaultPageSize(selectedPageSize);
        prefsHelper.setDefaultViewMode(selectedViewMode);
        prefsHelper.setDarkMode(switchDarkMode.isChecked());
        prefsHelper.setBudgetAlertEnabled(cbBudgetAlert.isChecked());

        hideKeyboard(btnSaveSettings);
        showToast(getString(R.string.msg_settings_saved));
    }

    private int parsePageSize(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    private int findIndex(String[] options, String target) {
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(target)) {
                return i;
            }
        }
        return 0;
    }
}
