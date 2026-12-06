package com.group2.expensetracker.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.group2.expensetracker.R;
import com.group2.expensetracker.model.CategoryBreakdown;
import com.group2.expensetracker.util.CategoryStyleHelper;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.util.UiFormHelper;

import java.util.List;
import java.util.Locale;

/**
 * Floating modal displaying per-category spending counts, amounts, and percentage share.
 */
public final class KpiBreakdownDialog {

    private KpiBreakdownDialog() {
    }

    /**
     * Displays the category breakdown dialog for the given aggregated spending data.
     */
    public static Dialog show(
            @NonNull Context context,
            @Nullable List<CategoryBreakdown> breakdownList,
            @Nullable String currencySymbol,
            int totalCount,
            double grandTotal
    ) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_kpi_breakdown);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.92f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvSummary = dialog.findViewById(R.id.tvKpiModalSummary);
        TextView tvEmpty = dialog.findViewById(R.id.tvKpiEmptyState);
        LinearLayout container = dialog.findViewById(R.id.layoutBreakdownContainer);
        Button btnClose = dialog.findViewById(R.id.btnKpiClose);
        ImageButton btnCloseIcon = dialog.findViewById(R.id.btnKpiCloseIcon);

        tvSummary.setText(String.format(
                Locale.US,
                "Records: %d   |   Total: %s",
                totalCount,
                CurrencyFormatter.format(currencySymbol, grandTotal)
        ));

        if (breakdownList == null || breakdownList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            container.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            container.setVisibility(View.VISIBLE);
            container.removeAllViews();

            for (int i = 0; i < breakdownList.size(); i++) {
                CategoryBreakdown item = breakdownList.get(i);
                container.addView(createBreakdownRow(context, item, currencySymbol));
                if (i < breakdownList.size() - 1) {
                    container.addView(createDivider(context));
                }
            }
        }

        View.OnClickListener closeAction = v -> dialog.dismiss();
        btnClose.setOnClickListener(closeAction);
        btnCloseIcon.setOnClickListener(closeAction);

        dialog.show();
        return dialog;
    }

    private static View createBreakdownRow(
            Context context,
            CategoryBreakdown item,
            @Nullable String currencySymbol
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        int padVertical = dpToPx(context, 10);
        row.setPadding(0, padVertical, 0, padVertical);

        LinearLayout topLine = new LinearLayout(context);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        CategoryStyleHelper.CategoryStyle style = CategoryStyleHelper.getStyle(item.getCategory());
        int textColor = ContextCompat.getColor(context, style.getTextColorRes());

        TextView tvCategoryPill = new TextView(context);
        tvCategoryPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvCategoryPill.setTypeface(null, Typeface.BOLD);
        tvCategoryPill.setMaxLines(1);
        tvCategoryPill.setEllipsize(TextUtils.TruncateAt.END);
        tvCategoryPill.setPadding(dpToPx(context, 10), dpToPx(context, 4), dpToPx(context, 10), dpToPx(context, 4));
        UiFormHelper.applyCategoryPill(tvCategoryPill, item.getCategory());

        TextView tvCount = new TextView(context);
        int count = item.getCount();
        tvCount.setText(String.format(Locale.US, "%d %s", count, count == 1 ? "item" : "items"));
        tvCount.setTextColor(ContextCompat.getColor(context, R.color.color_text_secondary));
        tvCount.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        countParams.setMarginStart(dpToPx(context, 8));
        tvCount.setLayoutParams(countParams);

        TextView tvAmountAndPct = new TextView(context);
        tvAmountAndPct.setText(String.format(
                Locale.US,
                "%s (%.1f%%)",
                CurrencyFormatter.format(currencySymbol, item.getTotalAmount()),
                item.getPercentage()
        ));
        tvAmountAndPct.setTextColor(ContextCompat.getColor(context, R.color.color_text_primary));
        tvAmountAndPct.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvAmountAndPct.setTypeface(null, Typeface.BOLD);

        topLine.addView(tvCategoryPill);
        topLine.addView(tvCount);
        topLine.addView(tvAmountAndPct);

        ProgressBar progressBar = new ProgressBar(
                context,
                null,
                android.R.attr.progressBarStyleHorizontal
        );
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(context, 5)
        );
        progressParams.topMargin = dpToPx(context, 7);
        progressBar.setLayoutParams(progressParams);
        progressBar.setMax(100);
        int clampedPct = Math.max(0, Math.min(100, (int) Math.round(item.getPercentage())));
        progressBar.setProgress(clampedPct);
        progressBar.setProgressTintList(ColorStateList.valueOf(textColor));
        progressBar.setProgressBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.color_surface_variant))
        );

        row.addView(topLine);
        row.addView(progressBar);
        return row;
    }

    private static View createDivider(Context context) {
        View divider = new View(context);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(context, 1)
        ));
        divider.setBackgroundColor(ContextCompat.getColor(context, R.color.color_border));
        return divider;
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
