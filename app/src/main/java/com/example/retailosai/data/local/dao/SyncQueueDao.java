package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.retailosai.data.local.entity.SyncQueueEntity;

import java.util.List;

@Dao
public interface SyncQueueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SyncQueueEntity syncItem);

    @Update
    void update(SyncQueueEntity syncItem);

    @Delete
    void delete(SyncQueueEntity syncItem);

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt ASC")
    List<SyncQueueEntity> getPendingItems();

    @Query("SELECT * FROM sync_queue ORDER BY createdAt DESC")
    LiveData<List<SyncQueueEntity>> getAllItems();

    @Query("DELETE FROM sync_queue WHERE status = 'COMPLETED'")
    void clearCompleted();
}