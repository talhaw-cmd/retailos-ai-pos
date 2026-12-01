package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.retailosai.data.local.entity.ExpenseEntity;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ExpenseEntity expense);

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    LiveData<List<ExpenseEntity>> getAllExpenses();

    @Query("SELECT * FROM expenses WHERE date >= :startTime AND date <= :endTime ORDER BY date DESC")
    LiveData<List<ExpenseEntity>> getExpensesByDateRange(long startTime, long endTime);

    @Query("SELECT SUM(amount) FROM expenses WHERE date >= :startTime AND date <= :endTime")
    LiveData<Double> getTotalExpensesByDateRange(long startTime, long endTime);
}