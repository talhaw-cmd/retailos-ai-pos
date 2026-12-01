package com.example.retailosai.data.network.model;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    @SerializedName("store_id")
    private String storeId;

    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    public LoginRequest(String storeId, String email, String password) {
        this.storeId = storeId;
        this.email = email;
        this.password = password;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}