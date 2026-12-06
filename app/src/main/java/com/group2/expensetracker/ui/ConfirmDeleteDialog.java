package com.group2.expensetracker.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.group2.expensetracker.R;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.CurrencyFormatter;

import java.util.Locale;

/**
 * Floating confirmation modal asking the user to confirm removing a specific expense record.
 */
public final class ConfirmDeleteDialog {

    /**
     * Callback invoked only if the user confirms deletion by tapping Yes.
     */
    public interface OnDeleteConfirmedListener {
        void onDeleteConfirmed(Expense expense);
    }

    private ConfirmDeleteDialog() {
    }

    /**
     * Shows the delete confirmation modal for {@code expense}.
     */
    public static Dialog show(
            @NonNull Context context,
            @NonNull Expense expense,
            @Nullable String currencySymbol,
            @Nullable OnDeleteConfirmedListener listener
    ) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_confirm_delete);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.90f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvSummary = dialog.findViewById(R.id.tvDeleteSummary);
        Button btnYes = dialog.findViewById(R.id.btnConfirmYes);
        Button btnNo = dialog.findViewById(R.id.btnConfirmNo);

        String formattedAmount = CurrencyFormatter.format(currencySymbol, expense.getAmount());
        String summary = String.format(
                Locale.US,
                "#%d \u2014 %s \u2014 %s (%s)",
                expense.getId(),
                expense.getName(),
                formattedAmount,
                expense.getCategory()
        );
        tvSummary.setText(summary);

        btnNo.setOnClickListener(v -> dialog.dismiss());
        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onDeleteConfirmed(expense);
            }
        });

        dialog.show();
        return dialog;
    }
}
