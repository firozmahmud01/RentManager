package com.techmiraj.rentmanager.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.BillingType;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Shop;
import com.techmiraj.rentmanager.ui.common.ConfirmDeleteDialog;
import com.techmiraj.rentmanager.ui.common.UiUtils;

public class ShopDetailActivity extends AppCompatActivity {

    private Repository repo;
    private long shopId;
    private Shop current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_detail);

        repo = new Repository(getApplicationContext());
        shopId = getIntent().getLongExtra("shopId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                Intent i = new Intent(this, AddEditShopActivity.class);
                i.putExtra("shopId", shopId);
                startActivity(i);
                return true;
            } else if (item.getItemId() == R.id.action_delete) {
                if (current == null) return true;
                ConfirmDeleteDialog.show(this, current.name, () -> {
                    repo.deleteShopIfSafe(current, (ok, msg) -> runOnUiThread(() -> {
                        UiUtils.toast(this, msg);
                        if (ok) finish();
                    }));
                });
                return true;
            }
            return false;
        });

        ImageView img = findViewById(R.id.imgShop);
        TextView name = findViewById(R.id.txtName);
        TextView location = findViewById(R.id.txtLocation);
        TextView rent = findViewById(R.id.txtRent);
        TextView security = findViewById(R.id.txtSecurity);
        TextView status = findViewById(R.id.txtStatus);

        repo.liveShop(shopId).observe(this, shop -> {
            if (shop == null) return;
            current = shop;
            toolbar.setTitle(shop.name);
            UiUtils.setImage(img, shop.photoPath);
            name.setText(shop.name);
            location.setText(shop.location == null ? "" : shop.location);

            String bt = shop.billingType == BillingType.YEARLY ? "Yearly" : "Monthly";
            rent.setText("Rent: " + CurrencyUtils.bdt(shop.rentAmount) + " (" + bt + ")");
            security.setText("Security: " + CurrencyUtils.bdt(shop.securityAmount));
            status.setText("Status: " + (shop.occupied ? "Occupied" : "Available"));
        });
    }
}
