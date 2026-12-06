package com.group2.expensetracker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.group2.expensetracker.R;
import com.group2.expensetracker.model.Expense;
import com.group2.expensetracker.util.CurrencyFormatter;
import com.group2.expensetracker.util.UiFormHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dual-mode RecyclerView adapter rendering expenses as either rich cards or compact table rows.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int VIEW_MODE_CARD = 0;
    public static final int VIEW_MODE_TABLE = 1;

    /**
     * Callbacks invoked when the user taps an expense row or its inline action icons.
     */
    public interface OnExpenseActionListener {
        void onItemClick(Expense expense);
        void onEditClick(Expense expense);
        void onDeleteClick(Expense expense);
    }

    private final List<Expense> items = new ArrayList<>();
    private String currencySymbol;
    @Nullable
    private final OnExpenseActionListener listener;
    private int viewMode = VIEW_MODE_CARD;

    /**
     * Constructs an {@code ExpenseAdapter}.
     *
     * @param items          initial expense items (may be null)
     * @param currencySymbol currency prefix symbol (defaults to Philippine Peso if null/blank)
     * @param listener       action callback listener, or {@code null} for read-only previews
     */
    public ExpenseAdapter(
            @Nullable List<Expense> items,
            @Nullable String currencySymbol,
            @Nullable OnExpenseActionListener listener
    ) {
        if (items != null) {
            this.items.addAll(items);
        }
        this.currencySymbol = normalizeSymbol(currencySymbol);
        this.listener = listener;
    }

    /**
     * Switches between {@link #VIEW_MODE_CARD} and {@link #VIEW_MODE_TABLE} and refreshes the list.
     */
    public void setViewMode(int viewMode) {
        this.viewMode = (viewMode == VIEW_MODE_TABLE) ? VIEW_MODE_TABLE : VIEW_MODE_CARD;
        notifyDataSetChanged();
    }

    /** Returns the active display mode ({@link #VIEW_MODE_CARD} or {@link #VIEW_MODE_TABLE}). */
    public int getViewMode() {
        return viewMode;
    }

    /**
     * Replaces the displayed items and currency symbol, then refreshes all bound views.
     */
    public void updateData(@Nullable List<Expense> items, @Nullable String currencySymbol) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        this.currencySymbol = normalizeSymbol(currencySymbol);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return viewMode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_MODE_TABLE) {
            View view = inflater.inflate(R.layout.item_expense_table_row, parent, false);
            return new TableViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_expense_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Expense expense = items.get(position);
        if (holder instanceof TableViewHolder) {
            ((TableViewHolder) holder).bind(expense);
        } else if (holder instanceof CardViewHolder) {
            ((CardViewHolder) holder).bind(expense);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String normalizeSymbol(@Nullable String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            return "\u20B1";
        }
        return symbol;
    }

    private void bindActions(
            View clickTarget,
            ImageButton editButton,
            ImageButton deleteButton,
            Expense expense
    ) {
        if (listener == null) {
            editButton.setVisibility(View.GONE);
            deleteButton.setVisibility(View.GONE);
            clickTarget.setOnClickListener(null);
            clickTarget.setClickable(false);
            return;
        }

        editButton.setVisibility(View.VISIBLE);
        deleteButton.setVisibility(View.VISIBLE);
        clickTarget.setClickable(true);
        clickTarget.setOnClickListener(v -> listener.onItemClick(expense));
        editButton.setOnClickListener(v -> listener.onEditClick(expense));
        deleteButton.setOnClickListener(v -> listener.onDeleteClick(expense));
    }

    private final class CardViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvId;
        private final TextView tvEssential;
        private final TextView tvDate;
        private final TextView tvName;
        private final TextView tvAmount;
        private final TextView tvNotes;
        private final TextView tvCategory;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvCardId);
            tvEssential = itemView.findViewById(R.id.tvCardEssential);
            tvDate = itemView.findViewById(R.id.tvCardDate);
            tvName = itemView.findViewById(R.id.tvCardName);
            tvAmount = itemView.findViewById(R.id.tvCardAmount);
            tvNotes = itemView.findViewById(R.id.tvCardNotes);
            tvCategory = itemView.findViewById(R.id.tvCardCategory);
            btnEdit = itemView.findViewById(R.id.btnCardEdit);
            btnDelete = itemView.findViewById(R.id.btnCardDelete);
        }

        void bind(Expense expense) {
            tvId.setText(String.format(Locale.US, "#%d", expense.getId()));
            tvEssential.setVisibility(expense.isEssential() ? View.VISIBLE : View.GONE);
            tvDate.setText(expense.getExpenseDate());
            tvName.setText(expense.getName());
            tvAmount.setText(CurrencyFormatter.format(currencySymbol, expense.getAmount()));

            String notes = expense.getNotes();
            if (notes != null && !notes.trim().isEmpty()) {
                tvNotes.setText(notes.trim());
                tvNotes.setVisibility(View.VISIBLE);
            } else {
                tvNotes.setVisibility(View.GONE);
            }

            UiFormHelper.applyCategoryPill(tvCategory, expense.getCategory());
            bindActions(itemView, btnEdit, btnDelete, expense);
        }
    }

    private final class TableViewHolder extends RecyclerView.ViewHolder {
        private final View rowContent;
        private final TextView tvId;
        private final TextView tvName;
        private final TextView tvCategory;
        private final TextView tvAmount;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        TableViewHolder(@NonNull View itemView) {
            super(itemView);
            rowContent = itemView.findViewById(R.id.layoutTableRowContent);
            tvId = itemView.findViewById(R.id.tvRowId);
            tvName = itemView.findViewById(R.id.tvRowName);
            tvCategory = itemView.findViewById(R.id.tvRowCategory);
            tvAmount = itemView.findViewById(R.id.tvRowAmount);
            btnEdit = itemView.findViewById(R.id.btnRowEdit);
            btnDelete = itemView.findViewById(R.id.btnRowDelete);
        }

        void bind(Expense expense) {
            tvId.setText(String.format(Locale.US, "#%d", expense.getId()));
            tvName.setText(expense.getName());
            UiFormHelper.applyCategoryPill(tvCategory, expense.getCategory());
            tvAmount.setText(CurrencyFormatter.format(currencySymbol, expense.getAmount()));
            bindActions(rowContent, btnEdit, btnDelete, expense);
        }
    }
}
