package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminDashboardController {
    private final Activity activity;
    private View rootView;

    private TextView tvDateLabel;
    private TextView tvSummaryHeroAmount;
    private TextView tvSummarySalesMade;
    private TextView tvSummaryAverageSale;
    private TextView tvSummaryExpenses;
    private TextView tvSummaryLeftAfterExpenses;
    private TextView chipSummaryCashTotal;

    private TextView tvKpiNetSales;
    private TextView tvKpiTransactions;
    private TextView tvKpiAverageSale;
    private TextView tvKpiActiveShifts;

    private SalesExpensesChartView salesExpensesChartView;
    private PesoBreakdownDonutView paymentMixDonutView;

    private int selectedRangeDays = 0; // 0 = Today, 7 = 7 Days, 30 = 30 Days
    private boolean isSummaryYesterday = false;

    public AdminDashboardController(Activity activity, View container) {
        this.activity = activity;
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        bindViews();
        refresh();
    }

    private void bindViews() {
        if (rootView == null) return;
        tvDateLabel = rootView.findViewById(R.id.tv_dashboard_date_label);
        tvSummaryHeroAmount = rootView.findViewById(R.id.tv_dashboard_summary_hero_amount);
        tvSummarySalesMade = rootView.findViewById(R.id.tv_summary_sales_made);
        tvSummaryAverageSale = rootView.findViewById(R.id.tv_summary_average_sale);
        tvSummaryExpenses = rootView.findViewById(R.id.tv_summary_expenses);
        tvSummaryLeftAfterExpenses = rootView.findViewById(R.id.tv_summary_left_after_expenses);
        chipSummaryCashTotal = rootView.findViewById(R.id.chip_summary_cash_total);

        tvKpiNetSales = rootView.findViewById(R.id.tv_kpi_net_sales);
        tvKpiTransactions = rootView.findViewById(R.id.tv_kpi_transactions);
        tvKpiAverageSale = rootView.findViewById(R.id.tv_kpi_average_sale);
        tvKpiActiveShifts = rootView.findViewById(R.id.tv_kpi_active_shifts);

        salesExpensesChartView = rootView.findViewById(R.id.chart_dashboard_sales_overview);
        paymentMixDonutView = rootView.findViewById(R.id.donut_dashboard_payment_mix);

        // Range pills: Today, 7 Days, 30 Days
        View pillToday = rootView.findViewById(R.id.pill_dashboard_range_today);
        View pill7d = rootView.findViewById(R.id.pill_dashboard_range_7d);
        View pill30d = rootView.findViewById(R.id.pill_dashboard_range_30d);

        if (pillToday != null) {
            pillToday.setOnClickListener(v -> {
                selectedRangeDays = 0;
                updateRangePillStyles();
                refresh();
            });
        }
        if (pill7d != null) {
            pill7d.setOnClickListener(v -> {
                selectedRangeDays = 7;
                updateRangePillStyles();
                refresh();
            });
        }
        if (pill30d != null) {
            pill30d.setOnClickListener(v -> {
                selectedRangeDays = 30;
                updateRangePillStyles();
                refresh();
            });
        }

        // Summary Toggles: Today vs Yesterday
        View btnSumToday = rootView.findViewById(R.id.btn_summary_day_today);
        View btnSumYesterday = rootView.findViewById(R.id.btn_summary_day_yesterday);
        if (btnSumToday != null) {
            btnSumToday.setOnClickListener(v -> {
                isSummaryYesterday = false;
                updateSummaryDayStyles();
                refresh();
            });
        }
        if (btnSumYesterday != null) {
            btnSumYesterday.setOnClickListener(v -> {
                isSummaryYesterday = true;
                updateSummaryDayStyles();
                refresh();
            });
        }

        // Quick action buttons
        View addItemsBtn = rootView.findViewById(R.id.btn_quick_add_items);
        if (addItemsBtn != null && activity instanceof AdminActivity) {
            addItemsBtn.setOnClickListener(v -> ((AdminActivity) activity).showMenuWorkspace());
        }

        View viewReportsBtn = rootView.findViewById(R.id.btn_quick_view_reports);
        if (viewReportsBtn != null && activity instanceof AdminActivity) {
            viewReportsBtn.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(0));
        }

        View seeFullReport = rootView.findViewById(R.id.btn_dashboard_see_full_report);
        if (seeFullReport != null && activity instanceof AdminActivity) {
            seeFullReport.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(0));
        }

        View viewSalesRepo = rootView.findViewById(R.id.btn_dashboard_view_sales_report);
        if (viewSalesRepo != null && activity instanceof AdminActivity) {
            viewSalesRepo.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(1)); // Sales tab
        }

        View viewShifts = rootView.findViewById(R.id.btn_dashboard_view_shifts);
        if (viewShifts != null && activity instanceof AdminActivity) {
            viewShifts.setOnClickListener(v -> ((AdminActivity) activity).showEmployeesWorkspace(2)); // Shifts tab
        }

        View productReport = rootView.findViewById(R.id.btn_dashboard_product_report);
        if (productReport != null && activity instanceof AdminActivity) {
            productReport.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(2)); // Products tab
        }

        View viewAllTx = rootView.findViewById(R.id.btn_dashboard_view_all_transactions);
        if (viewAllTx != null && activity instanceof AdminActivity) {
            viewAllTx.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(4)); // Employees tab inside Sales Reports
        }

        View salesExpDetails = rootView.findViewById(R.id.btn_dashboard_sales_expenses_details);
        if (salesExpDetails != null && activity instanceof AdminActivity) {
            salesExpDetails.setOnClickListener(v -> ((AdminActivity) activity).showReportsWorkspace(0));
        }
    }

    private void updateRangePillStyles() {
        if (rootView == null) return;
        TextView p0 = rootView.findViewById(R.id.pill_dashboard_range_today);
        TextView p7 = rootView.findViewById(R.id.pill_dashboard_range_7d);
        TextView p30 = rootView.findViewById(R.id.pill_dashboard_range_30d);

        TextView[] pills = new TextView[]{p0, p7, p30};
        int[] days = new int[]{0, 7, 30};

        for (int i = 0; i < pills.length; i++) {
            if (pills[i] == null) continue;
            boolean isSelected = (selectedRangeDays == days[i]);
            if (isSelected) {
                pills[i].setBackgroundResource(R.drawable.rounded_white_background);
                pills[i].setBackgroundTintList(ColorStateList.valueOf(android.graphics.Color.parseColor("#0F7648")));
                pills[i].setTextColor(android.graphics.Color.WHITE);
            } else {
                pills[i].setBackgroundResource(0);
                pills[i].setBackgroundTintList(null);
                pills[i].setTextColor(android.graphics.Color.parseColor("#111827"));
            }
        }
    }

    private void updateSummaryDayStyles() {
        if (rootView == null) return;
        TextView bToday = rootView.findViewById(R.id.btn_summary_day_today);
        TextView bYest = rootView.findViewById(R.id.btn_summary_day_yesterday);

        if (bToday != null) {
            bToday.setBackgroundTintList(ColorStateList.valueOf(isSummaryYesterday ? 0x00000000 : 0xFFFFFFFF));
            bToday.setTextColor(isSummaryYesterday ? 0xFF6B7280 : 0xFF111827);
        }
        if (bYest != null) {
            bYest.setBackgroundTintList(ColorStateList.valueOf(isSummaryYesterday ? 0xFFFFFFFF : 0x00000000));
            bYest.setTextColor(isSummaryYesterday ? 0xFF111827 : 0xFF6B7280);
        }
    }

    public void refresh() {
        if (rootView == null) return;

        SimpleDateFormat sdfDate = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault());
        if (tvDateLabel != null) {
            tvDateLabel.setText(sdfDate.format(new Date()));
        }

        long now = System.currentTimeMillis();
        long startTime = 0L;
        long endTime = Long.MAX_VALUE;

        if (selectedRangeDays > 0) {
            startTime = now - (selectedRangeDays * 24L * 60L * 60L * 1000L);
        } else {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            if (isSummaryYesterday) {
                cal.add(Calendar.DAY_OF_YEAR, -1);
                startTime = cal.getTimeInMillis();
                Calendar calEnd = Calendar.getInstance();
                calEnd.setTimeInMillis(startTime);
                calEnd.set(Calendar.HOUR_OF_DAY, 23);
                calEnd.set(Calendar.MINUTE, 59);
                calEnd.set(Calendar.SECOND, 59);
                calEnd.set(Calendar.MILLISECOND, 999);
                endTime = calEnd.getTimeInMillis();
            } else {
                startTime = cal.getTimeInMillis();
            }
        }

        List<Order> allOrders = PosStorageManager.getInstance().getOrders();
        List<PosExpenseRecord> allExpenses = PosStorageManager.getInstance().getExpenses();

        List<Order> filteredOrders = new ArrayList<>();
        for (Order o : allOrders) {
            if (o != null && o.getCreatedAtMillis() >= startTime && o.getCreatedAtMillis() <= endTime) {
                filteredOrders.add(o);
            }
        }

        List<PosExpenseRecord> filteredExpenses = new ArrayList<>();
        for (PosExpenseRecord exp : allExpenses) {
            if (exp != null && exp.getTimestampMillis() >= startTime && exp.getTimestampMillis() <= endTime) {
                filteredExpenses.add(exp);
            }
        }

        double totalSales = 0.0;
        double totalExpenses = 0.0;
        int txCount = filteredOrders.size();

        for (Order o : filteredOrders) {
            totalSales += o.getTotalAmount();
        }

        for (PosExpenseRecord exp : filteredExpenses) {
            totalExpenses += exp.getAmount();
        }

        double avgSale = txCount > 0 ? (totalSales / txCount) : 0.0;
        double leftAfter = totalSales - totalExpenses;

        if (tvSummaryHeroAmount != null) tvSummaryHeroAmount.setText(formatPeso(totalSales));
        if (tvSummarySalesMade != null) tvSummarySalesMade.setText(String.valueOf(txCount));
        if (tvSummaryAverageSale != null) tvSummaryAverageSale.setText(formatPeso(avgSale));
        if (tvSummaryExpenses != null) tvSummaryExpenses.setText(formatPeso(totalExpenses));
        if (tvSummaryLeftAfterExpenses != null) tvSummaryLeftAfterExpenses.setText(formatPeso(leftAfter));
        if (chipSummaryCashTotal != null) chipSummaryCashTotal.setText("Cash " + formatPeso(totalSales));

        if (tvKpiNetSales != null) tvKpiNetSales.setText(formatPeso(totalSales));
        if (tvKpiTransactions != null) tvKpiTransactions.setText(String.valueOf(txCount));
        if (tvKpiAverageSale != null) tvKpiAverageSale.setText(formatPeso(avgSale));
        if (tvKpiActiveShifts != null) {
            boolean active = PosStorageManager.getInstance().hasActiveShift();
            tvKpiActiveShifts.setText(active ? "1" : "0");
        }

        if (paymentMixDonutView != null) {
            paymentMixDonutView.setAmounts(Math.max(0.0, leftAfter), totalExpenses);
        }

        if (salesExpensesChartView != null) {
            List<SalesExpensesChartView.DataPoint> points = new ArrayList<>();
            if (filteredOrders.isEmpty() && filteredExpenses.isEmpty()) {
                salesExpensesChartView.clearData();
            } else {
                points.add(new SalesExpensesChartView.DataPoint("Period", totalSales, totalExpenses));
                salesExpensesChartView.setDataPoints(points);
            }
        }
    }

    private String formatPeso(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return "₱" + formatter.format(amount);
    }
}
