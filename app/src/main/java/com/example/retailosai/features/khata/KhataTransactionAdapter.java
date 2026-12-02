package com.example.retailosai.features.khata;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.R;
import com.example.retailosai.data.local.entity.KhataTransactionEntity;
import com.example.retailosai.databinding.ItemKhataTransactionBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class KhataTransactionAdapter extends RecyclerView.Adapter<KhataTransactionAdapter.TxViewHolder> {

    private final List<KhataTransactionEntity> transactions = new ArrayList<>();

    public void setTransactions(List<KhataTransactionEntity> newItems) {
        this.transactions.clear();
        if (newItems != null) {
            this.transactions.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TxViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemKhataTransactionBinding binding = ItemKhataTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new TxViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TxViewHolder holder, int position) {
        holder.bind(transactions.get(position));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TxViewHolder extends RecyclerView.ViewHolder {
        private final ItemKhataTransactionBinding binding;

        public TxViewHolder(ItemKhataTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(KhataTransactionEntity tx) {
            boolean isRecovery = "PAYMENT_RECOVERY".equalsIgnoreCase(tx.getType());

            binding.tvTxTypeNotes.setText(isRecovery ? "Payment Received" : "Udhaar Credit Sale");
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            binding.tvTxDate.setText(sdf.format(new Date(tx.getCreatedAt())));

            if (isRecovery) {
                binding.tvTxAmount.setText(String.format(Locale.getDefault(), "- Rs. %.2f", tx.getAmount()));
                binding.tvTxAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.success));
            } else {
                binding.tvTxAmount.setText(String.format(Locale.getDefault(), "+ Rs. %.2f", tx.getAmount()));
                binding.tvTxAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.danger));
            }
        }
    }
}