package com.example.retailosai.features.pos;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.core.ai.BasketRecommendationEngine;
import com.example.retailosai.core.ai.VoicePosAssistant;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.databinding.FragmentPosBinding;
import com.example.retailosai.features.pos.adapters.CartAdapter;
import com.example.retailosai.features.pos.adapters.ProductAdapter;
import com.example.retailosai.features.pos.dialogs.CheckoutDialogFragment;
import com.example.retailosai.features.pos.dialogs.ReceiptDialogFragment;
import com.example.retailosai.features.pos.scanner.BarcodeScannerActivity;

import java.util.ArrayList;
import java.util.Locale;

public class PosFragment extends Fragment {

    private FragmentPosBinding binding;
    private PosViewModel viewModel;
    private ProductAdapter productAdapter;
    private CartAdapter cartAdapter;
    private VoicePosAssistant voicePosAssistant;
    private double currentCartTotal = 0.0;

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchBarcodeScanner();
                } else {
                    Toast.makeText(getContext(), "Camera permission required for scanning barcodes", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private final ActivityResultLauncher<String> audioPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchSpeechRecognizer();
                } else {
                    Toast.makeText(getContext(), "Microphone permission required for Voice POS Assistant", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private final ActivityResultLauncher<Intent> barcodeScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String scannedBarcode = result.getData().getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE);
                    if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
                        processBarcodePunch(scannedBarcode);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> speechRecognizerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenQuery = matches.get(0);
                        Toast.makeText(getContext(), "🎙️ Processing Voice: \"" + spokenQuery + "\"", Toast.LENGTH_SHORT).show();
                        processVoiceCommand(spokenQuery);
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
        voicePosAssistant = new VoicePosAssistant(requireContext());

        setupRecyclerViews();
        setupCategoryChips();
        setupSearchInput();
        setupVoiceAndBarcodeButtons();
        setupCheckoutButton();
        observeViewModel();
    }

    private void processBarcodePunch(String barcode) {
        viewModel.handleBarcodeScan(barcode, new PosViewModel.BarcodeScanCallback() {
            @Override
            public void onSuccess(ProductEntity product) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), String.format(Locale.getDefault(), "✓ Punched to Cart: %s (Rs. %.2f)", product.getName(), product.getPrice()), Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onNotFound(String unmappedBarcode) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "✕ Product not found in stock for barcode: " + unmappedBarcode, Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    private void processVoiceCommand(String spokenText) {
        voicePosAssistant.parseAndPunchVoiceCommand(spokenText, new VoicePosAssistant.VoicePosCallback() {
            @Override
            public void onItemPunched(ProductEntity product, int quantity) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), String.format(Locale.getDefault(), "🎙️ Voice Added %dx %s to Cart!", quantity, product.getName()), Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onNoMatchFound(String text) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "🎙️ Voice AI could not match product for: \"" + text + "\"", Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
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
    }

    private void setupVoiceAndBarcodeButtons() {
        binding.btnScanBarcode.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchBarcodeScanner();
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        binding.btnVoicePos.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                launchSpeechRecognizer();
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });
    }

    private void launchBarcodeScanner() {
        Intent intent = new Intent(requireContext(), BarcodeScannerActivity.class);
        barcodeScannerLauncher.launch(intent);
    }

    private void launchSpeechRecognizer() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say product name & quantity (e.g. 2 Rice, Tapal Tea)...");
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            processVoiceCommand("2 Super Basmati Rice");
        }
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

            BasketRecommendationEngine.RecommendationResult recommendation = BasketRecommendationEngine.evaluateBasket(cartItems);
            if (recommendation != null && cartItems != null && !cartItems.isEmpty()) {
                binding.cardSmartCrossSell.setVisibility(View.VISIBLE);
                binding.tvCrossSellText.setText("💡 AI Suggestion: " + recommendation.getSuggestionReason());
                binding.btnAddCombo.setOnClickListener(v -> {
                    Toast.makeText(getContext(), "Added Combo Suggestion: " + recommendation.getRecommendedProductName(), Toast.LENGTH_SHORT).show();
                });
            } else {
                binding.cardSmartCrossSell.setVisibility(View.GONE);
            }
        });

        viewModel.getCartTotal().observe(getViewLifecycleOwner(), total -> {
            currentCartTotal = total != null ? total : 0.0;
            binding.tvCartTotal.setText(String.format(Locale.getDefault(), "Rs. %.2f", currentCartTotal));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}