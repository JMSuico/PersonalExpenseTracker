package com.group2.expensetracker.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.group2.expensetracker.R;
import com.group2.expensetracker.adapter.ExpenseAdapter;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.model.ExpenseFilter;
import com.group2.expensetracker.model.ExpenseSummary;
import com.group2.expensetracker.model.PagedResult;
import com.group2.expensetracker.storage.PreferencesHelper;
import com.group2.expensetracker.util.CategoryStyleHelper;
import com.group2.expensetracker.util.CurrencyFormatter;

import java.util.List;

/**
 * Full expense management workspace supporting debounced search, category filtering,
 * whitelisted multi-field sorting, card/table view switching, pagination, and CRUD modals.
 */
public class ReadExpensesActivity extends BaseThemedActivity
        implements ExpenseAdapter.OnExpenseActionListener {

    private static final long SEARCH_DEBOUNCE_MS = 300L;
    private static final String[] SORT_FIELDS = {
            "Date", "Expense Name", "Amount", "Category", "Expense ID"
    };
    private static final Integer[] PAGE_SIZES = {10, 20, 30, 50, 100};

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private final ExpenseFilter currentFilter = new ExpenseFilter();
    private Runnable searchRunnable;

    private TextView tvKpiTotalRecords;
    private TextView tvKpiFilteredSpent;
    private TextView tvKpiEssential;
    private EditText etSearch;
    private ImageButton btnClearSearch;
    private Spinner spinnerFilterCategory;
    private Spinner spinnerSortField;
    private MaterialButton btnSortDirection;
    private MaterialButton btnViewModeToggle;
    private LinearLayout layoutTableHeader;
    private RecyclerView recyclerExpenses;
    private TextView tvEmptyState;
    private Spinner spinnerPageSize;
    private TextView tvPageInfo;
    private MaterialButton btnPrevPage;
    private MaterialButton btnNextPage;

    private ExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read_expenses);
        applyEdgeToEdge(findViewById(R.id.main));

        Toolbar toolbar = findViewById(R.id.toolbarRead);
        setupToolbar(toolbar, getString(R.string.manage_expenses_title), true);

        bindViews();
        initStateFromPreferences();
        setupRecyclerView();
        setupActionListeners();
        setupSearchBar();
        setupCategoryFilterSpinner();
        setupSortControls();
        setupPageSizeSpinner();
        refreshData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    protected void onStop() {
        super.onStop();
        cancelPendingSearch();
    }

    @Override
    protected void onDestroy() {
        cancelPendingSearch();
        super.onDestroy();
    }

    private void bindViews() {
        tvKpiTotalRecords = findViewById(R.id.tvKpiTotalRecords);
        tvKpiFilteredSpent = findViewById(R.id.tvKpiFilteredSpent);
        tvKpiEssential = findViewById(R.id.tvKpiEssential);
        etSearch = findViewById(R.id.etSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        spinnerFilterCategory = findViewById(R.id.spinnerFilterCategory);
        spinnerSortField = findViewById(R.id.spinnerSortField);
        btnSortDirection = findViewById(R.id.btnSortDirection);
        btnViewModeToggle = findViewById(R.id.btnViewModeToggle);
        layoutTableHeader = findViewById(R.id.layoutTableHeader);
        recyclerExpenses = findViewById(R.id.recyclerExpenses);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        spinnerPageSize = findViewById(R.id.spinnerPageSize);
        tvPageInfo = findViewById(R.id.tvPageInfo);
        btnPrevPage = findViewById(R.id.btnPrevPage);
        btnNextPage = findViewById(R.id.btnNextPage);
    }

    private void initStateFromPreferences() {
        currentFilter.setPageSize(prefsHelper.getDefaultPageSize());
        adapter = new ExpenseAdapter(null, prefsHelper.getCurrencySymbol(), this);
        int initialViewMode = PreferencesHelper.VIEW_MODE_TABLE.equals(prefsHelper.getDefaultViewMode())
                ? ExpenseAdapter.VIEW_MODE_TABLE
                : ExpenseAdapter.VIEW_MODE_CARD;
        applyViewMode(initialViewMode);
    }

    private void setupRecyclerView() {
        recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerExpenses.setAdapter(adapter);
    }

    private void setupActionListeners() {
        MaterialButton btnAddToolbar = findViewById(R.id.btnAddToolbar);
        FloatingActionButton fabAddExpense = findViewById(R.id.fabAddExpense);
        LinearLayout layoutKpiStrip = findViewById(R.id.layoutKpiStrip);

        View.OnClickListener openCreateAction = v -> openCreateDialog();
        btnAddToolbar.setOnClickListener(openCreateAction);
        fabAddExpense.setOnClickListener(openCreateAction);

        layoutKpiStrip.setOnClickListener(v -> openKpiBreakdownDialog());

        btnViewModeToggle.setOnClickListener(v -> {
            int nextMode = adapter.getViewMode() == ExpenseAdapter.VIEW_MODE_CARD
                    ? ExpenseAdapter.VIEW_MODE_TABLE
                    : ExpenseAdapter.VIEW_MODE_CARD;
            applyViewMode(nextMode);
        });

        btnPrevPage.setOnClickListener(v -> {
            if (currentFilter.getPage() > 1) {
                currentFilter.setPage(currentFilter.getPage() - 1);
                refreshData();
            }
        });

        btnNextPage.setOnClickListener(v -> {
            currentFilter.setPage(currentFilter.getPage() + 1);
            refreshData();
        });
    }

    private void setupSearchBar() {
        searchRunnable = () -> {
            String query = etSearch.getText().toString().trim();
            if (!query.equals(currentFilter.getSearchQuery())) {
                currentFilter.setSearchQuery(query);
                currentFilter.setPage(1);
                refreshData();
            }
        };

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                boolean hasText = s != null && s.length() > 0;
                btnClearSearch.setVisibility(hasText ? View.VISIBLE : View.GONE);
                cancelPendingSearch();
                searchHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
            }
        });

        btnClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            cancelPendingSearch();
            hideKeyboard(etSearch);
            if (!currentFilter.getSearchQuery().isEmpty()) {
                currentFilter.setSearchQuery("");
                currentFilter.setPage(1);
                refreshData();
            }
        });
    }

    private void setupCategoryFilterSpinner() {
        List<String> categories = CategoryStyleHelper.getFilterCategories();
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterCategory.setAdapter(categoryAdapter);

        spinnerFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = categories.get(position);
                if (!selected.equals(currentFilter.getCategory())) {
                    currentFilter.setCategory(selected);
                    currentFilter.setPage(1);
                    refreshData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSortControls() {
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                SORT_FIELDS
        );
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortField.setAdapter(sortAdapter);

        spinnerSortField.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = SORT_FIELDS[position];
                if (!selected.equals(currentFilter.getSortField())) {
                    currentFilter.setSortField(selected);
                    currentFilter.setPage(1);
                    refreshData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        updateSortDirectionLabel();
        btnSortDirection.setOnClickListener(v -> {
            currentFilter.setSortAscending(!currentFilter.isSortAscending());
            currentFilter.setPage(1);
            updateSortDirectionLabel();
            refreshData();
        });
    }

    private void setupPageSizeSpinner() {
        ArrayAdapter<Integer> pageSizeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                PAGE_SIZES
        );
        pageSizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPageSize.setAdapter(pageSizeAdapter);

        int preferredSize = currentFilter.getPageSize();
        for (int i = 0; i < PAGE_SIZES.length; i++) {
            if (PAGE_SIZES[i] == preferredSize) {
                spinnerPageSize.setSelection(i);
                break;
            }
        }

        spinnerPageSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedSize = PAGE_SIZES[position];
                if (selectedSize != currentFilter.getPageSize()) {
                    currentFilter.setPageSize(selectedSize);
                    currentFilter.setPage(1);
                    refreshData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateSortDirectionLabel() {
        String label = currentFilter.isSortAscending()
                ? getString(R.string.sort_asc) + " (A-Z)"
                : getString(R.string.sort_desc) + " (Z-A)";
        btnSortDirection.setText(label);
    }

    private void applyViewMode(int viewMode) {
        boolean isTable = viewMode == ExpenseAdapter.VIEW_MODE_TABLE;
        adapter.setViewMode(viewMode);
        layoutTableHeader.setVisibility(isTable ? View.VISIBLE : View.GONE);
        btnViewModeToggle.setText(isTable ? R.string.view_mode_table : R.string.view_mode_card);
        btnViewModeToggle.setIconResource(isTable ? R.drawable.ic_view_table : R.drawable.ic_view_card);
    }

    private void refreshData() {
        String currencySymbol = prefsHelper.getCurrencySymbol();
        ExpenseSummary summary = dbHelper.getSummary();
        PagedResult pagedResult = dbHelper.getPagedExpenses(currentFilter);
        currentFilter.setPage(pagedResult.getCurrentPage());

        double filteredSpent = dbHelper.getFilteredTotalAmount(currentFilter);
        int filteredEssential = dbHelper.getFilteredEssentialCount(currentFilter);

        tvKpiTotalRecords.setText(getString(R.string.kpi_total_format, summary.getTotalCount()));
        tvKpiFilteredSpent.setText(getString(
                R.string.kpi_filtered_format,
                CurrencyFormatter.format(currencySymbol, filteredSpent)
        ));
        tvKpiEssential.setText(getString(R.string.kpi_essential_format, filteredEssential));

        adapter.updateData(pagedResult.getItems(), currencySymbol);

        boolean empty = pagedResult.getItems().isEmpty();
        tvEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerExpenses.setVisibility(empty ? View.GONE : View.VISIBLE);

        updatePaginationFooter(pagedResult);
    }

    private void updatePaginationFooter(PagedResult result) {
        int totalCount = result.getTotalCount();
        int currentPage = result.getCurrentPage();
        int totalPages = result.getTotalPages();

        if (totalCount == 0) {
            tvPageInfo.setText(R.string.pagination_zero_results);
        } else {
            int start = (currentPage - 1) * result.getPageSize() + 1;
            int end = Math.min(totalCount, start + result.getItems().size() - 1);
            tvPageInfo.setText(getString(
                    R.string.pagination_page_format,
                    currentPage,
                    totalPages,
                    start,
                    end,
                    totalCount
            ));
        }

        boolean hasPrev = totalCount > 0 && currentPage > 1;
        boolean hasNext = totalCount > 0 && currentPage < totalPages;
        btnPrevPage.setEnabled(hasPrev);
        btnPrevPage.setAlpha(hasPrev ? 1.0f : 0.45f);
        btnNextPage.setEnabled(hasNext);
        btnNextPage.setAlpha(hasNext ? 1.0f : 0.45f);
    }

    private void openCreateDialog() {
        trackDialog(ExpenseFormDialog.showCreate(this, expense -> {
            long insertedId = dbHelper.insertExpense(expense);
            if (insertedId > 0) {
                showToast(getString(R.string.msg_expense_saved));
                refreshData();
            }
        }));
    }

    private void openEditDialog(Expense target) {
        Expense fresh = dbHelper.getExpenseById(target.getId());
        if (fresh == null) {
            showToast(getString(R.string.msg_expense_not_found));
            refreshData();
            return;
        }
        trackDialog(ExpenseFormDialog.showEdit(this, fresh, updated -> {
            if (dbHelper.updateExpense(updated)) {
                showToast(getString(R.string.msg_expense_updated));
            } else {
                showToast(getString(R.string.msg_expense_not_found));
            }
            refreshData();
        }));
    }

    @Override
    public void onItemClick(Expense expense) {
        openEditDialog(expense);
    }

    @Override
    public void onEditClick(Expense expense) {
        openEditDialog(expense);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        trackDialog(ConfirmDeleteDialog.show(this, expense, prefsHelper.getCurrencySymbol(), confirmed -> {
            boolean deleted = dbHelper.deleteExpense(confirmed.getId());
            if (deleted) {
                showToast(getString(R.string.msg_expense_deleted));
                if (adapter.getItemCount() <= 1 && currentFilter.getPage() > 1) {
                    currentFilter.setPage(currentFilter.getPage() - 1);
                }
            } else {
                showToast(getString(R.string.msg_expense_not_found));
            }
            refreshData();
        }));
    }

    private void cancelPendingSearch() {
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
    }
}
