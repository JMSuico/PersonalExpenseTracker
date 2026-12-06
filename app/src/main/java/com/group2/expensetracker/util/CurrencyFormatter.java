package com.group2.expensetracker.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utility for formatting monetary amounts consistently using US decimal separators.
 */
public final class CurrencyFormatter {

    private static final DecimalFormatSymbols US_SYMBOLS = DecimalFormatSymbols.getInstance(Locale.US);
    private static final ThreadLocal<DecimalFormat> GROUPED_FORMAT =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.00", US_SYMBOLS));
    private static final ThreadLocal<DecimalFormat> PLAIN_FORMAT =
            ThreadLocal.withInitial(() -> new DecimalFormat("0.00", US_SYMBOLS));

    private CurrencyFormatter() {
    }

    /**
     * Formats an amount with a leading currency symbol and US thousands grouping.
     *
     * @param symbol currency prefix (e.g., {@code "$"} or {@code "\u20B1"})
     * @param amount numeric monetary amount
     * @return formatted currency string
     */
    public static String format(String symbol, double amount) {
        String safeSymbol = symbol == null ? "" : symbol;
        return safeSymbol + GROUPED_FORMAT.get().format(amount);
    }

    /**
     * Formats an amount as a plain two-decimal string without grouping commas.
     *
     * @param amount numeric monetary amount
     * @return plain decimal string (e.g., {@code "1250.50"})
     */
    public static String formatPlainDecimal(double amount) {
        return PLAIN_FORMAT.get().format(amount);
    }
}
