package com.techmiraj.rentmanager.ui.shopkeeper;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Shop;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class ShopSelectActivity extends AppCompatActivity {

    private Repository repo;
    private long shopkeeperId;
    private ShopSelectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_select);

        repo = new Repository(getApplicationContext());
        shopkeeperId = getIntent().getLongExtra("shopkeeperId", 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_done) {
                List<Long> ids = adapter.getSelectedShopIds();
                if (ids.isEmpty()) {
                    UiUtils.toast(this, "Select at least 1 shop");
                    return true;
                }
                repo.assignShops(shopkeeperId, ids, () -> runOnUiThread(() -> {
                    UiUtils.toast(this, "Assigned");
                    finish();
                }));
                return true;
            }
            return false;
        });

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShopSelectAdapter();
        rv.setAdapter(adapter);

        repo.liveShops().observe(this, shops -> {
            List<Shop> available = new ArrayList<>();
            if (shops != null) {
                for (Shop s : shops) if (!s.occupied) available.add(s);
            }
            adapter.submit(available);
        });
    }
}
