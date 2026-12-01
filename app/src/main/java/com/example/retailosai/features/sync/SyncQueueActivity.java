package com.example.retailosai.features.sync;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.retailosai.core.sync.SyncEngine;
import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.databinding.ActivitySyncQueueBinding;

public class SyncQueueActivity extends AppCompatActivity {

    private ActivitySyncQueueBinding binding;
    private AppDatabase db;
    private SyncQueueAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySyncQueueBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        binding.toolbarSyncQueue.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        observeQueue();
        setupSyncButton();
    }

    private void setupRecyclerView() {
        adapter = new SyncQueueAdapter();
        binding.rvSyncQueue.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSyncQueue.setAdapter(adapter);
    }

    private void observeQueue() {
        db.syncQueueDao().getAllItems().observe(this, items -> {
            adapter.setItems(items);
        });
    }

    private void setupSyncButton() {
        binding.btnSyncNow.setOnClickListener(v -> {
            binding.btnSyncNow.setEnabled(false);
            SyncEngine.getInstance(this).triggerSync(new SyncEngine.SyncListener() {
                @Override
                public void onSyncStarted() {
                    runOnUiThread(() -> Toast.makeText(SyncQueueActivity.this, "Sync process started", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onSyncProgress(int completed, int total) {
                    runOnUiThread(() -> Toast.makeText(SyncQueueActivity.this, "Synced " + completed + " / " + total, Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onSyncFinished(boolean success, String message) {
                    runOnUiThread(() -> {
                        binding.btnSyncNow.setEnabled(true);
                        Toast.makeText(SyncQueueActivity.this, message, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }
}