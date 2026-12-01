package com.example.retailosai.features.business;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.retailosai.databinding.ActivityExpensesBinding;

public class ExpensesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityExpensesBinding binding = ActivityExpensesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarExpenses.setNavigationOnClickListener(v -> finish());
    }
}