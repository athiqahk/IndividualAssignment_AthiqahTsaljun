package com.example.individualassignment_athiqahtsaljun;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Small helper that remembers the user's chosen theme (Light / Dark / Follow system)
 * in SharedPreferences and applies it across the whole app.
 */
public class ThemePrefs {

    private static final String PREFS = "settings";
    private static final String KEY_MODE = "theme_mode";

    // 0 = follow system, 1 = light, 2 = dark
    public static final int MODE_SYSTEM = 0;
    public static final int MODE_LIGHT  = 1;
    public static final int MODE_DARK   = 2;

    // Save the user's choice
    public static void saveMode(Context context, int mode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_MODE, mode).apply();
    }

    // Read the saved choice (defaults to follow-system the first time)
    public static int getMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_MODE, MODE_SYSTEM);
    }

    // Turn our simple int into the AppCompat night-mode constant and apply it
    public static void applyMode(int mode) {
        switch (mode) {
            case MODE_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case MODE_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    // Convenience: load the saved choice and apply it in one call
    public static void applySaved(Context context) {
        applyMode(getMode(context));
    }
}
