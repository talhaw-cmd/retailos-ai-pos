package com.example.retailosai.features.ai.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.retailosai.databinding.DialogOcrReviewBinding;

public class OcrReviewDialogFragment extends DialogFragment {

    private DialogOcrReviewBinding binding;

    public static OcrReviewDialogFragment newInstance(String extractedText) {
        OcrReviewDialogFragment fragment = new OcrReviewDialogFragment();
        Bundle args = new Bundle();
        args.putString("extracted_text", extractedText);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogOcrReviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String text = getArguments() != null ? getArguments().getString("extracted_text", "") : "";
        binding.etOcrExtractedText.setText(text);

        binding.btnCancelOcr.setOnClickListener(v -> dismiss());

        binding.btnConfirmOcrStock.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Supplier Invoice Verified & Stock Logged", Toast.LENGTH_SHORT).show();
            dismiss();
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