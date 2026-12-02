package com.example.retailosai.features.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.retailosai.MainActivity;
import com.example.retailosai.databinding.FragmentMoreBinding;
import com.example.retailosai.features.business.CustomersActivity;
import com.example.retailosai.features.business.ExpensesActivity;
import com.example.retailosai.features.business.ReportsActivity;
import com.example.retailosai.features.business.SuppliersActivity;
import com.example.retailosai.features.khata.KhataActivity;

public class MoreFragment extends Fragment {

    private FragmentMoreBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.itemKhata.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), KhataActivity.class));
        });

        binding.itemCustomers.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), CustomersActivity.class));
        });

        binding.itemSuppliers.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SuppliersActivity.class));
        });

        binding.itemPurchases.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Purchase Orders & Supplier Invoices", Toast.LENGTH_SHORT).show();
        });

        binding.itemExpenses.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ExpensesActivity.class));
        });

        binding.itemReports.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ReportsActivity.class));
        });

        binding.itemSignOut.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).signOut();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}