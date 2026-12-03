package com.example.lepauzecafepos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

public class PesoBreakdownDonutView extends View {

    private double leftAmount = 0.0;
    private double expensesAmount = 0.0;

    private final Paint leftArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint expenseArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelSmallPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF arcBounds = new RectF();

    public PesoBreakdownDonutView(Context context) {
        super(context);
        init();
    }

    public PesoBreakdownDonutView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PesoBreakdownDonutView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;
        float strokeWidth = 22f * density;

        leftArcPaint.setColor(Color.parseColor("#0F7648"));
        leftArcPaint.setStyle(Paint.Style.STROKE);
        leftArcPaint.setStrokeWidth(strokeWidth);

        expenseArcPaint.setColor(Color.parseColor("#C85A2B"));
        expenseArcPaint.setStyle(Paint.Style.STROKE);
        expenseArcPaint.setStrokeWidth(strokeWidth);

        emptyArcPaint.setColor(Color.parseColor("#E5E7EB"));
        emptyArcPaint.setStyle(Paint.Style.STROKE);
        emptyArcPaint.setStrokeWidth(strokeWidth);

        labelSmallPaint.setColor(Color.parseColor("#6B7280"));
        labelSmallPaint.setTextSize(11f * density);
        labelSmallPaint.setTextAlign(Paint.Align.CENTER);

        percentPaint.setColor(Color.parseColor("#111827"));
        percentPaint.setTextSize(20f * density);
        percentPaint.setFakeBoldText(true);
        percentPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setAmounts(double leftAfterExpenses, double expenses) {
        this.leftAmount = Math.max(0.0, leftAfterExpenses);
        this.expensesAmount = Math.max(0.0, expenses);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float strokeWidth = leftArcPaint.getStrokeWidth();
        float pad = (strokeWidth / 2f) + (4f * density);

        int size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float halfSpan = (size / 2f) - pad;

        if (halfSpan <= 0f) return;

        arcBounds.set(cx - halfSpan, cy - halfSpan, cx + halfSpan, cy + halfSpan);

        double total = leftAmount + expensesAmount;
        if (total <= 0.0) {
            canvas.drawArc(arcBounds, 0f, 360f, false, emptyArcPaint);
            drawCenterText(canvas, cx, cy, 0);
            return;
        }

        float gapDegrees = 2.5f;
        int leftPercent = (int) Math.round((leftAmount / total) * 100.0);
        float leftSweep = (float) ((leftAmount / total) * 360.0);
        float expSweep = 360f - leftSweep;

        if (leftSweep > gapDegrees && expSweep > gapDegrees) {
            canvas.drawArc(arcBounds, -90f + (gapDegrees / 2f), leftSweep - gapDegrees, false, leftArcPaint);
            canvas.drawArc(arcBounds, -90f + leftSweep + (gapDegrees / 2f), expSweep - gapDegrees, false, expenseArcPaint);
        } else {
            canvas.drawArc(arcBounds, -90f, leftSweep, false, leftArcPaint);
            canvas.drawArc(arcBounds, -90f + leftSweep, expSweep, false, expenseArcPaint);
        }

        drawCenterText(canvas, cx, cy, leftPercent);
    }

    private void drawCenterText(Canvas canvas, float cx, float cy, int percent) {
        float density = getResources().getDisplayMetrics().density;
        if (leftAmount <= 0.0 && expensesAmount <= 0.0) {
            canvas.drawText("No sales", cx, cy - (12f * density), labelSmallPaint);
            canvas.drawText("0%", cx, cy + (7f * density), percentPaint);
            canvas.drawText("recorded yet", cx, cy + (22f * density), labelSmallPaint);
            return;
        }
        canvas.drawText("Left", cx, cy - (14f * density), labelSmallPaint);
        canvas.drawText(String.format(Locale.US, "%d%%", percent), cx, cy + (6f * density), percentPaint);
        canvas.drawText("after expenses", cx, cy + (21f * density), labelSmallPaint);
    }
}