package com.example.retailosai.features.sync;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.retailosai.R;
import com.example.retailosai.data.local.entity.SyncQueueEntity;
import com.example.retailosai.databinding.ItemSyncQueueBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SyncQueueAdapter extends RecyclerView.Adapter<SyncQueueAdapter.SyncViewHolder> {

    private final List<SyncQueueEntity> items = new ArrayList<>();

    public void setItems(List<SyncQueueEntity> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SyncViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSyncQueueBinding binding = ItemSyncQueueBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SyncViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SyncViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SyncViewHolder extends RecyclerView.ViewHolder {
        private final ItemSyncQueueBinding binding;

        public SyncViewHolder(ItemSyncQueueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SyncQueueEntity item) {
            binding.tvSyncOperationType.setText(item.getOperationType());
            binding.tvSyncOperationId.setText(String.format(Locale.getDefault(), "UUID: %s", item.getOperationId()));

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
            binding.tvSyncTimestamp.setText(sdf.format(new Date(item.getCreatedAt())));

            binding.chipSyncStatus.setText(item.getStatus());
            if ("COMPLETED".equalsIgnoreCase(item.getStatus())) {
                binding.chipSyncStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.success));
            } else if ("FAILED".equalsIgnoreCase(item.getStatus())) {
                binding.chipSyncStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.danger));
            } else {
                binding.chipSyncStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.warning));
            }
        }
    }
}