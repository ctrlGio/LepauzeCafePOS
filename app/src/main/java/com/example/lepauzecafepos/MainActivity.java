package com.example.lepauzecafepos;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.widget.FrameLayout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.TooltipCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.lepauzecafepos.model.ShiftSession;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private View leftMenuDrawer;
    private FrameLayout layoutCatalogContainer;

    private View checkoutSidebar;

    private ShiftSession currentShift;
    private PopupWindow shiftPopupWindow;

    private String activeCashierName = "Demo Barista";
    private String activeCashierRole = "Barista";
    private boolean isHistoryViewActive = false;

    // Toolbar views (layout_toolbar.xml)
    private View btnMenuContainer;
    private View pillShiftStatus;
    private ImageView ivShiftIndicator;
    private TextView tvShiftStatus;
    private TextView tvShiftDetails;

    // Left drawer views (layout_left_menu.xml)
    private View btnCollapseMenu;
    private View cardCashier;
    private TextView tvDrawerCashierName;
    private TextView tvDrawerCashierShift;
    private View navCashier;
    private ImageView ivNavCashier;
    private TextView tvNavCashier;
    private View navHistory;
    private ImageView ivNavHistory;
    private TextView tvNavHistory;
    private View navLogout;

    // Checkout sidebar views (layout_checkout_sidebar.xml)
    private View btnCustomerIcon;
    private TextView tvCustomerName;
    private View btnEditCustomer;
    private TextView spinnerOrderType;
    private Button btnCloseOrder;
    private Button btnPlaceOrder;

    public interface OnAmountConfirmed {
        void onConfirmed(double amount);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        leftMenuDrawer = findViewById(R.id.include_left_menu);
        layoutCatalogContainer = findViewById(R.id.layout_catalog_container);


        View rootContent = findViewById(R.id.main);
        if (rootContent != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootContent, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // 1. Read cashier info passed from LoginActivity (with safe defaults)
        String extraName = getIntent().getStringExtra(LoginActivity.EXTRA_CASHIER_NAME);
        String extraRole = getIntent().getStringExtra(LoginActivity.EXTRA_CASHIER_ROLE);
        if (extraName != null && !extraName.trim().isEmpty()) {
            activeCashierName = extraName.trim();
        }
        if (extraRole != null && !extraRole.trim().isEmpty()) {
            activeCashierRole = extraRole.trim();
        }

        // 2. Bind toolbar views (layout_toolbar.xml)
        bindToolbarViews();

        // 3. Bind left menu drawer views (layout_left_menu.xml)
        bindLeftMenuDrawer();

        // 4. Bind checkout sidebar views (layout_checkout_sidebar.xml)
        bindSidebarInteractiveControls();

        // 5. Handle hardware/gesture back press when drawer is open
        setupDrawerBackHandler();

        // 6. Initialize sample shift for the logged-in user
        currentShift = createDemoShiftForUser(activeCashierName, activeCashierRole);
        refreshShiftPill();
        refreshDrawerCashierInfo();

        showCatalogWorkspace();
    }

    private void bindToolbarViews() {
        btnMenuContainer = findViewById(R.id.btn_menu_container);
        pillShiftStatus = findViewById(R.id.pill_shift_status);
        ivShiftIndicator = findViewById(R.id.iv_shift_indicator);
        tvShiftStatus = findViewById(R.id.tv_shift_status);
        tvShiftDetails = findViewById(R.id.tv_shift_details);

        if (btnMenuContainer != null) {
            TooltipCompat.setTooltipText(btnMenuContainer, "Menu");
            btnMenuContainer.setOnClickListener(v -> toggleLeftMenuDrawer());
        }

        if (pillShiftStatus != null) {
            TooltipCompat.setTooltipText(pillShiftStatus, "Shift details");
            pillShiftStatus.setOnClickListener(this::toggleShiftPopover);
        }
    }

    private void bindLeftMenuDrawer() {
        if (leftMenuDrawer == null) return;

        btnCollapseMenu = leftMenuDrawer.findViewById(R.id.btn_collapse_menu);
        cardCashier = leftMenuDrawer.findViewById(R.id.card_cashier);
        tvDrawerCashierName = leftMenuDrawer.findViewById(R.id.tv_cashier_name);
        tvDrawerCashierShift = leftMenuDrawer.findViewById(R.id.tv_cashier_shift);

        navCashier = leftMenuDrawer.findViewById(R.id.nav_cashier);
        ivNavCashier = leftMenuDrawer.findViewById(R.id.iv_nav_cashier);
        tvNavCashier = leftMenuDrawer.findViewById(R.id.tv_nav_cashier);

        navHistory = leftMenuDrawer.findViewById(R.id.nav_history);
        ivNavHistory = leftMenuDrawer.findViewById(R.id.iv_nav_history);
        tvNavHistory = leftMenuDrawer.findViewById(R.id.tv_nav_history);

        navLogout = leftMenuDrawer.findViewById(R.id.nav_logout);

        if (btnCollapseMenu != null) {
            btnCollapseMenu.setOnClickListener(v -> closeLeftMenuDrawer());
        }

        if (cardCashier != null) {
            cardCashier.setOnClickListener(v -> switchCashier());
        }

        if (navCashier != null) {
            navCashier.setOnClickListener(v -> {
                closeLeftMenuDrawer();
                showCatalogWorkspace();
            });
        }

        if (navHistory != null) {
            navHistory.setOnClickListener(v -> {
                closeLeftMenuDrawer();
                openOrderHistoryWorkspace();
            });
        }

        if (navLogout != null) {
            navLogout.setOnClickListener(v -> switchCashier());
        }

        updateDrawerActiveState(false);
    }

    private void refreshDrawerCashierInfo() {
        if (tvDrawerCashierName != null) {
            tvDrawerCashierName.setText(activeCashierName);
        }
        if (tvDrawerCashierShift != null) {
            if (currentShift != null && currentShift.isActive) {
                tvDrawerCashierShift.setText(activeCashierRole + " · Since " + formatStartTime(currentShift.startedAtMillis));
            } else {
                tvDrawerCashierShift.setText(activeCashierRole + " · Shift closed");
            }
        }
    }

    private void updateDrawerActiveState(boolean historySelected) {
        isHistoryViewActive = historySelected;

        int activeColor = Color.parseColor("#0F7648");
        int inactiveColor = Color.parseColor("#9CA3AF");

        if (ivNavCashier != null) {
            ivNavCashier.setColorFilter(historySelected ? inactiveColor : activeColor);
        }
        if (tvNavCashier != null) {
            tvNavCashier.setTextColor(historySelected ? inactiveColor : activeColor);
        }

        if (ivNavHistory != null) {
            ivNavHistory.setColorFilter(historySelected ? activeColor : inactiveColor);
        }
        if (tvNavHistory != null) {
            tvNavHistory.setTextColor(historySelected ? activeColor : inactiveColor);
        }
    }

    private void toggleLeftMenuDrawer() {
        if (drawerLayout == null) return;

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }

    private void closeLeftMenuDrawer() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    private void setupDrawerBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return;
                }
                if (isHistoryViewActive) {
                    showCatalogWorkspace();
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    private void openOrderHistoryWorkspace() {
        updateDrawerActiveState(true);

        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.GONE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View historyView = LayoutInflater.from(this)
                .inflate(R.layout.fragment_history, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(historyView);

        EditText etHistorySearch = historyView.findViewById(R.id.et_history_search);
        ImageButton btnFilter = historyView.findViewById(R.id.btn_filter);
        RecyclerView recyclerHistoryLogs = historyView.findViewById(R.id.recycler_history_logs);
        TextView tvPageIndicator = historyView.findViewById(R.id.tv_page_indicator);

        if (recyclerHistoryLogs != null) {
            recyclerHistoryLogs.setLayoutManager(new LinearLayoutManager(this));
            // Attach your Order history RecyclerView.Adapter here
        }

        if (btnFilter != null) {
            btnFilter.setOnClickListener(v ->
                    Toast.makeText(this, "Filter options coming next", Toast.LENGTH_SHORT).show()
            );
        }

        if (tvPageIndicator != null) {
            tvPageIndicator.setText("Page 1 of 1");
        }
    }

    private void showCatalogWorkspace() {
        updateDrawerActiveState(false);

        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.VISIBLE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View catalogView = LayoutInflater.from(this)
                .inflate(R.layout.layout_product_catalog, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(catalogView);

        bindCatalogViews(catalogView);
    }

    private void bindCatalogViews(View catalogView) {
        // Look up views inside layout_product_catalog.xml using catalogView.findViewById(...)
        // Example:
        // RecyclerView rvProducts = catalogView.findViewById(R.id.recycler_products);
        // EditText etSearch = catalogView.findViewById(R.id.et_search_product);
    }

    private void switchCashier() {
        closeLeftMenuDrawer();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void bindSidebarInteractiveControls() {
        btnCustomerIcon = findViewById(R.id.btn_customer_icon);
        tvCustomerName = findViewById(R.id.tv_customer_name);
        btnEditCustomer = findViewById(R.id.btn_edit_customer);
        spinnerOrderType = findViewById(R.id.spinner_order_type);
        btnCloseOrder = findViewById(R.id.btn_close_order);
        btnPlaceOrder = findViewById(R.id.btn_place_order);

        View.OnClickListener customerEditListener = v -> showEditCustomerDialog();

        if (btnCustomerIcon != null) {
            TooltipCompat.setTooltipText(btnCustomerIcon, "Customer Info");
            btnCustomerIcon.setOnClickListener(customerEditListener);
        }

        if (tvCustomerName != null) {
            TooltipCompat.setTooltipText(tvCustomerName, "Edit Customer Name");
            tvCustomerName.setOnClickListener(customerEditListener);
        }

        if (btnEditCustomer != null) {
            TooltipCompat.setTooltipText(btnEditCustomer, "Edit Customer Name");
            btnEditCustomer.setOnClickListener(customerEditListener);
        }

        if (spinnerOrderType != null) {
            TooltipCompat.setTooltipText(spinnerOrderType, "Select Order Type");
            spinnerOrderType.setOnClickListener(v -> {
                String[] orderTypes = new String[]{"Dine In", "Take Out", "Delivery"};
                new AlertDialog.Builder(this)
                        .setTitle("Select Order Type")
                        .setItems(orderTypes, (dialog, which) -> spinnerOrderType.setText(orderTypes[which]))
                        .show();
            });
        }

        if (btnCloseOrder != null) {
            TooltipCompat.setTooltipText(btnCloseOrder, "Cancel Order");
            btnCloseOrder.setOnClickListener(v ->
                    Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnPlaceOrder != null) {
            TooltipCompat.setTooltipText(btnPlaceOrder, "Place Order");
            btnPlaceOrder.setOnClickListener(v ->
                    Toast.makeText(this, "Order placed", Toast.LENGTH_SHORT).show()
            );
        }
    }

    private void showEditCustomerDialog() {
        if (tvCustomerName == null) return;

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(tvCustomerName.getText().toString());
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Edit Customer Name")
                .setMessage("Enter customer name")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        tvCustomerName.setText(newName);
                        Toast.makeText(this, "Customer updated to " + newName, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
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

    private void refreshShiftPill() {
        if (tvShiftStatus == null || tvShiftDetails == null) return;

        if (currentShift != null && currentShift.isActive) {
            tvShiftStatus.setText("Shift active");
            tvShiftStatus.setTextColor(Color.parseColor("#15803D"));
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

        refreshDrawerCashierInfo();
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

        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_shift_details, null);
        bindShiftPopup(popupView, currentShift);

        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 310, getResources().getDisplayMetrics());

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
            shiftPopupWindow.dismiss();
            showDrawerAmountDialog("Cash in", amount -> {
                currentShift.cashIn += amount;
                Toast.makeText(this, "Added " + formatPeso(amount) + " Cash In", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_cash_out).setOnClickListener(v -> {
            shiftPopupWindow.dismiss();
            showDrawerAmountDialog("Cash out", amount -> {
                currentShift.cashOut += amount;
                Toast.makeText(this, "Recorded " + formatPeso(amount) + " Cash Out", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_add_expense).setOnClickListener(v -> {
            shiftPopupWindow.dismiss();
            showDrawerAmountDialog("Add expense", amount -> {
                currentShift.expenses += amount;
                Toast.makeText(this, "Added " + formatPeso(amount) + " Expense", Toast.LENGTH_SHORT).show();
            });
        });

        popupView.findViewById(R.id.btn_popup_view_shift).setOnClickListener(v -> {
            shiftPopupWindow.dismiss();
            Toast.makeText(this, "Full shift details view coming next", Toast.LENGTH_SHORT).show();
        });

        popupView.findViewById(R.id.btn_popup_end_shift).setOnClickListener(v -> {
            shiftPopupWindow.dismiss();
            confirmEndShift();
        });

        int yOffsetPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());
        shiftPopupWindow.showAsDropDown(anchorPill, 0, yOffsetPx);
    }

    private void bindShiftPopup(View popupView, ShiftSession shift) {
        ((TextView) popupView.findViewById(R.id.tv_popup_cashier_name)).setText(shift.cashierName);
        ((TextView) popupView.findViewById(R.id.tv_popup_cashier_role)).setText(shift.cashierRole);

        TextView tvStatus = popupView.findViewById(R.id.tv_popup_status);
        tvStatus.setText(shift.isActive ? "Active" : "Closed");
        tvStatus.setTextColor(Color.parseColor(shift.isActive ? "#15803D" : "#6B7280"));

        ((TextView) popupView.findViewById(R.id.tv_popup_started))
                .setText(formatStartTime(shift.startedAtMillis));
        ((TextView) popupView.findViewById(R.id.tv_popup_duration))
                .setText(formatDuration(shift.startedAtMillis));
        ((TextView) popupView.findViewById(R.id.tv_popup_opening_cash))
                .setText(formatPeso(shift.openingCash));
        ((TextView) popupView.findViewById(R.id.tv_popup_current_sales))
                .setText(formatPeso(shift.currentSales));
        ((TextView) popupView.findViewById(R.id.tv_popup_transactions))
                .setText(String.valueOf(shift.transactionCount));
        ((TextView) popupView.findViewById(R.id.tv_popup_cash_sales))
                .setText(formatPeso(shift.cashSales));
        ((TextView) popupView.findViewById(R.id.tv_popup_cash_in))
                .setText(formatPeso(shift.cashIn));
        ((TextView) popupView.findViewById(R.id.tv_popup_cash_out))
                .setText(formatPeso(shift.cashOut));
        ((TextView) popupView.findViewById(R.id.tv_popup_expenses))
                .setText(formatPeso(shift.expenses));
        ((TextView) popupView.findViewById(R.id.tv_popup_expected_cash))
                .setText(formatPeso(shift.getExpectedCashInDrawer()));
    }

    private void showDrawerAmountDialog(String title, OnAmountConfirmed callback) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("0.00");

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Enter amount (₱)")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    if (!raw.isEmpty()) {
                        try {
                            double value = Double.parseDouble(raw);
                            if (value > 0) {
                                callback.onConfirmed(value);
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmEndShift() {
        new AlertDialog.Builder(this)
                .setTitle("End Shift")
                .setMessage("Expected cash in drawer: " + formatPeso(currentShift.getExpectedCashInDrawer())
                        + "\n\nAre you sure you want to end this shift?")
                .setPositiveButton("End Shift", (dialog, which) -> {
                    currentShift.isActive = false;
                    refreshShiftPill();
                    Toast.makeText(this, "Shift ended", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showStartShiftDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("0.00");

        new AlertDialog.Builder(this)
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
                            activeCashierName,
                            activeCashierRole,
                            true,
                            System.currentTimeMillis(),
                            opening
                    );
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