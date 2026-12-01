package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cart_items")
public class CartItemEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long productId;
    private String productName;
    private String barcode;
    private double unitPrice;
    private int quantity;
    private double discount;

    public CartItemEntity(long productId, String productName, String barcode,
                          double unitPrice, int quantity, double discount) {
        this.productId = productId;
        this.productName = productName;
        this.barcode = barcode;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.discount = discount;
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

    public String getBarcode() {
        return barcode;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTotal() {
        return (unitPrice * quantity) - discount;
    }
}