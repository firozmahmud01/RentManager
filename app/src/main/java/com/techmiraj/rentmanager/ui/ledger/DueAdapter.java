package com.techmiraj.rentmanager.ui.ledger;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.model.DueWithPaid;

import java.util.ArrayList;
import java.util.List;

public class DueAdapter extends RecyclerView.Adapter<DueAdapter.VH> {

    public interface OnClick { void onClick(DueWithPaid item); }
    public interface OnLong { void onLong(DueWithPaid item); }

    private final List<DueWithPaid> items = new ArrayList<>();
    private final OnClick onClick,onpayclick;
    private final OnLong onLong;

    public DueAdapter(OnClick onClick, OnLong onLong,OnClick onpayclick) {
        this.onClick = onClick;
        this.onLong = onLong;
        this.onpayclick=onpayclick;

    }

    public void submit(List<DueWithPaid> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ledger_due_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        DueWithPaid d = items.get(position);
        String ym = d.due.year + "-" + String.format("%02d", d.due.month);
        String title = (d.due.title == null || d.due.title.isEmpty()) ? "Due " + ym : d.due.title;
        h.title.setText(title);

        long paid = d.paidAmount;
        long remaining = Math.max(0, d.due.amount - paid);
        h.subtitle.setText("Amount: " + CurrencyUtils.bdt(d.due.amount) + " | Paid: " + CurrencyUtils.bdt(paid) + " | Remaining: " + CurrencyUtils.bdt(remaining));

        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(d); });
        h.itemView.setOnLongClickListener(v -> { if (onLong != null) onLong.onLong(d); return true; });
        h.paybutton.setOnClickListener(v -> { if (onpayclick != null) onpayclick.onClick(d); });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        Button paybutton;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            paybutton= itemView.findViewById(R.id.item_ledger_due_pay_button);
        }
    }
}
