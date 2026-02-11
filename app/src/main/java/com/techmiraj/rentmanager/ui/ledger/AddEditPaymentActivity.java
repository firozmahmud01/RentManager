package com.techmiraj.rentmanager.ui.ledger;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Payment;
import com.techmiraj.rentmanager.ui.common.UiUtils;

public class AddEditPaymentActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;

    private long paymentId;

    private TextInputEditText edtTitle, edtAmount;
    private Payment editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_payment);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);
        paymentId = getIntent().getLongExtra("paymentId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(paymentId == 0 ? getString(R.string.add_payment) : "Edit Payment");

        edtTitle = findViewById(R.id.edtTitle);
        edtAmount = findViewById(R.id.edtAmount);

        if (paymentId != 0) {
            repo.livePayment(paymentId).observe(this, p -> {
                if (p == null) return;
                editing = p;
                edtTitle.setText(p.title);
                edtAmount.setText(String.valueOf(p.amount));
            });
        }else{
            int month = getIntent().getIntExtra("duemonth", 0);
            int year=getIntent().getIntExtra("dueyear", 0);
            if(month!=0&&year!=0) {
                edtTitle.setText("Rent of "+month + "/" + year);
            }
        }

        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
    }

    private void save() {
        String title = safe(edtTitle.getText());
        long amount = parseLong(safe(edtAmount.getText()));
        if (amount <= 0) { UiUtils.toast(this, "Amount must be > 0"); return; }

        if (editing == null) {
            repo.addPaymentOldestFirst(shopkeeperId, title, amount, (ok, msg) -> runOnUiThread(() -> {
                UiUtils.toast(this, msg);
                finish();
            }));
        } else {
            repo.editPaymentReallocate(editing.id, shopkeeperId, title, amount, (ok, msg) -> runOnUiThread(() -> {
                UiUtils.toast(this, msg);
                finish();
            }));
        }
    }

    private static String safe(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
    private static long parseLong(String s) { try { return Long.parseLong(s); } catch (Exception e) { return 0; } }
}
