package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.retailosai.data.local.entity.SupplierEntity;

import java.util.List;

@Dao
public interface SupplierDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SupplierEntity supplier);

    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    LiveData<List<SupplierEntity>> getAllSuppliers();

    @Query("SELECT * FROM suppliers WHERE id = :id LIMIT 1")
    SupplierEntity getById(long id);
}