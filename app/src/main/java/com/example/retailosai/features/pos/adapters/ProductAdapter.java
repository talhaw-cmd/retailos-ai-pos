package com.example.retailosai.features.pos.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.R;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.databinding.ItemPosProductBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onAddClick(ProductEntity product);
    }

    private final List<ProductEntity> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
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
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPosProductBinding binding = ItemPosProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(products.get(position));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemPosProductBinding binding;

        public ProductViewHolder(ItemPosProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ProductEntity product) {
            binding.tvProductName.setText(product.getName());
            binding.tvCategory.setText(product.getCategory());
            binding.tvBarcode.setText(product.getBarcode());
            binding.tvPrice.setText(String.format(Locale.getDefault(), "PKR %.2f", product.getPrice()));

            if (product.getStockQuantity() <= product.getMinStockThreshold()) {
                binding.tvStockBadge.setText(String.format(Locale.getDefault(), "Low Stock (%d)", product.getStockQuantity()));
                binding.tvStockBadge.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.danger));
            } else {
                binding.tvStockBadge.setText(String.format(Locale.getDefault(), "Stock: %d %s", product.getStockQuantity(), product.getUnit()));
                binding.tvStockBadge.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.success));
            }

            binding.btnAdd.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddClick(product);
                }
            });
        }
    }
}