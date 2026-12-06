package com.group2.expensetracker.model;

/**
 * Aggregated metrics summarizing recorded expenses.
 */
public class ExpenseSummary {

    private final int totalCount;
    private final double totalAmount;
    private final int essentialCount;
    private final String topCategory;
    private final int activeCategoriesCount;

    /**
     * Constructs an immutable {@code ExpenseSummary}.
     *
     * @param totalCount            total number of matching expenses
     * @param totalAmount           sum of expense amounts
     * @param essentialCount        number of essential expenses
     * @param topCategory           highest-spending category label
     * @param activeCategoriesCount number of distinct categories present
     */
    public ExpenseSummary(
            int totalCount,
            double totalAmount,
            int essentialCount,
            String topCategory,
            int activeCategoriesCount
    ) {
        this.totalCount = totalCount;
        this.totalAmount = totalAmount;
        this.essentialCount = essentialCount;
        this.topCategory = topCategory == null ? "" : topCategory;
        this.activeCategoriesCount = activeCategoriesCount;
    }

    /** Returns the total number of expenses. */
    public int getTotalCount() {
        return totalCount;
    }

    /** Returns the total amount across expenses. */
    public double getTotalAmount() {
        return totalAmount;
    }

    /** Returns the count of essential expenses. */
    public int getEssentialCount() {
        return essentialCount;
    }

    /** Returns the highest-spending category name. */
    public String getTopCategory() {
        return topCategory;
    }

    /** Returns the number of distinct active categories. */
    public int getActiveCategoriesCount() {
        return activeCategoriesCount;
    }
}
