package com.group2.expensetracker.util;

import com.group2.expensetracker.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides supported expense categories and their corresponding pill color resources.
 */
public final class CategoryStyleHelper {

    public static final String ALL_CATEGORIES = "All Categories";

    private static final CategoryStyle OTHER_STYLE =
            new CategoryStyle(R.color.cat_other_text, R.color.cat_other_bg);

    private static final Map<String, CategoryStyle> CATEGORY_STYLES;
    private static final List<String> CATEGORIES;
    private static final List<String> FILTER_CATEGORIES;

    static {
        Map<String, CategoryStyle> styles = new LinkedHashMap<>();
        styles.put("Food & Dining", new CategoryStyle(R.color.cat_food_text, R.color.cat_food_bg));
        styles.put("Transportation", new CategoryStyle(R.color.cat_transport_text, R.color.cat_transport_bg));
        styles.put("Utilities & Bills", new CategoryStyle(R.color.cat_utilities_text, R.color.cat_utilities_bg));
        styles.put("Shopping", new CategoryStyle(R.color.cat_shopping_text, R.color.cat_shopping_bg));
        styles.put("Health & Medical", new CategoryStyle(R.color.cat_health_text, R.color.cat_health_bg));
        styles.put("Entertainment", new CategoryStyle(R.color.cat_entertainment_text, R.color.cat_entertainment_bg));
        styles.put("Education", new CategoryStyle(R.color.cat_education_text, R.color.cat_education_bg));
        styles.put("Other", OTHER_STYLE);

        CATEGORY_STYLES = Collections.unmodifiableMap(styles);
        CATEGORIES = Collections.unmodifiableList(new ArrayList<>(styles.keySet()));

        List<String> filterList = new ArrayList<>(styles.size() + 1);
        filterList.add(ALL_CATEGORIES);
        filterList.addAll(CATEGORIES);
        FILTER_CATEGORIES = Collections.unmodifiableList(filterList);
    }

    private CategoryStyleHelper() {
    }

    /**
     * Color resource pair used to render a category pill.
     */
    public static final class CategoryStyle {

        private final int textColorRes;
        private final int bgColorRes;

        /**
         * Constructs a {@code CategoryStyle} from foreground and background color resource IDs.
         */
        public CategoryStyle(int textColorRes, int bgColorRes) {
            this.textColorRes = textColorRes;
            this.bgColorRes = bgColorRes;
        }

        /** Returns the foreground text color resource ID. */
        public int getTextColorRes() {
            return textColorRes;
        }

        /** Returns the background fill color resource ID. */
        public int getBgColorRes() {
            return bgColorRes;
        }
    }

    /**
     * Returns an unmodifiable ordered list of the eight supported expense categories.
     */
    public static List<String> getCategories() {
        return CATEGORIES;
    }

    /**
     * Returns an unmodifiable list containing {@code "All Categories"} followed by all categories.
     */
    public static List<String> getFilterCategories() {
        return FILTER_CATEGORIES;
    }

    /**
     * Resolves the {@link CategoryStyle} for the given category, falling back to {@code "Other"}
     * for unknown, null, or blank values.
     *
     * @param category category name
     * @return matching {@link CategoryStyle} or the {@code "Other"} fallback style
     */
    public static CategoryStyle getStyle(String category) {
        if (category == null) {
            return OTHER_STYLE;
        }
        CategoryStyle style = CATEGORY_STYLES.get(category);
        return style != null ? style : OTHER_STYLE;
    }
}
