package com.rahul.expensetracker;

import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenses = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
    private final SimpleDateFormat fullDateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public void setExpenses(List<Expense> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    public Expense getExpenseAt(int position) {
        return expenses.get(position);
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense currentExpense = expenses.get(position);

        holder.tvTitle.setText(currentExpense.title);

        if (currentExpense.isIncome) {
            holder.tvAmount.setText(String.format(Locale.getDefault(), "+ ₹ %.2f", currentExpense.amount));
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.stat_income_icon));
        } else {
            holder.tvAmount.setText(String.format(Locale.getDefault(), "- ₹ %.2f", currentExpense.amount));
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.md_theme_light_onSurface));
        }

        // Smart relative date formatting
        holder.tvDate.setText(getRelativeDate(currentExpense.date));

        // Set category icon and colors
        boolean isDark = (holder.itemView.getContext().getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        holder.ivCategoryIcon.setImageResource(CategoryHelper.getIconRes(currentExpense.category));
        holder.ivCategoryIcon.setColorFilter(CategoryHelper.getIconColor(holder.itemView.getContext(), currentExpense.category));
        holder.categoryIconCard.setCardBackgroundColor(
                CategoryHelper.getBgColor(holder.itemView.getContext(), currentExpense.category, isDark));
    }

    private String getRelativeDate(long timestamp) {
        Calendar now = Calendar.getInstance();
        Calendar expenseDate = Calendar.getInstance();
        expenseDate.setTimeInMillis(timestamp);

        if (now.get(Calendar.YEAR) == expenseDate.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == expenseDate.get(Calendar.DAY_OF_YEAR)) {
            return "Today, " + timeFormat.format(new Date(timestamp));
        }

        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (yesterday.get(Calendar.YEAR) == expenseDate.get(Calendar.YEAR) &&
                yesterday.get(Calendar.DAY_OF_YEAR) == expenseDate.get(Calendar.DAY_OF_YEAR)) {
            return "Yesterday, " + timeFormat.format(new Date(timestamp));
        }

        if (now.get(Calendar.YEAR) == expenseDate.get(Calendar.YEAR)) {
            return dateFormat.format(new Date(timestamp)) + ", " + timeFormat.format(new Date(timestamp));
        }

        return fullDateFormat.format(new Date(timestamp));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvAmount;
        ImageView ivCategoryIcon;
        MaterialCardView categoryIconCard;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            categoryIconCard = itemView.findViewById(R.id.categoryIconCard);
        }
    }
}
