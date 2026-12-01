package com.example.retailosai.features.business;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.databinding.ActivityReportsBinding;

import java.util.Calendar;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private ActivityReportsBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        binding.toolbarReports.setNavigationOnClickListener(v -> finish());

        setupDateRangeChips();
        loadReportForToday();
    }

    private void setupDateRangeChips() {
        binding.chipGroupReportRange.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == binding.chipReportToday.getId()) {
                loadReportForToday();
            } else if (checkedId == binding.chipReportYesterday.getId()) {
                loadReportForYesterday();
            } else if (checkedId == binding.chipReportLast7Days.getId()) {
                loadReportForDays(7);
            } else if (checkedId == binding.chipReportLast30Days.getId()) {
                loadReportForDays(30);
            }
        });
    }

    private void loadReportForToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        long startTime = cal.getTimeInMillis();
        long endTime = System.currentTimeMillis();
        fetchDataAndDisplay(startTime, endTime);
    }

    private void loadReportForYesterday() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        long startTime = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        long endTime = cal.getTimeInMillis();

        fetchDataAndDisplay(startTime, endTime);
    }

    private void loadReportForDays(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        long startTime = cal.getTimeInMillis();
        long endTime = System.currentTimeMillis();
        fetchDataAndDisplay(startTime, endTime);
    }

    private void fetchDataAndDisplay(long startTime, long endTime) {
        db.saleDao().getTotalSalesAmountByDateRange(startTime, endTime).observe(this, revenue -> {
            double rev = revenue != null ? revenue : 0.0;
            binding.tvReportRevenue.setText(String.format(Locale.getDefault(), "PKR %.2f", rev));

            db.expenseDao().getTotalExpensesByDateRange(startTime, endTime).observe(this, expenses -> {
                double exp = expenses != null ? expenses : 0.0;
                binding.tvReportExpenses.setText(String.format(Locale.getDefault(), "PKR %.2f", exp));

                double netProfit = rev - exp;
                binding.tvReportNetProfit.setText(String.format(Locale.getDefault(), "PKR %.2f", netProfit));
            });
        });
    }
}