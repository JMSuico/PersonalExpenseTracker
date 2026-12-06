package com.group2.expensetracker.model;

/**
 * Query criteria for filtering, sorting, and paginating expense records.
 */
public class ExpenseFilter {

    private static final String DEFAULT_CATEGORY = "All Categories";
    private static final String DEFAULT_SORT_FIELD = "Date";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private String searchQuery;
    private String category;
    private String sortField;
    private boolean sortAscending;
    private int page;
    private int pageSize;

    /**
     * Constructs an {@code ExpenseFilter} with default search, sort, and pagination settings.
     */
    public ExpenseFilter() {
        this.searchQuery = "";
        this.category = DEFAULT_CATEGORY;
        this.sortField = DEFAULT_SORT_FIELD;
        this.sortAscending = false;
        this.page = DEFAULT_PAGE;
        this.pageSize = DEFAULT_PAGE_SIZE;
    }

    /** Returns the search query text. */
    public String getSearchQuery() {
        return searchQuery;
    }

    /** Sets the search query text, normalizing {@code null} to an empty string. */
    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery == null ? "" : searchQuery;
    }

    /** Returns the category filter value. */
    public String getCategory() {
        return category;
    }

    /** Sets the category filter value, defaulting blank values to {@code "All Categories"}. */
    public void setCategory(String category) {
        this.category = (category == null || category.trim().isEmpty()) ? DEFAULT_CATEGORY : category;
    }

    /** Returns the active sort field name. */
    public String getSortField() {
        return sortField;
    }

    /** Sets the active sort field name, defaulting blank values to {@code "Date"}. */
    public void setSortField(String sortField) {
        this.sortField = (sortField == null || sortField.trim().isEmpty()) ? DEFAULT_SORT_FIELD : sortField;
    }

    /** Returns {@code true} when results are sorted in ascending order. */
    public boolean isSortAscending() {
        return sortAscending;
    }

    /** Sets the sort direction. */
    public void setSortAscending(boolean sortAscending) {
        this.sortAscending = sortAscending;
    }

    /** Returns the 1-based page number. */
    public int getPage() {
        return page;
    }

    /** Sets the 1-based page number, clamping values below {@code 1} to {@code 1}. */
    public void setPage(int page) {
        this.page = Math.max(DEFAULT_PAGE, page);
    }

    /** Returns the number of items per page. */
    public int getPageSize() {
        return pageSize;
    }

    /** Sets the page size, clamping non-positive values to {@code 10}. */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize <= 0 ? DEFAULT_PAGE_SIZE : pageSize;
    }
}
