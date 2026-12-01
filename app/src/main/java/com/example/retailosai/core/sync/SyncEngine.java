package com.example.retailosai.core.sync;

import android.content.Context;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.SyncQueueDao;
import com.example.retailosai.data.local.entity.SyncQueueEntity;
import com.example.retailosai.data.network.ApiClient;
import com.example.retailosai.data.network.ApiService;
import com.example.retailosai.data.network.model.ApiResponse;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Response;

public class SyncEngine {

    public interface SyncListener {
        void onSyncStarted();
        void onSyncProgress(int completed, int total);
        void onSyncFinished(boolean success, String message);
    }

    private static SyncEngine instance;
    private final SyncQueueDao syncQueueDao;
    private final ApiService apiService;
    private final ExecutorService executor;

    private SyncEngine(Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.syncQueueDao = db.syncQueueDao();
        this.apiService = ApiClient.getInstance(context.getApplicationContext()).getApiService();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized SyncEngine getInstance(Context context) {
        if (instance == null) {
            instance = new SyncEngine(context);
        }
        return instance;
    }

    public void triggerSync(SyncListener listener) {
        executor.execute(() -> {
            if (listener != null) {
                listener.onSyncStarted();
            }

            List<SyncQueueEntity> pendingItems = syncQueueDao.getPendingItems();
            if (pendingItems == null || pendingItems.isEmpty()) {
                if (listener != null) {
                    listener.onSyncFinished(true, "All transactions synced");
                }
                return;
            }

            int total = pendingItems.size();
            int completedCount = 0;

            for (SyncQueueEntity item : pendingItems) {
                try {
                    Call<ApiResponse<Object>> call = apiService.syncSale(item.getPayloadJson());
                    Response<ApiResponse<Object>> response = call.execute();

                    if (response.isSuccessful()) {
                        item.setStatus("COMPLETED");
                        syncQueueDao.update(item);
                        completedCount++;
                    } else {
                        item.setRetryCount(item.getRetryCount() + 1);
                        if (item.getRetryCount() >= 5) {
                            item.setStatus("FAILED");
                        }
                        syncQueueDao.update(item);
                    }
                } catch (Exception e) {
                    item.setRetryCount(item.getRetryCount() + 1);
                    if (item.getRetryCount() >= 5) {
                        item.setStatus("FAILED");
                    }
                    syncQueueDao.update(item);
                }

                if (listener != null) {
                    listener.onSyncProgress(completedCount, total);
                }
            }

            if (listener != null) {
                listener.onSyncFinished(completedCount > 0, completedCount + " of " + total + " items synced");
            }
        });
    }
}