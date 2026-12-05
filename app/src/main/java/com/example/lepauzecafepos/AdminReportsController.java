package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminReportsController {
    private final Activity activity;
    private View rootView;
    private FrameLayout containerTabContent;

    private int activeTab = 0; // 0=Overview, 1=Sales, 2=Products, 3=Expenses, 4=Employees
    private int selectedRange = 0; // 0=Today, 1=Yesterday, 2=Week, 3=Month, 4=LastMonth, 5=Custom
    private long customStartTime = 0L;
    private long customEndTime = Long.MAX_VALUE;

    public AdminReportsController(Activity activity, View container) {
        this.activity = activity;
    }

    public void setActiveTab(int tabIndex) {
        this.activeTab = tabIndex;
        if (rootView != null) {
            updateTabHighlightStyles();
            loadActiveTabContent();
        }
    }

    public void setSelectedRange(int rangeIndex) {
        this.selectedRange = rangeIndex;
        if (rootView != null) {
            updateRangePillStyles();
            refresh();
        }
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

        if (tabOverview != null) tabOverview.setOnClickListener(v -> setActiveTab(0));
        if (tabSales != null) tabSales.setOnClickListener(v -> setActiveTab(1));
        if (tabProducts != null) tabProducts.setOnClickListener(v -> setActiveTab(2));
        if (tabExpenses != null) tabExpenses.setOnClickListener(v -> setActiveTab(3));
        if (tabEmployees != null) tabEmployees.setOnClickListener(v -> setActiveTab(4));

        View btnExportCsv = rootView.findViewById(R.id.btn_reports_export_csv);
        if (btnExportCsv != null) {
            btnExportCsv.setOnClickListener(v -> {
                List<Order> orders = PosStorageManager.getInstance().getOrders();
                List<PosExpenseRecord> expenses = PosStorageManager.getInstance().getExpenses();
                CsvReportExporter.exportSalesAndExpensesCsv(activity, orders, expenses);
            });
        }

        // Date range buttons
        View btnToday = rootView.findViewById(R.id.btn_reports_range_today);
        View btnYest = rootView.findViewById(R.id.btn_reports_range_yesterday);
        View btnWeek = rootView.findViewById(R.id.btn_reports_range_week);
        View btnMonth = rootView.findViewById(R.id.btn_reports_range_month);
        View btnLastMonth = rootView.findViewById(R.id.btn_reports_range_last_month);
        View btnCustom = rootView.findViewById(R.id.btn_reports_range_custom);

        if (btnToday != null) btnToday.setOnClickListener(v -> setSelectedRange(0));
        if (btnYest != null) btnYest.setOnClickListener(v -> setSelectedRange(1));
        if (btnWeek != null) btnWeek.setOnClickListener(v -> setSelectedRange(2));
        if (btnMonth != null) btnMonth.setOnClickListener(v -> setSelectedRange(3));
        if (btnLastMonth != null) btnLastMonth.setOnClickListener(v -> setSelectedRange(4));
        if (btnCustom != null) btnCustom.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(activity, (view, year, month, dayOfMonth) -> {
                java.util.Calendar chosen = java.util.Calendar.getInstance();
                chosen.set(year, month, dayOfMonth, 0, 0, 0);
                chosen.set(java.util.Calendar.MILLISECOND, 0);
                long start = chosen.getTimeInMillis();

                java.util.Calendar chosenEnd = java.util.Calendar.getInstance();
                chosenEnd.set(year, month, dayOfMonth, 23, 59, 59);
                chosenEnd.set(java.util.Calendar.MILLISECOND, 999);
                long end = chosenEnd.getTimeInMillis();

                customStartTime = start;
                customEndTime = end;
                setSelectedRange(5);
                Toast.makeText(activity, "Reports filtered for date: " + (month + 1) + "/" + dayOfMonth + "/" + year, Toast.LENGTH_SHORT).show();
            }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });

        updateTabHighlightStyles();
        updateRangePillStyles();
        loadActiveTabContent();
    }

    private void updateTabHighlightStyles() {
        if (rootView == null) return;
        TextView tvOverview = rootView.findViewById(R.id.tv_reports_tab_overview);
        TextView tvSales = rootView.findViewById(R.id.tv_reports_tab_sales);
        TextView tvProducts = rootView.findViewById(R.id.tv_reports_tab_products);
        TextView tvExpenses = rootView.findViewById(R.id.tv_reports_tab_expenses);
        TextView tvEmployees = rootView.findViewById(R.id.tv_reports_tab_employees);

        TextView[] tabs = new TextView[]{tvOverview, tvSales, tvProducts, tvExpenses, tvEmployees};
        int activeGreen = Color.parseColor("#0F7648");
        int inactiveGray = Color.parseColor("#6B7280");

        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i] == null) continue;
            boolean isActive = (i == activeTab);
            tabs[i].setTextColor(isActive ? activeGreen : inactiveGray);
            tabs[i].setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void updateRangePillStyles() {
        if (rootView == null) return;
        MaterialButton btnToday = rootView.findViewById(R.id.btn_reports_range_today);
        MaterialButton btnYest = rootView.findViewById(R.id.btn_reports_range_yesterday);
        MaterialButton btnWeek = rootView.findViewById(R.id.btn_reports_range_week);
        MaterialButton btnMonth = rootView.findViewById(R.id.btn_reports_range_month);
        MaterialButton btnLastMonth = rootView.findViewById(R.id.btn_reports_range_last_month);
        MaterialButton btnCustom = rootView.findViewById(R.id.btn_reports_range_custom);

        MaterialButton[] pills = new MaterialButton[]{btnToday, btnYest, btnWeek, btnMonth, btnLastMonth, btnCustom};
        int activeGreen = Color.parseColor("#0F7648");
        int softGreenFill = Color.parseColor("#E4F3EC");
        int neutralText = Color.parseColor("#374151");
        int neutralStroke = Color.parseColor("#D1D5DB");

        for (int i = 0; i < pills.length; i++) {
            if (pills[i] == null) continue;
            boolean isActive = (i == selectedRange);
            pills[i].setTextColor(isActive ? activeGreen : neutralText);
            pills[i].setStrokeColor(ColorStateList.valueOf(isActive ? activeGreen : neutralStroke));
            pills[i].setBackgroundTintList(ColorStateList.valueOf(isActive ? softGreenFill : Color.TRANSPARENT));
            pills[i].setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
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
        long startTime = 0L;
        long endTime = Long.MAX_VALUE;

        if (selectedRange == 0) { // Today
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            startTime = cal.getTimeInMillis();
        } else if (selectedRange == 1) { // Yesterday
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            startTime = cal.getTimeInMillis();

            Calendar calEnd = Calendar.getInstance();
            calEnd.setTimeInMillis(startTime);
            calEnd.set(Calendar.HOUR_OF_DAY, 23);
            calEnd.set(Calendar.MINUTE, 59);
            calEnd.set(Calendar.SECOND, 59);
            calEnd.set(Calendar.MILLISECOND, 999);
            endTime = calEnd.getTimeInMillis();
        } else if (selectedRange == 2) { // Week
            startTime = System.currentTimeMillis() - (7L * 24L * 60L * 60L * 1000L);
        } else if (selectedRange == 3) { // Month
            startTime = System.currentTimeMillis() - (30L * 24L * 60L * 60L * 1000L);
        } else if (selectedRange == 4) { // Last Month
            startTime = System.currentTimeMillis() - (60L * 24L * 60L * 60L * 1000L);
            endTime = System.currentTimeMillis() - (30L * 24L * 60L * 60L * 1000L);
        } else if (selectedRange == 5) { // Custom
            startTime = customStartTime;
            endTime = customEndTime;
        }

        List<Order> allOrders = PosStorageManager.getInstance().getOrders();
        List<PosExpenseRecord> allExpenses = PosStorageManager.getInstance().getExpenses();

        List<Order> orders = new ArrayList<>();
        for (Order o : allOrders) {
            if (o != null && o.getCreatedAtMillis() >= startTime && o.getCreatedAtMillis() <= endTime) {
                orders.add(o);
            }
        }

        List<PosExpenseRecord> expenses = new ArrayList<>();
        for (PosExpenseRecord exp : allExpenses) {
            if (exp != null && exp.getTimestampMillis() >= startTime && exp.getTimestampMillis() <= endTime) {
                expenses.add(exp);
            }
        }

        if (activeTab == 0) {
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
        } else if (activeTab == 1) { // Sales Tab
            double totalSales = 0.0;
            int orderCount = orders.size();
            double dineInTotal = 0.0;
            int dineInCount = 0;
            double takeOutTotal = 0.0;
            int takeOutCount = 0;

            for (Order o : orders) {
                if (o == null) continue;
                totalSales += o.getTotalAmount();
                if ("Take Out".equalsIgnoreCase(o.getOrderType())) {
                    takeOutTotal += o.getTotalAmount();
                    takeOutCount++;
                } else {
                    dineInTotal += o.getTotalAmount();
                    dineInCount++;
                }
            }

            double avgSale = orderCount > 0 ? (totalSales / orderCount) : 0.0;

            TextView tvSalesTotal = tabView.findViewById(R.id.tv_reports_sales_total);
            if (tvSalesTotal != null) tvSalesTotal.setText(formatPeso(totalSales));

            TextView tvSalesCount = tabView.findViewById(R.id.tv_reports_sales_count);
            if (tvSalesCount != null) tvSalesCount.setText(String.valueOf(orderCount));

            TextView tvSalesAverage = tabView.findViewById(R.id.tv_reports_sales_average);
            if (tvSalesAverage != null) tvSalesAverage.setText(formatPeso(avgSale));

            TextView tvSalesDiscounts = tabView.findViewById(R.id.tv_reports_sales_discounts);
            if (tvSalesDiscounts != null) tvSalesDiscounts.setText("₱0.00");

            double dineInPct = orderCount > 0 ? (dineInCount * 100.0 / orderCount) : 0.0;
            double takeOutPct = orderCount > 0 ? (takeOutCount * 100.0 / orderCount) : 0.0;

            TextView tvDineIn = tabView.findViewById(R.id.tv_reports_sales_dine_in_summary);
            if (tvDineIn != null) {
                tvDineIn.setText(String.format(Locale.US, "Dine in · %.0f%%   —   ₱%.2f", dineInPct, dineInTotal));
            }

            TextView tvTakeOut = tabView.findViewById(R.id.tv_reports_sales_take_out_summary);
            if (tvTakeOut != null) {
                tvTakeOut.setText(String.format(Locale.US, "Take out · %.0f%%   —   ₱%.2f", takeOutPct, takeOutTotal));
            }

            SalesExpensesChartView salesChart = tabView.findViewById(R.id.chart_reports_sales_only);
            if (salesChart != null) {
                if (orders.isEmpty()) {
                    salesChart.clearData();
                } else {
                    List<SalesExpensesChartView.DataPoint> points = new ArrayList<>();
                    points.add(new SalesExpensesChartView.DataPoint("Period", totalSales, 0.0));
                    salesChart.setDataPoints(points);
                }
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
