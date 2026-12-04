package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.InputType;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.TooltipCompat;

import com.example.lepauzecafepos.model.CashMovement;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.example.lepauzecafepos.model.ShiftSession;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ShiftSessionController {
    private final Activity activity;
    private ShiftSession currentShift;
    private PopupWindow shiftPopupWindow;

    private View pillShiftStatus;
    private ImageView ivShiftIndicator;
    private TextView tvShiftStatus;
    private TextView tvShiftDetails;
    private TextView tvDrawerCashierShift;

    private String cashierName;
    private String cashierRole;

    public interface OnMovementConfirmed {
        void onConfirmed(double amount, String reason);
    }

    public ShiftSessionController(Activity activity, String cashierName, String cashierRole) {
        this.activity = activity;
        this.cashierName = cashierName;
        this.cashierRole = cashierRole;

        ShiftSession activeFromStorage = PosStorageManager.getInstance().getActiveShift();
        if (activeFromStorage != null && activeFromStorage.isActive) {
            this.currentShift = activeFromStorage;
        } else {
            this.currentShift = createDemoShiftForUser(cashierName, cashierRole);
            PosStorageManager.getInstance().setActiveShift(currentShift);
        }
    }

    public void bindToolbarViews(View parentView, TextView tvDrawerShift) {
        this.tvDrawerCashierShift = tvDrawerShift;
        pillShiftStatus = parentView.findViewById(R.id.pill_shift_status);
        ivShiftIndicator = parentView.findViewById(R.id.iv_shift_indicator);
        tvShiftStatus = parentView.findViewById(R.id.tv_shift_status);
        tvShiftDetails = parentView.findViewById(R.id.tv_shift_details);

        if (pillShiftStatus != null) {
            TooltipCompat.setTooltipText(pillShiftStatus, "Shift details");
            pillShiftStatus.setOnClickListener(this::toggleShiftPopover);
        }
        refreshShiftPill();
    }

    public ShiftSession getCurrentShift() {
        return currentShift;
    }

    public void setCurrentShift(ShiftSession shift) {
        this.currentShift = shift;
        PosStorageManager.getInstance().setActiveShift(shift);
        refreshShiftPill();
    }

    public void dismissPopup() {
        if (shiftPopupWindow != null && shiftPopupWindow.isShowing()) {
            shiftPopupWindow.dismiss();
        }
    }

    private ShiftSession createDemoShiftForUser(String name, String role) {
        long now = System.currentTimeMillis();
        long startedAt = now - (2 * 60 * 60 * 1000L);
        ShiftSession session = new ShiftSession(name, role, true, startedAt, 0.00);
        session.currentSales = 7376.50;
        session.transactionCount = 23;
        session.cashSales = 4253.00;
        return session;
    }

    public void refreshShiftPill() {
        if (tvShiftStatus == null || tvShiftDetails == null) return;

        if (currentShift != null && currentShift.isActive) {
            tvShiftStatus.setText("Shift active");
            tvShiftStatus.setTextColor(Color.parseColor("#0F7648"));
            if (ivShiftIndicator != null) {
                ivShiftIndicator.setImageResource(R.drawable.ic_shift_active_dot);
            }
            String details = "Started " + formatStartTime(currentShift.startedAtMillis)
                    + " · Opening cash " + formatPeso(currentShift.openingCash);
            tvShiftDetails.setText(details);
        } else {
            tvShiftStatus.setText("No active shift");
            tvShiftStatus.setTextColor(Color.parseColor("#6B7280"));
            tvShiftDetails.setText("Tap to start a shift");
        }

        if (tvDrawerCashierShift != null) {
            if (currentShift != null && currentShift.isActive) {
                tvDrawerCashierShift.setText(cashierRole + " · Since " + formatStartTime(currentShift.startedAtMillis));
            } else {
                tvDrawerCashierShift.setText(cashierRole + " · Shift closed");
            }
        }
    }

    private void toggleShiftPopover(View anchorPill) {
        if (currentShift == null || !currentShift.isActive) {
            showStartShiftDialog();
            return;
        }

        if (shiftPopupWindow != null && shiftPopupWindow.isShowing()) {
            shiftPopupWindow.dismiss();
            return;
        }

        View popupView = LayoutInflater.from(activity).inflate(R.layout.popup_pos_shift_details, null);
        bindShiftPopup(popupView, currentShift);

        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 310, activity.getResources().getDisplayMetrics());

        shiftPopupWindow = new PopupWindow(
                popupView,
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        shiftPopupWindow.setElevation(16f);

        ImageView chevron = anchorPill.findViewById(R.id.iv_shift_chevron);
        if (chevron != null) {
            chevron.animate().rotation(90f).setDuration(150).start();
        }

        shiftPopupWindow.setOnDismissListener(() -> {
            if (chevron != null) {
                chevron.animate().rotation(0f).setDuration(150).start();
            }
        });

        popupView.findViewById(R.id.btn_popup_cash_in).setOnClickListener(v -> {
            showCustomCashMovementDialog("Cash In", (amount, reason) -> {
                currentShift.cashIn += amount;
                PosStorageManager.getInstance().addCashMovement(new CashMovement(
                        String.valueOf(System.currentTimeMillis()),
                        "Cash in",
                        amount,
                        reason,
                        System.currentTimeMillis(),
                        cashierName
                ));
                bindShiftPopup(popupView, currentShift);
                refreshShiftPill();
                Toast.makeText(activity, "Added " + formatPeso(amount) + " Cash In (" + reason + ")", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_cash_out).setOnClickListener(v -> {
            showCustomCashMovementDialog("Cash Out", (amount, reason) -> {
                currentShift.cashOut += amount;
                PosStorageManager.getInstance().addCashMovement(new CashMovement(
                        String.valueOf(System.currentTimeMillis()),
                        "Cash out",
                        amount,
                        reason,
                        System.currentTimeMillis(),
                        cashierName
                ));
                bindShiftPopup(popupView, currentShift);
                refreshShiftPill();
                Toast.makeText(activity, "Recorded " + formatPeso(amount) + " Cash Out (" + reason + ")", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_add_expense).setOnClickListener(v -> {
            showCustomCashMovementDialog("Add Expense", (amount, reason) -> {
                currentShift.expenses += amount;
                PosStorageManager.getInstance().addExpense(new PosExpenseRecord(
                        String.valueOf(System.currentTimeMillis()),
                        reason,
                        "General",
                        amount,
                        System.currentTimeMillis(),
                        cashierName,
                        reason
                ));
                bindShiftPopup(popupView, currentShift);
                refreshShiftPill();
                Toast.makeText(activity, "Added " + formatPeso(amount) + " Expense (" + reason + ")", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_end_shift).setOnClickListener(v -> {
            shiftPopupWindow.dismiss();
            BaristaShiftFlowController flowController = new BaristaShiftFlowController(activity, cashierName, cashierRole);
            flowController.showFullScreenShiftDetailsScreen(currentShift);
        });

        int yOffsetPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8, activity.getResources().getDisplayMetrics());
        shiftPopupWindow.showAsDropDown(anchorPill, 0, yOffsetPx);
    }

    private void showCustomCashMovementDialog(String movementType, OnMovementConfirmed callback) {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_cash_movement, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvTitle = dialogView.findViewById(R.id.tv_dialog_movement_title);
        if (tvTitle != null) tvTitle.setText(movementType);

        EditText etAmount = dialogView.findViewById(R.id.et_movement_amount);
        EditText etReason = dialogView.findViewById(R.id.et_movement_reason);
        TextView tvError = dialogView.findViewById(R.id.tv_movement_error);

        View btnCancel = dialogView.findViewById(R.id.btn_cancel_movement);
        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());

        MaterialButton btnSave = dialogView.findViewById(R.id.btn_save_movement);
        if (btnSave != null) {
            if ("Expense".equalsIgnoreCase(movementType) || "Add Expense".equalsIgnoreCase(movementType) || "Cash Out".equalsIgnoreCase(movementType)) {
                btnSave.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#C85A2B")));
            }
            btnSave.setOnClickListener(v -> {
                String rawAmount = etAmount != null ? etAmount.getText().toString().trim() : "";
                String reason = etReason != null ? etReason.getText().toString().trim() : "";

                double amount = 0.0;
                try {
                    amount = Double.parseDouble(rawAmount);
                } catch (NumberFormatException ignored) {}

                if (amount <= 0.0 || reason.isEmpty()) {
                    if (tvError != null) {
                        tvError.setText("Valid amount (> ₱0.00) and reason are required.");
                        tvError.setVisibility(View.VISIBLE);
                    }
                    return;
                }

                callback.onConfirmed(amount, reason);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void bindShiftPopup(View popupView, ShiftSession shift) {
        TextView tvName = popupView.findViewById(R.id.tv_popup_cashier_name);
        if (tvName != null) tvName.setText(shift.cashierName != null ? shift.cashierName : cashierName);

        TextView tvRole = popupView.findViewById(R.id.tv_popup_cashier_role);
        if (tvRole != null) tvRole.setText(shift.cashierRole != null ? shift.cashierRole : cashierRole);

        TextView tvStatus = popupView.findViewById(R.id.tv_popup_status);
        if (tvStatus != null) {
            tvStatus.setText(shift.isActive ? "Active" : "Closed");
            tvStatus.setTextColor(Color.parseColor(shift.isActive ? "#0F7648" : "#C85A2B"));
        }

        View dotStatus = popupView.findViewById(R.id.view_popup_status_dot);
        if (dotStatus != null) {
            dotStatus.setBackgroundResource(shift.isActive ? R.drawable.ic_shift_active_dot : android.R.color.darker_gray);
        }

        TextView tvStarted = popupView.findViewById(R.id.tv_popup_started);
        if (tvStarted != null) tvStarted.setText(formatStartTime(shift.startedAtMillis));

        TextView tvDuration = popupView.findViewById(R.id.tv_popup_duration);
        if (tvDuration != null) tvDuration.setText(formatDuration(shift.startedAtMillis));

        TextView tvOpening = popupView.findViewById(R.id.tv_popup_opening_cash);
        if (tvOpening != null) tvOpening.setText(formatPeso(shift.openingCash));

        TextView tvSales = popupView.findViewById(R.id.tv_popup_current_sales);
        if (tvSales != null) tvSales.setText(formatPeso(shift.currentSales));

        TextView tvTx = popupView.findViewById(R.id.tv_popup_transactions);
        if (tvTx != null) tvTx.setText(String.valueOf(shift.transactionCount));

        TextView tvCashSales = popupView.findViewById(R.id.tv_popup_cash_sales);
        if (tvCashSales != null) tvCashSales.setText(formatPeso(shift.cashSales));

        TextView tvCashIn = popupView.findViewById(R.id.tv_popup_cash_in);
        if (tvCashIn != null) tvCashIn.setText(formatPeso(shift.cashIn));

        TextView tvCashOut = popupView.findViewById(R.id.tv_popup_cash_out);
        if (tvCashOut != null) tvCashOut.setText(formatPeso(shift.cashOut));

        TextView tvExpenses = popupView.findViewById(R.id.tv_popup_expenses);
        if (tvExpenses != null) {
            tvExpenses.setText(formatPeso(shift.expenses));
            if (shift.expenses > 0) {
                tvExpenses.setTextColor(Color.parseColor("#C85A2B"));
            }
        }

        TextView tvExpected = popupView.findViewById(R.id.tv_popup_expected_cash);
        if (tvExpected != null) tvExpected.setText(formatPeso(shift.getExpectedCashInDrawer()));
    }

    private void showStartShiftDialog() {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("0.00");

        new AlertDialog.Builder(activity)
                .setTitle("Start New Shift")
                .setMessage("Enter opening cash amount (₱)")
                .setView(input)
                .setPositiveButton("Start Shift", (dialog, which) -> {
                    double opening = 0.0;
                    String raw = input.getText().toString().trim();
                    if (!raw.isEmpty()) {
                        try {
                            opening = Double.parseDouble(raw);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    currentShift = new ShiftSession(
                            cashierName,
                            cashierRole,
                            true,
                            System.currentTimeMillis(),
                            opening
                    );
                    PosStorageManager.getInstance().setActiveShift(currentShift);
                    refreshShiftPill();
                })
                .setNegativeButton("Cancel", null)
                .show();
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
