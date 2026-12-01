package com.example.retailosai.features.ai.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.retailosai.core.ai.RetailAiCopilot;
import com.example.retailosai.databinding.DialogAiCopilotBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AiCopilotBottomSheetDialogFragment extends BottomSheetDialogFragment {

    private DialogAiCopilotBinding binding;
    private RetailAiCopilot copilot;

    public static AiCopilotBottomSheetDialogFragment newInstance() {
        return new AiCopilotBottomSheetDialogFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        copilot = new RetailAiCopilot(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogAiCopilotBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCloseCopilot.setOnClickListener(v -> dismiss());

        binding.chipQueryProfit.setOnClickListener(v -> askCopilot("Today's Profit & Sales"));
        binding.chipQueryStock.setOnClickListener(v -> askCopilot("Which items are low in stock?"));
        binding.chipQueryPayments.setOnClickListener(v -> askCopilot("Payment Methods Breakdown"));

        askCopilot("Today's Profit & Sales");
    }

    private void askCopilot(String query) {
        copilot.askQuestion(query, answer -> {
            if (binding != null) {
                binding.tvAiCopilotResponse.setText(answer);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}