package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.TooltipCompat;

import com.example.lepauzecafepos.model.CartItem;
import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.ShiftSession;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CheckoutController {
    private final Activity activity;
    private final List<CartItem> cartItems;
    private final ShiftSessionController shiftController;

    private TextView tvCustomerName;
    private View btnEditCustomer;
    private View btnDineIn;
    private View btnTakeOut;
    private ImageView ivDineIn;
    private TextView tvDineIn;
    private ImageView ivTakeOut;
    private TextView tvTakeOut;
    private View btnAddDiscount;
    private TextView tvDiscountLabel;
    private Button btnCloseOrder;
    private Button btnPlaceOrder;

    private String selectedOrderType = "Dine In";
    private double currentSubtotal = 0.0;
    private double discountRate = 0.0;
    private double fixedDiscountAmount = 0.0;

    public CheckoutController(Activity activity, List<CartItem> cartItems, ShiftSessionController shiftController) {
        this.activity = activity;
        this.cartItems = cartItems;
        this.shiftController = shiftController;
    }

    public void bindControls(View parentView) {
        tvCustomerName = parentView.findViewById(R.id.tv_customer_name);
        btnEditCustomer = parentView.findViewById(R.id.btn_edit_customer);

        btnDineIn = parentView.findViewById(R.id.btn_dine_in);
        btnTakeOut = parentView.findViewById(R.id.btn_take_out);
        ivDineIn = parentView.findViewById(R.id.iv_dine_in);
        tvDineIn = parentView.findViewById(R.id.tv_dine_in);
        ivTakeOut = parentView.findViewById(R.id.iv_take_out);
        tvTakeOut = parentView.findViewById(R.id.tv_take_out);

        btnAddDiscount = parentView.findViewById(R.id.btn_add_discount);
        tvDiscountLabel = parentView.findViewById(R.id.tv_discount_label);

        btnCloseOrder = parentView.findViewById(R.id.btn_close_order);
        btnPlaceOrder = parentView.findViewById(R.id.btn_place_order);

        View.OnClickListener customerEditListener = v -> showEditCustomerDialog();

        if (tvCustomerName != null) {
            TooltipCompat.setTooltipText(tvCustomerName, "Edit Customer Name");
            tvCustomerName.setOnClickListener(customerEditListener);
        }

        if (btnEditCustomer != null) {
            TooltipCompat.setTooltipText(btnEditCustomer, "Edit Customer Name");
            btnEditCustomer.setOnClickListener(customerEditListener);
        }

        if (btnDineIn != null) {
            btnDineIn.setOnClickListener(v -> setOrderTypeSelection("Dine In"));
        }

        if (btnTakeOut != null) {
            btnTakeOut.setOnClickListener(v -> setOrderTypeSelection("Take Out"));
        }
        setOrderTypeSelection(selectedOrderType);

        if (btnAddDiscount != null) {
            TooltipCompat.setTooltipText(btnAddDiscount, "Add discount");
            btnAddDiscount.setOnClickListener(v -> showDiscountDialog());
        }

        if (btnCloseOrder != null) {
            TooltipCompat.setTooltipText(btnCloseOrder, "Cancel Order");
            btnCloseOrder.setOnClickListener(v -> {
                cartItems.clear();
                currentSubtotal = 0.0;
                discountRate = 0.0;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) {
                    tvDiscountLabel.setText("Add discount");
                }
                refreshOrderTotals();
                Toast.makeText(activity, "Order cancelled", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnPlaceOrder != null) {
            TooltipCompat.setTooltipText(btnPlaceOrder, "Place Order");
            btnPlaceOrder.setOnClickListener(v -> handlePlaceOrderClick());
        }

        refreshOrderTotals();
    }

    private void setOrderTypeSelection(String type) {
        selectedOrderType = type;
        boolean isDineIn = "Dine In".equalsIgnoreCase(type);

        int activeGreen = Color.parseColor("#0F7648");
        int inactiveGray = Color.parseColor("#4B5563");

        if (btnDineIn != null) {
            btnDineIn.setBackgroundResource(isDineIn ? R.drawable.bg_segmented_tab_active : android.R.color.transparent);
        }
        if (ivDineIn != null) {
            ivDineIn.setColorFilter(isDineIn ? activeGreen : inactiveGray);
        }
        if (tvDineIn != null) {
            tvDineIn.setTextColor(isDineIn ? activeGreen : inactiveGray);
        }

        if (btnTakeOut != null) {
            btnTakeOut.setBackgroundResource(!isDineIn ? R.drawable.bg_segmented_tab_active : android.R.color.transparent);
        }
        if (ivTakeOut != null) {
            ivTakeOut.setColorFilter(!isDineIn ? activeGreen : inactiveGray);
        }
        if (tvTakeOut != null) {
            tvTakeOut.setTextColor(!isDineIn ? activeGreen : inactiveGray);
        }
    }

    public double getDiscountedTotal() {
        double afterPercent = currentSubtotal * (1.0 - discountRate);
        return Math.max(0.0, afterPercent - fixedDiscountAmount);
    }

    public void refreshOrderTotals() {
        TextView tvSubtotal = activity.findViewById(R.id.tv_subtotal_amount);
        TextView tvTotal = activity.findViewById(R.id.tv_total_amount);

        if (tvSubtotal != null) {
            tvSubtotal.setText(formatPeso(currentSubtotal));
        }
        if (tvTotal != null) {
            tvTotal.setText(formatPeso(getDiscountedTotal()));
        }
    }

    private void showEditCustomerDialog() {
        if (tvCustomerName == null) return;

        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_edit_customer, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etName = dialogView.findViewById(R.id.et_dialog_customer_name);
        if (etName != null) {
            etName.setText(tvCustomerName.getText().toString());
            etName.setSelection(etName.getText().length());
            etName.requestFocus();
            etName.post(() -> {
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(etName, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }

        View btnCancel = dialogView.findViewById(R.id.btn_dialog_customer_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        View btnSave = dialogView.findViewById(R.id.btn_dialog_customer_save);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String newName = etName != null ? etName.getText().toString().trim() : "";
                if (!newName.isEmpty()) {
                    tvCustomerName.setText(newName);
                    Toast.makeText(activity, "Customer updated to " + newName, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void showDiscountDialog() {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_discount, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        MaterialButton btnNone = dialogView.findViewById(R.id.btn_discount_none);
        MaterialButton btn10 = dialogView.findViewById(R.id.btn_discount_10);
        MaterialButton btn20 = dialogView.findViewById(R.id.btn_discount_20);
        EditText etCustomPeso = dialogView.findViewById(R.id.et_custom_discount_peso);

        int initialPreset = -1;
        if (fixedDiscountAmount <= 0.0) {
            if (Math.abs(discountRate - 0.0) < 0.0001) initialPreset = 0;
            else if (Math.abs(discountRate - 0.10) < 0.0001) initialPreset = 1;
            else if (Math.abs(discountRate - 0.20) < 0.0001) initialPreset = 2;
        }
        final int[] selectedPreset = {initialPreset};
        styleDiscountPresetButtons(btnNone, btn10, btn20, selectedPreset[0]);

        if (btnNone != null) {
            btnNone.setOnClickListener(v -> {
                selectedPreset[0] = 0;
                if (etCustomPeso != null) etCustomPeso.setText("");
                styleDiscountPresetButtons(btnNone, btn10, btn20, selectedPreset[0]);
                discountRate = 0.0;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) tvDiscountLabel.setText("Add discount");
                refreshOrderTotals();
                dialog.dismiss();
            });
        }

        if (btn10 != null) {
            btn10.setOnClickListener(v -> {
                selectedPreset[0] = 1;
                if (etCustomPeso != null) etCustomPeso.setText("");
                styleDiscountPresetButtons(btnNone, btn10, btn20, selectedPreset[0]);
                discountRate = 0.10;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) tvDiscountLabel.setText("10% Discount");
                refreshOrderTotals();
                dialog.dismiss();
            });
        }

        if (btn20 != null) {
            btn20.setOnClickListener(v -> {
                selectedPreset[0] = 2;
                if (etCustomPeso != null) etCustomPeso.setText("");
                styleDiscountPresetButtons(btnNone, btn10, btn20, selectedPreset[0]);
                discountRate = 0.20;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) tvDiscountLabel.setText("20% Discount (PWD/Senior)");
                refreshOrderTotals();
                dialog.dismiss();
            });
        }

        if (etCustomPeso != null) {
            etCustomPeso.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (!s.toString().trim().isEmpty()) {
                        selectedPreset[0] = -1;
                        styleDiscountPresetButtons(btnNone, btn10, btn20, selectedPreset[0]);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) { }
            });
        }

        View btnCancel = dialogView.findViewById(R.id.btn_cancel_discount);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        View btnApply = dialogView.findViewById(R.id.btn_apply_discount);
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                String raw = etCustomPeso != null ? etCustomPeso.getText().toString().trim() : "";
                if (!raw.isEmpty()) {
                    try {
                        double pesoOff = Math.max(0.0, Double.parseDouble(raw));
                        discountRate = 0.0;
                        fixedDiscountAmount = pesoOff;
                        if (tvDiscountLabel != null) {
                            tvDiscountLabel.setText(pesoOff > 0
                                    ? "Discount (-" + formatPeso(pesoOff) + ")"
                                    : "Add discount");
                        }
                        refreshOrderTotals();
                    } catch (NumberFormatException ignored) {
                    }
                }
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void styleDiscountPresetButtons(MaterialButton btnNone,
                                            MaterialButton btn10,
                                            MaterialButton btn20,
                                            int selectedPreset) {
        int activeGreen = Color.parseColor("#0F7648");
        int softGreenFill = Color.parseColor("#ECFDF5");
        int neutralText = Color.parseColor("#374151");
        int neutralStroke = Color.parseColor("#D1D5DB");
        int transparent = Color.TRANSPARENT;

        MaterialButton[] buttons = new MaterialButton[]{btnNone, btn10, btn20};
        for (int i = 0; i < buttons.length; i++) {
            MaterialButton btn = buttons[i];
            if (btn == null) continue;
            boolean isSelected = (i == selectedPreset);
            btn.setTextColor(isSelected ? activeGreen : neutralText);
            btn.setStrokeColor(ColorStateList.valueOf(isSelected ? activeGreen : neutralStroke));
            btn.setBackgroundTintList(ColorStateList.valueOf(isSelected ? softGreenFill : transparent));
        }
    }

    private void handlePlaceOrderClick() {
        if (cartItems.isEmpty() || getDiscountedTotal() <= 0.0) {
            new AlertDialog.Builder(activity)
                    .setTitle("No orders yet")
                    .setMessage("There are no items in the current order. Add items from the catalog before placing an order.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        showPaymentDialog();
    }

    private void showPaymentDialog() {
        double orderTotal = getDiscountedTotal();

        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_pos_payment, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnClosePayment = dialogView.findViewById(R.id.btn_close_payment_dialog);
        if (btnClosePayment != null) {
            btnClosePayment.setOnClickListener(v -> dialog.dismiss());
        }

        TextView tvTotal = dialogView.findViewById(R.id.tv_payment_total);
        if (tvTotal != null) {
            tvTotal.setText(formatPeso(orderTotal));
        }

        EditText etCashReceived = dialogView.findViewById(R.id.et_cash_received);
        TextView tvChange = dialogView.findViewById(R.id.tv_payment_change);

        final String[] dialogOrderType = {selectedOrderType};
        View btnDineInModal = dialogView.findViewById(R.id.btn_payment_dine_in);
        View btnTakeOutModal = dialogView.findViewById(R.id.btn_payment_take_out);
        ImageView ivDineInModal = dialogView.findViewById(R.id.iv_payment_dine_in);
        TextView tvDineInModal = dialogView.findViewById(R.id.tv_payment_dine_in);
        ImageView ivTakeOutModal = dialogView.findViewById(R.id.iv_payment_take_out);
        TextView tvTakeOutModal = dialogView.findViewById(R.id.tv_payment_take_out);

        Runnable syncModalOrderType = () -> {
            boolean isDineIn = "Dine In".equalsIgnoreCase(dialogOrderType[0]);
            int activeGreen = Color.parseColor("#0F7648");
            int inactiveGray = Color.parseColor("#4B5563");

            if (btnDineInModal != null) {
                btnDineInModal.setBackgroundResource(isDineIn ? R.drawable.bg_segmented_tab_active : android.R.color.transparent);
            }
            if (ivDineInModal != null) {
                ivDineInModal.setColorFilter(isDineIn ? activeGreen : inactiveGray);
            }
            if (tvDineInModal != null) {
                tvDineInModal.setTextColor(isDineIn ? activeGreen : inactiveGray);
            }

            if (btnTakeOutModal != null) {
                btnTakeOutModal.setBackgroundResource(!isDineIn ? R.drawable.bg_segmented_tab_active : android.R.color.transparent);
            }
            if (ivTakeOutModal != null) {
                ivTakeOutModal.setColorFilter(!isDineIn ? activeGreen : inactiveGray);
            }
            if (tvTakeOutModal != null) {
                tvTakeOutModal.setTextColor(!isDineIn ? activeGreen : inactiveGray);
            }
        };
        syncModalOrderType.run();

        if (btnDineInModal != null) {
            btnDineInModal.setOnClickListener(v -> {
                dialogOrderType[0] = "Dine In";
                setOrderTypeSelection("Dine In");
                syncModalOrderType.run();
            });
        }

        if (btnTakeOutModal != null) {
            btnTakeOutModal.setOnClickListener(v -> {
                dialogOrderType[0] = "Take Out";
                setOrderTypeSelection("Take Out");
                syncModalOrderType.run();
            });
        }

        Runnable updateChangeLabel = () -> {
            if (tvChange == null || etCashReceived == null) return;
            String raw = etCashReceived.getText().toString().trim();
            double received = 0.0;
            if (!raw.isEmpty()) {
                try {
                    received = Double.parseDouble(raw);
                } catch (NumberFormatException ignored) {
                }
            }
            double change = Math.max(0.0, received - orderTotal);
            tvChange.setText("Change: " + formatPeso(change));
        };

        if (etCashReceived != null) {
            etCashReceived.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    updateChangeLabel.run();
                }

                @Override
                public void afterTextChanged(Editable s) { }
            });
        }

        View btnCash100 = dialogView.findViewById(R.id.btn_cash_100);
        if (btnCash100 != null && etCashReceived != null) {
            btnCash100.setOnClickListener(v -> etCashReceived.setText("100.00"));
        }

        View btnCash500 = dialogView.findViewById(R.id.btn_cash_500);
        if (btnCash500 != null && etCashReceived != null) {
            btnCash500.setOnClickListener(v -> etCashReceived.setText("500.00"));
        }

        View btnCash1000 = dialogView.findViewById(R.id.btn_cash_1000);
        if (btnCash1000 != null && etCashReceived != null) {
            btnCash1000.setOnClickListener(v -> etCashReceived.setText("1000.00"));
        }

        View btnExact = dialogView.findViewById(R.id.btn_exact_payment);
        if (btnExact != null && etCashReceived != null) {
            btnExact.setOnClickListener(v ->
                    etCashReceived.setText(String.format(Locale.US, "%.2f", orderTotal)));
        }

        View btnConfirm = dialogView.findViewById(R.id.btn_confirm_payment);
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                String raw = etCashReceived != null ? etCashReceived.getText().toString().trim() : "";
                double received = 0.0;
                if (!raw.isEmpty()) {
                    try {
                        received = Double.parseDouble(raw);
                    } catch (NumberFormatException ignored) {
                    }
                }

                if (received < orderTotal) {
                    Toast.makeText(activity, "Cash received is less than Total.", Toast.LENGTH_SHORT).show();
                    return;
                }

                double change = received - orderTotal;
                ShiftSession shift = shiftController.getCurrentShift();
                if (shift != null && shift.isActive) {
                    shift.recordSale(orderTotal, true);
                    shiftController.refreshShiftPill();
                }

                String orderId = "#" + OrderSequenceManager.getNextOrderId(activity);
                String customerName = tvCustomerName != null ? tvCustomerName.getText().toString().trim() : "Walk-in";
                Order newOrder = Order.fromCart(orderId, customerName, dialogOrderType[0], "Cash", cartItems);
                PosStorageManager.getInstance().addOrder(newOrder);

                cartItems.clear();
                currentSubtotal = 0.0;
                discountRate = 0.0;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) {
                    tvDiscountLabel.setText("Add discount");
                }
                refreshOrderTotals();

                dialog.dismiss();
                Toast.makeText(activity, "Payment confirmed · Order " + orderId + " · Change: " + formatPeso(change), Toast.LENGTH_LONG).show();
            });
        }

        dialog.show();
    }

    private String formatPeso(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return "₱" + formatter.format(amount);
    }
}
