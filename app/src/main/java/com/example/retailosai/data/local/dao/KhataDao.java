package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.retailosai.data.local.entity.KhataTransactionEntity;

import java.util.List;

@Dao
public interface KhataDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(KhataTransactionEntity transaction);

    @Query("SELECT * FROM khata_transactions WHERE customerId = :customerId ORDER BY createdAt DESC")
    LiveData<List<KhataTransactionEntity>> getTransactionsByCustomer(long customerId);

    @Query("SELECT SUM(balance) FROM customers")
    LiveData<Double> getTotalOutstandingKhata();

    @Query("UPDATE customers SET balance = balance + :amount WHERE id = :customerId")
    void addCreditDebt(long customerId, double amount);

    @Query("UPDATE customers SET balance = balance - :amount WHERE id = :customerId")
    void recoverCreditPayment(long customerId, double amount);
}