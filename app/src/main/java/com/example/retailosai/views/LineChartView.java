package com.example.retailosai.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class LineChartView extends View {

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float[] dataPoints = new float[]{30, 45, 35, 70, 60, 90, 85};
    private String[] labels = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public LineChartView(Context context) {
        super(context);
        init();
    }

    public LineChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        linePaint.setColor(Color.parseColor("#2563EB"));
        linePaint.setStrokeWidth(6f);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        dotPaint.setColor(Color.parseColor("#2563EB"));
        dotPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.parseColor("#64748B"));
        textPaint.setTextSize(26f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setColor(Color.parseColor("#E2E8F0"));
        gridPaint.setStrokeWidth(2f);
    }

    public void setData(float[] points, String[] xAxisLabels) {
        if (points != null && points.length > 0) {
            this.dataPoints = points;
        }
        if (xAxisLabels != null && xAxisLabels.length > 0) {
            this.labels = xAxisLabels;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0 || dataPoints.length == 0) return;

        float paddingLeft = 40f;
        float paddingRight = 40f;
        float paddingTop = 30f;
        float paddingBottom = 60f;

        float usableWidth = width - paddingLeft - paddingRight;
        float usableHeight = height - paddingTop - paddingBottom;

        float max = Float.MIN_VALUE;
        float min = Float.MAX_VALUE;
        for (float val : dataPoints) {
            if (val > max) max = val;
            if (val < min) min = val;
        }
        if (max == min) {
            max += 1f;
        }

        // Draw horizontal grid lines
        for (int i = 0; i <= 3; i++) {
            float y = paddingTop + (usableHeight / 3f) * i;
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);
        }

        Path path = new Path();
        Path fillPath = new Path();

        float stepX = usableWidth / (dataPoints.length - 1);

        for (int i = 0; i < dataPoints.length; i++) {
            float x = paddingLeft + i * stepX;
            float normalized = (dataPoints[i] - min) / (max - min);
            float y = (paddingTop + usableHeight) - (normalized * usableHeight * 0.8f);

            if (i == 0) {
                path.moveTo(x, y);
                fillPath.moveTo(x, height - paddingBottom);
                fillPath.lineTo(x, y);
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }

            // Draw label
            if (i < labels.length) {
                canvas.drawText(labels[i], x, height - 15f, textPaint);
            }
        }

        fillPath.lineTo(paddingLeft + (dataPoints.length - 1) * stepX, height - paddingBottom);
        fillPath.close();

        // Fill gradient
        LinearGradient gradient = new LinearGradient(
                0, paddingTop, 0, height - paddingBottom,
                Color.parseColor("#3B82F6"), Color.parseColor("#002563EB"),
                Shader.TileMode.CLAMP
        );
        fillPaint.setShader(gradient);

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);

        // Draw dots
        for (int i = 0; i < dataPoints.length; i++) {
            float x = paddingLeft + i * stepX;
            float normalized = (dataPoints[i] - min) / (max - min);
            float y = (paddingTop + usableHeight) - (normalized * usableHeight * 0.8f);
            canvas.drawCircle(x, y, 8f, dotPaint);
        }
    }
}