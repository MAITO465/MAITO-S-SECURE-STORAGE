package com.maito.securestorage.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public final class MaitoSecurePrefs {

    private static final String SECURE_PREFS_NAME = "maito_vault_prefs";
    private static final String KEY_SECRET_TOKEN = "vault_token";

    private MaitoSecurePrefs() {}

    private static SharedPreferences getVault(Context context) throws Exception {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                SECURE_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static void storeToken(Context context, String token) throws Exception {
        getVault(context).edit().putString(KEY_SECRET_TOKEN, token).apply();
    }

    public static String retrieveToken(Context context) throws Exception {
        return getVault(context).getString(KEY_SECRET_TOKEN, "");
    }

    public static void destroyVault(Context context) throws Exception {
        getVault(context).edit().clear().apply();
    }
}
