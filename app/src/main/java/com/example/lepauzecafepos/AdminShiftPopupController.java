package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

public class AdminShiftPopupController {

    public AdminShiftPopupController(Activity activity) {
    }

    public void checkShiftAndLogout(Activity currentActivity) {
        if (currentActivity == null) return;

        View dialogView = LayoutInflater.from(currentActivity).inflate(R.layout.dialog_admin_logout, null);
        AlertDialog dialog = new AlertDialog.Builder(currentActivity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnClose = dialogView.findViewById(R.id.btn_close_admin_logout);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        View btnCancel = dialogView.findViewById(R.id.btn_cancel_admin_logout);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        View btnConfirm = dialogView.findViewById(R.id.btn_confirm_admin_logout);
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(currentActivity, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                currentActivity.startActivity(intent);
                currentActivity.finish();
            });
        }

        dialog.show();
    }
}
