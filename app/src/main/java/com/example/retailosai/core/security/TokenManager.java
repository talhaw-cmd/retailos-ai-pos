package com.example.retailosai.core.security;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class TokenManager {

    private static final String PREF_NAME = "retailos_secure_prefs";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_STORE_ID = "store_id";
    private static final String KEY_CASHIER_EMAIL = "cashier_email";
    private static final String KEY_USER_ROLE = "user_role";

    private static TokenManager instance;
    private final SharedPreferences preferences;

    private TokenManager(Context context) {
        SharedPreferences prefs;
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        this.preferences = prefs;
    }

    public static synchronized TokenManager getInstance(Context context) {
        if (instance == null) {
            instance = new TokenManager(context);
        }
        return instance;
    }

    public void saveSession(String token, String refreshToken, String storeId, String email, String role) {
        preferences.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_REFRESH_TOKEN, refreshToken)
                .putString(KEY_STORE_ID, storeId)
                .putString(KEY_CASHIER_EMAIL, email)
                .putString(KEY_USER_ROLE, role != null ? role : "ADMIN")
                .apply();
    }

    public void saveSession(String token, String refreshToken, String storeId, String email) {
        saveSession(token, refreshToken, storeId, email, "ADMIN");
    }

    public String getToken() {
        return preferences.getString(KEY_TOKEN, null);
    }

    public String getRefreshToken() {
        return preferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public String getStoreId() {
        return preferences.getString(KEY_STORE_ID, "STORE-PK-001");
    }

    public String getCashierEmail() {
        return preferences.getString(KEY_CASHIER_EMAIL, "admin@retailos.pk");
    }

    public String getUserRole() {
        return preferences.getString(KEY_USER_ROLE, "ADMIN");
    }

    public boolean isLoggedIn() {
        return getToken() != null && !getToken().isEmpty();
    }

    public void clearSession() {
        preferences.edit().clear().apply();
    }
}