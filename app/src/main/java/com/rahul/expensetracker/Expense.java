package com.rahul.expensetracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expense_table")
public class Expense {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public double amount;
    public long date;
    public String category;
    public boolean isIncome;

    public Expense(String title, double amount, long date, String category, boolean isIncome) {
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.isIncome = isIncome;
    }
}
