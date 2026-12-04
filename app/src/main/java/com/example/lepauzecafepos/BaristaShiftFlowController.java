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

        ShiftSession storedShift = PosStorageManager.getInstance().getActiveShift();
        if (storedShift != null && storedShift.isActive) {
            this.activeShift = storedShift;
            this.shiftStarted = true;
        } else {
            this.activeShift = new ShiftSession(cashierName, cashierRole, false, System.currentTimeMillis(), 0.00);
        }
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
                PosStorageManager.getInstance().setActiveShift(activeShift);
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
                    showFullScreenShiftDetailsScreen(activeShift);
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
                    showFullScreenShiftDetailsScreen(activeShift);
                });
            }
            dialog.show();
        } else {
            Intent intent = new Intent(activity, LoginActivity.class);
            activity.startActivity(intent);
            activity.finish();
        }
    }

    public void showFullScreenShiftDetailsScreen(ShiftSession shift) {
        if (shift == null) shift = activeShift;
        activity.setContentView(R.layout.view_pos_shift_details_screen);

        View btnBack = activity.findViewById(R.id.btn_back_shift_details);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(activity, MainActivity.class);
                activity.startActivity(intent);
                activity.finish();
            });
        }

        TextView tvName = activity.findViewById(R.id.tv_popup_cashier_name);
        if (tvName != null) tvName.setText(shift.cashierName != null ? shift.cashierName : cashierName);

        TextView tvRole = activity.findViewById(R.id.tv_popup_cashier_role);
        if (tvRole != null) tvRole.setText(shift.cashierRole != null ? shift.cashierRole : cashierRole);

        TextView tvStatus = activity.findViewById(R.id.tv_popup_status);
        if (tvStatus != null) {
            tvStatus.setText(shift.isActive ? "Active" : "Closed");
            tvStatus.setTextColor(Color.parseColor(shift.isActive ? "#0F7648" : "#C85A2B"));
        }

        View dotStatus = activity.findViewById(R.id.view_popup_status_dot);
        if (dotStatus != null) {
            dotStatus.setBackgroundResource(shift.isActive ? R.drawable.ic_shift_active_dot : android.R.color.darker_gray);
        }

        TextView tvStarted = activity.findViewById(R.id.tv_popup_started);
        if (tvStarted != null) tvStarted.setText(formatStartTime(shift.startedAtMillis));

        TextView tvDuration = activity.findViewById(R.id.tv_popup_duration);
        if (tvDuration != null) tvDuration.setText(formatDuration(shift.startedAtMillis));

        TextView tvOpening = activity.findViewById(R.id.tv_popup_opening_cash);
        if (tvOpening != null) tvOpening.setText(formatPeso(shift.openingCash));

        TextView tvSales = activity.findViewById(R.id.tv_popup_current_sales);
        if (tvSales != null) tvSales.setText(formatPeso(shift.currentSales));

        TextView tvTx = activity.findViewById(R.id.tv_popup_transactions);
        if (tvTx != null) tvTx.setText(String.valueOf(shift.transactionCount));

        TextView tvCashSales = activity.findViewById(R.id.tv_popup_cash_sales);
        if (tvCashSales != null) tvCashSales.setText(formatPeso(shift.cashSales));

        TextView tvCashIn = activity.findViewById(R.id.tv_popup_cash_in);
        if (tvCashIn != null) tvCashIn.setText(formatPeso(shift.cashIn));

        TextView tvCashOut = activity.findViewById(R.id.tv_popup_cash_out);
        if (tvCashOut != null) tvCashOut.setText(formatPeso(shift.cashOut));

        TextView tvExpenses = activity.findViewById(R.id.tv_popup_expenses);
        if (tvExpenses != null) {
            tvExpenses.setText(formatPeso(shift.expenses));
            if (shift.expenses > 0) {
                tvExpenses.setTextColor(Color.parseColor("#C85A2B"));
            }
        }

        TextView tvExpected = activity.findViewById(R.id.tv_popup_expected_cash);
        if (tvExpected != null) tvExpected.setText(formatPeso(shift.getExpectedCashInDrawer()));

        final ShiftSession finalShift = shift;
        View btnExit = activity.findViewById(R.id.btn_exit_shift_details);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> {
                PosStorageManager.getInstance().logClosedShift(finalShift);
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
