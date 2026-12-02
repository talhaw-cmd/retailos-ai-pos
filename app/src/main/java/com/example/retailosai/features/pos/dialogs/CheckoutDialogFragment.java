package com.example.retailosai.features.pos.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.retailosai.data.repository.KhataRepository;
import com.example.retailosai.data.repository.SaleRepository;
import com.example.retailosai.databinding.DialogCheckoutBinding;

import java.util.Locale;

public class CheckoutDialogFragment extends DialogFragment {

    public interface OnCheckoutSuccessListener {
        void onSaleCompleted(String saleNumber, String paymentMethod, double totalAmount);
    }

    private DialogCheckoutBinding binding;
    private SaleRepository saleRepository;
    private KhataRepository khataRepository;
    private double cartTotal = 0.0;
    private String selectedPaymentMethod = "Cash";
    private OnCheckoutSuccessListener listener;

    public static CheckoutDialogFragment newInstance(double totalAmount) {
        CheckoutDialogFragment fragment = new CheckoutDialogFragment();
        Bundle args = new Bundle();
        args.putDouble("total_amount", totalAmount);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnCheckoutSuccessListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cartTotal = getArguments().getDouble("total_amount", 0.0);
        }
        saleRepository = new SaleRepository(requireContext());
        khataRepository = new KhataRepository(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvCheckoutTotal.setText(String.format(Locale.getDefault(), "Total Amount: Rs. %.2f", cartTotal));
        binding.togglePaymentMethod.check(binding.btnPayCash.getId());

        setupListeners();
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

    private void setupListeners() {
        binding.togglePaymentMethod.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == binding.btnPayCash.getId()) {
                selectedPaymentMethod = "Cash";
                binding.layoutCashDetails.setVisibility(View.VISIBLE);
                binding.tilPaymentRef.setVisibility(View.GONE);
            } else if (checkedId == binding.btnPayJazzCash.getId()) {
                selectedPaymentMethod = "JazzCash";
                binding.layoutCashDetails.setVisibility(View.GONE);
                binding.tilPaymentRef.setVisibility(View.VISIBLE);
            } else if (checkedId == binding.btnPayKhata.getId()) {
                selectedPaymentMethod = "Khata (Udhaar)";
                binding.layoutCashDetails.setVisibility(View.GONE);
                binding.tilPaymentRef.setVisibility(View.GONE);
            }
        });

        binding.etCashTendered.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateChange();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnCancelCheckout.setOnClickListener(v -> dismiss());

        binding.btnConfirmCheckout.setOnClickListener(v -> attemptCheckout());
    }

    private void calculateChange() {
        String input = binding.etCashTendered.getText() != null
                ? binding.etCashTendered.getText().toString().trim() : "";
        if (input.isEmpty()) {
            binding.tvChangeAmount.setText("Change Due: Rs. 0.00");
            return;
        }

        try {
            double tendered = Double.parseDouble(input);
            double change = tendered - cartTotal;
            if (change >= 0) {
                binding.tvChangeAmount.setText(String.format(Locale.getDefault(), "Change Due: Rs. %.2f", change));
            } else {
                binding.tvChangeAmount.setText("Insufficient Cash Received");
            }
        } catch (NumberFormatException e) {
            binding.tvChangeAmount.setText("Change Due: Rs. 0.00");
        }
    }

    private void attemptCheckout() {
        String paymentRef = binding.etPaymentRef.getText() != null
                ? binding.etPaymentRef.getText().toString().trim() : "";

        if (selectedPaymentMethod.equals("JazzCash") && paymentRef.isEmpty()) {
            binding.tilPaymentRef.setError("Reference TID required for verification");
            return;
        }

        binding.btnConfirmCheckout.setEnabled(false);

        saleRepository.processCheckout(
                selectedPaymentMethod,
                paymentRef,
                2L, // Ali Khan (Udhaar Customer)
                "Ali Khan",
                0.0,
                0.0,
                new SaleRepository.CheckoutCallback() {
                    @Override
                    public void onSuccess(String saleNumber) {
                        if (selectedPaymentMethod.contains("Khata")) {
                            khataRepository.recordCreditSale(2L, "Ali Khan", cartTotal, saleNumber, null);
                        }

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "Sale Completed: " + saleNumber, Toast.LENGTH_SHORT).show();
                                if (listener != null) {
                                    listener.onSaleCompleted(saleNumber, selectedPaymentMethod, cartTotal);
                                }
                                dismiss();
                            });
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                binding.btnConfirmCheckout.setEnabled(true);
                                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    }
                }
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}