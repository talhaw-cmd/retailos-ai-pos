package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.retailosai.data.local.entity.ProductBatchEntity;

import java.util.List;

@Dao
public interface ProductBatchDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertBatch(ProductBatchEntity batch);

    @Update
    void updateBatch(ProductBatchEntity batch);

    @Query("SELECT * FROM product_batches WHERE productId = :productId AND quantity > 0 ORDER BY expiryDate ASC")
    List<ProductBatchEntity> getBatchesByProductFEFO(long productId);

    @Query("SELECT * FROM product_batches WHERE expiryDate <= :thresholdTimestamp AND quantity > 0 ORDER BY expiryDate ASC")
    LiveData<List<ProductBatchEntity>> getNearExpiryBatches(long thresholdTimestamp);

    @Query("SELECT * FROM product_batches ORDER BY expiryDate ASC")
    LiveData<List<ProductBatchEntity>> getAllBatches();
}