package com.example.retailosai.features.inventory;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.databinding.ItemStockProductBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.StockViewHolder> {

    public interface OnStockAdjustmentClickListener {
        void onAdjustStockClick(ProductEntity product);
    }

    private final List<ProductEntity> products = new ArrayList<>();
    private final OnStockAdjustmentClickListener listener;

    public StockAdapter(OnStockAdjustmentClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<ProductEntity> newProducts) {
        this.products.clear();
        if (newProducts != null) {
            this.products.addAll(newProducts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStockProductBinding binding = ItemStockProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new StockViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StockViewHolder holder, int position) {
        holder.bind(products.get(position));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class StockViewHolder extends RecyclerView.ViewHolder {
        private final ItemStockProductBinding binding;

        public StockViewHolder(ItemStockProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ProductEntity product) {
            binding.tvStockProductName.setText(product.getName());
            binding.tvStockQuantityBadge.setText(String.format(Locale.getDefault(), "Qty: %d %s", product.getStockQuantity(), product.getUnit()));
            binding.tvStockCategoryBarcode.setText(String.format(Locale.getDefault(), "%s • Barcode: %s", product.getCategory(), product.getBarcode()));
            binding.tvStockPrice.setText(String.format(Locale.getDefault(), "PKR %.2f", product.getPrice()));

            binding.btnAdjustStock.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAdjustStockClick(product);
                }
            });
        }
    }
}