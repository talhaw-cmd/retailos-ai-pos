package com.example.retailosai.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class BarChartView extends View {

    private final Paint barPaint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float[] primaryValues = new float[]{45, 60, 50, 75, 80, 95};
    private float[] secondaryValues = new float[]{40, 55, 48, 70, 75, 90};
    private String[] labels = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun"};

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint1.setColor(Color.parseColor("#2563EB")); // Primary Blue
        barPaint1.setStyle(Paint.Style.FILL);

        barPaint2.setColor(Color.parseColor("#93C5FD")); // Light Accent Blue
        barPaint2.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.parseColor("#64748B"));
        textPaint.setTextSize(26f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setColor(Color.parseColor("#E2E8F0"));
        gridPaint.setStrokeWidth(2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0 || primaryValues.length == 0) return;

        float paddingLeft = 40f;
        float paddingRight = 40f;
        float paddingTop = 30f;
        float paddingBottom = 60f;

        float usableWidth = width - paddingLeft - paddingRight;
        float usableHeight = height - paddingTop - paddingBottom;

        float max = 100f;
        for (float val : primaryValues) {
            if (val > max) max = val;
        }

        // Draw horizontal grid lines
        for (int i = 0; i <= 3; i++) {
            float y = paddingTop + (usableHeight / 3f) * i;
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);
        }

        int count = primaryValues.length;
        float groupWidth = usableWidth / count;
        float barWidth = groupWidth * 0.35f;

        for (int i = 0; i < count; i++) {
            float groupLeft = paddingLeft + i * groupWidth;

            // Primary Bar
            float bar1Height = (primaryValues[i] / max) * usableHeight;
            float left1 = groupLeft + (groupWidth * 0.12f);
            float top1 = (paddingTop + usableHeight) - bar1Height;
            float right1 = left1 + barWidth;
            float bottom1 = height - paddingBottom;
            RectF rect1 = new RectF(left1, top1, right1, bottom1);
            canvas.drawRoundRect(rect1, 8f, 8f, barPaint1);

            // Secondary Bar (if available)
            if (secondaryValues != null && i < secondaryValues.length) {
                float bar2Height = (secondaryValues[i] / max) * usableHeight;
                float left2 = right1 + 6f;
                float top2 = (paddingTop + usableHeight) - bar2Height;
                float right2 = left2 + barWidth;
                float bottom2 = height - paddingBottom;
                RectF rect2 = new RectF(left2, top2, right2, bottom2);
                canvas.drawRoundRect(rect2, 8f, 8f, barPaint2);
            }

            // X-Axis Label
            if (i < labels.length) {
                float labelX = groupLeft + (groupWidth / 2f);
                canvas.drawText(labels[i], labelX, height - 15f, textPaint);
            }
        }
    }
}