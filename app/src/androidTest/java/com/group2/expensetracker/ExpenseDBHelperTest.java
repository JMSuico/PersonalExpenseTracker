package com.group2.expensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.group2.expensetracker.database.ExpenseContract;
import com.group2.expensetracker.database.ExpenseDBHelper;
import com.group2.expensetracker.model.CategoryBreakdown;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.model.ExpenseFilter;
import com.group2.expensetracker.model.ExpenseSummary;
import com.group2.expensetracker.model.PagedResult;
import com.group2.expensetracker.storage.PreferencesHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ExpenseDBHelperTest {

    private Context context;
    private ExpenseDBHelper dbHelper;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(ExpenseContract.DB_NAME);
        dbHelper = new ExpenseDBHelper(context);
    }

    @After
    public void tearDown() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        if (context != null) {
            context.deleteDatabase(ExpenseContract.DB_NAME);
        }
    }

    @Test
    public void crud_insertGetUpdateDelete_workEndToEnd() {
        Expense toInsert = new Expense(
                0,
                "Coffee",
                145.50,
                "Food & Dining",
                "2026-11-20",
                "Morning brew",
                false,
                1000L,
                1000L
        );

        long insertedId = dbHelper.insertExpense(toInsert);
        assertTrue(insertedId > 0L);

        Expense fetched = dbHelper.getExpenseById((int) insertedId);
        assertNotNull(fetched);
        assertEquals((int) insertedId, fetched.getId());
        assertEquals("Coffee", fetched.getName());
        assertEquals(145.50, fetched.getAmount(), 0.001);
        assertEquals("Food & Dining", fetched.getCategory());
        assertEquals("2026-11-20", fetched.getExpenseDate());
        assertEquals("Morning brew", fetched.getNotes());
        assertFalse(fetched.isEssential());

        fetched.setName("Iced Coffee");
        fetched.setAmount(180.00);
        fetched.setCategory("Entertainment");
        fetched.setExpenseDate("2026-11-21");
        fetched.setNotes("With pastry");
        fetched.setEssential(true);

        assertTrue(dbHelper.updateExpense(fetched));

        Expense updated = dbHelper.getExpenseById((int) insertedId);
        assertNotNull(updated);
        assertEquals("Iced Coffee", updated.getName());
        assertEquals(180.00, updated.getAmount(), 0.001);
        assertEquals("Entertainment", updated.getCategory());
        assertEquals("2026-11-21", updated.getExpenseDate());
        assertEquals("With pastry", updated.getNotes());
        assertTrue(updated.isEssential());

        assertTrue(dbHelper.deleteExpense((int) insertedId));
        assertNull(dbHelper.getExpenseById((int) insertedId));
        assertFalse(dbHelper.deleteExpense((int) insertedId));
    }

    @Test
    public void getPagedExpenses_searchLike_matchesNameCategoryAndId() {
        long firstId = insertSample("Espresso Beans", 450.0, "Food & Dining", "2026-11-10", true);
        insertSample("Bus Ticket", 65.0, "Transportation", "2026-11-11", true);
        insertSample("Movie Pass", 350.0, "Entertainment", "2026-11-12", false);

        ExpenseFilter nameFilter = new ExpenseFilter();
        nameFilter.setSearchQuery("Espresso");
        PagedResult nameResult = dbHelper.getPagedExpenses(nameFilter);
        assertEquals(1, nameResult.getTotalCount());
        assertEquals("Espresso Beans", nameResult.getItems().get(0).getName());

        ExpenseFilter categoryFilter = new ExpenseFilter();
        categoryFilter.setSearchQuery("Transport");
        PagedResult categoryResult = dbHelper.getPagedExpenses(categoryFilter);
        assertEquals(1, categoryResult.getTotalCount());
        assertEquals("Bus Ticket", categoryResult.getItems().get(0).getName());

        ExpenseFilter idFilter = new ExpenseFilter();
        idFilter.setSearchQuery(String.valueOf(firstId));
        PagedResult idResult = dbHelper.getPagedExpenses(idFilter);
        assertEquals(1, idResult.getTotalCount());
        assertEquals((int) firstId, idResult.getItems().get(0).getId());
    }

    @Test
    public void getPagedExpenses_categoryFilter_narrowsResults() {
        insertSample("Lunch", 220.0, "Food & Dining", "2026-11-10", false);
        insertSample("Dinner", 380.0, "Food & Dining", "2026-11-11", true);
        insertSample("Electric Bill", 2100.0, "Utilities & Bills", "2026-11-12", true);

        ExpenseFilter filter = new ExpenseFilter();
        filter.setCategory("Food & Dining");

        PagedResult result = dbHelper.getPagedExpenses(filter);
        assertEquals(2, result.getTotalCount());
        for (Expense item : result.getItems()) {
            assertEquals("Food & Dining", item.getCategory());
        }
        assertEquals(600.0, dbHelper.getFilteredTotalAmount(filter), 0.001);
        assertEquals(1, dbHelper.getFilteredEssentialCount(filter));
    }

    @Test
    public void getPagedExpenses_sortAscAndDesc_ordersCorrectly() {
        insertSample("Bravo", 300.0, "Shopping", "2026-11-02", false);
        insertSample("Alpha", 100.0, "Education", "2026-11-03", true);
        insertSample("Charlie", 200.0, "Food & Dining", "2026-11-01", false);

        ExpenseFilter byAmountAsc = new ExpenseFilter();
        byAmountAsc.setSortField("Amount");
        byAmountAsc.setSortAscending(true);
        List<Expense> ascItems = dbHelper.getPagedExpenses(byAmountAsc).getItems();
        assertEquals("Alpha", ascItems.get(0).getName());
        assertEquals("Charlie", ascItems.get(1).getName());
        assertEquals("Bravo", ascItems.get(2).getName());

        ExpenseFilter byNameDesc = new ExpenseFilter();
        byNameDesc.setSortField("Expense Name");
        byNameDesc.setSortAscending(false);
        List<Expense> descItems = dbHelper.getPagedExpenses(byNameDesc).getItems();
        assertEquals("Charlie", descItems.get(0).getName());
        assertEquals("Bravo", descItems.get(1).getName());
        assertEquals("Alpha", descItems.get(2).getName());
    }

    @Test
    public void getPagedExpenses_paginationLimitOffsetAndClamping_workCorrectly() {
        for (int i = 1; i <= 5; i++) {
            insertSample("Item " + i, i * 100.0, "Other", "2026-11-0" + i, i % 2 == 0);
        }

        ExpenseFilter page1Filter = new ExpenseFilter();
        page1Filter.setSortField("Expense ID");
        page1Filter.setSortAscending(true);
        page1Filter.setPageSize(2);
        page1Filter.setPage(1);

        PagedResult page1 = dbHelper.getPagedExpenses(page1Filter);
        assertEquals(5, page1.getTotalCount());
        assertEquals(1, page1.getCurrentPage());
        assertEquals(3, page1.getTotalPages());
        assertEquals(2, page1.getItems().size());
        assertEquals("Item 1", page1.getItems().get(0).getName());
        assertEquals("Item 2", page1.getItems().get(1).getName());

        ExpenseFilter outOfBoundsFilter = new ExpenseFilter();
        outOfBoundsFilter.setSortField("Expense ID");
        outOfBoundsFilter.setSortAscending(true);
        outOfBoundsFilter.setPageSize(2);
        outOfBoundsFilter.setPage(99);

        PagedResult clampedPage = dbHelper.getPagedExpenses(outOfBoundsFilter);
        assertEquals(5, clampedPage.getTotalCount());
        assertEquals(3, clampedPage.getCurrentPage());
        assertEquals(1, clampedPage.getItems().size());
        assertEquals("Item 5", clampedPage.getItems().get(0).getName());
    }

    @Test
    public void getSummaryAndCategoryBreakdown_returnAccurateAggregates() {
        ExpenseSummary emptySummary = dbHelper.getSummary();
        assertEquals(0, emptySummary.getTotalCount());
        assertEquals(0.0, emptySummary.getTotalAmount(), 0.001);
        assertEquals(0, emptySummary.getEssentialCount());
        assertEquals(0, emptySummary.getActiveCategoriesCount());
        assertTrue(dbHelper.getCategoryBreakdown().isEmpty());

        insertSample("Rent Share", 3000.0, "Utilities & Bills", "2026-11-01", true);
        insertSample("Water Bill", 1000.0, "Utilities & Bills", "2026-11-02", true);
        insertSample("Groceries", 1000.0, "Food & Dining", "2026-11-03", false);

        ExpenseSummary summary = dbHelper.getSummary();
        assertEquals(3, summary.getTotalCount());
        assertEquals(5000.0, summary.getTotalAmount(), 0.001);
        assertEquals(2, summary.getEssentialCount());
        assertEquals("Utilities & Bills", summary.getTopCategory());
        assertEquals(2, summary.getActiveCategoriesCount());

        List<CategoryBreakdown> breakdowns = dbHelper.getCategoryBreakdown();
        assertEquals(2, breakdowns.size());

        CategoryBreakdown first = breakdowns.get(0);
        assertEquals("Utilities & Bills", first.getCategory());
        assertEquals(2, first.getCount());
        assertEquals(4000.0, first.getTotalAmount(), 0.001);
        assertEquals(80.0, first.getPercentage(), 0.01);

        CategoryBreakdown second = breakdowns.get(1);
        assertEquals("Food & Dining", second.getCategory());
        assertEquals(1, second.getCount());
        assertEquals(1000.0, second.getTotalAmount(), 0.001);
        assertEquals(20.0, second.getPercentage(), 0.01);

        List<Expense> recent = dbHelper.getRecentExpenses(2);
        assertEquals(2, recent.size());
        assertEquals("Groceries", recent.get(0).getName());
        assertEquals("Water Bill", recent.get(1).getName());
    }

    @Test
    public void adversarial_wildcardsNotesAndLookupProjection_behaveSafely() {
        long wildcardId = dbHelper.insertExpense(new Expense(
                0, "100%_Match\\Item", 99.0, "Other", "2026-11-15", "Vendor_XYZ", false, 100L, 100L
        ));
        dbHelper.insertExpense(new Expense(
                0, "Normal Coffee", 150.0, "Food & Dining", "2026-11-16", "Morning cafe", true, 101L, 101L
        ));
        dbHelper.insertExpense(new Expense(
                0, "Train Ticket", 75.0, "Transportation", "2026-11-17", "Station pass", false, 102L, 102L
        ));

        ExpenseFilter pctFilter = new ExpenseFilter();
        pctFilter.setSearchQuery("%");
        PagedResult pctResult = dbHelper.getPagedExpenses(pctFilter);
        assertEquals(1, pctResult.getTotalCount());
        assertEquals((int) wildcardId, pctResult.getItems().get(0).getId());

        ExpenseFilter injectionFilter = new ExpenseFilter();
        injectionFilter.setSearchQuery("'; DROP TABLE expenses;--");
        PagedResult injectionResult = dbHelper.getPagedExpenses(injectionFilter);
        assertEquals(0, injectionResult.getTotalCount());
        assertEquals(3, dbHelper.getSummary().getTotalCount());

        ExpenseFilter notesFilter = new ExpenseFilter();
        notesFilter.setSearchQuery("Station");
        PagedResult notesResult = dbHelper.getPagedExpenses(notesFilter);
        assertEquals(1, notesResult.getTotalCount());
        assertEquals("Train Ticket", notesResult.getItems().get(0).getName());

        List<ExpenseDBHelper.ExpenseLookupItem> lookup = dbHelper.getExpenseLookupItems(2);
        assertEquals(2, lookup.size());
        assertEquals("Train Ticket", lookup.get(0).getName());
        assertEquals("Normal Coffee", lookup.get(1).getName());
    }

    @Test
    public void preferencesHelper_defaultsCorruptBudgetAndDraftLifecycle_workCorrectly() {
        context.deleteSharedPreferences(PreferencesHelper.PREF_NAME);
        PreferencesHelper prefs = new PreferencesHelper(context);

        assertEquals("User", prefs.getUsername());
        assertEquals(10000.0, prefs.getMonthlyBudgetValue(), 0.001);
        assertEquals(PreferencesHelper.VIEW_MODE_CARD, prefs.getDefaultViewMode());

        prefs.setMonthlyBudget("not_a_number");
        assertEquals(10000.0, prefs.getMonthlyBudgetValue(), 0.001);

        prefs.setDefaultViewMode("INVALID_MODE");
        assertEquals(PreferencesHelper.VIEW_MODE_CARD, prefs.getDefaultViewMode());

        prefs.saveDraft("Taxi", "120", 1, "Airport", true);
        assertTrue(prefs.hasPendingDraft());
        assertEquals("Taxi", prefs.getDraftName());
        assertEquals("120", prefs.getDraftAmount());
        assertEquals(1, prefs.getDraftCategoryIndex());
        assertEquals("Airport", prefs.getDraftNotes());
        assertTrue(prefs.isDraftEssential());

        prefs.clearDraft();
        assertFalse(prefs.hasPendingDraft());
        context.deleteSharedPreferences(PreferencesHelper.PREF_NAME);
    }

    private long insertSample(String name, double amount, String category, String date, boolean essential) {
        long now = System.currentTimeMillis();
        return dbHelper.insertExpense(
                new Expense(0, name, amount, category, date, "", essential, now, now)
        );
    }
}
