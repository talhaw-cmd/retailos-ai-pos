package com.example.retailosai.features.pos.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.retailosai.databinding.DialogReceiptBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReceiptDialogFragment extends DialogFragment {

    private DialogReceiptBinding binding;

    public static ReceiptDialogFragment newInstance(String saleNumber, String paymentMethod, double totalAmount) {
        ReceiptDialogFragment fragment = new ReceiptDialogFragment();
        Bundle args = new Bundle();
        args.putString("sale_number", saleNumber);
        args.putString("payment_method", paymentMethod);
        args.putDouble("total_amount", totalAmount);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogReceiptBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String saleNumber = getArguments() != null ? getArguments().getString("sale_number", "") : "";
        String paymentMethod = getArguments() != null ? getArguments().getString("payment_method", "Cash") : "Cash";
        double totalAmount = getArguments() != null ? getArguments().getDouble("total_amount", 0.0) : 0.0;

        binding.tvReceiptInvoiceNumber.setText(saleNumber);
        binding.tvReceiptPaymentMethod.setText("Paid via " + paymentMethod);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        binding.tvReceiptDate.setText(sdf.format(new Date()));

        binding.tvReceiptTotalAmount.setText(String.format(Locale.getDefault(), "PKR %.2f", totalAmount));

        binding.btnCloseReceipt.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}