package com.techmiraj.rentmanager.core;

import android.app.Application;

public class RentManagerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // init singleton DB early
        AppDatabase.getInstance(this);
    }
}
