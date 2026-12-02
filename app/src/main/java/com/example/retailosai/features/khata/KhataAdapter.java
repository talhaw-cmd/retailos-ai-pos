package com.example.retailosai.features.khata;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.data.local.entity.CustomerEntity;
import com.example.retailosai.databinding.ItemKhataCustomerBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KhataAdapter extends RecyclerView.Adapter<KhataAdapter.KhataViewHolder> {

    public interface OnCustomerClickListener {
        void onCustomerClick(CustomerEntity customer);
    }

    private final List<CustomerEntity> customers = new ArrayList<>();
    private final OnCustomerClickListener listener;

    public KhataAdapter(OnCustomerClickListener listener) {
        this.listener = listener;
    }

    public void setCustomers(List<CustomerEntity> newCustomers) {
        this.customers.clear();
        if (newCustomers != null) {
            for (CustomerEntity c : newCustomers) {
                if (c.getBalance() > 0) {
                    this.customers.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KhataViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemKhataCustomerBinding binding = ItemKhataCustomerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new KhataViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull KhataViewHolder holder, int position) {
        holder.bind(customers.get(position));
    }

    @Override
    public int getItemCount() {
        return customers.size();
    }

    class KhataViewHolder extends RecyclerView.ViewHolder {
        private final ItemKhataCustomerBinding binding;

        public KhataViewHolder(ItemKhataCustomerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CustomerEntity customer) {
            binding.tvCustomerName.setText(customer.getName());
            binding.tvCustomerPhone.setText(customer.getPhone());
            binding.tvKhataBalance.setText(String.format(Locale.getDefault(), "Rs. %.2f", customer.getBalance()));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCustomerClick(customer);
                }
            });
        }
    }
}