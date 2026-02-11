package com.techmiraj.rentmanager.ui.shopkeeper;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.AppExecutors;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.ui.common.ConfirmDeleteDialog;
import com.techmiraj.rentmanager.ui.common.UiUtils;
import com.techmiraj.rentmanager.ui.ledger.LedgerActivity;

public class ShopkeeperDetailActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;

    private ImageView imgFace, imgVoterFront, imgVoterBack;
    private TextView txtName, txtPhone, txtAddress, txtTotals;
    private RecyclerView rvAssigned, rvHistory;
    private TextView emptyAssigned;

    private AssignedAdapter assignedAdapter;
    private HistoryAdapter historyAdapter;

    private com.techmiraj.rentmanager.data.entity.Shopkeeper current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopkeeper_detail);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                Intent i = new Intent(this, AddEditShopkeeperActivity.class);
                i.putExtra("shopkeeperId", shopkeeperId);
                startActivity(i);
                return true;
            } else if (item.getItemId() == R.id.action_delete) {
                if (current == null) return true;
                ConfirmDeleteDialog.show(this, current.name, () -> {
                    repo.deleteShopkeeperIfSafe(current, (ok, msg) -> runOnUiThread(() -> {
                        UiUtils.toast(this, msg);
                        if (ok) finish();
                    }));
                });
                return true;
            }
            return false;
        });

        imgFace = findViewById(R.id.imgFace);
        imgVoterFront = findViewById(R.id.imgVoterFront);
        imgVoterBack = findViewById(R.id.imgVoterBack);
        txtName = findViewById(R.id.txtName);
        txtPhone = findViewById(R.id.txtPhone);
        txtAddress = findViewById(R.id.txtAddress);
        txtTotals = findViewById(R.id.txtTotals);
        emptyAssigned = findViewById(R.id.emptyAssigned);

        rvAssigned = findViewById(R.id.recyclerAssigned);
        rvHistory = findViewById(R.id.recyclerHistory);

        assignedAdapter = new AssignedAdapter((assignmentId, returned) -> {
            repo.releaseAssignment(assignmentId, returned, () -> runOnUiThread(() -> UiUtils.toast(this, "Released")));
        });

        historyAdapter = new HistoryAdapter();

        rvAssigned.setLayoutManager(new LinearLayoutManager(this));
        rvAssigned.setAdapter(assignedAdapter);
        rvAssigned.setNestedScrollingEnabled(false);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);
        rvHistory.setNestedScrollingEnabled(false);

        MaterialButton btnAssign = findViewById(R.id.btnAssign);
        btnAssign.setOnClickListener(v -> {
            Intent i = new Intent(this, ShopSelectActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            startActivity(i);
        });

        MaterialButton btnLedger = findViewById(R.id.btnLedger);
        btnLedger.setOnClickListener(v -> {
            Intent i = new Intent(this, LedgerActivity.class);
            i.putExtra("shopkeeperId", shopkeeperId);
            startActivity(i);
        });

        repo.liveShopkeeper(shopkeeperId).observe(this, s -> {
            if (s == null) return;
            current = s;
            toolbar.setTitle(s.name);
            UiUtils.setImage(imgFace, s.facePath);
            UiUtils.setImage(imgVoterFront, s.voterFrontPath);
            UiUtils.setImage(imgVoterBack, s.voterBackPath);
            txtName.setText(s.name);
            txtPhone.setText(s.phone == null ? "" : s.phone);
            txtAddress.setText(s.address == null ? "" : s.address);
        });

        repo.liveActiveAssigned(shopkeeperId).observe(this, list -> {
            assignedAdapter.submit(list);
            emptyAssigned.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        repo.liveHistoryAssigned(shopkeeperId).observe(this, list -> historyAdapter.submit(list));

        repo.liveDues(shopkeeperId).observe(this, list -> {
            long outstanding = 0;
            if (list != null) {
                for (com.techmiraj.rentmanager.data.model.DueWithPaid d : list) {
                    long remaining = Math.max(0, d.due.amount - d.paidAmount);
                    outstanding += remaining;
                }
            }
            txtTotals.setText("Outstanding Due: " + CurrencyUtils.bdt(outstanding));
        });

        // Ensure dues (background)
        AppExecutors.get().io().execute(() -> repo.ensureAutoDuesForShopkeeper(shopkeeperId));
    }
}
