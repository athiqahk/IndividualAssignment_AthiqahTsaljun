package com.example.individualassignment_athiqahtsaljun;

import android.app.Application;

/**
 * Runs once when the app process starts. We apply the user's saved theme here
 * so the correct Light/Dark mode is set before any Activity is shown.
 */
public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemePrefs.applySaved(this);
    }
}
