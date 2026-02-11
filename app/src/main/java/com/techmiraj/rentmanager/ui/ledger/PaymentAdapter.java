package com.techmiraj.rentmanager.ui.ledger;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.core.DateUtils;
import com.techmiraj.rentmanager.data.entity.Payment;

import java.util.ArrayList;
import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.VH> {

    public interface OnClick { void onClick(Payment p); }
    public interface OnLong { void onLong(Payment p); }

    private final List<Payment> items = new ArrayList<>();
    private final OnClick onClick;
    private final OnLong onLong;

    public PaymentAdapter(OnClick onClick, OnLong onLong) {
        this.onClick = onClick;
        this.onLong = onLong;
    }

    public void submit(List<Payment> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ledger_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Payment p = items.get(position);
        String title = (p.title == null || p.title.isEmpty()) ? "Payment" : p.title;
        h.title.setText(title);

        String date = DateUtils.formatDate(p.createdAt);
        h.subtitle.setText("Paid: " + CurrencyUtils.bdt(p.amount) + " | Date: " + date);

        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(p); });
        h.itemView.setOnLongClickListener(v -> { if (onLong != null) onLong.onLong(p); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
        }
    }
}
