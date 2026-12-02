package com.example.retailosai.features.khata;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.data.repository.KhataRepository;
import com.example.retailosai.databinding.ActivityKhataBinding;

import java.util.Locale;

public class KhataActivity extends AppCompatActivity {

    private ActivityKhataBinding binding;
    private KhataRepository repository;
    private KhataAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKhataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new KhataRepository(this);

        binding.toolbarKhata.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new KhataAdapter(customer -> {
            Intent intent = new Intent(KhataActivity.this, KhataDetailActivity.class);
            intent.putExtra("customer_id", customer.getId());
            intent.putExtra("customer_name", customer.getName());
            intent.putExtra("customer_phone", customer.getPhone());
            intent.putExtra("customer_balance", customer.getBalance());
            startActivity(intent);
        });
        binding.rvKhataCustomers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvKhataCustomers.setAdapter(adapter);
    }

    private void observeData() {
        repository.getAllCustomers().observe(this, customers -> {
            adapter.setCustomers(customers);
        });

        repository.getTotalOutstandingKhata().observe(this, total -> {
            double totalKhata = total != null ? total : 0.0;
            binding.tvTotalOutstandingKhata.setText(String.format(Locale.getDefault(), "Rs. %.2f", totalKhata));
        });
    }
}