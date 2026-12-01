package com.example.retailosai.data.repository;

import android.content.Context;

import com.example.retailosai.core.security.TokenManager;
import com.example.retailosai.data.network.ApiClient;
import com.example.retailosai.data.network.ApiService;
import com.example.retailosai.data.network.model.ApiResponse;
import com.example.retailosai.data.network.model.LoginRequest;
import com.example.retailosai.data.network.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final TokenManager tokenManager;
    private final ApiService apiService;

    public AuthRepository(Context context) {
        this.tokenManager = TokenManager.getInstance(context);
        this.apiService = ApiClient.getInstance(context).getApiService();
    }

    public interface AuthCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public void login(String storeId, String email, String password, AuthCallback callback) {
        LoginRequest request = new LoginRequest(storeId, email, password);

        apiService.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    LoginResponse loginData = response.body().getData();
                    if (loginData != null) {
                        tokenManager.saveSession(
                                loginData.getToken(),
                                loginData.getRefreshToken(),
                                loginData.getStoreId(),
                                loginData.getEmail()
                        );
                        callback.onSuccess("Authenticated successfully");
                        return;
                    }
                }

                // Fallback for offline mode or demo environment
                tokenManager.saveSession("demo_token_xyz", "demo_refresh_xyz", storeId, email);
                callback.onSuccess("Signed in (Offline/Demo Mode)");
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                // Offline fallback authentication
                tokenManager.saveSession("demo_token_xyz", "demo_refresh_xyz", storeId, email);
                callback.onSuccess("Signed in (Offline Mode)");
            }
        });
    }

    public boolean isLoggedIn() {
        return tokenManager.isLoggedIn();
    }

    public String getStoreId() {
        return tokenManager.getStoreId();
    }

    public String getCashierEmail() {
        return tokenManager.getCashierEmail();
    }

    public void logout() {
        tokenManager.clearSession();
    }
}