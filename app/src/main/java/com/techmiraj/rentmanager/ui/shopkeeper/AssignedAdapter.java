package com.techmiraj.rentmanager.ui.shopkeeper;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.techmiraj.rentmanager.R;
import com.techmiraj.rentmanager.core.CurrencyUtils;
import com.techmiraj.rentmanager.data.model.AssignedShopItem;

import java.util.ArrayList;
import java.util.List;

public class AssignedAdapter extends RecyclerView.Adapter<AssignedAdapter.VH> {

    public interface OnRelease { void onRelease(long assignmentId, boolean securityReturned); }

    private final List<AssignedShopItem> items = new ArrayList<>();
    private final OnRelease onRelease;

    public AssignedAdapter(OnRelease onRelease) {
        this.onRelease = onRelease;
    }

    public void submit(List<AssignedShopItem> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assigned_shop, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AssignedShopItem it = items.get(position);
        h.title.setText(it.shopName);
        h.subtitle.setText(it.shopLocation == null ? "" : it.shopLocation);
        h.securityInfo.setText("Security: Paid " + CurrencyUtils.bdt(it.securityPaidAmount) + " | Returned: " + (it.securityReturned ? "Yes" : "No"));

        h.btnRelease.setOnClickListener(v -> showReleaseDialog(h.itemView.getContext(), it));
    }

    private void showReleaseDialog(Context ctx, AssignedShopItem it) {
        final boolean[] returned = new boolean[]{ false };
        new AlertDialog.Builder(ctx)
                .setTitle("Release Shop")
                .setMessage("Did you return the security money?")
                .setPositiveButton("Returned", (d, which) -> {
                    returned[0] = true;
                    if (onRelease != null) onRelease.onRelease(it.assignmentId, true);
                })
                .setNegativeButton("Not returned", (d, which) -> {
                    if (onRelease != null) onRelease.onRelease(it.assignmentId, false);
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle, securityInfo;
        MaterialButton btnRelease;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            securityInfo = itemView.findViewById(R.id.securityInfo);
            btnRelease = itemView.findViewById(R.id.btnRelease);
        }
    }
}
