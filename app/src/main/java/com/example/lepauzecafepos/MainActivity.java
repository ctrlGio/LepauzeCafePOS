package com.example.lepauzecafepos;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lepauzecafepos.model.CartItem;
import com.example.lepauzecafepos.model.ShiftSession;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private View leftMenuDrawer;
    private View adminDrawer;
    private FrameLayout layoutCatalogContainer;
    private View checkoutSidebar;

    private ShiftSession currentShift;
    private PopupWindow shiftPopupWindow;
    private PopupWindow historyFilterPopupWindow;

    private String activeCashierName = "Demo Barista";
    private String activeCashierRole = "Barista";
    private boolean isHistoryViewActive = false;
    private boolean isAdminMenuActive = false;

    private final List<String> adminCategories = new ArrayList<>();

    private static final int HISTORY_PAGE_SIZE = 10;
    private int currentHistoryPage = 1;
    private int totalHistoryPages = 5;
    private String selectedServiceFilter = "All";
    private String selectedDateRangeFilter = "All";

    // Toolbar views (layout_toolbar.xml)
    private View btnMenuContainer;
    private View pillShiftStatus;
    private ImageView ivShiftIndicator;
    private TextView tvShiftStatus;
    private TextView tvShiftDetails;

    // Cashier left drawer views (layout_left_menu.xml)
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

    // Admin drawer views (layout_admin_drawer.xml / layout_admin_drawer_root)
    private ImageButton btnAdminCollapseMenu;
    private View navAdminDashboard;
    private View navAdminSalesReport;
    private View navAdminMenu;
    private ImageView ivNavAdminMenu;
    private TextView tvNavAdminMenu;
    private View navAdminEmployees;
    private View navAdminSettings;
    private View navAdminLogout;

    // Checkout sidebar views & order state (layout_checkout_sidebar.xml)
    private View btnEditCustomer;
    private TextView tvCustomerName;
    private View toggleOrderType;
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

    private final List<CartItem> cartItems = new ArrayList<>();
    private String selectedOrderType = "Dine In";
    private double currentSubtotal = 0.0;
    private double discountRate = 0.0;
    private double fixedDiscountAmount = 0.0;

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

        bindToolbarViews();
        bindLeftMenuDrawer();
        bindAdminDrawer();
        bindSidebarInteractiveControls();
        setupDrawerBackHandler();

        currentShift = createDemoShiftForUser(activeCashierName, activeCashierRole);
        refreshShiftPill();
        refreshDrawerCashierInfo();

        if (isAdminUser()) {
            openAdminMenuWorkspace();
        } else {
            showCatalogWorkspace();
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
        pillShiftStatus = findViewById(R.id.pill_shift_status);
        ivShiftIndicator = findViewById(R.id.iv_shift_indicator);
        tvShiftStatus = findViewById(R.id.tv_shift_status);
        tvShiftDetails = findViewById(R.id.tv_shift_details);

        if (btnMenuContainer != null) {
            TooltipCompat.setTooltipText(btnMenuContainer, "Menu");
            btnMenuContainer.setOnClickListener(v -> toggleActiveDrawer());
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
            btnCollapseMenu.setOnClickListener(v -> closeAllDrawers());
        }

        if (cardCashier != null) {
            cardCashier.setOnClickListener(v -> switchCashier());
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
            navLogout.setOnClickListener(v -> switchCashier());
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

    // ==================== ADMIN MENU & CUSTOMIZATIONS WORKSPACE ====================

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

        TabLayout tabMode = menuView.findViewById(R.id.tab_menu_mode);
        bindMenuModeTabs(tabMode, 0);

        ChipGroup chipGroupMenuCategories = menuView.findViewById(R.id.chip_group_menu_categories);
        populateMenuFilterChips(chipGroupMenuCategories);

        RecyclerView recyclerMenuItems = menuView.findViewById(R.id.recycler_menu_items);
        if (recyclerMenuItems != null) {
            recyclerMenuItems.setLayoutManager(new LinearLayoutManager(this));
            // Attach menu items adapter here; on item click, call showEditMenuItemDialog(...)
        }

        View btnAddItems = menuView.findViewById(R.id.btn_add_menu_item);
        if (btnAddItems != null) {
            btnAddItems.setOnClickListener(v -> showNewMenuItemDialog(chipGroupMenuCategories));
        }
    }

    private void openAdminCustomizationsWorkspace() {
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

        View customizationsView = LayoutInflater.from(this)
                .inflate(R.layout.view_admin_customizations, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(customizationsView);

        TabLayout tabMode = customizationsView.findViewById(R.id.tab_customizations_mode);
        bindMenuModeTabs(tabMode, 1);

        RecyclerView recyclerActive = customizationsView.findViewById(R.id.recycler_active_customizations);
        if (recyclerActive != null) {
            recyclerActive.setLayoutManager(new LinearLayoutManager(this));
            // Attach active customizations adapter here (empty until DB loads)
        }

        View btnNewCustomization = customizationsView.findViewById(R.id.btn_new_customization);
        if (btnNewCustomization != null) {
            btnNewCustomization.setOnClickListener(v -> showNewCustomizationDialog());
        }
    }

    private void bindMenuModeTabs(TabLayout tabLayout, int selectedIndex) {
        if (tabLayout == null) return;

        TabLayout.Tab targetTab = tabLayout.getTabAt(selectedIndex);
        if (targetTab != null && !targetTab.isSelected()) {
            targetTab.select();
        }

        tabLayout.clearOnTabSelectedListeners();
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0 && !isCurrentAdminMenuTab()) {
                    openAdminMenuWorkspace();
                } else if (pos == 1) {
                    openAdminCustomizationsWorkspace();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private boolean isCurrentAdminMenuTab() {
        return layoutCatalogContainer != null
                && layoutCatalogContainer.findViewById(R.id.tab_menu_mode) != null;
    }

    private void populateMenuFilterChips(ChipGroup chipGroupMenuCategories) {
        if (chipGroupMenuCategories == null) return;

        for (int i = chipGroupMenuCategories.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroupMenuCategories.getChildAt(i);
            if (child.getId() != R.id.chip_category_all) {
                chipGroupMenuCategories.removeViewAt(i);
            }
        }

        for (String category : adminCategories) {
            appendCategoryChip(chipGroupMenuCategories, category, null, false);
        }
    }

    private void populateItemDialogCategoryChips(ChipGroup chipGroup, Chip chipAddNew) {
        if (chipGroup == null) return;

        for (int i = chipGroup.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroup.getChildAt(i);
            if (child != chipAddNew) {
                chipGroup.removeViewAt(i);
            }
        }

        for (String category : adminCategories) {
            appendCategoryChip(chipGroup, category, chipAddNew, false);
        }
    }

    private void appendCategoryChip(ChipGroup chipGroup,
                                    String categoryName,
                                    Chip insertBeforeChip,
                                    boolean checked) {
        if (chipGroup == null || categoryName == null || categoryName.trim().isEmpty()) return;

        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(categoryName.trim());
        chip.setCheckable(true);
        chip.setChecked(checked);

        if (insertBeforeChip != null) {
            int index = Math.max(0, chipGroup.indexOfChild(insertBeforeChip));
            chipGroup.addView(chip, index);
        } else {
            chipGroup.addView(chip);
        }
    }

    private void showAddCategoryDialog(ChipGroup itemChipGroup,
                                       Chip chipAddNew,
                                       ChipGroup menuFilterChipGroup) {
        EditText etCategoryName = new EditText(this);
        etCategoryName.setHint("e.g. Coffee, Pastries, Non-coffee");
        etCategoryName.setSingleLine(true);

        int padHorizontal = (int) (20 * getResources().getDisplayMetrics().density);
        int padVertical = (int) (12 * getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(this);
        container.setPadding(padHorizontal, padVertical, padHorizontal, 0);
        container.addView(etCategoryName);

        new AlertDialog.Builder(this)
                .setTitle("New category")
                .setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String categoryName = etCategoryName.getText().toString().trim();
                    if (categoryName.isEmpty()) return;

                    boolean exists = false;
                    for (String existing : adminCategories) {
                        if (existing.equalsIgnoreCase(categoryName)) {
                            categoryName = existing;
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        adminCategories.add(categoryName);
                        if (menuFilterChipGroup != null) {
                            appendCategoryChip(menuFilterChipGroup, categoryName, null, false);
                        }
                    }

                    if (itemChipGroup != null) {
                        for (int i = 0; i < itemChipGroup.getChildCount(); i++) {
                            View child = itemChipGroup.getChildAt(i);
                            if (child instanceof Chip && child != chipAddNew) {
                                Chip existingChip = (Chip) child;
                                if (existingChip.getText() != null
                                        && existingChip.getText().toString().equalsIgnoreCase(categoryName)) {
                                    existingChip.setChecked(true);
                                    return;
                                }
                            }
                        }
                        appendCategoryChip(itemChipGroup, categoryName, chipAddNew, true);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNewCustomizationDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_customization_edit, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnClose = dialogView.findViewById(R.id.btn_close_customization_dialog);
        EditText etName = dialogView.findViewById(R.id.et_customization_name);
        LinearLayout optionsContainer = dialogView.findViewById(R.id.layout_customization_options_container);
        View btnAddOption = dialogView.findViewById(R.id.btn_add_customization_option);
        View btnSave = dialogView.findViewById(R.id.btn_save_customization);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        Runnable addOptionRow = () -> {
            View rowView = LayoutInflater.from(this)
                    .inflate(R.layout.item_admin_customization_option_row, optionsContainer, false);
            ImageButton btnRemove = rowView.findViewById(R.id.btn_remove_option);
            if (btnRemove != null && optionsContainer != null) {
                btnRemove.setOnClickListener(v -> optionsContainer.removeView(rowView));
            }
            if (optionsContainer != null) {
                optionsContainer.addView(rowView);
            }
        };

        addOptionRow.run();

        if (btnAddOption != null) {
            btnAddOption.setOnClickListener(v -> addOptionRow.run());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String customizationName = etName != null ? etName.getText().toString().trim() : "";
                if (customizationName.isEmpty()) {
                    if (etName != null) etName.setError("Name is required");
                    return;
                }
                // Collect option rows and save to DB/adapter later
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void showNewMenuItemDialog(ChipGroup menuFilterChipGroup) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_menu_item_add, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnBack = dialogView.findViewById(R.id.btn_back_new_item);
        EditText etName = dialogView.findViewById(R.id.et_new_item_name);
        EditText etPrice = dialogView.findViewById(R.id.et_new_item_price);
        ChipGroup chipGroupCategories = dialogView.findViewById(R.id.chip_group_item_categories);
        Chip chipNewCategory = dialogView.findViewById(R.id.chip_add_new_category);
        Button btnSave = dialogView.findViewById(R.id.btn_save_new_item);

        populateItemDialogCategoryChips(chipGroupCategories, chipNewCategory);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> dialog.dismiss());
        }

        if (chipNewCategory != null && chipGroupCategories != null) {
            chipNewCategory.setOnClickListener(v ->
                    showAddCategoryDialog(chipGroupCategories, chipNewCategory, menuFilterChipGroup));
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String itemName = etName != null ? etName.getText().toString().trim() : "";
                String priceText = etPrice != null ? etPrice.getText().toString().trim() : "";

                if (itemName.isEmpty()) {
                    if (etName != null) etName.setError("Item name is required");
                    return;
                }
                if (priceText.isEmpty()) {
                    if (etPrice != null) etPrice.setError("Price is required");
                    return;
                }

                try {
                    double price = Double.parseDouble(priceText);
                    // Persist item (name, price, selected category chip) to DB/adapter later
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    if (etPrice != null) etPrice.setError("Enter a valid price");
                }
            });
        }

        dialog.show();
    }

    private void showEditMenuItemDialog(String currentName,
                                        double currentPrice,
                                        ChipGroup menuFilterChipGroup) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_menu_item_edit, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnBack = dialogView.findViewById(R.id.btn_back_edit_item);
        View cardPhoto = dialogView.findViewById(R.id.card_edit_item_photo);
        ImageView ivPhoto = dialogView.findViewById(R.id.iv_edit_item_photo);
        View btnRemovePhoto = dialogView.findViewById(R.id.btn_remove_edit_item_photo);
        EditText etName = dialogView.findViewById(R.id.et_edit_item_name);
        EditText etPrice = dialogView.findViewById(R.id.et_edit_item_price);
        ChipGroup chipGroupCategories = dialogView.findViewById(R.id.chip_group_edit_item_categories);
        Chip chipNewCategory = dialogView.findViewById(R.id.chip_edit_add_new_category);
        View btnDelete = dialogView.findViewById(R.id.btn_delete_edit_item);
        View btnSave = dialogView.findViewById(R.id.btn_save_edit_item);

        populateItemDialogCategoryChips(chipGroupCategories, chipNewCategory);

        if (etName != null) etName.setText(currentName);
        if (etPrice != null) etPrice.setText(String.format(Locale.US, "%.2f", currentPrice));

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> dialog.dismiss());
        }

        if (cardPhoto != null) {
            cardPhoto.setOnClickListener(v -> {
                // Launch photo picker to replace item photo
            });
        }

        if (btnRemovePhoto != null && ivPhoto != null) {
            btnRemovePhoto.setOnClickListener(v -> {
                ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
                btnRemovePhoto.setVisibility(View.GONE);
            });
        }

        if (chipNewCategory != null && chipGroupCategories != null) {
            chipNewCategory.setOnClickListener(v ->
                    showAddCategoryDialog(chipGroupCategories, chipNewCategory, menuFilterChipGroup));
        }

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                // Delete item from DB/adapter later
                dialog.dismiss();
            });
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String updatedName = etName != null ? etName.getText().toString().trim() : "";
                String priceText = etPrice != null ? etPrice.getText().toString().trim() : "";

                if (updatedName.isEmpty()) {
                    if (etName != null) etName.setError("Item name is required");
                    return;
                }
                if (priceText.isEmpty()) {
                    if (etPrice != null) etPrice.setError("Price is required");
                    return;
                }

                try {
                    double updatedPrice = Double.parseDouble(priceText);
                    // Save updated item fields to DB/adapter later
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    if (etPrice != null) etPrice.setError("Enter a valid price");
                }
            });
        }

        dialog.show();
    }

    // ==================== ORDER HISTORY WORKSPACE ====================

    private void openOrderHistoryWorkspace() {
        isAdminMenuActive = false;
        updateDrawerActiveState(true);
        updateAdminDrawerActiveState(false);

        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.GONE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View historyView = LayoutInflater.from(this)
                .inflate(R.layout.view_order_history, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(historyView);

        if (totalHistoryPages < 1) {
            totalHistoryPages = 5;
        }

        EditText etHistorySearch = historyView.findViewById(R.id.et_history_search);
        View btnFilter = historyView.findViewById(R.id.btn_filter);
        RecyclerView recyclerHistoryLogs = historyView.findViewById(R.id.recycler_history_logs);
        TextView tvPageIndicator = historyView.findViewById(R.id.tv_page_indicator);

        if (recyclerHistoryLogs != null) {
            recyclerHistoryLogs.setLayoutManager(new LinearLayoutManager(this));
        }

        Runnable refreshHistoryPaginationUi = () -> refreshHistoryDataAndPagination(
                historyView,
                tvPageIndicator,
                0,
                () -> {
                }
        );

        refreshHistoryPaginationUi.run();

        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> toggleHistoryFilterPopup(v, refreshHistoryPaginationUi));
        }
    }

    private void rebuildHistoryPagination(View historyView,
                                          TextView tvPageIndicator,
                                          Runnable onPageChanged) {
        if (totalHistoryPages < 1) {
            totalHistoryPages = 1;
        }
        if (currentHistoryPage < 1) {
            currentHistoryPage = 1;
        } else if (currentHistoryPage > totalHistoryPages) {
            currentHistoryPage = totalHistoryPages;
        }

        if (tvPageIndicator != null) {
            tvPageIndicator.setText("Page " + currentHistoryPage + " of " + totalHistoryPages);
        }

        Button btnPrev = historyView.findViewById(R.id.btn_page_first);
        Button btnNext = historyView.findViewById(R.id.btn_page_next);

        if (btnPrev != null) {
            boolean canPrev = currentHistoryPage > 1;
            btnPrev.setEnabled(canPrev);
            btnPrev.setAlpha(canPrev ? 1.0f : 0.4f);
            btnPrev.setOnClickListener(v -> {
                if (currentHistoryPage > 1) {
                    currentHistoryPage--;
                    rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                    if (onPageChanged != null) onPageChanged.run();
                }
            });
        }

        if (btnNext != null) {
            boolean canNext = currentHistoryPage < totalHistoryPages;
            btnNext.setEnabled(canNext);
            btnNext.setAlpha(canNext ? 1.0f : 0.4f);
            btnNext.setOnClickListener(v -> {
                if (currentHistoryPage < totalHistoryPages) {
                    currentHistoryPage++;
                    rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                    if (onPageChanged != null) onPageChanged.run();
                }
            });
        }

        ViewGroup pageNumbersContainer = historyView.findViewById(R.id.layout_page_numbers);
        if (pageNumbersContainer == null) return;
        pageNumbersContainer.removeAllViews();

        int windowSize = 3;
        int startPage = Math.max(1, currentHistoryPage - 1);
        int endPage = Math.min(totalHistoryPages, startPage + windowSize - 1);
        startPage = Math.max(1, endPage - windowSize + 1);

        if (startPage > 1) {
            pageNumbersContainer.addView(createPageButton(1, historyView, tvPageIndicator, onPageChanged));
            if (startPage > 2) {
                pageNumbersContainer.addView(createEllipsisView());
            }
        }

        for (int page = startPage; page <= endPage; page++) {
            pageNumbersContainer.addView(createPageButton(page, historyView, tvPageIndicator, onPageChanged));
        }

        if (endPage < totalHistoryPages) {
            if (endPage < totalHistoryPages - 1) {
                pageNumbersContainer.addView(createEllipsisView());
            }
            pageNumbersContainer.addView(createPageButton(totalHistoryPages, historyView, tvPageIndicator, onPageChanged));
        }
    }

    private void refreshHistoryDataAndPagination(View historyView,
                                                 TextView tvPageIndicator,
                                                 int filteredItemCount,
                                                 Runnable renderRows) {
        int safeCount = Math.max(0, filteredItemCount);
        totalHistoryPages = Math.max(1, (int) Math.ceil(safeCount / (double) HISTORY_PAGE_SIZE));

        if (currentHistoryPage > totalHistoryPages) {
            currentHistoryPage = totalHistoryPages;
        } else if (currentHistoryPage < 1) {
            currentHistoryPage = 1;
        }

        if (renderRows != null) {
            renderRows.run();
        }

        rebuildHistoryPagination(historyView, tvPageIndicator, () -> {
            if (renderRows != null) {
                renderRows.run();
            }
        });
    }

    private Button createPageButton(int pageNumber,
                                    View historyView,
                                    TextView tvPageIndicator,
                                    Runnable onPageChanged) {
        int sizePx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 36, getResources().getDisplayMetrics());

        Button btn = new Button(this, null, android.R.attr.borderlessButtonStyle);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sizePx, sizePx);
        btn.setLayoutParams(params);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setPadding(0, 0, 0, 0);
        btn.setText(String.valueOf(pageNumber));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);

        boolean isSelected = (pageNumber == currentHistoryPage);
        if (isSelected) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1A1F17")));
            btn.setTextColor(Color.WHITE);
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            btn.setTextColor(Color.parseColor("#4B5563"));
        }

        btn.setOnClickListener(v -> {
            if (currentHistoryPage != pageNumber) {
                currentHistoryPage = pageNumber;
                rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                if (onPageChanged != null) onPageChanged.run();
            }
        });

        return btn;
    }

    private TextView createEllipsisView() {
        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics());
        int heightPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 36, getResources().getDisplayMetrics());

        TextView tv = new TextView(this);
        tv.setLayoutParams(new LinearLayout.LayoutParams(widthPx, heightPx));
        tv.setGravity(Gravity.CENTER);
        tv.setText("...");
        tv.setTextColor(Color.parseColor("#4B5563"));
        return tv;
    }

    private void toggleHistoryFilterPopup(View anchorView, Runnable onFilterChanged) {
        if (historyFilterPopupWindow != null && historyFilterPopupWindow.isShowing()) {
            historyFilterPopupWindow.dismiss();
            return;
        }

        View popupView = LayoutInflater.from(this)
                .inflate(R.layout.popup_history_filter, null);

        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 290, getResources().getDisplayMetrics());

        historyFilterPopupWindow = new PopupWindow(
                popupView,
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        historyFilterPopupWindow.setElevation(16f);

        Chip chipServiceAll = popupView.findViewById(R.id.chip_service_all);
        Chip chipServiceDineIn = popupView.findViewById(R.id.chip_service_dine_in);
        Chip chipServiceTakeOut = popupView.findViewById(R.id.chip_service_take_out);
        Chip chipServiceDelivery = popupView.findViewById(R.id.chip_service_delivery);

        Chip chipRangeAll = popupView.findViewById(R.id.chip_range_all);
        Chip chipRangeToday = popupView.findViewById(R.id.chip_range_today);
        Chip chipRangeWeek = popupView.findViewById(R.id.chip_range_week);

        Runnable applyCurrentSelectionsToChips = () -> {
            if (chipServiceAll != null) chipServiceAll.setChecked("All".equals(selectedServiceFilter));
            if (chipServiceDineIn != null) chipServiceDineIn.setChecked("Dine In".equals(selectedServiceFilter));
            if (chipServiceTakeOut != null) chipServiceTakeOut.setChecked("Take Out".equals(selectedServiceFilter));
            if (chipServiceDelivery != null) chipServiceDelivery.setChecked("Delivery".equals(selectedServiceFilter));

            if (chipRangeAll != null) chipRangeAll.setChecked("All".equals(selectedDateRangeFilter));
            if (chipRangeToday != null) chipRangeToday.setChecked("Today".equals(selectedDateRangeFilter));
            if (chipRangeWeek != null) chipRangeWeek.setChecked("This Week".equals(selectedDateRangeFilter));
        };
        applyCurrentSelectionsToChips.run();

        View btnReset = popupView.findViewById(R.id.btn_filter_reset);
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                selectedServiceFilter = "All";
                selectedDateRangeFilter = "All";
                applyCurrentSelectionsToChips.run();
            });
        }

        View btnCancel = popupView.findViewById(R.id.btn_filter_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> historyFilterPopupWindow.dismiss());
        }

        View btnApply = popupView.findViewById(R.id.btn_filter_apply);
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                if (chipServiceDineIn != null && chipServiceDineIn.isChecked()) {
                    selectedServiceFilter = "Dine In";
                } else if (chipServiceTakeOut != null && chipServiceTakeOut.isChecked()) {
                    selectedServiceFilter = "Take Out";
                } else if (chipServiceDelivery != null && chipServiceDelivery.isChecked()) {
                    selectedServiceFilter = "Delivery";
                } else {
                    selectedServiceFilter = "All";
                }

                if (chipRangeToday != null && chipRangeToday.isChecked()) {
                    selectedDateRangeFilter = "Today";
                } else if (chipRangeWeek != null && chipRangeWeek.isChecked()) {
                    selectedDateRangeFilter = "This Week";
                } else {
                    selectedDateRangeFilter = "All";
                }

                currentHistoryPage = 1;
                if (onFilterChanged != null) {
                    onFilterChanged.run();
                }

                historyFilterPopupWindow.dismiss();
                Toast.makeText(
                        this,
                        "Filter: " + selectedServiceFilter + " · " + selectedDateRangeFilter,
                        Toast.LENGTH_SHORT
                ).show();
            });
        }

        int yOffsetPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 6, getResources().getDisplayMetrics());
        historyFilterPopupWindow.showAsDropDown(anchorView, -widthPx + anchorView.getWidth(), yOffsetPx);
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

        bindCatalogViews(catalogView);
    }

    private void bindCatalogViews(View catalogView) {
    }

    private void switchCashier() {
        closeAllDrawers();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    // ==================== SIDEBAR & SHIFT CONTROLS ====================

    private void bindSidebarInteractiveControls() {
        tvCustomerName = findViewById(R.id.tv_customer_name);
        btnEditCustomer = findViewById(R.id.btn_edit_customer);

        toggleOrderType = findViewById(R.id.toggle_order_type);
        btnDineIn = findViewById(R.id.btn_dine_in);
        btnTakeOut = findViewById(R.id.btn_take_out);
        ivDineIn = findViewById(R.id.iv_dine_in);
        tvDineIn = findViewById(R.id.tv_dine_in);
        ivTakeOut = findViewById(R.id.iv_take_out);
        tvTakeOut = findViewById(R.id.tv_take_out);

        btnAddDiscount = findViewById(R.id.btn_add_discount);
        tvDiscountLabel = findViewById(R.id.tv_discount_label);

        btnCloseOrder = findViewById(R.id.btn_close_order);
        btnPlaceOrder = findViewById(R.id.btn_place_order);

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
                Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show();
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

    private double getDiscountedTotal() {
        double afterPercent = currentSubtotal * (1.0 - discountRate);
        return Math.max(0.0, afterPercent - fixedDiscountAmount);
    }

    private void refreshOrderTotals() {
        TextView tvSubtotal = findViewById(R.id.tv_subtotal_amount);
        TextView tvTotal = findViewById(R.id.tv_total_amount);

        if (tvSubtotal != null) {
            tvSubtotal.setText(formatPeso(currentSubtotal));
        }
        if (tvTotal != null) {
            tvTotal.setText(formatPeso(getDiscountedTotal()));
        }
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

    private void showDiscountDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_pos_discount, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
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
                    if (s.toString().trim().length() > 0) {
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

    private void handlePlaceOrderClick() {
        if (cartItems.isEmpty() || getDiscountedTotal() <= 0.0) {
            new AlertDialog.Builder(this)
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

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_pos_payment, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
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
                    Toast.makeText(this, "Cash received is less than Total.", Toast.LENGTH_SHORT).show();
                    return;
                }

                double change = received - orderTotal;
                if (currentShift != null && currentShift.isActive) {
                    currentShift.recordSale(orderTotal, true);
                    refreshShiftPill();
                }

                cartItems.clear();
                currentSubtotal = 0.0;
                discountRate = 0.0;
                fixedDiscountAmount = 0.0;
                if (tvDiscountLabel != null) {
                    tvDiscountLabel.setText("Add discount");
                }
                refreshOrderTotals();

                dialog.dismiss();
                Toast.makeText(this, "Payment confirmed · Change: " + formatPeso(change), Toast.LENGTH_LONG).show();
            });
        }

        dialog.show();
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

        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_pos_shift_details, null);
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