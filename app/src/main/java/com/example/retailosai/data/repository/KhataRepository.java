package com.example.retailosai.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.CustomerDao;
import com.example.retailosai.data.local.dao.KhataDao;
import com.example.retailosai.data.local.entity.CustomerEntity;
import com.example.retailosai.data.local.entity.KhataTransactionEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KhataRepository {

    private final CustomerDao customerDao;
    private final KhataDao khataDao;
    private final ExecutorService executor;

    public KhataRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.customerDao = db.customerDao();
        this.khataDao = db.khataDao();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<CustomerEntity>> getAllCustomers() {
        return customerDao.getAllCustomers();
    }

    public LiveData<Double> getTotalOutstandingKhata() {
        return khataDao.getTotalOutstandingKhata();
    }

    public LiveData<List<KhataTransactionEntity>> getCustomerTransactions(long customerId) {
        return khataDao.getTransactionsByCustomer(customerId);
    }

    public void recoverPayment(long customerId, String customerName, double amount, String notes, Runnable onComplete) {
        executor.execute(() -> {
            khataDao.recoverCreditPayment(customerId, amount);
            CustomerEntity customer = customerDao.getById(customerId);
            double newBalance = customer != null ? customer.getBalance() : 0.0;

            KhataTransactionEntity tx = new KhataTransactionEntity(
                    customerId,
                    customerName,
                    "PAYMENT_RECOVERY",
                    amount,
                    newBalance,
                    "CASH",
                    notes != null ? notes : "Payment Recovery",
                    System.currentTimeMillis()
            );
            khataDao.insert(tx);

            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public void recordCreditSale(long customerId, String customerName, double amount, String invoiceNo, Runnable onComplete) {
        executor.execute(() -> {
            khataDao.addCreditDebt(customerId, amount);
            CustomerEntity customer = customerDao.getById(customerId);
            double newBalance = customer != null ? customer.getBalance() : amount;

            KhataTransactionEntity tx = new KhataTransactionEntity(
                    customerId,
                    customerName,
                    "DEBIT_CREDIT_SALE",
                    amount,
                    newBalance,
                    "UDHAAR_CREDIT",
                    "Credit Sale #" + invoiceNo,
                    System.currentTimeMillis()
            );
            khataDao.insert(tx);

            if (onComplete != null) {
                onComplete.run();
            }
        });
    }
}