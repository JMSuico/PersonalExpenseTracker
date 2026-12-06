package com.group2.expensetracker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Paginated slice of {@link Expense} items along with pagination metadata.
 */
public class PagedResult {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final List<Expense> items;
    private final int totalCount;
    private final int currentPage;
    private final int pageSize;

    /**
     * Constructs an immutable {@code PagedResult}.
     *
     * @param items       expenses on the current page
     * @param totalCount  total number of matching expenses across all pages
     * @param currentPage 1-based current page number
     * @param pageSize    maximum items per page
     */
    public PagedResult(List<Expense> items, int totalCount, int currentPage, int pageSize) {
        this.items = items == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(items));
        this.totalCount = Math.max(0, totalCount);
        this.currentPage = Math.max(1, currentPage);
        this.pageSize = pageSize <= 0 ? DEFAULT_PAGE_SIZE : pageSize;
    }

    /** Returns an unmodifiable list of items for the current page. */
    public List<Expense> getItems() {
        return items;
    }

    /** Returns the total matching item count across all pages. */
    public int getTotalCount() {
        return totalCount;
    }

    /** Returns the 1-based current page number. */
    public int getCurrentPage() {
        return currentPage;
    }

    /** Returns the configured page size. */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Returns the total number of pages, guaranteed to be at least {@code 1}.
     */
    public int getTotalPages() {
        if (totalCount == 0) {
            return 1;
        }
        return (int) (((long) totalCount + pageSize - 1) / pageSize);
    }
}
