package com.group2.expensetracker.validation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Stateless validation and numeric parsing helpers for expense form inputs.
 */
public final class ExpenseValidator {

    private static final int MAX_NAME_LENGTH = 80;
    private static final String ALL_CATEGORIES = "All Categories";
    private static final DateTimeFormatter STRICT_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd", Locale.US)
            .withResolverStyle(ResolverStyle.STRICT);

    private ExpenseValidator() {
    }

    /**
     * Validates all fields of an expense entry form.
     *
     * @param name      expense title (required, up to 80 characters)
     * @param amountStr raw amount string (required, finite number greater than zero)
     * @param category  selected category (required, must not be {@code "All Categories"})
     * @param dateStr   date string in strict {@code yyyy-MM-dd} format
     * @return {@link ValidationResult#ok()} if all fields pass, or the first failing field error
     */
    public static ValidationResult validateForm(
            String name,
            String amountStr,
            String category,
            String dateStr
    ) {
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            return ValidationResult.error("name", "Expense name is required.");
        }
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            return ValidationResult.error("name", "Expense name must be at most 80 characters.");
        }

        if (parsePositiveAmount(amountStr) <= 0.0) {
            return ValidationResult.error("amount", "Amount must be greater than zero.");
        }

        String trimmedCategory = category == null ? "" : category.trim();
        if (trimmedCategory.isEmpty() || ALL_CATEGORIES.equals(trimmedCategory)) {
            return ValidationResult.error("category", "Please select a valid category.");
        }

        if (!isValidStrictDate(dateStr)) {
            return ValidationResult.error("date", "Date must be a valid yyyy-MM-dd date.");
        }

        return ValidationResult.ok();
    }

    /**
     * Parses a positive integer identifier.
     *
     * @param idStr raw identifier string
     * @return parsed positive integer, or {@code -1} if null, blank, non-numeric, or non-positive
     */
    public static int parsePositiveId(String idStr) {
        if (idStr == null) {
            return -1;
        }
        String trimmed = idStr.trim();
        if (trimmed.isEmpty()) {
            return -1;
        }
        try {
            int parsed = Integer.parseInt(trimmed);
            return parsed > 0 ? parsed : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Parses a finite positive decimal amount.
     *
     * @param amountStr raw amount string
     * @return parsed positive finite double, or {@code -1.0} if invalid or non-positive
     */
    public static double parsePositiveAmount(String amountStr) {
        if (amountStr == null) {
            return -1.0;
        }
        String trimmed = amountStr.trim();
        if (trimmed.isEmpty()) {
            return -1.0;
        }
        try {
            double parsed = Double.parseDouble(trimmed);
            if (Double.isNaN(parsed) || Double.isInfinite(parsed) || parsed <= 0.0) {
                return -1.0;
            }
            return parsed;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    /**
     * Checks whether {@code dateStr} is a strict ISO {@code yyyy-MM-dd} calendar date.
     */
    public static boolean isValidStrictDate(String dateStr) {
        if (dateStr == null) {
            return false;
        }
        String trimmed = dateStr.trim();
        if (trimmed.length() != 10) {
            return false;
        }
        try {
            LocalDate.parse(trimmed, STRICT_DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
