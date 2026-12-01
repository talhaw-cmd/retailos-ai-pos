package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class CustomerEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String phone;
    private String email;
    private int points;
    private double balance;

    public CustomerEntity(String name, String phone, String email, int points, double balance) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.points = points;
        this.balance = balance;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public int getPoints() {
        return points;
    }

    public double getBalance() {
        return balance;
    }
}