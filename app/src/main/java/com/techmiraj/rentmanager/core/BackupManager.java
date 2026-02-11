package com.techmiraj.rentmanager.core;

import android.content.Context;
import android.net.Uri;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class BackupManager {

    public static final String DB_NAME = "rent_manager.db";

    public static File createBackupZip(Context context) throws Exception {
        File tmp = new File(context.getCacheDir(), "rent_manager_backup.zip");
        if (tmp.exists()) tmp.delete();

        File db = context.getDatabasePath(DB_NAME);

        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
            // DB
            if (db.exists()) {
                zipFile(zos, db, "db/" + DB_NAME);
            }
            // Images
            File imgRoot = new File(context.getFilesDir(), "images");
            if (imgRoot.exists()) {
                zipDir(zos, imgRoot, "images");
            }
        }
        return tmp;
    }

    public static void exportBackupToUri(Context context, Uri outUri) throws Exception {
        File zip = createBackupZip(context);
        try (InputStream is = new BufferedInputStream(new FileInputStream(zip));
             OutputStream os = new BufferedOutputStream(context.getContentResolver().openOutputStream(outUri))) {
            copy(is, os);
        }
    }

    public static void importBackupFromUri(Context context, Uri inUri) throws Exception {
        // Close DB before overwrite
        AppDatabase.destroyInstance();

        File tmpDir = new File(context.getCacheDir(), "restore_tmp");
        deleteRec(tmpDir);
        tmpDir.mkdirs();

        try (InputStream is = new BufferedInputStream(context.getContentResolver().openInputStream(inUri));
             ZipInputStream zis = new ZipInputStream(is)) {

            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                File out = new File(tmpDir, e.getName());
                File parent = out.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();

                try (FileOutputStream fos = new FileOutputStream(out)) {
                    copy(zis, fos);
                }
                zis.closeEntry();
            }
        }

        // Move DB
        File restoredDb = new File(tmpDir, "db/" + DB_NAME);
        if (restoredDb.exists()) {
            File db = context.getDatabasePath(DB_NAME);
            File dbDir = db.getParentFile();
            if (dbDir != null && !dbDir.exists()) dbDir.mkdirs();
            if (db.exists()) db.delete();
            copyFile(restoredDb, db);
        }

        // Move images
        File restoredImages = new File(tmpDir, "images");
        File destImages = new File(context.getFilesDir(), "images");
        if (restoredImages.exists()) {
            deleteRec(destImages);
            copyDir(restoredImages, destImages);
        }

        deleteRec(tmpDir);
    }

    private static void zipFile(ZipOutputStream zos, File file, String entryName) throws Exception {
        ZipEntry entry = new ZipEntry(entryName);
        zos.putNextEntry(entry);
        try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
            copy(is, zos);
        }
        zos.closeEntry();
    }

    private static void zipDir(ZipOutputStream zos, File dir, String baseName) throws Exception {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File c : children) {
            String name = baseName + "/" + c.getName();
            if (c.isDirectory()) zipDir(zos, c, name);
            else zipFile(zos, c, name);
        }
    }

    private static void copy(InputStream is, OutputStream os) throws Exception {
        byte[] buf = new byte[8192];
        int r;
        while ((r = is.read(buf)) != -1) os.write(buf, 0, r);
        os.flush();
    }

    private static void copyFile(File src, File dst) throws Exception {
        try (InputStream is = new BufferedInputStream(new FileInputStream(src));
             OutputStream os = new BufferedOutputStream(new FileOutputStream(dst))) {
            copy(is, os);
        }
    }

    private static void copyDir(File src, File dst) throws Exception {
        if (src.isDirectory()) {
            if (!dst.exists()) dst.mkdirs();
            File[] children = src.listFiles();
            if (children != null) {
                for (File c : children) {
                    copyDir(c, new File(dst, c.getName()));
                }
            }
        } else {
            File parent = dst.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            copyFile(src, dst);
        }
    }

    private static void deleteRec(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRec(c);
            }
        }
        f.delete();
    }
}
