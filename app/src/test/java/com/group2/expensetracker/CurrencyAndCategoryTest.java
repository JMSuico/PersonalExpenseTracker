package com.group2.expensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import com.group2.expensetracker.util.CategoryStyleHelper;
import com.group2.expensetracker.util.CurrencyFormatter;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CurrencyAndCategoryTest {

    private static final List<String> EXPECTED_CATEGORIES = Arrays.asList(
            "Food & Dining",
            "Transportation",
            "Utilities & Bills",
            "Shopping",
            "Health & Medical",
            "Entertainment",
            "Education",
            "Other"
    );

    // -------------------------------------------------------------------------
    // CurrencyFormatter tests
    // -------------------------------------------------------------------------

    @Test
    public void format_appliesSymbolAndUsGroupingWithTwoDecimals() {
        assertEquals("\u20B11,250.50", CurrencyFormatter.format("\u20B1", 1250.5));
        assertEquals("$0.00", CurrencyFormatter.format("$", 0));
        assertEquals("$9.50", CurrencyFormatter.format("$", 9.5));
        assertEquals("\u20AC1,000,000.75", CurrencyFormatter.format("\u20AC", 1000000.75));
        assertEquals("PHP 99.99", CurrencyFormatter.format("PHP ", 99.99));
    }

    @Test
    public void formatPlainDecimal_formatsWithoutGroupingCommas() {
        assertEquals("1250.50", CurrencyFormatter.formatPlainDecimal(1250.5));
        assertEquals("0.00", CurrencyFormatter.formatPlainDecimal(0.0));
        assertEquals("9.50", CurrencyFormatter.formatPlainDecimal(9.5));
        assertEquals("1000000.25", CurrencyFormatter.formatPlainDecimal(1000000.25));
    }

    // -------------------------------------------------------------------------
    // CategoryStyleHelper tests
    // -------------------------------------------------------------------------

    @Test
    public void getCategories_returnsExactEightCategoriesInOrder() {
        List<String> categories = CategoryStyleHelper.getCategories();
        assertNotNull(categories);
        assertEquals(8, categories.size());
        assertEquals(EXPECTED_CATEGORIES, categories);
    }

    @Test
    public void getFilterCategories_prefixesAllCategoriesBeforeEightCategories() {
        List<String> filterCategories = CategoryStyleHelper.getFilterCategories();
        assertNotNull(filterCategories);
        assertEquals(9, filterCategories.size());
        assertEquals("All Categories", filterCategories.get(0));
        assertEquals(EXPECTED_CATEGORIES, filterCategories.subList(1, filterCategories.size()));
    }

    @Test
    public void getStyle_knownCategories_returnExpectedColorResources() {
        var food = CategoryStyleHelper.getStyle("Food & Dining");
        assertEquals(R.color.cat_food_text, food.getTextColorRes());
        assertEquals(R.color.cat_food_bg, food.getBgColorRes());

        var transport = CategoryStyleHelper.getStyle("Transportation");
        assertEquals(R.color.cat_transport_text, transport.getTextColorRes());
        assertEquals(R.color.cat_transport_bg, transport.getBgColorRes());

        var utilities = CategoryStyleHelper.getStyle("Utilities & Bills");
        assertEquals(R.color.cat_utilities_text, utilities.getTextColorRes());
        assertEquals(R.color.cat_utilities_bg, utilities.getBgColorRes());

        var shopping = CategoryStyleHelper.getStyle("Shopping");
        assertEquals(R.color.cat_shopping_text, shopping.getTextColorRes());
        assertEquals(R.color.cat_shopping_bg, shopping.getBgColorRes());

        var health = CategoryStyleHelper.getStyle("Health & Medical");
        assertEquals(R.color.cat_health_text, health.getTextColorRes());
        assertEquals(R.color.cat_health_bg, health.getBgColorRes());

        var entertainment = CategoryStyleHelper.getStyle("Entertainment");
        assertEquals(R.color.cat_entertainment_text, entertainment.getTextColorRes());
        assertEquals(R.color.cat_entertainment_bg, entertainment.getBgColorRes());

        var education = CategoryStyleHelper.getStyle("Education");
        assertEquals(R.color.cat_education_text, education.getTextColorRes());
        assertEquals(R.color.cat_education_bg, education.getBgColorRes());

        var other = CategoryStyleHelper.getStyle("Other");
        assertEquals(R.color.cat_other_text, other.getTextColorRes());
        assertEquals(R.color.cat_other_bg, other.getBgColorRes());
    }

    @Test
    public void getStyle_allEightCategoriesHaveNonZeroAndDistinctStyles() {
        Set<Integer> textColors = new HashSet<>();
        Set<Integer> bgColors = new HashSet<>();

        for (String category : EXPECTED_CATEGORIES) {
            var style = CategoryStyleHelper.getStyle(category);
            assertNotNull(style);
            assertNotEquals(0, style.getTextColorRes());
            assertNotEquals(0, style.getBgColorRes());
            textColors.add(style.getTextColorRes());
            bgColors.add(style.getBgColorRes());
        }

        assertEquals(8, textColors.size());
        assertEquals(8, bgColors.size());
    }

    @Test
    public void getStyle_unknownNullOrBlankCategory_fallsBackToOtherStyle() {
        var otherStyle = CategoryStyleHelper.getStyle("Other");
        assertNotNull(otherStyle);

        String[] fallbackInputs = {"Unknown Category", "All Categories", "", "   ", null};
        for (String input : fallbackInputs) {
            var style = CategoryStyleHelper.getStyle(input);
            assertNotNull("Expected non-null fallback style for: " + input, style);
            assertEquals(otherStyle.getTextColorRes(), style.getTextColorRes());
            assertEquals(otherStyle.getBgColorRes(), style.getBgColorRes());
        }
    }
}
