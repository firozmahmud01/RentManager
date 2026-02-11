package com.techmiraj.rentmanager.ui.shopkeeper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.core.DateUtils;
import com.techmiraj.rentmanager.data.model.AssignedShopItem;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    private final List<AssignedShopItem> items = new ArrayList<>();

    public void submit(List<AssignedShopItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AssignedShopItem it = items.get(position);
        h.title.setText(it.shopName + (it.shopLocation == null ? "" : (" - " + it.shopLocation)));

        String from = DateUtils.formatDate(it.startDate);
        String to = (it.endDate == null) ? "Present" : DateUtils.formatDate(it.endDate);
        h.subtitle.setText("From: " + from + "  To: " + to);

        h.security.setText("Security: Paid " + CurrencyUtils.bdt(it.securityPaidAmount) + ", Returned: " + (it.securityReturned ? "Yes" : "No"));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle, security;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            security = itemView.findViewById(R.id.security);
        }
    }
}
