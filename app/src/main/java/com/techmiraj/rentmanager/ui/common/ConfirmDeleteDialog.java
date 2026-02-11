package com.techmiraj.rentmanager.ui.common;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import com.techmiraj.rentmanager.R;

public class ConfirmDeleteDialog {

    public interface OnConfirm {
        void onConfirmed();
    }

    public static void show(Context context, String itemName, OnConfirm onConfirm) {
        View v = LayoutInflater.from(context).inflate(R.layout.dialog_confirm_delete, null, false);
        EditText edt = v.findViewById(R.id.edtConfirm);

        new AlertDialog.Builder(context)
                .setTitle(itemName == null ? "Delete" : "Delete: " + itemName)
                .setView(v)
                .setPositiveButton("Delete", (d, which) -> {
                    String txt = edt.getText() == null ? "" : edt.getText().toString().trim();
                    if ("CONFIRM".equalsIgnoreCase(txt)) {
                        if (onConfirm != null) onConfirm.onConfirmed();
                    } else {
                        UiUtils.toast(context, "Type CONFIRM to delete.");
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
