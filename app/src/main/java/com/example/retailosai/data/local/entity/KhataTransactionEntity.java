package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "khata_transactions")
public class KhataTransactionEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long customerId;
    private String customerName;
    private String type; // "DEBIT_CREDIT_SALE" or "PAYMENT_RECOVERY"
    private double amount;
    private double balanceAfter;
    private String paymentMethod; // "CASH", "JAZZCASH", "BANK"
    private String notes;
    private long createdAt;

    public KhataTransactionEntity(long customerId, String customerName, String type,
                                  double amount, double balanceAfter, String paymentMethod,
                                  String notes, long createdAt) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}