package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class ProductEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String barcode;
    private String name;
    private String category;
    private double price;
    private double costPrice;
    private int stockQuantity;
    private int minStockThreshold;
    private String unit;
    private long createdAt;

    public ProductEntity(String barcode, String name, String category, double price,
                         double costPrice, int stockQuantity, int minStockThreshold,
                         String unit, long createdAt) {
        this.barcode = barcode;
        this.name = name;
        this.category = category;
        this.price = price;
        this.costPrice = costPrice;
        this.stockQuantity = stockQuantity;
        this.minStockThreshold = minStockThreshold;
        this.unit = unit;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getMinStockThreshold() {
        return minStockThreshold;
    }

    public String getUnit() {
        return unit;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}