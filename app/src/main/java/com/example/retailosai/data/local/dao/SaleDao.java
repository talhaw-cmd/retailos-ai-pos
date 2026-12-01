package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.retailosai.data.local.entity.SaleEntity;
import com.example.retailosai.data.local.entity.SaleItemEntity;

import java.util.List;

@Dao
public interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertSale(SaleEntity sale);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSaleItems(List<SaleItemEntity> items);

    @Query("SELECT * FROM sales ORDER BY createdAt DESC")
    LiveData<List<SaleEntity>> getAllSales();

    @Query("SELECT * FROM sales WHERE createdAt >= :startTime AND createdAt <= :endTime ORDER BY createdAt DESC")
    LiveData<List<SaleEntity>> getSalesByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM sales WHERE isSynced = 0 ORDER BY createdAt ASC")
    List<SaleEntity> getUnsyncedSales();

    @Query("UPDATE sales SET isSynced = 1 WHERE id = :saleId")
    void markAsSynced(long saleId);

    @Query("SELECT SUM(totalAmount) FROM sales WHERE createdAt >= :startTime AND createdAt <= :endTime")
    LiveData<Double> getTotalSalesAmountByDateRange(long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM sales WHERE createdAt >= :startTime AND createdAt <= :endTime")
    LiveData<Integer> getSalesCountByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    LiveData<List<SaleItemEntity>> getSaleItems(long saleId);
}