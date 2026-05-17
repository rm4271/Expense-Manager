package com.rahul.expensetracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;
    private AppDatabase database;
    private HomeFragment homeFragment;
    private TransactionsFragment transactionsFragment;
    private SettingsFragment settingsFragment;
    private Fragment activeFragment;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        android.content.SharedPreferences prefs = getSharedPreferences("expense_prefs", 0);
        int themeMode = prefs.getInt("theme_mode", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(themeMode);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = AppDatabase.getDatabase(this);
        homeFragment = new HomeFragment();
        transactionsFragment = new TransactionsFragment();
        settingsFragment = new SettingsFragment();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, homeFragment)
                .commit();
        activeFragment = homeFragment;

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        fabAdd = findViewById(R.id.fabAdd);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) selected = homeFragment;
            else if (id == R.id.nav_transactions) selected = transactionsFragment;
            else if (id == R.id.nav_settings) selected = settingsFragment;

            if (selected != null && selected != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
                activeFragment = selected;
            }

            // Show FAB only on Home and Transactions
            if (id == R.id.nav_settings) fabAdd.hide();
            else fabAdd.show();

            return true;
        });

        fabAdd.setOnClickListener(v -> showAddExpenseBottomSheet());
        checkSmsPermission();
    }

    private void showAddExpenseBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_add_expense, null);
        dialog.setContentView(sheet);

        TextInputEditText etTitle = sheet.findViewById(R.id.etTitle);
        TextInputEditText etAmount = sheet.findViewById(R.id.etAmount);
        ChipGroup chipGroup = sheet.findViewById(R.id.chipGroupCategory);
        MaterialButton btnAdd = sheet.findViewById(R.id.btnAddExpense);
        com.google.android.material.button.MaterialButtonToggleGroup toggleGroupType = sheet.findViewById(R.id.toggleGroupType);

        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (title.isEmpty()) { etTitle.setError("Enter a title"); return; }
            if (amountStr.isEmpty()) { etAmount.setError("Enter amount"); return; }

            double amount = Double.parseDouble(amountStr);
            String category = getSelectedCategory(chipGroup);
            boolean isIncome = toggleGroupType.getCheckedButtonId() == R.id.btnTypeIncome;

            Expense expense = new Expense(title, amount, System.currentTimeMillis(), category, isIncome);
            AppDatabase.databaseWriteExecutor.execute(() -> {
                database.expenseDao().insert(expense);
                runOnUiThread(() -> {
                    dialog.dismiss();
                    if (activeFragment instanceof HomeFragment)
                        ((HomeFragment) activeFragment).loadData();
                    else if (activeFragment instanceof TransactionsFragment)
                        ((TransactionsFragment) activeFragment).loadData();
                });
            });
        });

        dialog.show();
    }

    private String getSelectedCategory(ChipGroup chipGroup) {
        int id = chipGroup.getCheckedChipId();
        if (id == R.id.chipFood) return "Food & Drinks";
        if (id == R.id.chipTransport) return "Transport";
        if (id == R.id.chipShopping) return "Shopping";
        if (id == R.id.chipBills) return "Bills & Utilities";
        if (id == R.id.chipEntertainment) return "Entertainment";
        if (id == R.id.chipHealth) return "Health";
        if (id == R.id.chipEducation) return "Education";
        if (id == R.id.chipOther) return "Other";
        return "Other";
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS},
                    SMS_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                Toast.makeText(this, "SMS Permission Granted!", Toast.LENGTH_SHORT).show();
            else
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
        }
    }
}
