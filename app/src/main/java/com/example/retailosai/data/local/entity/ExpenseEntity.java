package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class ExpenseEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private String category;
    private double amount;
    private String notes;
    private long date;
    private long createdAt;

    public ExpenseEntity(String title, String category, double amount, String notes, long date, long createdAt) {
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.notes = notes;
        this.date = date;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getNotes() {
        return notes;
    }

    public long getDate() {
        return date;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}