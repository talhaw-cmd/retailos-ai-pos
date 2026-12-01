package com.example.retailosai.features.ai.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.databinding.DialogReorderRecommendationBinding;

import java.util.List;

public class ReorderRecommendationDialogFragment extends DialogFragment {

    private DialogReorderRecommendationBinding binding;

    public static ReorderRecommendationDialogFragment newInstance() {
        return new ReorderRecommendationDialogFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogReorderRecommendationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCloseReorder.setOnClickListener(v -> dismiss());

        loadReorderData();
    }

    private void loadReorderData() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.productDao().getLowStockProducts().observe(getViewLifecycleOwner(), lowStockList -> {
            if (lowStockList == null || lowStockList.isEmpty()) {
                binding.tvReorderContent.setText("All inventory levels are healthy. No immediate reorder required.");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("Recommended Reorder List:\n\n");
                for (ProductEntity p : lowStockList) {
                    int suggestedQty = Math.max(20, (p.getMinStockThreshold() * 2) - p.getStockQuantity());
                    sb.append("• ").append(p.getName())
                            .append("\n   Current Stock: ").append(p.getStockQuantity()).append(" ").append(p.getUnit())
                            .append("\n   Suggested Order: ").append(suggestedQty).append(" ").append(p.getUnit())
                            .append("\n\n");
                }
                binding.tvReorderContent.setText(sb.toString());
            }
        });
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