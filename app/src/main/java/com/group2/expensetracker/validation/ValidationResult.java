package com.group2.expensetracker.validation;

/**
 * Immutable outcome of validating user input, carrying an optional failing field key and message.
 */
public final class ValidationResult {

    private final boolean valid;
    private final String fieldKey;
    private final String errorMessage;

    private ValidationResult(boolean valid, String fieldKey, String errorMessage) {
        this.valid = valid;
        this.fieldKey = fieldKey;
        this.errorMessage = errorMessage;
    }

    /**
     * Creates a successful validation result.
     */
    public static ValidationResult ok() {
        return new ValidationResult(true, null, null);
    }

    /**
     * Creates a failed validation result for the specified field.
     *
     * @param fieldKey     identifier of the invalid field
     * @param errorMessage human-readable explanation of the validation failure
     */
    public static ValidationResult error(String fieldKey, String errorMessage) {
        return new ValidationResult(false, fieldKey, errorMessage);
    }

    /** Returns {@code true} if validation succeeded. */
    public boolean isValid() {
        return valid;
    }

    /** Returns the failing field key, or {@code null} when valid. */
    public String getFieldKey() {
        return fieldKey;
    }

    /** Returns the error message, or {@code null} when valid. */
    public String getErrorMessage() {
        return errorMessage;
    }
}
