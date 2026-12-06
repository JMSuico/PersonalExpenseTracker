package com.group2.expensetracker.model;

/**
 * Spending breakdown metrics for a single expense category.
 */
public class CategoryBreakdown {

    private final String category;
    private final int count;
    private final double totalAmount;
    private final double percentage;

    /**
     * Constructs an immutable {@code CategoryBreakdown}.
     *
     * @param category    category display name
     * @param count       number of expenses in this category
     * @param totalAmount sum of amounts in this category
     * @param percentage  share of overall spending (0 to 100)
     */
    public CategoryBreakdown(String category, int count, double totalAmount, double percentage) {
        this.category = category == null ? "" : category;
        this.count = count;
        this.totalAmount = totalAmount;
        this.percentage = percentage;
    }

    /** Returns the category name. */
    public String getCategory() {
        return category;
    }

    /** Returns the number of expenses in this category. */
    public int getCount() {
        return count;
    }

    /** Returns the total amount spent in this category. */
    public double getTotalAmount() {
        return totalAmount;
    }

    /** Returns the percentage share of total spending. */
    public double getPercentage() {
        return percentage;
    }
}
