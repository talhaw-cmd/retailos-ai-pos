package com.example.retailosai.features.ai;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.retailosai.databinding.FragmentAiBinding;
import com.example.retailosai.features.ai.dialogs.ReorderRecommendationDialogFragment;
import com.example.retailosai.features.ai.ocr.InvoiceOcrActivity;

public class AiFragment extends Fragment {

    private FragmentAiBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAiBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnScanInvoiceOcr.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), InvoiceOcrActivity.class);
            startActivity(intent);
        });

        binding.btnGenerateReorderList.setOnClickListener(v -> {
            ReorderRecommendationDialogFragment dialog = ReorderRecommendationDialogFragment.newInstance();
            dialog.show(getParentFragmentManager(), "reorder_recommendation");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}