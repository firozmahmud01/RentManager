package com.techmiraj.rentmanager.core;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class FaceCropper {

    public static Bitmap cropBestFace(Context context, Bitmap src) {
        try {
            FaceDetectorOptions opts = new FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                    .build();
            FaceDetector detector = FaceDetection.getClient(opts);

            InputImage image = InputImage.fromBitmap(src, 0);
            final CountDownLatch latch = new CountDownLatch(1);
            final Holder<List<Face>> holder = new Holder<>();

            detector.process(image)
                    .addOnSuccessListener(faces -> { holder.value = faces; latch.countDown(); })
                    .addOnFailureListener(e -> latch.countDown());

            latch.await(2, TimeUnit.SECONDS);
            detector.close();

            List<Face> faces = holder.value;
            if (faces == null || faces.isEmpty()) return src;

            Face best = faces.get(0);
            for (Face f : faces) {
                if (f.getBoundingBox().width() * f.getBoundingBox().height() >
                        best.getBoundingBox().width() * best.getBoundingBox().height()) {
                    best = f;
                }
            }

            Rect b = best.getBoundingBox();
            int padX = (int) (b.width() * 0.35f);
            int padY = (int) (b.height() * 0.45f);

            int left = clamp(b.left - padX, 0, src.getWidth() - 1);
            int top = clamp(b.top - padY, 0, src.getHeight() - 1);
            int right = clamp(b.right + padX, 1, src.getWidth());
            int bottom = clamp(b.bottom + padY, 1, src.getHeight());

            int cw = Math.max(1, right - left);
            int ch = Math.max(1, bottom - top);

            return Bitmap.createBitmap(src, left, top, cw, ch);
        } catch (Exception e) {
            return src;
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static class Holder<T> { T value; }
}
