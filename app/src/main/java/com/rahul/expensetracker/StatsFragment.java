package com.rahul.expensetracker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatsFragment extends Fragment {

    private BarChart barChart;
    private PieChart pieChart;
    private LinearLayout categoryList;
    private TextView tvAvgPerDay, tvTotalTransactions, tvBiggestExpense;
    private AppDatabase database;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        database = AppDatabase.getDatabase(requireContext());

        barChart = view.findViewById(R.id.barChart);
        pieChart = view.findViewById(R.id.statsPieChart);
        categoryList = view.findViewById(R.id.categoryList);
        tvAvgPerDay = view.findViewById(R.id.tvAvgPerDay);
        tvTotalTransactions = view.findViewById(R.id.tvTotalTransactions);
        tvBiggestExpense = view.findViewById(R.id.tvBiggestExpense);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Expense> allExpenses = database.expenseDao().getAllExpenses();
            int count = database.expenseDao().getExpenseCount();
            double maxExpense = database.expenseDao().getMaxExpense();
            double total = database.expenseDao().getTotalExpenses();

            // Calculate monthly totals for the last 6 months
            ArrayList<BarEntry> barEntries = new ArrayList<>();
            ArrayList<String> monthLabels = new ArrayList<>();
            SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.getDefault());

            for (int i = 5; i >= 0; i--) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MONTH, -i);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                long startOfMonth = cal.getTimeInMillis();

                cal.add(Calendar.MONTH, 1);
                long endOfMonth = cal.getTimeInMillis();

                double monthTotal = database.expenseDao().getTotalExpensesByMonth(startOfMonth, endOfMonth);
                barEntries.add(new BarEntry(5 - i, (float) monthTotal));

                Calendar labelCal = Calendar.getInstance();
                labelCal.add(Calendar.MONTH, -i);
                monthLabels.add(monthFormat.format(labelCal.getTime()));
            }

            // Category breakdown
            HashMap<String, Float> categoryMap = new HashMap<>();
            for (Expense e : allExpenses) {
                float currentSum = categoryMap.getOrDefault(e.category, 0f);
                categoryMap.put(e.category, currentSum + (float) e.amount);
            }

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                // Quick stats
                int daysInMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
                double avg = count > 0 ? total / daysInMonth : 0;
                tvAvgPerDay.setText(String.format(Locale.getDefault(), "₹ %.0f", avg));
                tvTotalTransactions.setText(String.valueOf(count));
                tvBiggestExpense.setText(String.format(Locale.getDefault(), "₹ %.0f", maxExpense));

                // Bar chart
                setupBarChart(barEntries, monthLabels);

                // Pie chart
                setupPieChart(categoryMap);

                // Category breakdown list
                setupCategoryList(categoryMap, (float) total);
            });
        });
    }

    private void setupBarChart(ArrayList<BarEntry> entries, ArrayList<String> labels) {
        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.md_theme_light_primary));
        dataSet.setValueTextSize(10f);
        dataSet.setDrawValues(true);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setFitBars(true);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.setTouchEnabled(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);

        barChart.animateY(800);
        barChart.invalidate();
    }

    private void setupPieChart(HashMap<String, Float> categoryMap) {
        if (categoryMap.isEmpty()) {
            pieChart.clear();
            return;
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(CategoryHelper.getChartColor(requireContext(), i));
            i++;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(2f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(50f);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.getLegend().setEnabled(false);
        pieChart.setEntryLabelTextSize(0f);

        pieChart.animateY(800);
        pieChart.invalidate();
    }

    private void setupCategoryList(HashMap<String, Float> categoryMap, float total) {
        categoryList.removeAllViews();

        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 16, 0, 16);

            // Category icon circle
            View dot = new View(requireContext());
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(24, 24);
            dot.setLayoutParams(dotParams);
            dot.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.ic_other));

            // Category name
            TextView name = new TextView(requireContext());
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            nameParams.setMarginStart(16);
            name.setLayoutParams(nameParams);
            name.setText(entry.getKey());
            name.setTextSize(14);

            // Amount
            TextView amount = new TextView(requireContext());
            amount.setText(String.format(Locale.getDefault(), "₹ %.0f", entry.getValue()));
            amount.setTextSize(14);
            amount.setTypeface(null, android.graphics.Typeface.BOLD);

            // Percentage
            TextView pct = new TextView(requireContext());
            int percentage = total > 0 ? (int) ((entry.getValue() / total) * 100) : 0;
            pct.setText(String.format(Locale.getDefault(), "  %d%%", percentage));
            pct.setTextSize(12);
            pct.setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_light_outline));

            row.addView(name);
            row.addView(amount);
            row.addView(pct);
            categoryList.addView(row);
        }
    }
}
