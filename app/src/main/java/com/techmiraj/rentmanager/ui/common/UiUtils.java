package com.techmiraj.rentmanager.ui.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;

public class UiUtils {
    public static void toast(Context c, String msg) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }

    public static void setImage(ImageView iv, String path) {
        if (path == null) return;
        File f = new File(path);
        if (!f.exists()) return;
        Bitmap bmp = BitmapFactory.decodeFile(path);
        if (bmp != null) iv.setImageBitmap(bmp);
    }
}
