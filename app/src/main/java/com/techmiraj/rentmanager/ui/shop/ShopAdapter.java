package com.techmiraj.rentmanager.ui.shop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.data.entity.Shop;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.VH> {

    public interface OnClick { void onClick(Shop shop); }
    public interface OnLongClick { void onLong(Shop shop); }

    private final OnClick onClick;
    private final OnLongClick onLong;
    private final List<Shop> items = new ArrayList<>();

    public ShopAdapter(OnClick onClick, OnLongClick onLong) {
        this.onClick = onClick;
        this.onLong = onLong;
    }

    public void submit(List<Shop> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Shop s = items.get(position);
        h.title.setText(s.name);
        h.subtitle.setText(s.location == null ? "" : s.location);
        h.status.setText(s.occupied ? "Occupied" : "Available");
        UiUtils.setImage(h.img, s.photoPath);

        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(s); });
        h.itemView.setOnLongClickListener(v -> { if (onLong != null) onLong.onLong(s); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView title, subtitle, status;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            status = itemView.findViewById(R.id.status);
        }
    }
}
