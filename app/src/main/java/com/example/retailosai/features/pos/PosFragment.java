package com.example.retailosai.features.pos;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.databinding.FragmentPosBinding;
import com.example.retailosai.features.pos.adapters.CartAdapter;
import com.example.retailosai.features.pos.adapters.ProductAdapter;
import com.example.retailosai.features.pos.dialogs.CheckoutDialogFragment;
import com.example.retailosai.features.pos.dialogs.ReceiptDialogFragment;
import com.example.retailosai.features.pos.scanner.BarcodeScannerActivity;

import java.util.Locale;

public class PosFragment extends Fragment {

    private FragmentPosBinding binding;
    private PosViewModel viewModel;
    private ProductAdapter productAdapter;
    private CartAdapter cartAdapter;
    private double currentCartTotal = 0.0;

    private final ActivityResultLauncher<Intent> barcodeScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String scannedBarcode = result.getData().getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE);
                    if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
                        binding.etPosSearch.setText(scannedBarcode);
                        Toast.makeText(getContext(), "Scanned Barcode: " + scannedBarcode, Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PosViewModel.class);

        setupRecyclerViews();
        setupCategoryChips();
        setupSearchInput();
        setupCheckoutButton();
        observeViewModel();
    }

    private void setupRecyclerViews() {
        productAdapter = new ProductAdapter(product -> viewModel.addToCart(product));
        binding.rvPosProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvPosProducts.setAdapter(productAdapter);

        cartAdapter = new CartAdapter((item, newQuantity) -> viewModel.updateCartQuantity(item, newQuantity));
        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCartItems.setAdapter(cartAdapter);
    }

    private void setupCategoryChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == binding.chipCatGrocery.getId()) {
                viewModel.setSelectedCategory("Grocery");
            } else if (checkedId == binding.chipCatBeverages.getId()) {
                viewModel.setSelectedCategory("Beverages");
            } else if (checkedId == binding.chipCatPersonal.getId()) {
                viewModel.setSelectedCategory("Personal Care");
            } else if (checkedId == binding.chipCatSnacks.getId()) {
                viewModel.setSelectedCategory("Snacks");
            } else {
                viewModel.setSelectedCategory("All");
            }
        });

        binding.btnScanBarcode.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), BarcodeScannerActivity.class);
            barcodeScannerLauncher.launch(intent);
        });
    }

    private void setupSearchInput() {
        binding.etPosSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCheckoutButton() {
        binding.btnPosCheckout.setOnClickListener(v -> {
            if (currentCartTotal <= 0) {
                Toast.makeText(getContext(), "Cart is empty. Please add items to cart.", Toast.LENGTH_SHORT).show();
                return;
            }

            CheckoutDialogFragment checkoutDialog = CheckoutDialogFragment.newInstance(currentCartTotal);
            checkoutDialog.setListener((saleNumber, paymentMethod, totalAmount) -> {
                ReceiptDialogFragment receiptDialog = ReceiptDialogFragment.newInstance(
                        saleNumber, paymentMethod, totalAmount
                );
                receiptDialog.show(getParentFragmentManager(), "receipt_dialog");
            });
            checkoutDialog.show(getParentFragmentManager(), "checkout_dialog");
        });
    }

    private void observeViewModel() {
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            productAdapter.setProducts(products);
        });

        viewModel.getCartItems().observe(getViewLifecycleOwner(), cartItems -> {
            cartAdapter.setCartItems(cartItems);
        });

        viewModel.getCartTotal().observe(getViewLifecycleOwner(), total -> {
            currentCartTotal = total != null ? total : 0.0;
            binding.tvCartTotal.setText(String.format(Locale.getDefault(), "PKR %.2f", currentCartTotal));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}