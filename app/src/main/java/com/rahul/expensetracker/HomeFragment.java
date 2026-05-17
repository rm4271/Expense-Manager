package com.rahul.expensetracker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private TextView tvStatTotalExpense, tvStatExpenseCount, tvStatTotalIncome;
    private TextView tvStatBiggest, tvStatBiggestCategory;
    private TextView tvStatTopCategory, tvStatTopCategoryAmount;
    private TextView tvStatSafeToSpend, tvStatNetSavings;
    private MaterialCardView chartCard;
    private PieChart pieChart;
    private com.github.mikephil.charting.charts.BarChart barChart;
    private AppDatabase database;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = AppDatabase.getDatabase(requireContext());

        tvStatTotalExpense = view.findViewById(R.id.tvStatTotalExpense);
        tvStatExpenseCount = view.findViewById(R.id.tvStatExpenseCount);
        tvStatTotalIncome = view.findViewById(R.id.tvStatTotalIncome);
        tvStatBiggest = view.findViewById(R.id.tvStatBiggest);
        tvStatBiggestCategory = view.findViewById(R.id.tvStatBiggestCategory);
        tvStatTopCategory = view.findViewById(R.id.tvStatTopCategory);
        tvStatTopCategoryAmount = view.findViewById(R.id.tvStatTopCategoryAmount);
        tvStatSafeToSpend = view.findViewById(R.id.tvStatSafeToSpend);
        tvStatNetSavings = view.findViewById(R.id.tvStatNetSavings);
        chartCard = view.findViewById(R.id.chartCard);
        pieChart = view.findViewById(R.id.pieChart);
        barChart = view.findViewById(R.id.barChart);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        if (database == null || !isAdded()) return;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfMonth = cal.getTimeInMillis();
        
        cal.add(Calendar.MONTH, 1);
        long endOfMonth = cal.getTimeInMillis();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Expense> allExpenses = database.expenseDao().getExpensesByMonth(startOfMonth, endOfMonth);
            double total = database.expenseDao().getTotalExpensesByMonth(startOfMonth, endOfMonth);
            double totalIncome = database.expenseDao().getTotalIncomeByMonth(startOfMonth, endOfMonth);
            int count = database.expenseDao().getExpenseCountByMonth(startOfMonth, endOfMonth);
            double maxExpense = database.expenseDao().getMaxExpenseByMonth(startOfMonth, endOfMonth);

            // Find top category and biggest expense category
            HashMap<String, Float> categoryMap = new HashMap<>();
            String biggestCategory = "";
            for (Expense e : allExpenses) {
                float sum = categoryMap.getOrDefault(e.category, 0f);
                categoryMap.put(e.category, sum + (float) e.amount);
                if (e.amount == maxExpense && biggestCategory.isEmpty()) {
                    biggestCategory = e.category != null ? e.category : "";
                }
            }

            String topCategory = "—";
            float topCategoryAmount = 0;
            for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
                if (entry.getValue() > topCategoryAmount) {
                    topCategoryAmount = entry.getValue();
                    topCategory = entry.getKey();
                }
            }

            android.content.SharedPreferences prefs = requireContext().getSharedPreferences("expense_prefs", 0);
            float budget = prefs.getFloat("monthly_budget", 0f);
            
            Calendar current = Calendar.getInstance();
            int currentDay = current.get(Calendar.DAY_OF_MONTH);
            int totalDays = current.getActualMaximum(Calendar.DAY_OF_MONTH);
            int daysLeft = totalDays - currentDay + 1;
            
            double safeToSpend = 0;
            if (budget > 0) {
                safeToSpend = (budget - total) / daysLeft;
                if (safeToSpend < 0) safeToSpend = 0;
            }

            final String finalTopCategory = topCategory;
            final float finalTopCategoryAmount = topCategoryAmount;
            final String finalBiggestCategory = biggestCategory;
            final double finalSafeToSpend = safeToSpend;

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                tvStatTotalExpense.setText(String.format(Locale.getDefault(), "₹%,.0f", total));
                tvStatExpenseCount.setText(count + " transactions");
                tvStatTotalIncome.setText(String.format(Locale.getDefault(), "₹%,.0f", totalIncome));
                tvStatBiggest.setText(String.format(Locale.getDefault(), "₹%,.0f", maxExpense));
                tvStatBiggestCategory.setText(finalBiggestCategory);
                tvStatTopCategory.setText(finalTopCategory);
                tvStatTopCategoryAmount.setText(String.format(Locale.getDefault(), "₹%,.0f", finalTopCategoryAmount));
                tvStatSafeToSpend.setText(String.format(Locale.getDefault(), "₹%,.0f", finalSafeToSpend));
                
                double netSavings = totalIncome - total;
                String sign = netSavings >= 0 ? "+" : "";
                tvStatNetSavings.setText(String.format(Locale.getDefault(), "%s₹%,.0f", sign, netSavings));

                if (!allExpenses.isEmpty()) {
                    chartCard.setVisibility(View.VISIBLE);
                    updateChart(categoryMap);
                } else {
                    chartCard.setVisibility(View.GONE);
                }
            });
            
            loadTrendsData();
        });
    }

    private void loadTrendsData() {
        if (database == null || !isAdded()) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            ArrayList<com.github.mikephil.charting.data.BarEntry> entries = new ArrayList<>();
            ArrayList<String> labels = new ArrayList<>();

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            cal.add(Calendar.MONTH, -5); // Go back 5 months + current = 6 months

            for (int i = 0; i < 6; i++) {
                long startOfMonth = cal.getTimeInMillis();
                Calendar nextMonth = (Calendar) cal.clone();
                nextMonth.add(Calendar.MONTH, 1);
                long endOfMonth = nextMonth.getTimeInMillis();

                double monthlyTotal = database.expenseDao().getTotalExpensesByMonth(startOfMonth, endOfMonth);
                entries.add(new com.github.mikephil.charting.data.BarEntry(i, (float) monthlyTotal));
                
                String monthName = new java.text.SimpleDateFormat("MMM", Locale.getDefault()).format(cal.getTime());
                labels.add(monthName);
                
                cal.add(Calendar.MONTH, 1);
            }

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    updateBarChart(entries, labels);
                });
            }
        });
    }

    private void updateBarChart(ArrayList<com.github.mikephil.charting.data.BarEntry> entries, ArrayList<String> labels) {
        com.github.mikephil.charting.data.BarDataSet dataSet = new com.github.mikephil.charting.data.BarDataSet(entries, "Spends");
        dataSet.setColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.md_theme_light_primary));
        dataSet.setDrawValues(false);

        com.github.mikephil.charting.data.BarData barData = new com.github.mikephil.charting.data.BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setDrawGridBackground(false);
        
        com.github.mikephil.charting.components.XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels));
        
        int textColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.md_theme_light_onSurface);
        if ((getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            textColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.md_theme_dark_onSurface);
        }
        xAxis.setTextColor(textColor);
        barChart.getAxisLeft().setTextColor(textColor);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setDrawGridLines(true);
        barChart.getAxisLeft().setAxisMinimum(0f);
        
        barChart.animateY(800);
        barChart.invalidate();
    }

    private void updateChart(HashMap<String, Float> categoryMap) {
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
        dataSet.setValueTextSize(0f);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(60f);
        pieChart.setTransparentCircleRadius(65f);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setCenterText("");
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setWordWrapEnabled(true);
        pieChart.setEntryLabelTextSize(0f);
        
        int textColor = ContextCompat.getColor(requireContext(), R.color.md_theme_light_onSurface);
        if ((getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            textColor = ContextCompat.getColor(requireContext(), R.color.md_theme_dark_onSurface);
        }
        pieChart.getLegend().setTextColor(textColor);
        
        pieChart.animateY(800);
        pieChart.invalidate();
    }
}
