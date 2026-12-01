package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "suppliers")
public class SupplierEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String company;
    private String phone;
    private String email;
    private String address;

    public SupplierEntity(String name, String company, String phone, String email, String address) {
        this.name = name;
        this.company = company;
        this.phone = phone;
        this.email = email;
        this.address = address;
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

    public String getCompany() {
        return company;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}