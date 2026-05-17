package com.rahul.expensetracker;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insert(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("DELETE FROM expense_table")
    void deleteAll();

    @Query("SELECT * FROM expense_table ORDER BY date DESC")
    List<Expense> getAllExpenses();

    @Query("SELECT * FROM expense_table WHERE date >= :startOfMonth AND date < :endOfMonth ORDER BY date DESC")
    List<Expense> getExpensesByMonth(long startOfMonth, long endOfMonth);

    @Query("SELECT SUM(amount) FROM expense_table WHERE isIncome = 0")
    double getTotalExpenses();

    @Query("SELECT SUM(amount) FROM expense_table WHERE isIncome = 1")
    double getTotalIncome();

    @Query("SELECT SUM(amount) FROM expense_table WHERE date >= :startOfMonth AND date < :endOfMonth AND isIncome = 0")
    double getTotalExpensesByMonth(long startOfMonth, long endOfMonth);

    @Query("SELECT SUM(amount) FROM expense_table WHERE date >= :startOfMonth AND date < :endOfMonth AND isIncome = 1")
    double getTotalIncomeByMonth(long startOfMonth, long endOfMonth);

    @Query("SELECT * FROM expense_table WHERE title LIKE '%' || :query || '%' ORDER BY date DESC")
    List<Expense> searchExpenses(String query);

    @Query("SELECT MAX(amount) FROM expense_table WHERE isIncome = 0")
    double getMaxExpense();

    @Query("SELECT MAX(amount) FROM expense_table WHERE date >= :startOfMonth AND date < :endOfMonth AND isIncome = 0")
    double getMaxExpenseByMonth(long startOfMonth, long endOfMonth);

    @Query("SELECT COUNT(*) FROM expense_table")
    int getExpenseCount();

    @Query("SELECT COUNT(*) FROM expense_table WHERE date >= :startOfMonth AND date < :endOfMonth AND isIncome = 0")
    int getExpenseCountByMonth(long startOfMonth, long endOfMonth);
}
