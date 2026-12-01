package com.example.retailosai.features.inventory;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.databinding.FragmentStockBinding;

public class StockFragment extends Fragment {

    private FragmentStockBinding binding;
    private StockViewModel viewModel;
    private StockAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStockBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(StockViewModel.class);

        setupRecyclerView();
        setupSearchAndFilters();
        setupFab();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new StockAdapter(product -> {
            StockAdjustmentDialogFragment dialog = StockAdjustmentDialogFragment.newInstance(
                    product.getId(), product.getName()
            );
            dialog.show(getParentFragmentManager(), "stock_adjustment");
        });
        binding.rvStockProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvStockProducts.setAdapter(adapter);
    }

    private void setupSearchAndFilters() {
        binding.etStockSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.cardLowStockBanner.setOnClickListener(v -> viewModel.toggleLowStockFilter());
    }

    private void setupFab() {
        binding.fabAddProduct.setOnClickListener(v -> {
            AddProductDialogFragment dialog = AddProductDialogFragment.newInstance();
            dialog.show(getParentFragmentManager(), "add_product");
        });
    }

    private void observeViewModel() {
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            adapter.setProducts(products);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}