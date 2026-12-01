package com.example.retailosai.features.pos.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.data.local.entity.CartItemEntity;
import com.example.retailosai.databinding.ItemCartItemBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartQuantityChangeListener {
        void onQuantityChanged(CartItemEntity item, int newQuantity);
    }

    private final List<CartItemEntity> cartItems = new ArrayList<>();
    private final OnCartQuantityChangeListener listener;

    public CartAdapter(OnCartQuantityChangeListener listener) {
        this.listener = listener;
    }

    public void setCartItems(List<CartItemEntity> newItems) {
        this.cartItems.clear();
        if (newItems != null) {
            this.cartItems.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartItemBinding binding = ItemCartItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(cartItems.get(position));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartItemBinding binding;

        public CartViewHolder(ItemCartItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CartItemEntity item) {
            binding.tvCartProductName.setText(item.getProductName());
            binding.tvCartUnitPrice.setText(String.format(Locale.getDefault(), "PKR %.2f", item.getUnitPrice()));
            binding.tvQuantity.setText(String.valueOf(item.getQuantity()));
            binding.tvSubtotal.setText(String.format(Locale.getDefault(), "PKR %.2f", item.getTotal()));

            binding.btnMinus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChanged(item, item.getQuantity() - 1);
                }
            });

            binding.btnPlus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChanged(item, item.getQuantity() + 1);
                }
            });
        }
    }
}