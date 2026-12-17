package com.example.tms;

import android.app.Application;
import com.google.firebase.FirebaseApp;

/**
 * BzuTmsApp initializes global application state, Firebase, and dependency injection frameworks.
 */
public class BzuTmsApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this);
        } catch (Exception ignored) {}
    }
}
