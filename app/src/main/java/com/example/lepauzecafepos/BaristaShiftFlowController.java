package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.lepauzecafepos.model.ShiftSession;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BaristaShiftFlowController {
    private final Activity activity;
    private final String cashierName;
    private final String cashierRole;
    private ShiftSession activeShift;
    private boolean shiftStarted = false;

    public BaristaShiftFlowController(Activity activity, String cashierName, String cashierRole) {
        this.activity = activity;
        this.cashierName = cashierName;
        this.cashierRole = cashierRole;
        // Start without an active shift so Barista must start shift first
        this.activeShift = new ShiftSession(cashierName, cashierRole, false, System.currentTimeMillis(), 0.00);
    }

    public ShiftSession getActiveShift() {
        return activeShift;
    }

    public boolean isShiftStarted() {
        return shiftStarted && activeShift != null && activeShift.isActive;
    }

    public void checkAndPromptStartShift(ViewGroup rootContainer, Runnable onShiftStarted) {
        if (shiftStarted && activeShift != null && activeShift.isActive) {
            return;
        }

        if (rootContainer == null) return;

        View startShiftOverlay = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_start_shift, rootContainer, false);
        EditText etOpeningCash = startShiftOverlay.findViewById(R.id.et_opening_cash);
        View btnConfirm = startShiftOverlay.findViewById(R.id.btn_confirm_start_shift);

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                double opening = 0.0;
                if (etOpeningCash != null) {
                    String raw = etOpeningCash.getText().toString().trim();
                    if (!raw.isEmpty()) {
                        try {
                            opening = Math.max(0.0, Double.parseDouble(raw));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }

                activeShift = new ShiftSession(cashierName, cashierRole, true, System.currentTimeMillis(), opening);
                shiftStarted = true;
                try {
                    rootContainer.removeView(startShiftOverlay);
                } catch (Exception ignored) {
                }
                Toast.makeText(activity, "Shift started successfully!", Toast.LENGTH_SHORT).show();
                if (onShiftStarted != null) {
                    onShiftStarted.run();
                }
            });
        }

        rootContainer.addView(startShiftOverlay);
    }

    public void handleLogout(Runnable onFinish) {
        if (shiftStarted && activeShift != null && activeShift.isActive) {
            View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_end_shift_logout, null);
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setView(dialogView)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            View btnCancel = dialogView.findViewById(R.id.btn_dialog_logout_cancel);
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> dialog.dismiss());
            }

            View btnContinue = dialogView.findViewById(R.id.btn_dialog_logout_continue);
            if (btnContinue != null) {
                btnContinue.setOnClickListener(v -> {
                    dialog.dismiss();
                    activeShift.isActive = false;
                    shiftStarted = false;
                    showFullScreenShiftDetailsScreen();
                });
            }
            dialog.show();
        } else {
            if (onFinish != null) onFinish.run();
        }
    }

    public void handleSwitchAccount() {
        if (shiftStarted && activeShift != null && activeShift.isActive) {
            View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_end_shift_switch_account, null);
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setView(dialogView)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            View btnCancel = dialogView.findViewById(R.id.btn_dialog_switch_cancel);
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> dialog.dismiss());
            }

            View btnContinue = dialogView.findViewById(R.id.btn_dialog_switch_continue);
            if (btnContinue != null) {
                btnContinue.setOnClickListener(v -> {
                    dialog.dismiss();
                    activeShift.isActive = false;
                    shiftStarted = false;
                    showFullScreenShiftDetailsScreen();
                });
            }
            dialog.show();
        } else {
            Intent intent = new Intent(activity, LoginActivity.class);
            activity.startActivity(intent);
            activity.finish();
        }
    }

    private void showFullScreenShiftDetailsScreen() {
        activity.setContentView(R.layout.view_pos_shift_details_screen);

        ((TextView) activity.findViewById(R.id.tv_popup_cashier_name)).setText(activeShift.cashierName);
        ((TextView) activity.findViewById(R.id.tv_popup_cashier_role)).setText(activeShift.cashierRole);

        TextView tvStatus = activity.findViewById(R.id.tv_popup_status);
        tvStatus.setText("Closed");
        tvStatus.setTextColor(Color.parseColor("#6B7280"));

        ((TextView) activity.findViewById(R.id.tv_popup_started))
                .setText(formatStartTime(activeShift.startedAtMillis));
        ((TextView) activity.findViewById(R.id.tv_popup_duration))
                .setText(formatDuration(activeShift.startedAtMillis));
        ((TextView) activity.findViewById(R.id.tv_popup_opening_cash))
                .setText(formatPeso(activeShift.openingCash));
        ((TextView) activity.findViewById(R.id.tv_popup_current_sales))
                .setText(formatPeso(activeShift.currentSales));
        ((TextView) activity.findViewById(R.id.tv_popup_transactions))
                .setText(String.valueOf(activeShift.transactionCount));
        ((TextView) activity.findViewById(R.id.tv_popup_cash_sales))
                .setText(formatPeso(activeShift.cashSales));
        ((TextView) activity.findViewById(R.id.tv_popup_cash_in))
                .setText(formatPeso(activeShift.cashIn));
        ((TextView) activity.findViewById(R.id.tv_popup_cash_out))
                .setText(formatPeso(activeShift.cashOut));
        ((TextView) activity.findViewById(R.id.tv_popup_expenses))
                .setText(formatPeso(activeShift.expenses));
        ((TextView) activity.findViewById(R.id.tv_popup_expected_cash))
                .setText(formatPeso(activeShift.getExpectedCashInDrawer()));

        View btnExit = activity.findViewById(R.id.btn_exit_shift_details);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> {
                Intent intent = new Intent(activity, LoginActivity.class);
                activity.startActivity(intent);
                activity.finish();
            });
        }
    }

    private String formatPeso(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return "₱" + formatter.format(amount);
    }

    private String formatStartTime(long startMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(new Date(startMillis));
    }

    private String formatDuration(long startMillis) {
        long elapsedMillis = Math.max(0L, System.currentTimeMillis() - startMillis);
        long totalMinutes = elapsedMillis / (60 * 1000);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return hours + "h " + minutes + "m";
    }
}
