package com.techmiraj.rentmanager.ui.shopkeeper;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.DateUtils;
import com.techmiraj.rentmanager.core.FaceCropper;
import com.techmiraj.rentmanager.core.ImageStore;
import com.techmiraj.rentmanager.core.ImageUtils;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Shopkeeper;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AddEditShopkeeperActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;

    private TextInputEditText edtName, edtPhone, edtAddress;
    private ImageView imgFace, imgVoterFront, imgVoterBack;

    private Shopkeeper editing;
    private String facePath, voterFrontPath, voterBackPath;

    private File pendingFile;

    private enum CaptureType { FACE, FRONT, BACK }
    private CaptureType pendingType;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    if (pendingType != null) {
                        dispatchTakePictureIntent(pendingType);
                    }
                } else {
                    UiUtils.toast(this, "Camera permission is required to take pictures.");
                }
            }
    );

    private final ActivityResultLauncher<Uri> takePicture = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            ok -> {
                if (ok && pendingFile != null && pendingType != null) {
                    String path = pendingFile.getAbsolutePath();
                    if (pendingType == CaptureType.FACE) {
                        // auto face crop
                        Bitmap src = ImageUtils.loadBitmapFromFile(path, 1200);
                        Bitmap crop = FaceCropper.cropBestFace(this, src);
                        try {
                            ImageUtils.saveJpeg(crop, pendingFile, 90);
                        } catch (Exception ignore) {}
                        if (crop != src) src.recycle();
                        imgFace.setImageURI(Uri.fromFile(pendingFile));
                        facePath = path;
                    } else if (pendingType == CaptureType.FRONT) {
                        imgVoterFront.setImageURI(Uri.fromFile(pendingFile));
                        voterFrontPath = path;
                    } else {
                        imgVoterBack.setImageURI(Uri.fromFile(pendingFile));
                        voterBackPath = path;
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null && pendingType != null) {
                    try {
                        File dir;
                        String prefix;
                        if (pendingType == CaptureType.FACE) {
                            dir = ImageStore.facesDir(this);
                            prefix = "face_";
                        } else if (pendingType == CaptureType.FRONT) {
                            dir = ImageStore.voterFrontDir(this);
                            prefix = "voter_front_";
                        } else {
                            dir = ImageStore.voterBackDir(this);
                            prefix = "voter_back_";
                        }
                        pendingFile = new File(dir, prefix + System.currentTimeMillis() + ".jpg");

                        InputStream inputStream = getContentResolver().openInputStream(uri);
                        FileOutputStream outputStream = new FileOutputStream(pendingFile);
                        byte[] buf = new byte[1024];
                        int len;
                        while ((len = inputStream.read(buf)) > 0) {
                            outputStream.write(buf, 0, len);
                        }
                        outputStream.close();
                        inputStream.close();

                        String path = pendingFile.getAbsolutePath();
                        if (pendingType == CaptureType.FACE) {
                            Bitmap src = ImageUtils.loadBitmapFromFile(path, 1200);
                            Bitmap crop = FaceCropper.cropBestFace(this, src);
                            try {
                                ImageUtils.saveJpeg(crop, pendingFile, 90);
                            } catch (Exception ignore) {}
                            if (crop != src) src.recycle();
                            imgFace.setImageURI(Uri.fromFile(pendingFile));
                            facePath = path;
                        } else if (pendingType == CaptureType.FRONT) {
                            imgVoterFront.setImageURI(Uri.fromFile(pendingFile));
                            voterFrontPath = path;
                        } else {
                            imgVoterBack.setImageURI(Uri.fromFile(pendingFile));
                            voterBackPath = path;
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        UiUtils.toast(this, "Failed to select image");
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_shopkeeper);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(shopkeeperId == 0 ? getString(R.string.add_shopkeeper) : "Edit Shopkeeper");

        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);

        imgFace = findViewById(R.id.imgFace);
        imgVoterFront = findViewById(R.id.imgVoterFront);
        imgVoterBack = findViewById(R.id.imgVoterBack);

        findViewById(R.id.btnFace).setOnClickListener(v -> capture(CaptureType.FACE));
        findViewById(R.id.btnVoterFront).setOnClickListener(v -> capture(CaptureType.FRONT));
        findViewById(R.id.btnVoterBack).setOnClickListener(v -> capture(CaptureType.BACK));
        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());

        if (shopkeeperId != 0) {
            repo.liveShopkeeper(shopkeeperId).observe(this, s -> {
                if (s == null) return;
                editing = s;
                edtName.setText(s.name);
                edtPhone.setText(s.phone);
                edtAddress.setText(s.address);
                facePath = s.facePath;
                voterFrontPath = s.voterFrontPath;
                voterBackPath = s.voterBackPath;

                UiUtils.setImage(imgFace, facePath);
                UiUtils.setImage(imgVoterFront, voterFrontPath);
                UiUtils.setImage(imgVoterBack, voterBackPath);
            });
        }
    }

    private void capture(CaptureType type) {
        pendingType = type;
        final CharSequence[] items = {"Take Photo", "Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(AddEditShopkeeperActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, (dialog, item) -> {
            if (items[item].equals("Take Photo")) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    dispatchTakePictureIntent(type);
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.CAMERA);
                }
            } else if (items[item].equals("Choose from Gallery")) {
                pickImage.launch("image/*");
            } else if (items[item].equals("Cancel")) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void dispatchTakePictureIntent(CaptureType type) {
        if (type == CaptureType.FACE) {
            pendingFile = new File(ImageStore.facesDir(this), "face_" + System.currentTimeMillis() + ".jpg");
        } else if (type == CaptureType.FRONT) {
            pendingFile = new File(ImageStore.voterFrontDir(this), "voter_front_" + System.currentTimeMillis() + ".jpg");
        } else {
            pendingFile = new File(ImageStore.voterBackDir(this), "voter_back_" + System.currentTimeMillis() + ".jpg");
        }

        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pendingFile);
        takePicture.launch(uri);
    }

    private void save() {
        String name = safe(edtName.getText());
        if (name.isEmpty()) { UiUtils.toast(this, "Name required"); return; }

        Shopkeeper s = (editing != null) ? editing : new Shopkeeper();
        if (s.createdAt == 0) s.createdAt = DateUtils.now();
        s.name = name;
        s.phone = safe(edtPhone.getText());
        s.address = safe(edtAddress.getText());
        s.facePath = facePath;
        s.voterFrontPath = voterFrontPath;
        s.voterBackPath = voterBackPath;

        repo.saveShopkeeper(s, () -> runOnUiThread(this::finish));
    }

    private static String safe(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
}
