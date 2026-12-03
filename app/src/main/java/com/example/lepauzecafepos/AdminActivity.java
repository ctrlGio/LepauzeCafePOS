package com.example.lepauzecafepos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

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
        View navDashboard = findViewById(R.id.nav_admin_dashboard);
        View navSales = findViewById(R.id._report_admin_sales);
        View navMenu = findViewById(R.id.nav_admin_menu);
        View navEmployees = findViewById(R.id.nav_admin_employees);
        View navSettings = findViewById(R.id.nav_admin_settings);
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
                // TODO: Open Settings screen or show settings dialog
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

    public void showDashboardWorkspace() {
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_dashboard, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (dashboardController != null) {
            dashboardController.bindAndRefresh(view);
        }
    }

    public void showReportsWorkspace() {
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_sales_reports, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (reportsController != null) {
            reportsController.bindAndRefresh(view);
        }
    }

    public void showMenuWorkspace() {
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_menu, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (menuController != null) {
            menuController.bindAndRefresh(view);
        }
    }

    public void showEmployeesWorkspace() {
        containerAdminWorkspace.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.view_admin_employees_team, containerAdminWorkspace, false);
        containerAdminWorkspace.addView(view);
        if (employeesController != null) {
            employeesController.bindAndRefresh(view);
        }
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
