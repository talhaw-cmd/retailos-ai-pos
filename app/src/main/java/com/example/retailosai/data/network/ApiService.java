package com.example.retailosai.data.network;

import com.example.retailosai.data.network.model.ApiResponse;
import com.example.retailosai.data.network.model.LoginRequest;
import com.example.retailosai.data.network.model.LoginResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/v1/auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest loginRequest);

    @GET("api/v1/products")
    Call<ApiResponse<List<Object>>> getProducts();

    @POST("api/v1/sales/sync")
    Call<ApiResponse<Object>> syncSale(@Body Object saleData);
}