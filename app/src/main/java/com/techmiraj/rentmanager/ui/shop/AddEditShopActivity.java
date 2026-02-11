package com.techmiraj.rentmanager.ui.shop;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.DateUtils;
import com.techmiraj.rentmanager.core.ImageStore;
import com.techmiraj.rentmanager.ui.common.UiUtils;
import com.techmiraj.rentmanager.data.BillingType;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Shop;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class AddEditShopActivity extends AppCompatActivity {

    private Repository repo;
    private long shopId;

    private TextInputEditText edtName, edtLocation, edtRent, edtSecurity;
    private MaterialAutoCompleteTextView spinnerYearStart;
    private ImageView imgShop;

    private Shop editing;
    private String photoPath;

    private File pendingPhotoFile;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    dispatchTakePictureIntent();
                } else {
                    UiUtils.toast(this, "Camera permission is required to take pictures.");
                }
            }
    );

    private final ActivityResultLauncher<Uri> takePicture = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            ok -> {
                if (ok && pendingPhotoFile != null) {
                    photoPath = pendingPhotoFile.getAbsolutePath();
                    imgShop.setImageURI(Uri.fromFile(pendingPhotoFile));
                }
            }
    );

    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        pendingPhotoFile = new File(ImageStore.shopsDir(this), "shop_" + System.currentTimeMillis() + ".jpg");
                        InputStream inputStream = getContentResolver().openInputStream(uri);
                        FileOutputStream outputStream = new FileOutputStream(pendingPhotoFile);
                        byte[] buf = new byte[1024];
                        int len;
                        while ((len = inputStream.read(buf)) > 0) {
                            outputStream.write(buf, 0, len);
                        }
                        outputStream.close();
                        inputStream.close();

                        photoPath = pendingPhotoFile.getAbsolutePath();
                        imgShop.setImageURI(Uri.fromFile(pendingPhotoFile));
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
        setContentView(R.layout.activity_add_edit_shop);

        repo = new Repository(getApplicationContext());
        shopId = getIntent().getLongExtra("shopId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(shopId == 0 ? getString(R.string.add_shop) : "Edit Shop");

        edtName = findViewById(R.id.edtName);
        edtLocation = findViewById(R.id.edtLocation);
        edtRent = findViewById(R.id.edtRent);
        edtSecurity = findViewById(R.id.edtSecurity);
        spinnerYearStart = findViewById(R.id.spinnerYearStart);
        imgShop = findViewById(R.id.imgShop);

        List<String> months = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec");
        spinnerYearStart.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, months));
        spinnerYearStart.setText(months.get(0), false);

        findViewById(R.id.btnTakePhoto).setOnClickListener(v -> capturePhoto());
        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());

        if (shopId != 0) {
            repo.liveShop(shopId).observe(this, shop -> {
                if (shop == null) return;
                editing = shop;
                edtName.setText(shop.name);
                edtLocation.setText(shop.location);
                edtRent.setText(String.valueOf(shop.rentAmount));
                edtSecurity.setText(String.valueOf(shop.securityAmount));
                photoPath = shop.photoPath;
                UiUtils.setImage(imgShop, shop.photoPath);

                if (shop.billingType == BillingType.YEARLY) {
                    findViewById(R.id.rbYearly).performClick();
                } else {
                    findViewById(R.id.rbMonthly).performClick();
                }

                int idx = Math.max(0, Math.min(11, shop.yearStartMonth - 1));
                spinnerYearStart.setText(months.get(idx), false);
            });
        }
    }

    private void capturePhoto() {
        final CharSequence[] items = {"Take Photo", "Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(AddEditShopActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, (dialog, item) -> {
            if (items[item].equals("Take Photo")) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    dispatchTakePictureIntent();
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

    private void dispatchTakePictureIntent() {
        pendingPhotoFile = new File(ImageStore.shopsDir(this), "shop_" + System.currentTimeMillis() + ".jpg");
        Uri photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pendingPhotoFile);
        takePicture.launch(photoURI);
    }

    private void save() {
        String name = safe(edtName.getText());
        if (name.isEmpty()) {
            UiUtils.toast(this, "Shop name required");
            return;
        }
        Shop s = (editing != null) ? editing : new Shop();
        if (s.createdAt == 0) s.createdAt = DateUtils.now();
        s.name = name;
        s.location = safe(edtLocation.getText());
        s.rentAmount = parseLong(safe(edtRent.getText()));
        s.securityAmount = parseLong(safe(edtSecurity.getText()));
        s.photoPath = photoPath;

        // We can't rely on isSelected, check radio group:
        if (((android.widget.RadioButton)findViewById(R.id.rbYearly)).isChecked()) {
            s.billingType = BillingType.YEARLY;
        } else {
            s.billingType = BillingType.MONTHLY;
        }

        int monthIdx = Arrays.asList("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec").indexOf(spinnerYearStart.getText().toString());
        s.yearStartMonth = (monthIdx >= 0) ? (monthIdx + 1) : 1;

        repo.saveShop(s, () -> runOnUiThread(this::finish));
    }

    private static String safe(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
    private static long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0; }
    }
}
