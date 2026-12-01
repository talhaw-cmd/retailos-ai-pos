package com.example.retailosai.data.network.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("token")
    private String token;

    @SerializedName("refresh_token")
    private String refreshToken;

    @SerializedName("store_id")
    private String storeId;

    @SerializedName("email")
    private String email;

    @SerializedName("name")
    private String name;

    public String getToken() {
        return token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }
}