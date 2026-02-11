package com.techmiraj.rentmanager.ui.backup;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.BackupManager;
import com.techmiraj.rentmanager.core.AppDatabase;
import com.techmiraj.rentmanager.ui.MainActivity;
import com.techmiraj.rentmanager.ui.common.UiUtils;

public class BackupActivity extends AppCompatActivity {

    private TextView txtResult;

    private final ActivityResultLauncher<String> createZip = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/zip"),
            uri -> {
                if (uri == null) return;
                new Thread(() -> {
                    try {
                        BackupManager.exportBackupToUri(this, uri);
                        runOnUiThread(() -> txtResult.setText("Backup exported successfully."));
                    } catch (Exception e) {
                        runOnUiThread(() -> txtResult.setText("Export failed: " + e.getMessage()));
                    }
                }).start();
            }
    );

    private final ActivityResultLauncher<String[]> openZip = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri == null) return;
                new Thread(() -> {
                    try {
                        BackupManager.importBackupFromUri(this, uri);
                        runOnUiThread(() -> {
                            txtResult.setText("Backup imported successfully. Restarting app...");
                            restartApp();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> txtResult.setText("Import failed: " + e.getMessage()));
                    }
                }).start();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        txtResult = findViewById(R.id.txtResult);

        MaterialButton btnExport = findViewById(R.id.btnExport);
        MaterialButton btnImport = findViewById(R.id.btnImport);

        btnExport.setOnClickListener(v -> createZip.launch("rent_manager_backup.zip"));
        btnImport.setOnClickListener(v -> openZip.launch(new String[]{"application/zip"}));
    }

    private void restartApp() {
        // Ensure new DB instance will open restored file
        AppDatabase.destroyInstance();
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
