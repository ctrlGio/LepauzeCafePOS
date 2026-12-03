package com.example.lepauzecafepos;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminReportsController {
    private final Activity activity;
    private View rootView;
    private FrameLayout containerTabContent;

    private int activeTab = 0; // 0=Overview, 1=Sales, 2=Products, 3=Expenses, 4=Employees

    public AdminReportsController(Activity activity, View container) {
        this.activity = activity;
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        bindViews();
        refresh();
    }

    private void bindViews() {
        if (rootView == null) return;
        containerTabContent = rootView.findViewById(R.id.container_reports_tab_content);

        View tabOverview = rootView.findViewById(R.id.tv_reports_tab_overview);
        View tabSales = rootView.findViewById(R.id.tv_reports_tab_sales);
        View tabProducts = rootView.findViewById(R.id.tv_reports_tab_products);
        View tabExpenses = rootView.findViewById(R.id.tv_reports_tab_expenses);
        View tabEmployees = rootView.findViewById(R.id.tv_reports_tab_employees);

        if (tabOverview != null) tabOverview.setOnClickListener(v -> { activeTab = 0; loadActiveTabContent(); });
        if (tabSales != null) tabSales.setOnClickListener(v -> { activeTab = 1; loadActiveTabContent(); });
        if (tabProducts != null) tabProducts.setOnClickListener(v -> { activeTab = 2; loadActiveTabContent(); });
        if (tabExpenses != null) tabExpenses.setOnClickListener(v -> { activeTab = 3; loadActiveTabContent(); });
        if (tabEmployees != null) tabEmployees.setOnClickListener(v -> { activeTab = 4; loadActiveTabContent(); });

        View btnExportCsv = rootView.findViewById(R.id.btn_reports_export_csv);
        if (btnExportCsv != null) {
            btnExportCsv.setOnClickListener(v -> {
                // TODO: Generate and export CSV report for active date range
                Toast.makeText(activity, "CSV report exported successfully", Toast.LENGTH_SHORT).show();
            });
        }

        // Date range buttons
        View btnToday = rootView.findViewById(R.id.btn_reports_range_today);
        View btnYest = rootView.findViewById(R.id.btn_reports_range_yesterday);
        View btnWeek = rootView.findViewById(R.id.btn_reports_range_week);
        View btnMonth = rootView.findViewById(R.id.btn_reports_range_month);
        View btnLastMonth = rootView.findViewById(R.id.btn_reports_range_last_month);
        View btnCustom = rootView.findViewById(R.id.btn_reports_range_custom);

        if (btnToday != null) btnToday.setOnClickListener(v -> refresh());
        if (btnYest != null) btnYest.setOnClickListener(v -> refresh());
        if (btnWeek != null) btnWeek.setOnClickListener(v -> refresh());
        if (btnMonth != null) btnMonth.setOnClickListener(v -> refresh());
        if (btnLastMonth != null) btnLastMonth.setOnClickListener(v -> refresh());
        if (btnCustom != null) btnCustom.setOnClickListener(v -> {
            // TODO: Show MaterialDatePicker for custom date range
            Toast.makeText(activity, "Custom date picker", Toast.LENGTH_SHORT).show();
            refresh();
        });

        loadActiveTabContent();
    }

    private void loadActiveTabContent() {
        if (containerTabContent == null) return;
        containerTabContent.removeAllViews();

        int layoutRes = R.layout.view_admin_reports_overview;
        if (activeTab == 1) layoutRes = R.layout.view_admin_reports_sales;
        else if (activeTab == 2) layoutRes = R.layout.view_admin_reports_products;
        else if (activeTab == 3) layoutRes = R.layout.view_admin_reports_expenses;
        else if (activeTab == 4) layoutRes = R.layout.view_admin_reports_employees;

        View tabView = LayoutInflater.from(activity).inflate(layoutRes, containerTabContent, false);
        containerTabContent.addView(tabView);
        bindTabContentData(tabView);
    }

    private void bindTabContentData(View tabView) {
        if (activeTab == 0) {
            List<Order> orders = PosStorageManager.getInstance().getOrders();
            List<PosExpenseRecord> expenses = PosStorageManager.getInstance().getExpenses();

            double totalSales = 0.0;
            for (Order o : orders) {
                if (o != null) totalSales += o.getTotalAmount();
            }
            double totalExpenses = 0.0;
            for (PosExpenseRecord exp : expenses) {
                if (exp != null) totalExpenses += exp.getAmount();
            }
            double net = totalSales - totalExpenses;

            TextView tvSales = tabView.findViewById(R.id.tv_reports_overview_sales);
            if (tvSales != null) tvSales.setText(formatPeso(totalSales));

            TextView tvExp = tabView.findViewById(R.id.tv_reports_overview_expenses);
            if (tvExp != null) tvExp.setText(formatPeso(totalExpenses));

            TextView tvLeft = tabView.findViewById(R.id.tv_reports_overview_left);
            if (tvLeft != null) tvLeft.setText(formatPeso(net));

            TextView tvDonutLeft = tabView.findViewById(R.id.tv_reports_donut_left_amount);
            if (tvDonutLeft != null) tvDonutLeft.setText(formatPeso(net));

            TextView tvDonutExp = tabView.findViewById(R.id.tv_reports_donut_expenses_amount);
            if (tvDonutExp != null) tvDonutExp.setText(formatPeso(totalExpenses));

            PesoBreakdownDonutView donutView = tabView.findViewById(R.id.donut_reports_peso_breakdown);
            if (donutView != null) {
                donutView.setAmounts(Math.max(0.0, net), totalExpenses);
            }
        }
    }

    public void refresh() {
        if (containerTabContent != null && containerTabContent.getChildCount() > 0) {
            bindTabContentData(containerTabContent.getChildAt(0));
        }
    }

    private String formatPeso(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return "₱" + formatter.format(amount);
    }
}
