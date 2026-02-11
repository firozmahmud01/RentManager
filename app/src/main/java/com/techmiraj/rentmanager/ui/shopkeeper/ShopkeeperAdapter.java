package com.techmiraj.rentmanager.ui.shopkeeper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.model.ShopkeeperWithTotals;
import com.techmiraj.rentmanager.ui.common.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class ShopkeeperAdapter extends RecyclerView.Adapter<ShopkeeperAdapter.VH> {

    public interface OnClick { void onClick(ShopkeeperWithTotals item); }
    public interface OnLong { void onLong(ShopkeeperWithTotals item); }

    private final List<ShopkeeperWithTotals> items = new ArrayList<>();
    private final OnClick onClick;
    private final OnLong onLong;

    public ShopkeeperAdapter(OnClick onClick, OnLong onLong) {
        this.onClick = onClick;
        this.onLong = onLong;
    }

    public void submit(List<ShopkeeperWithTotals> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shopkeeper, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ShopkeeperWithTotals item = items.get(position);
        h.name.setText(item.shopkeeper.name);
        long due = item.dueTotal;
        long paid = item.paidTotal;
        h.summary.setText("Due: " + CurrencyUtils.bdt(due) + "  | Paid: " + CurrencyUtils.bdt(paid));
        UiUtils.setImage(h.img, item.shopkeeper.facePath);

        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(item); });
        h.itemView.setOnLongClickListener(v -> { if (onLong != null) onLong.onLong(item); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, summary;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img);
            name = itemView.findViewById(R.id.name);
            summary = itemView.findViewById(R.id.summary);
        }
    }
}
