package com.example.lepauzecafepos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.TooltipCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.lepauzecafepos.model.CartItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private View leftMenuDrawer;
    private View adminDrawer;
    private FrameLayout layoutCatalogContainer;
    private View checkoutSidebar;

    private ShiftSessionController shiftController;
    private CheckoutController checkoutController;
    private OrderHistoryController historyController;
    private BaristaShiftFlowController baristaShiftController;

    private String activeCashierName = "Demo Barista";
    private String activeCashierRole = "Barista";
    private boolean isHistoryViewActive = false;
    private boolean isAdminMenuActive = false;

    private final List<CartItem> cartItems = new ArrayList<>();

    // Toolbar views (layout_toolbar.xml)
    private View btnMenuContainer;

    // Cashier left drawer views (layout_left_menu.xml)
    private View btnCollapseMenu;
    private View cardCashier;
    private TextView tvDrawerCashierShift;
    private View navCashier;
    private ImageView ivNavCashier;
    private TextView tvNavCashier;
    private View navHistory;
    private ImageView ivNavHistory;
    private TextView tvNavHistory;
    private View navLogout;

    // Admin drawer views
    private ImageButton btnAdminCollapseMenu;
    private View navAdminDashboard;
    private View navAdminSalesReport;
    private View navAdminMenu;
    private ImageView ivNavAdminMenu;
    private TextView tvNavAdminMenu;
    private View navAdminEmployees;
    private View navAdminSettings;
    private View navAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // --- Firebase test (delete after it works) ---
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> test = new HashMap<>();
        test.put("message", "Hello from LePauze POS");
        db.collection("test").add(test)
                .addOnSuccessListener(ref -> Log.d("Firebase", "Saved: " + ref.getId()))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed", e));
        // --- end test ---

        drawerLayout = findViewById(R.id.drawer_layout);
        leftMenuDrawer = findViewById(R.id.include_left_menu);
        adminDrawer = findViewById(R.id.layout_admin_drawer_root);
        layoutCatalogContainer = findViewById(R.id.layout_catalog_container);
        checkoutSidebar = findViewById(R.id.include_checkout_sidebar);

        View rootContent = findViewById(R.id.main);
        if (rootContent != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootContent, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        String extraName = getIntent().getStringExtra(LoginActivity.EXTRA_CASHIER_NAME);
        String extraRole = getIntent().getStringExtra(LoginActivity.EXTRA_CASHIER_ROLE);
        if (extraName != null && !extraName.trim().isEmpty()) {
            activeCashierName = extraName.trim();
        }
        if (extraRole != null && !extraRole.trim().isEmpty()) {
            activeCashierRole = extraRole.trim();
        }

        baristaShiftController = new BaristaShiftFlowController(this, activeCashierName, activeCashierRole);

        bindLeftMenuDrawer();
        bindAdminDrawer();

        shiftController = new ShiftSessionController(this, activeCashierName, activeCashierRole);
        shiftController.bindToolbarViews(findViewById(R.id.main), tvDrawerCashierShift);

        checkoutController = new CheckoutController(this, cartItems, shiftController);
        if (checkoutSidebar != null) {
            checkoutController.bindControls(checkoutSidebar);
        }

        historyController = new OrderHistoryController(this);

        bindToolbarViews();
        setupDrawerBackHandler();

        if (isAdminUser()) {
            openAdminMenuWorkspace();
        } else {
            showCatalogWorkspace();
            // Prompt start shift first for Barista if no shift started
            if (drawerLayout != null) {
                baristaShiftController.checkAndPromptStartShift(drawerLayout, this::showCatalogWorkspace);
            }
        }
    }

    private boolean isAdminUser() {
        return "Admin".equalsIgnoreCase(activeCashierRole);
    }

    private View getActiveDrawerView() {
        if (isAdminUser() && adminDrawer != null) {
            return adminDrawer;
        }
        return leftMenuDrawer;
    }

    private void handleAdminMenuAccess() {
        if (!isAdminUser()) {
            Toast.makeText(this, "Admin access required.", Toast.LENGTH_SHORT).show();
            return;
        }
        openAdminMenuWorkspace();
    }

    private void bindToolbarViews() {
        btnMenuContainer = findViewById(R.id.btn_menu_container);
        if (btnMenuContainer != null) {
            TooltipCompat.setTooltipText(btnMenuContainer, "Menu");
            btnMenuContainer.setOnClickListener(v -> toggleActiveDrawer());
        }
    }

    private void bindLeftMenuDrawer() {
        if (leftMenuDrawer == null) return;

        btnCollapseMenu = leftMenuDrawer.findViewById(R.id.btn_collapse_menu);
        cardCashier = leftMenuDrawer.findViewById(R.id.card_cashier);
        tvDrawerCashierShift = leftMenuDrawer.findViewById(R.id.tv_cashier_shift);

        navCashier = leftMenuDrawer.findViewById(R.id.nav_cashier);
        ivNavCashier = leftMenuDrawer.findViewById(R.id.iv_nav_cashier);
        tvNavCashier = leftMenuDrawer.findViewById(R.id.tv_nav_cashier);

        navHistory = leftMenuDrawer.findViewById(R.id.nav_history);
        ivNavHistory = leftMenuDrawer.findViewById(R.id.iv_nav_history);
        tvNavHistory = leftMenuDrawer.findViewById(R.id.tv_nav_history);

        navLogout = leftMenuDrawer.findViewById(R.id.nav_logout);

        if (btnCollapseMenu != null) {
            btnCollapseMenu.setOnClickListener(v -> closeAllDrawers());
        }

        if (cardCashier != null) {
            cardCashier.setOnClickListener(v -> {
                closeAllDrawers();
                if (!isAdminUser() && baristaShiftController != null) {
                    baristaShiftController.handleSwitchAccount();
                } else {
                    switchCashier();
                }
            });
        }

        if (navCashier != null) {
            navCashier.setOnClickListener(v -> {
                closeAllDrawers();
                showCatalogWorkspace();
            });
        }

        if (navHistory != null) {
            navHistory.setOnClickListener(v -> {
                closeAllDrawers();
                openOrderHistoryWorkspace();
            });
        }

        if (navLogout != null) {
            navLogout.setOnClickListener(v -> {
                closeAllDrawers();
                if (!isAdminUser() && baristaShiftController != null) {
                    baristaShiftController.handleLogout(() -> switchCashier());
                } else {
                    switchCashier();
                }
            });
        }

        updateDrawerActiveState(false);
    }

    private void bindAdminDrawer() {
        if (adminDrawer == null) return;

        btnAdminCollapseMenu = adminDrawer.findViewById(R.id.btn_admin_collapse_menu);
        navAdminDashboard = adminDrawer.findViewById(R.id.nav_admin_dashboard);
        navAdminSalesReport = adminDrawer.findViewById(R.id._report_admin_sales);
        navAdminMenu = adminDrawer.findViewById(R.id.nav_admin_menu);
        ivNavAdminMenu = adminDrawer.findViewById(R.id.iv_nav_admin_menu);
        tvNavAdminMenu = adminDrawer.findViewById(R.id.tv_nav_admin_menu);
        navAdminEmployees = adminDrawer.findViewById(R.id.nav_admin_employees);
        navAdminSettings = adminDrawer.findViewById(R.id.nav_admin_settings);
        navAdminLogout = adminDrawer.findViewById(R.id.nav_admin_logout);

        if (btnAdminCollapseMenu != null) {
            btnAdminCollapseMenu.setOnClickListener(v -> closeAllDrawers());
        }

        if (navAdminDashboard != null) {
            navAdminDashboard.setOnClickListener(v -> {
                closeAllDrawers();
                Toast.makeText(this, "Dashboard view coming soon", Toast.LENGTH_SHORT).show();
            });
        }

        if (navAdminSalesReport != null) {
            navAdminSalesReport.setOnClickListener(v -> {
                closeAllDrawers();
                openOrderHistoryWorkspace();
            });
        }

        if (navAdminMenu != null) {
            navAdminMenu.setOnClickListener(v -> {
                closeAllDrawers();
                handleAdminMenuAccess();
            });
        }

        if (navAdminEmployees != null) {
            navAdminEmployees.setOnClickListener(v -> {
                closeAllDrawers();
                Toast.makeText(this, "Employees view coming soon", Toast.LENGTH_SHORT).show();
            });
        }

        if (navAdminSettings != null) {
            navAdminSettings.setOnClickListener(v -> {
                closeAllDrawers();
                Toast.makeText(this, "Settings view coming soon", Toast.LENGTH_SHORT).show();
            });
        }

        if (navAdminLogout != null) {
            navAdminLogout.setOnClickListener(v -> switchCashier());
        }

        updateAdminDrawerActiveState(false);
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

    private void updateAdminDrawerActiveState(boolean menuSelected) {
        int activeColor = Color.parseColor("#0F7648");
        int inactiveColor = Color.parseColor("#9CA3AF");

        if (ivNavAdminMenu != null) {
            ivNavAdminMenu.setColorFilter(menuSelected ? activeColor : inactiveColor);
        }
        if (tvNavAdminMenu != null) {
            tvNavAdminMenu.setTextColor(menuSelected ? activeColor : inactiveColor);
        }
    }

    private void toggleActiveDrawer() {
        if (drawerLayout == null) return;

        View targetDrawer = getActiveDrawerView();
        if (targetDrawer == null) return;

        if (drawerLayout.isDrawerOpen(targetDrawer)) {
            drawerLayout.closeDrawer(targetDrawer);
        } else {
            closeAllDrawers();
            drawerLayout.openDrawer(targetDrawer);
        }
    }

    private void closeAllDrawers() {
        if (drawerLayout == null) return;
        if (leftMenuDrawer != null && drawerLayout.isDrawerOpen(leftMenuDrawer)) {
            drawerLayout.closeDrawer(leftMenuDrawer);
        }
        if (adminDrawer != null && drawerLayout.isDrawerOpen(adminDrawer)) {
            drawerLayout.closeDrawer(adminDrawer);
        }
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    private boolean isAnyDrawerOpen() {
        if (drawerLayout == null) return false;
        boolean leftOpen = leftMenuDrawer != null && drawerLayout.isDrawerOpen(leftMenuDrawer);
        boolean adminOpen = adminDrawer != null && drawerLayout.isDrawerOpen(adminDrawer);
        return leftOpen || adminOpen || drawerLayout.isDrawerOpen(GravityCompat.START);
    }

    private void setupDrawerBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isAnyDrawerOpen()) {
                    closeAllDrawers();
                    return;
                }
                if (isAdminMenuActive || isHistoryViewActive) {
                    showCatalogWorkspace();
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    private void openAdminMenuWorkspace() {
        if (!isAdminUser()) {
            Toast.makeText(this, "Admin access required.", Toast.LENGTH_SHORT).show();
            return;
        }

        isAdminMenuActive = true;
        isHistoryViewActive = false;
        updateDrawerActiveState(false);
        updateAdminDrawerActiveState(true);

        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.GONE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View menuView = LayoutInflater.from(this)
                .inflate(R.layout.view_admin_menu, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(menuView);
    }

    private void openOrderHistoryWorkspace() {
        isAdminMenuActive = false;
        updateDrawerActiveState(true);
        updateAdminDrawerActiveState(false);
        if (historyController != null) {
            historyController.openHistoryWorkspace(layoutCatalogContainer, checkoutSidebar);
        }
    }

    private void showCatalogWorkspace() {
        isAdminMenuActive = false;
        updateDrawerActiveState(false);
        updateAdminDrawerActiveState(false);

        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.VISIBLE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View catalogView = LayoutInflater.from(this)
                .inflate(R.layout.view_pos_catalog, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(catalogView);

        PosCatalogController catalogController = new PosCatalogController(this, cartItems, () -> {
            if (checkoutController != null) {
                checkoutController.refreshCartList();
            }
        });
        catalogController.bindCatalog(catalogView);

        if (checkoutController != null) {
            checkoutController.bindCartList(findViewById(R.id.include_checkout_sidebar));
        }
    }

    private void switchCashier() {
        closeAllDrawers();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (shiftController != null) {
            shiftController.dismissPopup();
        }
        if (historyController != null) {
            historyController.dismissPopup();
        }
    }
}