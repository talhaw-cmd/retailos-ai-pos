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

import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.repository.ProductRepository;
import com.example.retailosai.databinding.DialogAddProductBinding;

public class AddProductDialogFragment extends DialogFragment {

    private DialogAddProductBinding binding;
    private ProductRepository productRepository;

    public static AddProductDialogFragment newInstance() {
        return new AddProductDialogFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        productRepository = new ProductRepository(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogAddProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCancelAddProduct.setOnClickListener(v -> dismiss());

        binding.btnSaveProduct.setOnClickListener(v -> saveProduct());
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

    private void saveProduct() {
        String barcode = binding.etBarcode.getText() != null ? binding.etBarcode.getText().toString().trim() : "";
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String category = binding.etCategory.getText() != null ? binding.etCategory.getText().toString().trim() : "";
        String priceStr = binding.etPrice.getText() != null ? binding.etPrice.getText().toString().trim() : "";
        String costPriceStr = binding.etCostPrice.getText() != null ? binding.etCostPrice.getText().toString().trim() : "";
        String stockStr = binding.etStockQuantity.getText() != null ? binding.etStockQuantity.getText().toString().trim() : "";
        String minStockStr = binding.etMinStockThreshold.getText() != null ? binding.etMinStockThreshold.getText().toString().trim() : "";
        String unit = binding.etUnit.getText() != null ? binding.etUnit.getText().toString().trim() : "Pack";

        if (TextUtils.isEmpty(barcode)) {
            binding.tilBarcode.setError("Barcode required");
            return;
        }
        if (TextUtils.isEmpty(name)) {
            binding.tilName.setError("Product name required");
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            binding.tilPrice.setError("Selling price required");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            double costPrice = TextUtils.isEmpty(costPriceStr) ? price * 0.8 : Double.parseDouble(costPriceStr);
            int stockQuantity = TextUtils.isEmpty(stockStr) ? 0 : Integer.parseInt(stockStr);
            int minStock = TextUtils.isEmpty(minStockStr) ? 10 : Integer.parseInt(minStockStr);

            ProductEntity product = new ProductEntity(
                    barcode,
                    name,
                    category.isEmpty() ? "Grocery" : category,
                    price,
                    costPrice,
                    stockQuantity,
                    minStock,
                    unit.isEmpty() ? "Pack" : unit,
                    System.currentTimeMillis()
            );

            productRepository.insertProduct(product, () -> {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Product added successfully", Toast.LENGTH_SHORT).show();
                        dismiss();
                    });
                }
            });

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid numerical values entered", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}