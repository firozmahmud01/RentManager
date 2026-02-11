package com.techmiraj.rentmanager.ui.ledger;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.ui.common.ConfirmDeleteDialog;
import com.techmiraj.rentmanager.ui.common.UiUtils;

public class LedgerActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;

    private TextView txtSummary, emptyDues, emptyPayments;
    private DueAdapter dueAdapter;
    private PaymentAdapter paymentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        txtSummary = findViewById(R.id.txtSummary);
        emptyDues = findViewById(R.id.emptyDues);
        emptyPayments = findViewById(R.id.emptyPayments);

        RecyclerView rvDues = findViewById(R.id.recyclerDues);
        RecyclerView rvPayments = findViewById(R.id.recyclerPayments);

        rvDues.setLayoutManager(new LinearLayoutManager(this));
        rvPayments.setLayoutManager(new LinearLayoutManager(this));

        dueAdapter = new DueAdapter(item -> {
            Intent i = new Intent(this, AddEditDueActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            i.putExtra("dueId", item.due.id);
            startActivity(i);
        }, item -> {
            ConfirmDeleteDialog.show(this, "Due", () -> {
                repo.deleteDue(item.due.id, (ok, msg) -> runOnUiThread(() -> UiUtils.toast(this, msg)));
            });
        },item->{
            Intent i = new Intent(this, AddEditPaymentActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            i.putExtra("duemonth", item.due.month);
            i.putExtra("dueyear", item.due.year);
            startActivity(i);
        });

        paymentAdapter = new PaymentAdapter(p -> {
            Intent i = new Intent(this, AddEditPaymentActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            i.putExtra("paymentId", p.id);
            startActivity(i);
        }, p -> {
            ConfirmDeleteDialog.show(this, "Payment", () -> {
                repo.deletePayment(p.id, (ok, msg) -> runOnUiThread(() -> UiUtils.toast(this, msg)));
            });
        });

        rvDues.setAdapter(dueAdapter);
        rvPayments.setAdapter(paymentAdapter);

        MaterialButton btnAddDue = findViewById(R.id.btnAddDue);
        btnAddDue.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditDueActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            startActivity(i);
        });

//        MaterialButton btnAddPayment = findViewById(R.id.btnAddPayment);
//        btnAddPayment.setOnClickListener(v -> {
//            Intent i = new Intent(this, AddEditPaymentActivity.class);
//            i.putExtra("shopkeeperId", shopkeeperId);
//            startActivity(i);
//        });

        repo.liveDues(shopkeeperId).observe(this, list -> {
            dueAdapter.submit(list);
            emptyDues.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);

            long outstanding = 0;
            if (list != null) {
                for (com.techmiraj.rentmanager.data.model.DueWithPaid d : list) {
                    long remaining = Math.max(0, d.due.amount - d.paidAmount);
                    outstanding += remaining;
                }
            }
            txtSummary.setText("Outstanding Due: " + CurrencyUtils.bdt(outstanding));
        });

        repo.livePayments(shopkeeperId).observe(this, list -> {
            paymentAdapter.submit(list);
            emptyPayments.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
