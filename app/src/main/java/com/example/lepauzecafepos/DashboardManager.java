package com.example.lepauzecafepos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardManager {

    public static class OnDutyEmployee {
        public final String name;
        public final String role;
        public final String shiftLabel;

        public OnDutyEmployee(String name, String role, String shiftLabel) {
            this.name = (name == null || name.trim().isEmpty()) ? "Staff Member" : name.trim();
            this.role = (role == null || role.trim().isEmpty()) ? "Barista" : role.trim();
            this.shiftLabel = (shiftLabel == null || shiftLabel.trim().isEmpty()) ? "On Duty" : shiftLabel.trim();
        }
    }

    public static class ProductSalesItem {
        public final String productName;
        public final int quantitySold;

        public ProductSalesItem(String productName, int quantitySold) {
            this.productName = (productName == null || productName.trim().isEmpty()) ? "Unnamed Item" : productName.trim();
            this.quantitySold = Math.max(0, quantitySold);
        }
    }

    private final Context context;
    private final View rootView;

    private TextView tvDashboardDateLabel;
    private TextView tvDashTodaySales;
    private TextView tvDashTodayOrders;
    private TextView tvDashAvgTicket;
    private TextView tvDashSevenDayTotal;
    private FrameLayout dashboardSevenDayChartContainer;
    private TextView tvOnDutyCount;
    private LinearLayout onDutyEmployeesContainer;
    private LinearLayout topBestSellersContainer;

    private final List<SalesManager.RecordEntry> salesEntries = new ArrayList<SalesManager.RecordEntry>();
    private final List<OnDutyEmployee> onDutyEmployees = new ArrayList<OnDutyEmployee>();
    private final List<ProductSalesItem> productSalesList = new ArrayList<ProductSalesItem>();

    private final Locale phLocale = Locale.forLanguageTag("en-PH");
    private final NumberFormat pesoFormat = NumberFormat.getCurrencyInstance(phLocale);
    private final SimpleDateFormat todayLabelFormat = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());
    private final SimpleDateFormat dayShortFormat = new SimpleDateFormat("EEE", Locale.getDefault());

    public DashboardManager(Context context, View rootView) {
        this.context = context;
        this.rootView = rootView;

        bindViews();
        seedSampleDashboardData();
        refreshAll();
    }

    private void bindViews() {
        tvDashboardDateLabel = rootView.findViewById(R.id.tvDashboardDateLabel);
        tvDashTodaySales = rootView.findViewById(R.id.tvDashTodaySales);
        tvDashTodayOrders = rootView.findViewById(R.id.tvDashTodayOrders);
        tvDashAvgTicket = rootView.findViewById(R.id.tvDashAvgTicket);
        tvDashSevenDayTotal = rootView.findViewById(R.id.tvDashSevenDayTotal);
        dashboardSevenDayChartContainer = rootView.findViewById(R.id.dashboardSevenDayChartContainer);
        tvOnDutyCount = rootView.findViewById(R.id.tvOnDutyCount);
        onDutyEmployeesContainer = rootView.findViewById(R.id.onDutyEmployeesContainer);
        topBestSellersContainer = rootView.findViewById(R.id.topBestSellersContainer);
    }

    public void setSalesEntries(List<SalesManager.RecordEntry> entries) {
        salesEntries.clear();
        if (entries != null) {
            salesEntries.addAll(entries);
        }
        refreshAll();
    }

    public void setOnDutyEmployees(List<OnDutyEmployee> employees) {
        onDutyEmployees.clear();
        if (employees != null) {
            onDutyEmployees.addAll(employees);
        }
        renderOnDutyEmployees();
    }

    public void setProductSales(List<ProductSalesItem> items) {
        productSalesList.clear();
        if (items != null) {
            productSalesList.addAll(items);
        }
        renderTopBestSellers();
    }

    private void seedSampleDashboardData() {
        salesEntries.clear();
        Calendar nowCal = Calendar.getInstance();
        for (int dayOffset = 6; dayOffset >= 0; dayOffset--) {
            Calendar day = (Calendar) nowCal.clone();
            day.add(Calendar.DAY_OF_YEAR, -dayOffset);

            Calendar m1 = (Calendar) day.clone();
            m1.set(Calendar.HOUR_OF_DAY, 9);
            m1.set(Calendar.MINUTE, 20);
            salesEntries.add(new SalesManager.RecordEntry(m1.getTimeInMillis(), 2450.0 + (dayOffset % 3) * 350.0, "Morning Shift", "Barista Aron"));

            Calendar m2 = (Calendar) day.clone();
            m2.set(Calendar.HOUR_OF_DAY, 15);
            m2.set(Calendar.MINUTE, 30);
            salesEntries.add(new SalesManager.RecordEntry(m2.getTimeInMillis(), 3120.0 + (dayOffset % 4) * 250.0, "Afternoon Shift", "Barista Gian"));
        }

        onDutyEmployees.clear();
        onDutyEmployees.add(new OnDutyEmployee("Barista Aron", "Head Barista", "Morning / Mid Shift"));
        onDutyEmployees.add(new OnDutyEmployee("Barista Gian", "Barista", "Afternoon Shift"));
        onDutyEmployees.add(new OnDutyEmployee("Barista Ryan", "Cashier & Barista", "Closing Shift"));

        productSalesList.clear();
        productSalesList.add(new ProductSalesItem("Spanish Latte", 64));
        productSalesList.add(new ProductSalesItem("Sea Salt Latte", 52));
        productSalesList.add(new ProductSalesItem("Caramel Macchiato", 41));
        productSalesList.add(new ProductSalesItem("Americano", 35));
        productSalesList.add(new ProductSalesItem("Matcha Latte", 29));
        productSalesList.add(new ProductSalesItem("Croissant", 18));
    }

    public void refreshAll() {
        long now = System.currentTimeMillis();
        if (tvDashboardDateLabel != null) {
            tvDashboardDateLabel.setText("Today's Overview • " + todayLabelFormat.format(new Date(now)));
        }

        long todayStart = startOfDay(now);
        long todayEnd = endOfDay(now);

        double todaySales = 0.0;
        int todayOrders = 0;
        for (int i = 0; i < salesEntries.size(); i++) {
            SalesManager.RecordEntry entry = salesEntries.get(i);
            if (entry.timestampMillis >= todayStart && entry.timestampMillis <= todayEnd) {
                todaySales += entry.amount;
                todayOrders += 1;
            }
        }

        double avgTicket = (todayOrders > 0) ? (todaySales / todayOrders) : 0.0;

        if (tvDashTodaySales != null) tvDashTodaySales.setText(pesoFormat.format(todaySales));
        if (tvDashTodayOrders != null) tvDashTodayOrders.setText(String.valueOf(todayOrders));
        if (tvDashAvgTicket != null) tvDashAvgTicket.setText(pesoFormat.format(avgTicket));

        Map<String, Double> sevenDaySeries = buildLastSevenDaysSales(now);
        double sevenDayTotal = 0.0;
        for (Double val : sevenDaySeries.values()) {
            if (val != null) sevenDayTotal += val;
        }
        if (tvDashSevenDayTotal != null) tvDashSevenDayTotal.setText(pesoFormat.format(sevenDayTotal));

        renderSevenDayLineChart(sevenDaySeries);
        renderOnDutyEmployees();
        renderTopBestSellers();
    }

    private Map<String, Double> buildLastSevenDaysSales(long referenceMillis) {
        Map<String, Double> series = new LinkedHashMap<String, Double>();
        Calendar base = Calendar.getInstance();
        base.setTimeInMillis(referenceMillis);

        for (int offset = 6; offset >= 0; offset--) {
            Calendar dayCal = (Calendar) base.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, -offset);
            long dStart = startOfDay(dayCal.getTimeInMillis());
            long dEnd = endOfDay(dStart);

            double dayTotal = 0.0;
            for (int i = 0; i < salesEntries.size(); i++) {
                SalesManager.RecordEntry entry = salesEntries.get(i);
                if (entry.timestampMillis >= dStart && entry.timestampMillis <= dEnd) {
                    dayTotal += entry.amount;
                }
            }
            series.put(dayShortFormat.format(new Date(dStart)), dayTotal);
        }
        return series;
    }

    private void renderSevenDayLineChart(Map<String, Double> series) {
        if (dashboardSevenDayChartContainer == null) return;
        dashboardSevenDayChartContainer.removeAllViews();

        final List<String> labels = new ArrayList<String>(series.keySet());
        final List<Double> values = new ArrayList<Double>(series.values());

        dashboardSevenDayChartContainer.addView(new View(context) {
            private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint axisLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint xLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint areaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                gridPaint.setColor(Color.parseColor("#ECE7DC"));
                gridPaint.setStrokeWidth(1.5f);

                axisLabelPaint.setColor(Color.parseColor("#817060"));
                axisLabelPaint.setTextSize(24f);
                axisLabelPaint.setTextAlign(Paint.Align.LEFT);

                xLabelPaint.setColor(Color.parseColor("#817060"));
                xLabelPaint.setTextSize(25f);
                xLabelPaint.setTextAlign(Paint.Align.CENTER);

                areaPaint.setColor(Color.parseColor("#2416A34A"));
                areaPaint.setStyle(Paint.Style.FILL);

                linePaint.setColor(Color.parseColor("#16A34A"));
                linePaint.setStrokeWidth(4.5f);
                linePaint.setStyle(Paint.Style.STROKE);
                linePaint.setStrokeCap(Paint.Cap.ROUND);
                linePaint.setStrokeJoin(Paint.Join.ROUND);

                pointPaint.setColor(Color.parseColor("#16A34A"));
                pointPaint.setStyle(Paint.Style.FILL);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0 || values.isEmpty()) return;

                float leftAxisWidth = 76f;
                float rightPad = 20f;
                float topPad = 14f;
                float bottomPad = 42f;

                float plotLeft = leftAxisWidth;
                float plotRight = Math.max(plotLeft + 40f, w - rightPad);
                float plotBottom = Math.max(topPad + 40f, h - bottomPad);
                float plotHeight = plotBottom - topPad;
                float plotWidth = plotRight - plotLeft;

                double rawMax = 1000.0;
                for (int i = 0; i < values.size(); i++) {
                    rawMax = Math.max(rawMax, values.get(i));
                }
                double maxAxisVal = Math.ceil(rawMax / 5000.0) * 5000.0;
                if (maxAxisVal <= 0) maxAxisVal = 5000.0;

                int gridSteps = 3;
                for (int i = 0; i <= gridSteps; i++) {
                    float frac = (float) i / gridSteps;
                    float y = plotBottom - frac * plotHeight;
                    canvas.drawLine(plotLeft, y, plotRight, y, gridPaint);

                    double tickVal = maxAxisVal * frac;
                    String tickText = (tickVal == 0)
                            ? "₱0"
                            : String.format(Locale.getDefault(), "₱%.0fk", tickVal / 1000.0);
                    canvas.drawText(tickText, 4f, y + 8f, axisLabelPaint);
                }

                int count = values.size();
                float stepX = (count == 1) ? 0f : plotWidth / (count - 1);
                float[] ptsX = new float[count];
                float[] ptsY = new float[count];

                for (int i = 0; i < count; i++) {
                    float x = (count == 1) ? (plotLeft + plotWidth * 0.5f) : (plotLeft + i * stepX);
                    float y = plotBottom - (float) ((values.get(i) / maxAxisVal) * plotHeight);
                    ptsX[i] = x;
                    ptsY[i] = y;
                    canvas.drawText(labels.get(i), x, h - 10f, xLabelPaint);
                }

                if (count >= 2) {
                    Path areaPath = new Path();
                    Path linePath = new Path();
                    areaPath.moveTo(ptsX[0], plotBottom);
                    areaPath.lineTo(ptsX[0], ptsY[0]);
                    linePath.moveTo(ptsX[0], ptsY[0]);

                    for (int i = 1; i < count; i++) {
                        areaPath.lineTo(ptsX[i], ptsY[i]);
                        linePath.lineTo(ptsX[i], ptsY[i]);
                    }
                    areaPath.lineTo(ptsX[count - 1], plotBottom);
                    areaPath.close();

                    canvas.drawPath(areaPath, areaPaint);
                    canvas.drawPath(linePath, linePaint);
                }

                for (int i = 0; i < count; i++) {
                    canvas.drawCircle(ptsX[i], ptsY[i], 6.5f, pointPaint);
                }
            }
        });
    }

    private void renderOnDutyEmployees() {
        if (onDutyEmployeesContainer == null) return;
        onDutyEmployeesContainer.removeAllViews();

        if (tvOnDutyCount != null) {
            int count = onDutyEmployees.size();
            tvOnDutyCount.setText(count + " on duty");
        }

        if (onDutyEmployees.isEmpty()) {
            TextView emptyTv = new TextView(context);
            emptyTv.setPadding(12, 16, 12, 16);
            emptyTv.setText("No employees currently on duty.");
            emptyTv.setTextColor(Color.parseColor("#817060"));
            emptyTv.setTextSize(12f);
            onDutyEmployeesContainer.addView(emptyTv);
            return;
        }

        for (int i = 0; i < onDutyEmployees.size(); i++) {
            OnDutyEmployee emp = onDutyEmployees.get(i);

            LinearLayout row = new LinearLayout(context);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(8, 22, 8, 22);
            row.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout infoCol = new LinearLayout(context);
            infoCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f));
            infoCol.setOrientation(LinearLayout.VERTICAL);

            TextView nameTv = new TextView(context);
            nameTv.setText(emp.name);
            nameTv.setTextColor(Color.parseColor("#1A1F17"));
            nameTv.setTextSize(13f);
            nameTv.setTypeface(nameTv.getTypeface(), android.graphics.Typeface.BOLD);

            TextView roleTv = new TextView(context);
            roleTv.setText(emp.role + " • " + emp.shiftLabel);
            roleTv.setTextColor(Color.parseColor("#817060"));
            roleTv.setTextSize(11f);

            infoCol.addView(nameTv);
            infoCol.addView(roleTv);

            TextView badgeTv = new TextView(context);
            badgeTv.setText("On Duty");
            badgeTv.setTextColor(Color.parseColor("#16A34A"));
            badgeTv.setTextSize(11f);
            badgeTv.setTypeface(badgeTv.getTypeface(), android.graphics.Typeface.BOLD);
            badgeTv.setPadding(24, 10, 24, 10);

            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.RECTANGLE);
            badgeBg.setCornerRadius(999f);
            badgeBg.setColor(Color.parseColor("#2416A34A"));
            badgeTv.setBackground(badgeBg);

            row.addView(infoCol);
            row.addView(badgeTv);

            onDutyEmployeesContainer.addView(row);

            if (i < onDutyEmployees.size() - 1) {
                View divider = new View(context);
                divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(Color.parseColor("#EFECE6"));
                onDutyEmployeesContainer.addView(divider);
            }
        }
    }

    private void renderTopBestSellers() {
        if (topBestSellersContainer == null) return;
        topBestSellersContainer.removeAllViews();

        Map<String, Integer> aggregated = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < productSalesList.size(); i++) {
            ProductSalesItem item = productSalesList.get(i);
            String key = item.productName.toLowerCase(Locale.getDefault());
            int currentQty = aggregated.containsKey(key) ? aggregated.get(key) : 0;
            aggregated.put(key, currentQty + item.quantitySold);
        }

        List<ProductSalesItem> ranked = new ArrayList<ProductSalesItem>();
        Map<String, String> displayNames = new LinkedHashMap<String, String>();
        for (ProductSalesItem item : productSalesList) {
            String key = item.productName.toLowerCase(Locale.getDefault());
            if (!displayNames.containsKey(key)) {
                displayNames.put(key, item.productName);
            }
        }
        for (Map.Entry<String, Integer> entry : aggregated.entrySet()) {
            ranked.add(new ProductSalesItem(displayNames.get(entry.getKey()), entry.getValue()));
        }

        for (int outer = 0; outer < ranked.size(); outer++) {
            for (int inner = outer + 1; inner < ranked.size(); inner++) {
                if (ranked.get(inner).quantitySold > ranked.get(outer).quantitySold) {
                    ProductSalesItem swap = ranked.get(outer);
                    ranked.set(outer, ranked.get(inner));
                    ranked.set(inner, swap);
                }
            }
        }

        int limit = Math.min(5, ranked.size());
        if (limit == 0) {
            TextView emptyTv = new TextView(context);
            emptyTv.setPadding(24, 24, 24, 24);
            emptyTv.setText("No product sales recorded yet.");
            emptyTv.setTextColor(Color.parseColor("#817060"));
            emptyTv.setTextSize(12f);
            topBestSellersContainer.addView(emptyTv);
            return;
        }

        for (int idx = 0; idx < limit; idx++) {
            ProductSalesItem item = ranked.get(idx);

            LinearLayout row = new LinearLayout(context);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(36, 26, 36, 26);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView rankTv = new TextView(context);
            rankTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.5f));
            rankTv.setText(String.valueOf(idx + 1));
            rankTv.setTextColor(Color.parseColor("#817060"));
            rankTv.setTextSize(12f);
            rankTv.setTypeface(rankTv.getTypeface(), android.graphics.Typeface.BOLD);

            TextView nameTv = new TextView(context);
            nameTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.0f));
            nameTv.setText(item.productName);
            nameTv.setTextColor(Color.parseColor("#1A1F17"));
            nameTv.setTextSize(12f);

            TextView qtyTv = new TextView(context);
            qtyTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.9f));
            qtyTv.setText(item.quantitySold + (item.quantitySold == 1 ? " sold" : " sold"));
            qtyTv.setTextColor(Color.parseColor("#16A34A"));
            qtyTv.setTextSize(12f);
            qtyTv.setGravity(Gravity.END);
            qtyTv.setTypeface(qtyTv.getTypeface(), android.graphics.Typeface.BOLD);

            row.addView(rankTv);
            row.addView(nameTv);
            row.addView(qtyTv);

            topBestSellersContainer.addView(row);

            if (idx < limit - 1) {
                View divider = new View(context);
                divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(Color.parseColor("#EFECE6"));
                topBestSellersContainer.addView(divider);
            }
        }
    }

    private long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private long endOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTimeInMillis();
    }
}