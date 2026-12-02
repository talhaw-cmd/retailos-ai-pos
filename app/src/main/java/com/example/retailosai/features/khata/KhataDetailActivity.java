package com.example.retailosai.features.khata;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.data.repository.KhataRepository;
import com.example.retailosai.databinding.ActivityKhataDetailBinding;
import com.example.retailosai.databinding.DialogRecordKhataPaymentBinding;

import java.util.Locale;

public class KhataDetailActivity extends AppCompatActivity {

    private ActivityKhataDetailBinding binding;
    private KhataRepository repository;
    private KhataTransactionAdapter adapter;

    private long customerId = -1;
    private String customerName = "";
    private String customerPhone = "";
    private double currentBalance = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKhataDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new KhataRepository(this);

        if (getIntent() != null) {
            customerId = getIntent().getLongExtra("customer_id", -1);
            customerName = getIntent().getStringExtra("customer_name");
            customerPhone = getIntent().getStringExtra("customer_phone");
            currentBalance = getIntent().getDoubleExtra("customer_balance", 0.0);
        }

        binding.toolbarKhataDetail.setNavigationOnClickListener(v -> finish());

        updateUiHeader();
        setupRecyclerView();
        setupButtons();
        observeTransactions();
    }

    private void updateUiHeader() {
        binding.tvKhataCustomerName.setText(customerName);
        binding.tvKhataCustomerPhone.setText(customerPhone);
        binding.tvKhataCustomerBalance.setText(String.format(Locale.getDefault(), "Udhaar Due: Rs. %.2f", currentBalance));
    }

    private void setupRecyclerView() {
        adapter = new KhataTransactionAdapter();
        binding.rvKhataTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvKhataTransactions.setAdapter(adapter);
    }

    private void setupButtons() {
        binding.btnRecoverPayment.setOnClickListener(v -> showPaymentRecoveryDialog());

        binding.btnWhatsAppReminder.setOnClickListener(v -> sendWhatsAppReminder());
    }

    private void observeTransactions() {
        if (customerId > 0) {
            repository.getCustomerTransactions(customerId).observe(this, txs -> {
                adapter.setTransactions(txs);
            });
        }
    }

    private void showPaymentRecoveryDialog() {
        DialogRecordKhataPaymentBinding dialogBinding = DialogRecordKhataPaymentBinding.inflate(getLayoutInflater());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnCancelRecovery.setOnClickListener(v -> dialog.dismiss());

        dialogBinding.btnConfirmRecovery.setOnClickListener(v -> {
            String amountStr = dialogBinding.etRecoveryAmount.getText() != null
                    ? dialogBinding.etRecoveryAmount.getText().toString().trim() : "";
            String notes = dialogBinding.etRecoveryNotes.getText() != null
                    ? dialogBinding.etRecoveryNotes.getText().toString().trim() : "Cash Payment Recovery";

            if (TextUtils.isEmpty(amountStr)) {
                dialogBinding.tilRecoveryAmount.setError("Amount required");
                return;
            }

            try {
                double recoveryAmount = Double.parseDouble(amountStr);
                repository.recoverPayment(customerId, customerName, recoveryAmount, notes, () -> {
                    runOnUiThread(() -> {
                        currentBalance = Math.max(0.0, currentBalance - recoveryAmount);
                        updateUiHeader();
                        Toast.makeText(KhataDetailActivity.this, "Payment recovery recorded!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } catch (NumberFormatException e) {
                dialogBinding.tilRecoveryAmount.setError("Invalid amount");
            }
        });

        dialog.show();
    }

    private void sendWhatsAppReminder() {
        if (customerPhone == null || customerPhone.isEmpty()) {
            Toast.makeText(this, "Customer phone number unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = String.format(Locale.getDefault(),
                "Assalam-o-Alaikum %s, aapka RetailOS Store par Rs. %.2f udhaar baqi hai. Barah-e-karam payment Ada kar dein. Shukriya!",
                customerName, currentBalance
        );

        String cleanPhone = customerPhone.replaceAll("[^0-9]", "");
        if (cleanPhone.startsWith("0")) {
            cleanPhone = "92" + cleanPhone.substring(1);
        }

        try {
            Uri uri = Uri.parse("https://api.whatsapp.com/send?phone=" + cleanPhone + "&text=" + Uri.encode(message));
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp app not found on device", Toast.LENGTH_SHORT).show();
        }
    }
}