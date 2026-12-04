package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class AdminShiftPopupController {

    public AdminShiftPopupController(Activity activity) {
    }

    public void checkShiftAndLogout(Activity currentActivity) {
        if (PosStorageManager.getInstance().hasActiveShift()) {
            View dialogView = LayoutInflater.from(currentActivity).inflate(R.layout.dialog_pos_end_shift_logout, null);
            AlertDialog dialog = new AlertDialog.Builder(currentActivity)
                    .setView(dialogView)
                    .create();

            View btnCancel = dialogView.findViewById(R.id.btn_dialog_logout_cancel);
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> dialog.dismiss());
            }

            View btnContinue = dialogView.findViewById(R.id.btn_dialog_logout_continue);
            if (btnContinue != null) {
                btnContinue.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (PosStorageManager.getInstance().getActiveShift() != null) {
                        PosStorageManager.getInstance().getActiveShift().isActive = false;
                    }
                    Toast.makeText(currentActivity, "Shift ended. Logging out...", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(currentActivity, LoginActivity.class);
                    currentActivity.startActivity(intent);
                    currentActivity.finish();
                });
            }

            dialog.show();
        } else {
            Intent intent = new Intent(currentActivity, LoginActivity.class);
            currentActivity.startActivity(intent);
            currentActivity.finish();
        }
    }
}
