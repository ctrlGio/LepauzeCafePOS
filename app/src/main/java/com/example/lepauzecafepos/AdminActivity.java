package com.example.lepauzecafepos;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class AdminActivity extends AppCompatActivity {

    private DrawerLayout drawerLayoutAdmin;
    private FrameLayout containerAdminWorkspace;

    private AdminDashboardController dashboardController;
    private AdminReportsController reportsController;
    private AdminMenuController menuController;
    private AdminEmployeesController employeesController;
    private AdminShiftPopupController shiftPopupController;

    private View navDashboard;
    private View navSales;
    private View navMenu;
    private View navEmployees;
    private View navSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        drawerLayoutAdmin = findViewById(R.id.drawer_layout_admin);
        containerAdminWorkspace = findViewById(R.id.container_admin_workspace);

        View headerMenuButton = findViewById(R.id.btn_admin_menu_container);
        if (headerMenuButton != null) {
            headerMenuButton.setOnClickListener(v -> {
                if (drawerLayoutAdmin != null) {
                    drawerLayoutAdmin.openDrawer(GravityCompat.START);
                }
            });
        }

        View collapseMenuButton = findViewById(R.id.btn_admin_collapse_menu);
        if (collapseMenuButton != null) {
            collapseMenuButton.setOnClickListener(v -> {
                if (drawerLayoutAdmin != null) {
                    drawerLayoutAdmin.closeDrawer(GravityCompat.START);
                }
            });
        }

        setupDrawerNavigation();

        dashboardController = new AdminDashboardController(this, containerAdminWorkspace);
        reportsController = new AdminReportsController(this, containerAdminWorkspace);
        menuController = new AdminMenuController(this, containerAdminWorkspace);
        employeesController = new AdminEmployeesController(this, containerAdminWorkspace);
        shiftPopupController = new AdminShiftPopupController(this);

        showDashboardWorkspace();
    }

    private void setupDrawerNavigation() {
        navDashboard = findViewById(R.id.nav_admin_dashboard);
        navSales = findViewById(R.id._report_admin_sales);
        navMenu = findViewById(R.id.nav_admin_menu);
        navEmployees = findViewById(R.id.nav_admin_employees);
        navSettings = findViewById(R.id.nav_admin_settings);
        View navLogout = findViewById(R.id.nav_admin_logout);

        if (navDashboard != null) {
            navDashboard.setOnClickListener(v -> {
                showDashboardWorkspace();
                closeDrawer();
            });
        }
        if (navSales != null) {
            navSales.setOnClickListener(v -> {
                showReportsWorkspace();
                closeDrawer();
            });
        }
        if (navMenu != null) {
            navMenu.setOnClickListener(v -> {
                showMenuWorkspace();
                closeDrawer();
            });
        }
        if (navEmployees != null) {
            navEmployees.setOnClickListener(v -> {
                showEmployeesWorkspace();
                closeDrawer();
            });
        }
        if (navSettings != null) {
            navSettings.setOnClickListener(v -> {
                showSettingsWorkspace();
                closeDrawer();
            });
        }
        if (navLogout != null) {
            navLogout.setOnClickListener(v -> {
                closeDrawer();
                shiftPopupController.checkShiftAndLogout(this);
            });
        }
    }

    private void closeDrawer() {
        if (drawerLayoutAdmin != null) {
            drawerLayoutAdmin.closeDrawer(GravityCompat.START);
        }
    }

    private void updateAdminNavHighlight(View activeNav) {
        View[] navItems = new View[]{navDashboard, navSales, navMenu, navEmployees, navSettings};
        int activeColor = Color.parseColor("#0F7648");
        int inactiveColor = Color.parseColor("#9CA3AF");

        for (View item : navItems) {
            if (item == null) continue;
            boolean isActive = (item == activeNav);
            ImageView iv = null;
            TextView tv = null;
            if (item.getId() == R.id.nav_admin_dashboard) {
                iv = item.findViewById(R.id.iv_nav_admin_dashboard);
                tv = item.findViewById(R.id.tv_nav_admin_dashboard);
            } else if (item.getId() == R.id._report_admin_sales) {
                iv = item.findViewById(R.id.iv_nav_admin_sales_report);
                tv = item.findViewById(R.id.tv_nav_admin_sales_report);
            } else if (item.getId() == R.id.nav_admin_menu) {
                iv = item.findViewById(R.id.iv_nav_admin_menu);
                tv = item.findViewById(R.id.tv_nav_admin_menu);
            } else if (item.getId() == R.id.nav_admin_employees) {
                iv = item.findViewById(R.id.iv_nav_admin_employees);
                tv = item.findViewById(R.id.tv_nav_admin_employees);
            } else if (item.getId() == R.id.nav_admin_settings) {
                iv = item.findViewById(R.id.iv_nav_admin_settings);
                tv = item.findViewById(R.id.tv_nav_admin_settings);
            }

            if (iv != null) iv.setColorFilter(isActive ? activeColor : inactiveColor);
            if (tv != null) tv.setTextColor(isActive ? activeColor : inactiveColor);
        }
    }

    public void showDashboardWorkspace() {
        updateAdminNavHighlight(navDashboard);
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_dashboard, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (dashboardController != null) {
            dashboardController.bindAndRefresh(view);
        }
    }

    public void showReportsWorkspace() {
        updateAdminNavHighlight(navSales);
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_sales_reports, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (reportsController != null) {
            reportsController.bindAndRefresh(view);
        }
    }

    public void showReportsWorkspace(int initialTab) {
        if (reportsController != null) {
            reportsController.setActiveTab(initialTab);
        }
        showReportsWorkspace();
    }

    public void showMenuWorkspace() {
        updateAdminNavHighlight(navMenu);
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_menu, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (menuController != null) {
            menuController.bindAndRefresh(view);
        }
    }

    public void showCustomizationsWorkspace() {
        updateAdminNavHighlight(navMenu);
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_customizations, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (menuController != null) {
            menuController.bindAndRefreshCustomizations(view);
        }
    }

    public void showEmployeesWorkspace() {
        updateAdminNavHighlight(navEmployees);
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_employees_team, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (employeesController != null) {
            employeesController.bindAndRefresh(view);
        }
    }

    public void showEmployeesWorkspace(int initialTab) {
        if (employeesController != null) {
            employeesController.setActiveTab(initialTab);
        }
        showEmployeesWorkspace();
    }

    public void showSettingsWorkspace() {
        updateAdminNavHighlight(navSettings);
        containerAdminWorkspace.removeAllViews();
        LayoutInflater.from(this).inflate(R.layout.view_admin_settings, containerAdminWorkspace, true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAllAdminViews();
    }

    public void refreshAllAdminViews() {
        if (dashboardController != null) dashboardController.refresh();
        if (reportsController != null) reportsController.refresh();
        if (menuController != null) menuController.refresh();
        if (employeesController != null) employeesController.refresh();
    }
}
