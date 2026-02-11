package com.techmiraj.rentmanager.core;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    public static Bitmap loadBitmap(Context context, Uri uri, int maxDim) throws Exception {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(is, null, opts);
        }
        int w = opts.outWidth;
        int h = opts.outHeight;
        int sample = 1;
        while (w / sample > maxDim || h / sample > maxDim) sample *= 2;

        BitmapFactory.Options opts2 = new BitmapFactory.Options();
        opts2.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream is2 = context.getContentResolver().openInputStream(uri)) {
            bmp = BitmapFactory.decodeStream(is2, null, opts2);
        }
        return applyExifRotation(context, uri, bmp);
    }

    public static Bitmap loadBitmapFromFile(String path, int maxDim) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);

            int w = opts.outWidth;
            int h = opts.outHeight;
            int sample = 1;
            while (w / sample > maxDim || h / sample > maxDim) sample *= 2;

            BitmapFactory.Options opts2 = new BitmapFactory.Options();
            opts2.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeFile(path, opts2);
            return applyExifRotation(path, bmp);
        } catch (Exception e) {
            return BitmapFactory.decodeFile(path);
        }
    }

    private static Bitmap applyExifRotation(Context context, Uri uri, Bitmap bmp) {
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            ExifInterface exif = new ExifInterface(is);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            return rotateIfNeeded(bmp, orientation);
        } catch (Exception ignore) {}
        return bmp;
    }

    private static Bitmap applyExifRotation(String path, Bitmap bmp) {
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            return rotateIfNeeded(bmp, orientation);
        } catch (Exception ignore) {}
        return bmp;
    }

    private static Bitmap rotateIfNeeded(Bitmap bmp, int orientation) {
        Matrix m = new Matrix();
        if (orientation == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
        else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
        else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
        if (!m.isIdentity()) {
            Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
            bmp.recycle();
            return rotated;
        }
        return bmp;
    }

    public static void saveJpeg(Bitmap bmp, File dest, int quality) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, fos);
        }
    }
}
