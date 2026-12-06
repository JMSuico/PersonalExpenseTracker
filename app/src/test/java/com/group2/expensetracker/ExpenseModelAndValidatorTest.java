package com.group2.expensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.group2.expensetracker.database.ExpenseContract;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.model.ExpenseFilter;
import com.group2.expensetracker.model.PagedResult;
import com.group2.expensetracker.validation.ExpenseValidator;
import com.group2.expensetracker.validation.ValidationResult;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ExpenseModelAndValidatorTest {

    // -------------------------------------------------------------------------
    // Expense model tests
    // -------------------------------------------------------------------------

    @Test
    public void expense_constructorAndGetters_returnInitialValues() {
        Expense expense = new Expense(
                7,
                "Groceries",
                1250.50,
                "Food & Dining",
                "2026-03-15",
                "Weekly market run",
                true,
                1700000000000L,
                1700000001000L
        );

        assertEquals(7, expense.getId());
        assertEquals("Groceries", expense.getName());
        assertEquals(1250.50, expense.getAmount(), 0.0001);
        assertEquals("Food & Dining", expense.getCategory());
        assertEquals("2026-03-15", expense.getExpenseDate());
        assertEquals("Weekly market run", expense.getNotes());
        assertTrue(expense.isEssential());
        assertEquals(1700000000000L, expense.getCreatedAt());
        assertEquals(1700000001000L, expense.getUpdatedAt());
    }

    @Test
    public void expense_validSetters_updateFields() {
        Expense expense = new Expense(1, "Coffee", 120.0, "Food & Dining", "2026-03-01", "", false, 100L, 100L);

        expense.setId(42);
        expense.setName("Internet Bill");
        expense.setAmount(1899.99);
        expense.setCategory("Utilities & Bills");
        expense.setExpenseDate("2026-03-20");
        expense.setNotes("Monthly fiber");
        expense.setEssential(true);
        expense.setUpdatedAt(250L);

        assertEquals(42, expense.getId());
        assertEquals("Internet Bill", expense.getName());
        assertEquals(1899.99, expense.getAmount(), 0.0001);
        assertEquals("Utilities & Bills", expense.getCategory());
        assertEquals("2026-03-20", expense.getExpenseDate());
        assertEquals("Monthly fiber", expense.getNotes());
        assertTrue(expense.isEssential());
        assertEquals(100L, expense.getCreatedAt());
        assertEquals(250L, expense.getUpdatedAt());
    }

    @Test
    public void expense_setName_nullOrBlank_throwsIllegalArgumentException() {
        Expense expense = new Expense(1, "Coffee", 120.0, "Food & Dining", "2026-03-01", "", false, 100L, 100L);

        assertThrows(IllegalArgumentException.class, () -> expense.setName(null));
        assertThrows(IllegalArgumentException.class, () -> expense.setName(""));
        assertThrows(IllegalArgumentException.class, () -> expense.setName("   \t\n  "));
    }

    @Test
    public void expense_setAmount_nonPositiveOrNonFinite_throwsIllegalArgumentException() {
        Expense expense = new Expense(1, "Coffee", 120.0, "Food & Dining", "2026-03-01", "", false, 100L, 100L);

        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(0.0));
        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(-0.01));
        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(-500.0));
        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> expense.setAmount(Double.NEGATIVE_INFINITY));
    }

    @Test
    public void expense_setCategory_nullOrBlank_throwsIllegalArgumentException() {
        Expense expense = new Expense(1, "Coffee", 120.0, "Food & Dining", "2026-03-01", "", false, 100L, 100L);

        assertThrows(IllegalArgumentException.class, () -> expense.setCategory(null));
        assertThrows(IllegalArgumentException.class, () -> expense.setCategory(""));
        assertThrows(IllegalArgumentException.class, () -> expense.setCategory("   "));
    }

    @Test
    public void expense_setExpenseDate_nullBlankOrInvalid_throwsIllegalArgumentException() {
        Expense expense = new Expense(1, "Coffee", 120.0, "Food & Dining", "2026-03-01", "", false, 100L, 100L);

        assertThrows(IllegalArgumentException.class, () -> expense.setExpenseDate(null));
        assertThrows(IllegalArgumentException.class, () -> expense.setExpenseDate(""));
        assertThrows(IllegalArgumentException.class, () -> expense.setExpenseDate("   "));
        assertThrows(IllegalArgumentException.class, () -> expense.setExpenseDate("2025-02-29"));
        assertThrows(IllegalArgumentException.class, () -> expense.setExpenseDate("03/01/2026"));

        expense.setExpenseDate(" 2024-02-29 ");
        assertEquals("2024-02-29", expense.getExpenseDate());
    }

    // -------------------------------------------------------------------------
    // ExpenseFilter tests
    // -------------------------------------------------------------------------

    @Test
    public void expenseFilter_defaultConstructor_setsExpectedDefaults() {
        ExpenseFilter filter = new ExpenseFilter();

        assertEquals("", filter.getSearchQuery());
        assertEquals("All Categories", filter.getCategory());
        assertEquals("Date", filter.getSortField());
        assertFalse(filter.isSortAscending());
        assertEquals(1, filter.getPage());
        assertEquals(10, filter.getPageSize());
    }

    @Test
    public void expenseFilter_setters_updateValuesAndClampInvalidPageAndPageSize() {
        ExpenseFilter filter = new ExpenseFilter();

        filter.setSearchQuery("taxi");
        filter.setCategory("Transportation");
        filter.setSortField("Amount");
        filter.setSortAscending(true);
        filter.setPage(3);
        filter.setPageSize(25);

        assertEquals("taxi", filter.getSearchQuery());
        assertEquals("Transportation", filter.getCategory());
        assertEquals("Amount", filter.getSortField());
        assertTrue(filter.isSortAscending());
        assertEquals(3, filter.getPage());
        assertEquals(25, filter.getPageSize());

        filter.setPage(0);
        assertEquals(1, filter.getPage());
        filter.setPage(-5);
        assertEquals(1, filter.getPage());

        filter.setPageSize(0);
        assertEquals(10, filter.getPageSize());
        filter.setPageSize(-20);
        assertEquals(10, filter.getPageSize());
    }

    // -------------------------------------------------------------------------
    // PagedResult tests
    // -------------------------------------------------------------------------

    @Test
    public void pagedResult_emptyResults_hasMinimumOneTotalPage() {
        PagedResult result = new PagedResult(Collections.emptyList(), 0, 1, 10);

        assertNotNull(result.getItems());
        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getTotalCount());
        assertEquals(1, result.getCurrentPage());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalPages());
    }

    @Test
    public void pagedResult_partialAndExactPages_computesTotalPagesCorrectly() {
        List<Expense> items = Arrays.asList(
                new Expense(1, "Item 1", 10.0, "Other", "2026-03-01", "", false, 1L, 1L),
                new Expense(2, "Item 2", 20.0, "Other", "2026-03-02", "", false, 2L, 2L)
        );

        PagedResult partial = new PagedResult(items, 25, 2, 10);
        assertEquals(2, partial.getItems().size());
        assertEquals(25, partial.getTotalCount());
        assertEquals(2, partial.getCurrentPage());
        assertEquals(10, partial.getPageSize());
        assertEquals(3, partial.getTotalPages());

        PagedResult exact = new PagedResult(items, 20, 2, 10);
        assertEquals(2, exact.getTotalPages());

        PagedResult single = new PagedResult(items, 1, 1, 10);
        assertEquals(1, single.getTotalPages());
    }

    // -------------------------------------------------------------------------
    // ValidationResult tests
    // -------------------------------------------------------------------------

    @Test
    public void validationResult_factories_populateFieldsCorrectly() {
        ValidationResult ok = ValidationResult.ok();
        assertTrue(ok.isValid());
        assertNull(ok.getFieldKey());
        assertNull(ok.getErrorMessage());

        ValidationResult err = ValidationResult.error("amount", "Amount must be greater than zero");
        assertFalse(err.isValid());
        assertEquals("amount", err.getFieldKey());
        assertEquals("Amount must be greater than zero", err.getErrorMessage());
    }

    // -------------------------------------------------------------------------
    // ExpenseValidator.validateForm tests
    // -------------------------------------------------------------------------

    @Test
    public void validateForm_validInputs_returnsOk() {
        ValidationResult result = ExpenseValidator.validateForm(
                "Electric Bill",
                "2450.75",
                "Utilities & Bills",
                "2026-03-15"
        );
        assertTrue(result.isValid());
    }

    @Test
    public void validateForm_nameAtExact80Chars_returnsOk() {
        String eightyChars = "A".repeat(80);
        ValidationResult result = ExpenseValidator.validateForm(
                eightyChars,
                "100.00",
                "Shopping",
                "2026-03-15"
        );
        assertTrue(result.isValid());
    }

    @Test
    public void validateForm_invalidName_returnsNameFieldError() {
        ValidationResult nullName = ExpenseValidator.validateForm(null, "100", "Other", "2026-03-15");
        assertFalse(nullName.isValid());
        assertEquals("name", nullName.getFieldKey());
        assertNotNull(nullName.getErrorMessage());

        ValidationResult blankName = ExpenseValidator.validateForm("   ", "100", "Other", "2026-03-15");
        assertFalse(blankName.isValid());
        assertEquals("name", blankName.getFieldKey());

        String eightyOneChars = "A".repeat(81);
        ValidationResult tooLong = ExpenseValidator.validateForm(eightyOneChars, "100", "Other", "2026-03-15");
        assertFalse(tooLong.isValid());
        assertEquals("name", tooLong.getFieldKey());
    }

    @Test
    public void validateForm_invalidAmount_returnsAmountFieldError() {
        String[] badAmounts = {null, "", "   ", "abc", "0", "0.00", "-15.5", "NaN", "Infinity", "-Infinity"};
        for (String badAmount : badAmounts) {
            ValidationResult res = ExpenseValidator.validateForm("Lunch", badAmount, "Food & Dining", "2026-03-15");
            assertFalse("Expected invalid for amount: " + badAmount, res.isValid());
            assertEquals("amount", res.getFieldKey());
            assertNotNull(res.getErrorMessage());
        }
    }

    @Test
    public void validateForm_invalidCategory_returnsCategoryFieldError() {
        String[] badCategories = {null, "", "   ", "All Categories"};
        for (String badCategory : badCategories) {
            ValidationResult res = ExpenseValidator.validateForm("Lunch", "150", badCategory, "2026-03-15");
            assertFalse("Expected invalid for category: " + badCategory, res.isValid());
            assertEquals("category", res.getFieldKey());
            assertNotNull(res.getErrorMessage());
        }
    }

    @Test
    public void validateForm_invalidDate_returnsDateFieldError() {
        String[] badDates = {null, "", "   ", "2026/03/15", "03-15-2026", "2026-13-01", "2026-02-30", "2025-02-29", "not-a-date"};
        for (String badDate : badDates) {
            ValidationResult res = ExpenseValidator.validateForm("Lunch", "150", "Food & Dining", badDate);
            assertFalse("Expected invalid for date: " + badDate, res.isValid());
            assertEquals("date", res.getFieldKey());
            assertNotNull(res.getErrorMessage());
        }
    }

    @Test
    public void validateForm_leapYearFeb29_returnsOk() {
        ValidationResult res = ExpenseValidator.validateForm("Leap Day Snack", "50", "Food & Dining", "2024-02-29");
        assertTrue(res.isValid());
    }

    // -------------------------------------------------------------------------
    // ExpenseValidator numeric parser tests
    // -------------------------------------------------------------------------

    @Test
    public void parsePositiveId_validAndInvalidInputs() {
        assertEquals(1, ExpenseValidator.parsePositiveId("1"));
        assertEquals(42, ExpenseValidator.parsePositiveId("42"));
        assertEquals(999, ExpenseValidator.parsePositiveId(" 999 "));

        assertEquals(-1, ExpenseValidator.parsePositiveId(null));
        assertEquals(-1, ExpenseValidator.parsePositiveId(""));
        assertEquals(-1, ExpenseValidator.parsePositiveId("   "));
        assertEquals(-1, ExpenseValidator.parsePositiveId("0"));
        assertEquals(-1, ExpenseValidator.parsePositiveId("-7"));
        assertEquals(-1, ExpenseValidator.parsePositiveId("12.5"));
        assertEquals(-1, ExpenseValidator.parsePositiveId("abc"));
        assertEquals(-1, ExpenseValidator.parsePositiveId("99999999999999"));
    }

    @Test
    public void parsePositiveAmount_validAndInvalidInputs() {
        assertEquals(0.01, ExpenseValidator.parsePositiveAmount("0.01"), 0.0001);
        assertEquals(1250.5, ExpenseValidator.parsePositiveAmount("1250.50"), 0.0001);
        assertEquals(50.0, ExpenseValidator.parsePositiveAmount(" 50 "), 0.0001);

        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount(null), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount(""), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("   "), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("0"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("-10.25"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("NaN"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("Infinity"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("-Infinity"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("abc"), 0.0001);
        assertEquals(-1.0, ExpenseValidator.parsePositiveAmount("-0.0"), 0.0001);
    }

    @Test
    public void adversarial_unicodeNamesAndSqlInjectionSortColumn_handledSafely() {
        ValidationResult unicodeRes = ExpenseValidator.validateForm(
                "  Caf\u00E9 Latte \u20B1 ",
                "199.50",
                "Food & Dining",
                " 2024-02-29 "
        );
        assertTrue(unicodeRes.isValid());

        assertEquals(ExpenseContract.COL_DATE, ExpenseContract.resolveOrderByColumn(null));
        assertEquals(ExpenseContract.COL_DATE, ExpenseContract.resolveOrderByColumn("   "));
        assertEquals(
                ExpenseContract.COL_DATE,
                ExpenseContract.resolveOrderByColumn("amount DESC; DROP TABLE expenses;--")
        );
        assertEquals(ExpenseContract.COL_AMOUNT, ExpenseContract.resolveOrderByColumn(" Amount "));
    }
}
