package com.example.lepauzecafepos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SalesExpensesChartView extends View {

    public static class DataPoint {
        public final String label;
        public final double sales;
        public final double expenses;

        public DataPoint(String label, double sales, double expenses) {
            this.label = label;
            this.sales = sales;
            this.expenses = expenses;
        }
    }

    private final List<DataPoint> points = new ArrayList<>();

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    public SalesExpensesChartView(Context context) {
        super(context);
        init();
    }

    public SalesExpensesChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SalesExpensesChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#E5E7EB"));
        gridPaint.setStrokeWidth(1f * density);
        gridPaint.setStyle(Paint.Style.STROKE);

        axisTextPaint.setColor(Color.parseColor("#6B7280"));
        axisTextPaint.setTextSize(10f * density);

        emptyTextPaint.setColor(Color.parseColor("#6B7280"));
        emptyTextPaint.setTextSize(12f * density);
        emptyTextPaint.setTextAlign(Paint.Align.CENTER);

        barPaint.setColor(Color.parseColor("#C85A2B"));
        barPaint.setStyle(Paint.Style.FILL);

        linePaint.setColor(Color.parseColor("#0F7648"));
        linePaint.setStrokeWidth(2.2f * density);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setColor(Color.parseColor("#240F7648"));
        fillPaint.setStyle(Paint.Style.FILL);

        dotFillPaint.setColor(Color.parseColor("#0F7648"));
        dotFillPaint.setStyle(Paint.Style.FILL);

        dotStrokePaint.setColor(Color.WHITE);
        dotStrokePaint.setStrokeWidth(1.5f * density);
        dotStrokePaint.setStyle(Paint.Style.STROKE);
    }

    public void setDataPoints(List<DataPoint> newPoints) {
        points.clear();
        if (newPoints != null) {
            points.addAll(newPoints);
        }
        invalidate();
    }

    public void clearData() {
        points.clear();
        invalidate();
    }

    public boolean hasActivity() {
        for (DataPoint p : points) {
            if (p.sales > 0.0 || p.expenses > 0.0) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (points.isEmpty() || !hasActivity()) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            canvas.drawText("No transactions recorded yet.", cx, cy, emptyTextPaint);
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float leftAxisWidth = 36f * density;
        float rightPadding = 12f * density;
        float topPadding = 10f * density;
        float bottomAxisHeight = 24f * density;

        float chartLeft = getPaddingLeft() + leftAxisWidth;
        float chartRight = getWidth() - getPaddingRight() - rightPadding;
        float chartTop = getPaddingTop() + topPadding;
        float chartBottom = getHeight() - getPaddingBottom() - bottomAxisHeight;

        if (chartRight <= chartLeft || chartBottom <= chartTop) return;

        double maxValue = 0.0;
        for (DataPoint p : points) {
            maxValue = Math.max(maxValue, Math.max(p.sales, p.expenses));
        }
        double niceMax = roundUpAxisMax(maxValue);

        int gridSteps = 4;
        for (int i = 0; i <= gridSteps; i++) {
            float fraction = (float) i / gridSteps;
            float y = chartBottom - (fraction * (chartBottom - chartTop));
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint);

            double labelVal = niceMax * fraction;
            String yLabel = formatPesoAxis(labelVal);
            canvas.drawText(yLabel, getPaddingLeft(), y + (3.5f * density), axisTextPaint);
        }

        int count = points.size();
        float usableWidth = chartRight - chartLeft;
        float stepX = (count > 1) ? (usableWidth / (count - 1)) : 0f;

        float[] xs = new float[count];
        float[] salesYs = new float[count];
        float[] expenseYs = new float[count];

        for (int i = 0; i < count; i++) {
            DataPoint p = points.get(i);
            xs[i] = (count == 1) ? (chartLeft + usableWidth / 2f) : (chartLeft + (i * stepX));

            float salesRatio = (float) Math.max(0.0, Math.min(1.0, p.sales / niceMax));
            float expRatio = (float) Math.max(0.0, Math.min(1.0, p.expenses / niceMax));

            salesYs[i] = chartBottom - (salesRatio * (chartBottom - chartTop));
            expenseYs[i] = chartBottom - (expRatio * (chartBottom - chartTop));
        }

        float barWidth = Math.min(14f * density, Math.max(6f * density, stepX * 0.14f));
        float barRadius = 2f * density;
        for (int i = 0; i < count; i++) {
            if (points.get(i).expenses > 0.0) {
                float left = xs[i] - (barWidth / 2f);
                float right = xs[i] + (barWidth / 2f);
                canvas.drawRoundRect(left, expenseYs[i], right, chartBottom, barRadius, barRadius, barPaint);
            }
        }

        linePath.reset();
        fillPath.reset();

        linePath.moveTo(xs[0], salesYs[0]);
        fillPath.moveTo(xs[0], chartBottom);
        fillPath.lineTo(xs[0], salesYs[0]);

        for (int i = 0; i < count - 1; i++) {
            float midX = (xs[i] + xs[i + 1]) / 2f;
            float midY = (salesYs[i] + salesYs[i + 1]) / 2f;
            linePath.quadTo(xs[i], salesYs[i], midX, midY);
            fillPath.quadTo(xs[i], salesYs[i], midX, midY);
        }

        if (count > 1) {
            linePath.lineTo(xs[count - 1], salesYs[count - 1]);
            fillPath.lineTo(xs[count - 1], salesYs[count - 1]);
        }

        fillPath.lineTo(xs[count - 1], chartBottom);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);

        float dotRadius = 3.5f * density;
        for (int i = 0; i < count; i++) {
            if (i == count - 1) {
                canvas.drawCircle(xs[i], salesYs[i], dotRadius, dotFillPaint);
                canvas.drawCircle(xs[i], salesYs[i], dotRadius, dotStrokePaint);
            }

            String xLabel = points.get(i).label;
            float textWidth = axisTextPaint.measureText(xLabel);
            float labelX = xs[i] - (textWidth / 2f);
            if (i == 0) labelX = Math.max(chartLeft, labelX);
            if (i == count - 1) labelX = Math.min(chartRight - textWidth, labelX);
            canvas.drawText(xLabel, labelX, chartBottom + (16f * density), axisTextPaint);
        }
    }

    private double roundUpAxisMax(double value) {
        if (value <= 0) return 4000.0;
        double step = 2000.0;
        return Math.ceil(value / step) * step;
    }

    private String formatPesoAxis(double amount) {
        if (amount >= 1000.0) {
            double k = amount / 1000.0;
            if (Math.abs(k - Math.round(k)) < 0.01) {
                return String.format(Locale.US, "₱%dk", Math.round(k));
            }
            return String.format(Locale.US, "₱%.1fk", k);
        }
        return String.format(Locale.US, "₱%d", Math.round(amount));
    }
}