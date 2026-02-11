package com.techmiraj.rentmanager.core;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class AppExecutors {
    private static volatile AppExecutors instance;
    private final Executor io;
    private final Executor cpu;

    private AppExecutors() {
        io = Executors.newSingleThreadExecutor();
        cpu = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
    }

    public static AppExecutors get() {
        if (instance == null) {
            synchronized (AppExecutors.class) {
                if (instance == null) instance = new AppExecutors();
            }
        }
        return instance;
    }

    public Executor io() { return io; }
    public Executor cpu() { return cpu; }
}
