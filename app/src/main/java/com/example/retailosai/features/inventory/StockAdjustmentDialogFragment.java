package com.example.retailosai.features.inventory;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.retailosai.data.repository.ProductRepository;
import com.example.retailosai.databinding.DialogStockAdjustmentBinding;

public class StockAdjustmentDialogFragment extends DialogFragment {

    private DialogStockAdjustmentBinding binding;
    private ProductRepository productRepository;
    private long productId = -1;
    private String productName = "";

    public static StockAdjustmentDialogFragment newInstance(long productId, String productName) {
        StockAdjustmentDialogFragment fragment = new StockAdjustmentDialogFragment();
        Bundle args = new Bundle();
        args.putLong("product_id", productId);
        args.putString("product_name", productName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            productId = getArguments().getLong("product_id", -1);
            productName = getArguments().getString("product_name", "");
        }
        productRepository = new ProductRepository(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogStockAdjustmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvAdjustmentProductName.setText(productName);

        binding.btnCancelAdjustment.setOnClickListener(v -> dismiss());

        binding.btnSaveAdjustment.setOnClickListener(v -> saveAdjustment());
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

    private void saveAdjustment() {
        String qtyStr = binding.etAddQuantity.getText() != null ? binding.etAddQuantity.getText().toString().trim() : "";
        if (TextUtils.isEmpty(qtyStr)) {
            binding.tilAddQuantity.setError("Quantity required");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            productRepository.addStock(productId, qty, () -> {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Stock updated successfully", Toast.LENGTH_SHORT).show();
                        dismiss();
                    });
                }
            });
        } catch (NumberFormatException e) {
            binding.tilAddQuantity.setError("Invalid number");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}