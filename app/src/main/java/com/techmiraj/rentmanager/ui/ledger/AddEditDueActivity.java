package com.techmiraj.rentmanager.ui.ledger;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.DateUtils;
import com.techmiraj.rentmanager.data.BillingType;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Due;
import com.techmiraj.rentmanager.ui.common.UiUtils;

public class AddEditDueActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;
    private long dueId;

    private TextInputEditText edtTitle, edtYear, edtMonth, edtAmount;

    private Due editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_due);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);
        dueId = getIntent().getLongExtra("dueId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(dueId == 0 ? getString(R.string.add_due) : "Edit Due");

        edtTitle = findViewById(R.id.edtTitle);
        edtYear = findViewById(R.id.edtYear);
        edtMonth = findViewById(R.id.edtMonth);
        edtAmount = findViewById(R.id.edtAmount);

        if (dueId != 0) {
            repo.liveDue(dueId).observe(this, d -> {
                if (d == null) return;
                editing = d;
                edtTitle.setText(d.title);
                edtYear.setText(String.valueOf(d.year));
                edtMonth.setText(String.valueOf(d.month));
                edtAmount.setText(String.valueOf(d.amount));
            });
        } else {
            edtYear.setText(String.valueOf(DateUtils.currentYear()));
            edtMonth.setText(String.valueOf(DateUtils.currentMonth1to12()));
        }

        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
    }

    private void save() {
        String title = safe(edtTitle.getText());
        int year = (int) parseLong(safe(edtYear.getText()));
        int month = (int) parseLong(safe(edtMonth.getText()));
        long amount = parseLong(safe(edtAmount.getText()));

        if (year < 2000 || month < 1 || month > 12) {
            UiUtils.toast(this, "Invalid year/month");
            return;
        }
        if (amount <= 0) {
            UiUtils.toast(this, "Amount must be > 0");
            return;
        }

        if (editing == null) {
            repo.addManualDue(shopkeeperId, null, BillingType.MONTHLY, year, month, title, amount, () -> runOnUiThread(this::finish));
        } else {
            editing.title = title;
            editing.year = year;
            editing.month = month;
            editing.amount = amount;
            repo.updateDue(editing, () -> runOnUiThread(this::finish));
        }
    }

    private static String safe(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
    private static long parseLong(String s) { try { return Long.parseLong(s); } catch (Exception e) { return 0; } }
}
