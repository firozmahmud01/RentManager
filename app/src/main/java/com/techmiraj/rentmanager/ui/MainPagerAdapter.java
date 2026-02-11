package com.techmiraj.rentmanager.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.techmiraj.rentmanager.ui.shop.ShopsFragment;
import com.techmiraj.rentmanager.ui.shopkeeper.ShopkeepersFragment;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Default tab must be Shopkeepers (position 0)
        if (position == 0) return new ShopkeepersFragment();
        return new ShopsFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
