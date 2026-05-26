package com.maito.securestorage.prefs;

import android.content.Context;
import android.content.SharedPreferences;

public final class MaitoAppPrefs {

    private static final String PREFS_NAME = "maito_public_prefs";
    private static final String KEY_PSEUDO = "pref_pseudo";
    private static final String KEY_LANG = "pref_lang";
    private static final String KEY_DARK_MODE = "pref_dark_mode";

    private MaitoAppPrefs() {}

    public static boolean savePreferences(Context context, String pseudo, String lang, boolean isDarkMode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.edit()
                .putString(KEY_PSEUDO, pseudo)
                .putString(KEY_LANG, lang)
                .putBoolean(KEY_DARK_MODE, isDarkMode)
                .commit();
    }

    public static AppConfig loadPreferences(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String pseudo = prefs.getString(KEY_PSEUDO, "Invité");
        String lang = prefs.getString(KEY_LANG, "fr");
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        return new AppConfig(pseudo, lang, isDarkMode);
    }

    public static void wipePreferences(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }

    public static final class AppConfig {
        public final String pseudo;
        public final String lang;
        public final boolean isDarkMode;

        public AppConfig(String pseudo, String lang, boolean isDarkMode) {
            this.pseudo = pseudo;
            this.lang = lang;
            this.isDarkMode = isDarkMode;
        }
    }
}
