package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.retailosai.data.local.entity.CustomerEntity;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CustomerEntity customer);

    @Query("SELECT * FROM customers ORDER BY name ASC")
    LiveData<List<CustomerEntity>> getAllCustomers();

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    CustomerEntity getById(long id);

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<CustomerEntity>> searchCustomers(String query);
}