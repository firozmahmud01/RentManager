package com.techmiraj.rentmanager.ui.shopkeeper;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.Repository;
import com.techmiraj.rentmanager.data.model.ShopkeeperWithTotals;
import com.techmiraj.rentmanager.ui.common.ConfirmDeleteDialog;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.util.List;

public class ShopkeepersFragment extends Fragment {

    private Repository repo;
    private ShopkeeperAdapter adapter;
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
        empty.setText(R.string.empty_shopkeepers);

        adapter = new ShopkeeperAdapter(item -> {
            Intent i = new Intent(requireContext(), ShopkeeperDetailActivity.class);
            i.putExtra("shopkeeperId", item.shopkeeper.id);
            startActivity(i);
        }, item -> {
            ConfirmDeleteDialog.show(requireContext(), item.shopkeeper.name, () -> {
                repo.deleteShopkeeperIfSafe(item.shopkeeper, (ok, msg) -> requireActivity().runOnUiThread(() -> UiUtils.toast(requireContext(), msg)));
            });
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), AddEditShopkeeperActivity.class)));

        repo.liveShopkeepersWithTotals().observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            empty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
