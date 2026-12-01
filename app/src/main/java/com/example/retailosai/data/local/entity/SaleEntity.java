package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sales")
public class SaleEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String saleNumber;
    private Long customerId;
    private String customerName;
    private double totalAmount;
    private double taxAmount;
    private double discountAmount;
    private String paymentMethod;
    private String paymentReference;
    private boolean isSynced;
    private long createdAt;

    public SaleEntity(String saleNumber, Long customerId, String customerName,
                      double totalAmount, double taxAmount, double discountAmount,
                      String paymentMethod, String paymentReference, boolean isSynced,
                      long createdAt) {
        this.saleNumber = saleNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.paymentMethod = paymentMethod;
        this.paymentReference = paymentReference;
        this.isSynced = isSynced;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSaleNumber() {
        return saleNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public boolean isSynced() {
        return isSynced;
    }

    public void setSynced(boolean synced) {
        isSynced = synced;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}