package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "product_batches")
public class ProductBatchEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long productId;
    private String productName;
    private String batchNumber;
    private int quantity;
    private long expiryDate; // Timestamp in ms
    private double costPrice;
    private long createdAt;

    public ProductBatchEntity(long productId, String productName, String batchNumber,
                              int quantity, long expiryDate, double costPrice, long createdAt) {
        this.productId = productId;
        this.productName = productName;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.costPrice = costPrice;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long getExpiryDate() {
        return expiryDate;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}