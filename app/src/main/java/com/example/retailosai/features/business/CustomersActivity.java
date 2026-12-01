package com.example.retailosai.features.business;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.databinding.ActivityCustomersBinding;

public class CustomersActivity extends AppCompatActivity {

    private ActivityCustomersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarCustomers.setNavigationOnClickListener(v -> finish());
    }
}