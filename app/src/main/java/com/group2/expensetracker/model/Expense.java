package com.group2.expensetracker.model;

import com.group2.expensetracker.validation.ExpenseValidator;

/**
 * Domain entity representing a single personal expense record.
 */
public class Expense {

    private int id;
    private String name;
    private double amount;
    private String category;
    private String expenseDate;
    private String notes;
    private boolean essential;
    private long createdAt;
    private long updatedAt;

    /**
     * Constructs a fully populated {@code Expense} instance.
     *
     * @param id          unique database identifier
     * @param name        non-blank expense title
     * @param amount      finite positive expense amount
     * @param category    non-blank expense category
     * @param expenseDate ISO-8601 date string ({@code yyyy-MM-dd})
     * @param notes       optional notes (null normalized to empty string)
     * @param essential   whether the expense is essential
     * @param createdAt   creation timestamp in epoch milliseconds
     * @param updatedAt   last update timestamp in epoch milliseconds
     */
    public Expense(
            int id,
            String name,
            double amount,
            String category,
            String expenseDate,
            String notes,
            boolean essential,
            long createdAt,
            long updatedAt
    ) {
        this.id = id;
        setName(name);
        setAmount(amount);
        setCategory(category);
        setExpenseDate(expenseDate);
        setNotes(notes);
        setEssential(essential);
        this.createdAt = createdAt;
        setUpdatedAt(updatedAt);
    }

    /**
     * Convenience constructor for creating a new unsaved {@code Expense}.
     *
     * @param name        non-blank expense title
     * @param amount      finite positive expense amount
     * @param category    non-blank expense category
     * @param expenseDate ISO-8601 date string ({@code yyyy-MM-dd})
     * @param notes       optional notes (null normalized to empty string)
     * @param essential   whether the expense is essential
     */
    public Expense(
            String name,
            double amount,
            String category,
            String expenseDate,
            String notes,
            boolean essential
    ) {
        this(0, name, amount, category, expenseDate, notes, essential, 0L, 0L);
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Returns the unique database identifier. */
    public int getId() {
        return id;
    }

    /** Sets the unique database identifier. */
    public void setId(int id) {
        this.id = id;
    }

    /** Returns the expense name. */
    public String getName() {
        return name;
    }

    /**
     * Sets the expense name.
     *
     * @throws IllegalArgumentException if {@code name} is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Expense name must not be null or blank.");
        }
        this.name = name;
    }

    /** Returns the expense amount. */
    public double getAmount() {
        return amount;
    }

    /**
     * Sets the expense amount.
     *
     * @throws IllegalArgumentException if {@code amount} is not finite or is less than or equal to zero
     */
    public void setAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException("Expense amount must be a finite number greater than zero.");
        }
        this.amount = amount;
    }

    /** Returns the expense category. */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the expense category.
     *
     * @throws IllegalArgumentException if {@code category} is null or blank
     */
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Expense category must not be null or blank.");
        }
        this.category = category;
    }

    /** Returns the expense date in {@code yyyy-MM-dd} format. */
    public String getExpenseDate() {
        return expenseDate;
    }

    /**
     * Sets the expense date in strict {@code yyyy-MM-dd} format.
     *
     * @throws IllegalArgumentException if {@code expenseDate} is null, blank, or invalid
     */
    public void setExpenseDate(String expenseDate) {
        if (!ExpenseValidator.isValidStrictDate(expenseDate)) {
            throw new IllegalArgumentException("Expense date must be a valid yyyy-MM-dd date.");
        }
        this.expenseDate = expenseDate.trim();
    }

    /** Returns the expense notes (never null). */
    public String getNotes() {
        return notes;
    }

    /** Sets the expense notes, normalizing {@code null} to an empty string. */
    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }

    /** Returns {@code true} if the expense is marked as essential. */
    public boolean isEssential() {
        return essential;
    }

    /** Sets whether the expense is essential. */
    public void setEssential(boolean essential) {
        this.essential = essential;
    }

    /** Returns the creation timestamp in epoch milliseconds. */
    public long getCreatedAt() {
        return createdAt;
    }

    /** Returns the last update timestamp in epoch milliseconds. */
    public long getUpdatedAt() {
        return updatedAt;
    }

    /** Sets the last update timestamp in epoch milliseconds. */
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
