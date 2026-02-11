package com.techmiraj.rentmanager.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.ui.backup.BackupActivity;

public class MainActivity extends AppCompatActivity {

    private Repository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = new Repository(getApplicationContext());
        // Auto-generate dues in background
        repo.ensureAutoDuesForAllShopkeepers();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_backup) {
                startActivity(new Intent(this, BackupActivity.class));
                return true;
            }
            return false;
        });

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 pager = findViewById(R.id.viewPager);

        MainPagerAdapter adapter = new MainPagerAdapter(this);
        pager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, pager, (tab, position) -> {
            if (position == 0) tab.setText(R.string.tab_shopkeepers);
            else tab.setText(R.string.tab_shops);
        }).attach();

        // Default tab = Shopkeepers
        pager.setCurrentItem(0, false);
    }
}
