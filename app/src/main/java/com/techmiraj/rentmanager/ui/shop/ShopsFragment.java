package com.techmiraj.rentmanager.ui.shop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.entity.Shop;
import com.techmiraj.rentmanager.ui.common.ConfirmDeleteDialog;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.util.List;

public class ShopsFragment extends Fragment {

    private Repository repo;
    private ShopAdapter adapter;
    private TextView empty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new Repository(requireContext().getApplicationContext());

        RecyclerView rv = view.findViewById(R.id.recycler);
        empty = view.findViewById(R.id.emptyText);
        empty.setText(R.string.empty_shops);

        adapter = new ShopAdapter(shop -> {
            Intent i = new Intent(requireContext(), ShopDetailActivity.class);
            i.putExtra("shopId", shop.id);
            startActivity(i);
        }, shop -> {
            ConfirmDeleteDialog.show(requireContext(), shop.name, () -> {
                repo.deleteShopIfSafe(shop, (ok, msg) -> requireActivity().runOnUiThread(() -> UiUtils.toast(requireContext(), msg)));
            });
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), AddEditShopActivity.class)));

        repo.liveShops().observe(getViewLifecycleOwner(), shops -> {
            adapter.submit(shops);
            empty.setVisibility(shops == null || shops.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
