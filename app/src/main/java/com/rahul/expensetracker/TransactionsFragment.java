package com.rahul.expensetracker;

import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class TransactionsFragment extends Fragment {

    private ExpenseAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyState;
    private TextView tvTransactionCount;
    private AppDatabase database;
    private String currentFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = AppDatabase.getDatabase(requireContext());

        recyclerView = view.findViewById(R.id.recyclerView);
        emptyState = view.findViewById(R.id.emptyState);
        tvTransactionCount = view.findViewById(R.id.tvTransactionCount);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseAdapter();
        recyclerView.setAdapter(adapter);

        setupSwipeToDelete();

        // Search bar click
        MaterialCardView searchBar = view.findViewById(R.id.searchBar);
        searchBar.setOnClickListener(v -> showSearchDialog());

        // Filter chips
        ChipGroup chipGroup = view.findViewById(R.id.filterChipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipAll) currentFilter = "All";
            else if (id == R.id.chipManual) currentFilter = "Manual";
            else if (id == R.id.chipSms) currentFilter = "SMS";
            else if (id == R.id.chipFood) currentFilter = "Food";
            else if (id == R.id.chipShopping) currentFilter = "Shopping";
            else if (id == R.id.chipTransport) currentFilter = "Transport";
            loadData();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        if (database == null || !isAdded()) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Expense> allExpenses = database.expenseDao().getAllExpenses();
            List<Expense> filtered = filterExpenses(allExpenses);

            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                adapter.setExpenses(filtered);
                tvTransactionCount.setText(filtered.size() + " transactions");

                if (filtered.isEmpty()) {
                    emptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private List<Expense> filterExpenses(List<Expense> all) {
        if ("All".equals(currentFilter)) return all;
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : all) {
            String cat = e.category != null ? e.category.toLowerCase() : "";
            switch (currentFilter) {
                case "Manual":
                    if (cat.contains("manual") || cat.contains("food") || cat.contains("transport")
                            || cat.contains("shopping") || cat.contains("bills")
                            || cat.contains("entertainment") || cat.contains("health")
                            || cat.contains("education") || cat.contains("other"))
                        filtered.add(e);
                    break;
                case "SMS":
                    if (cat.contains("sms") || cat.contains("auto")) filtered.add(e);
                    break;
                case "Food":
                    if (cat.contains("food")) filtered.add(e);
                    break;
                case "Shopping":
                    if (cat.contains("shopping")) filtered.add(e);
                    break;
                case "Transport":
                    if (cat.contains("transport")) filtered.add(e);
                    break;
            }
        }
        return filtered;
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            private final Drawable deleteIcon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_delete);
            private final ColorDrawable background = new ColorDrawable(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_errorContainer));

            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                Expense deleted = adapter.getExpenseAt(pos);
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    database.expenseDao().delete(deleted);
                    if (isAdded()) requireActivity().runOnUiThread(() -> loadData());
                });
                Snackbar.make(recyclerView, "Expense deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> {
                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                database.expenseDao().insert(deleted);
                                if (isAdded()) requireActivity().runOnUiThread(() -> loadData());
                            });
                        }).show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh, float dX, float dY,
                                    int actionState, boolean isActive) {
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isActive);
                View item = vh.itemView;
                if (dX < 0) {
                    background.setBounds(item.getRight() + (int) dX, item.getTop(),
                            item.getRight(), item.getBottom());
                    background.draw(c);
                    if (deleteIcon != null) {
                        int margin = (item.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;
                        deleteIcon.setBounds(item.getRight() - margin - deleteIcon.getIntrinsicWidth(),
                                item.getTop() + margin,
                                item.getRight() - margin,
                                item.getTop() + margin + deleteIcon.getIntrinsicHeight());
                        deleteIcon.setTint(ContextCompat.getColor(requireContext(), R.color.stat_expense_icon));
                        deleteIcon.draw(c);
                    }
                }
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void showSearchDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_search, null);
        TextInputEditText etSearch = dialogView.findViewById(R.id.etSearch);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Search Expenses")
                .setView(dialogView)
                .setPositiveButton("Search", (d, w) -> {
                    String query = etSearch.getText().toString().trim();
                    if (!query.isEmpty()) searchExpenses(query);
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Show All", (d, w) -> loadData())
                .show();
    }

    private void searchExpenses(String query) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Expense> results = database.expenseDao().searchExpenses(query);
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setExpenses(results);
                    tvTransactionCount.setText(results.size() + " results for \"" + query + "\"");
                });
            }
        });
    }
}
