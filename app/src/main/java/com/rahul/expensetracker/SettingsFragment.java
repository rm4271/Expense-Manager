package com.rahul.expensetracker;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Locale;

public class SettingsFragment extends Fragment {

    private AppDatabase database;
    private TextView tvCurrentBudget, tvSmsStatus, tvRescanStatus, tvThemeStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = AppDatabase.getDatabase(requireContext());

        tvCurrentBudget = view.findViewById(R.id.tvCurrentBudget);
        tvSmsStatus = view.findViewById(R.id.tvSmsStatus);
        tvRescanStatus = view.findViewById(R.id.tvRescanStatus);
        tvThemeStatus = view.findViewById(R.id.tvThemeStatus);
        
        LinearLayout btnSetBudget = view.findViewById(R.id.btnSetBudget);
        LinearLayout btnClearData = view.findViewById(R.id.btnClearData);
        LinearLayout btnRescanInbox = view.findViewById(R.id.btnRescanInbox);
        LinearLayout btnTheme = view.findViewById(R.id.btnTheme);

        btnSetBudget.setOnClickListener(v -> showBudgetDialog());
        btnClearData.setOnClickListener(v -> showClearDataDialog());
        btnRescanInbox.setOnClickListener(v -> rescanSmsInbox());
        btnTheme.setOnClickListener(v -> showThemeDialog());

        updateBudgetDisplay();
        updateSmsStatus();
        updateThemeStatus();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateSmsStatus();
        updateThemeStatus();
    }

    private void updateBudgetDisplay() {
        SharedPreferences prefs = requireContext().getSharedPreferences("expense_prefs", 0);
        float budget = prefs.getFloat("monthly_budget", 0f);
        if (budget > 0) {
            tvCurrentBudget.setText(String.format(Locale.getDefault(), "₹%.0f per month", budget));
        } else {
            tvCurrentBudget.setText("Not set");
        }
    }

    private void updateSmsStatus() {
        boolean granted = ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED;
        tvSmsStatus.setText(granted ? "Granted" : "Not granted");
        tvSmsStatus.setTextColor(ContextCompat.getColor(requireContext(),
                granted ? R.color.stat_income_icon : R.color.stat_expense_icon));
    }

    private void rescanSmsInbox() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            Snackbar.make(requireView(), "Need SMS permission first", Snackbar.LENGTH_SHORT).show();
            return;
        }

        Snackbar.make(requireView(), "Scanning inbox...", Snackbar.LENGTH_SHORT).show();
        tvRescanStatus.setText("Scanning...");

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int count = 0;
            try (android.database.Cursor cursor = requireContext().getContentResolver().query(
                    android.net.Uri.parse("content://sms/inbox"),
                    new String[]{"body", "address", "date"}, null, null, "date ASC")) {

                if (cursor != null && cursor.moveToFirst()) {
                    do {
                        String body = cursor.getString(0);
                        String sender = cursor.getString(1);
                        long date = cursor.getLong(2);

                        int type = SmsReceiver.getTransactionType(body);
                        if (type > 0) {
                            SmsReceiver.processExpenseSms(requireContext(), body, sender, type == 2, date);
                            count++;
                        }
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            final int finalCount = count;
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    tvRescanStatus.setText(finalCount + " transactions imported");
                    Snackbar.make(requireView(), "Imported " + finalCount + " past transactions", Snackbar.LENGTH_LONG).show();
                });
            }
        });
    }

    private void showBudgetDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_budget, null);
        TextInputEditText etBudget = dialogView.findViewById(R.id.etBudget);

        SharedPreferences prefs = requireContext().getSharedPreferences("expense_prefs", 0);
        float current = prefs.getFloat("monthly_budget", 0f);
        if (current > 0) etBudget.setText(String.format(Locale.getDefault(), "%.0f", current));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Set Budget")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    String s = etBudget.getText().toString().trim();
                    if (!s.isEmpty()) {
                        float budget = Float.parseFloat(s);
                        prefs.edit().putFloat("monthly_budget", budget).apply();
                        updateBudgetDisplay();
                        Snackbar.make(requireView(), "Budget set to ₹" + (int) budget,
                                Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showClearDataDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Clear All Data")
                .setMessage("Are you sure? This will delete all expenses permanently.")
                .setPositiveButton("Delete All", (d, w) -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        database.expenseDao().deleteAll();
                        if (isAdded()) {
                            requireActivity().runOnUiThread(() -> {
                                tvRescanStatus.setText("Tap to scan previous SMS");
                                Snackbar.make(requireView(), "All data cleared",
                                        Snackbar.LENGTH_SHORT).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateThemeStatus() {
        SharedPreferences prefs = requireContext().getSharedPreferences("expense_prefs", 0);
        int theme = prefs.getInt("theme_mode", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (theme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) {
            tvThemeStatus.setText("Light");
        } else if (theme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) {
            tvThemeStatus.setText("Dark");
        } else {
            tvThemeStatus.setText("System Default");
        }
    }

    private void showThemeDialog() {
        String[] options = {"System Default", "Light", "Dark"};
        SharedPreferences prefs = requireContext().getSharedPreferences("expense_prefs", 0);
        int currentTheme = prefs.getInt("theme_mode", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int checkedItem = 0;
        if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) checkedItem = 1;
        else if (currentTheme == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) checkedItem = 2;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Choose Theme")
                .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                    int mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                    if (which == 1) mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
                    else if (which == 2) mode = androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
                    
                    prefs.edit().putInt("theme_mode", mode).apply();
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);
                    updateThemeStatus();
                    dialog.dismiss();
                })
                .show();
    }
}
