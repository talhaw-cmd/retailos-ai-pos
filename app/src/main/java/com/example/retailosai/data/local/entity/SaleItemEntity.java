package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "sale_items",
    foreignKeys = @ForeignKey(
        entity = SaleEntity.class,
        parentColumns = "id",
        childColumns = "saleId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("saleId")}
)
public class SaleItemEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long saleId;
    private long productId;
    private String productName;
    private double unitPrice;
    private int quantity;
    private double discount;
    private double subtotal;

    public SaleItemEntity(long saleId, long productId, String productName,
                          double unitPrice, int quantity, double discount, double subtotal) {
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.discount = discount;
        this.subtotal = subtotal;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSaleId() {
        return saleId;
    }

    public void setSaleId(long saleId) {
        this.saleId = saleId;
    }

    public long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getDiscount() {
        return discount;
    }

    public double getSubtotal() {
        return subtotal;
    }
}