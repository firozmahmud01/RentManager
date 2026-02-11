package com.techmiraj.rentmanager.ui.shopkeeper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.entity.Shop;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ShopSelectAdapter extends RecyclerView.Adapter<ShopSelectAdapter.VH> {

    private final List<Shop> items = new ArrayList<>();
    private final Set<Long> selected = new HashSet<>();

    public void submit(List<Shop> list) {
        items.clear();
        selected.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public List<Long> getSelectedShopIds() {
        return new ArrayList<>(selected);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_select, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Shop s = items.get(position);
        h.title.setText(s.name);
        h.subtitle.setText(s.location == null ? "" : s.location);
        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(selected.contains(s.id));
        h.check.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) selected.add(s.id);
            else selected.remove(s.id);
        });

        h.itemView.setOnClickListener(v -> h.check.setChecked(!h.check.isChecked()));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        CheckBox check;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            check = itemView.findViewById(R.id.check);
        }
    }
}
