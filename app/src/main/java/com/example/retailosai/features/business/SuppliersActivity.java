package com.example.retailosai.features.business;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.retailosai.databinding.ActivitySuppliersBinding;

public class SuppliersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySuppliersBinding binding = ActivitySuppliersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarSuppliers.setNavigationOnClickListener(v -> finish());
    }
}