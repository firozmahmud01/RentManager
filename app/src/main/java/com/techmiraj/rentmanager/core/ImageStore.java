package com.techmiraj.rentmanager.core;

import android.content.Context;

import java.io.File;

public class ImageStore {
    public static File shopsDir(Context c) {
        return ensure(new File(c.getFilesDir(), "images/shops"));
    }
    public static File facesDir(Context c) {
        return ensure(new File(c.getFilesDir(), "images/faces"));
    }
    public static File voterFrontDir(Context c) {
        return ensure(new File(c.getFilesDir(), "images/voter_front"));
    }
    public static File voterBackDir(Context c) {
        return ensure(new File(c.getFilesDir(), "images/voter_back"));
    }

    public static File ensure(File dir) {
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }
}
