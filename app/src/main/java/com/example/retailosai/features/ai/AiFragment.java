package com.example.retailosai.features.ai;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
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

import com.example.retailosai.databinding.FragmentAiBinding;
import com.example.retailosai.features.ai.dialogs.ReorderRecommendationDialogFragment;
import com.example.retailosai.features.ai.ocr.InvoiceOcrActivity;

public class AiFragment extends Fragment {

    private FragmentAiBinding binding;

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchInvoiceOcr();
                } else {
                    Toast.makeText(getContext(), "Camera permission required for Invoice OCR scanning", Toast.LENGTH_SHORT).show();
                }
            }
    );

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
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchInvoiceOcr();
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        binding.btnGenerateReorderList.setOnClickListener(v -> {
            ReorderRecommendationDialogFragment dialog = ReorderRecommendationDialogFragment.newInstance();
            dialog.show(getParentFragmentManager(), "reorder_recommendation");
        });
    }

    private void launchInvoiceOcr() {
        Intent intent = new Intent(requireContext(), InvoiceOcrActivity.class);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}