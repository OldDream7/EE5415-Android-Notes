package com.example.bmiassignment02;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Canvas 折线图：日期映射为 x，电费映射为 y；单条及同值记录也有非零纵轴范围。 */
public final class ElectricityTrendView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<ElectricityHistoryRepository.Entry> entries = Collections.emptyList();
    private String month = "";

    public ElectricityTrendView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setData(String month, List<ElectricityHistoryRepository.Entry> entries) {
        this.month = month;
        this.entries = entries;
        setContentDescription(getContext().getString(R.string.history_count, entries.size()));
        invalidate(); // 通知系统重画，而不是直接调用 onDraw。
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (month.isEmpty()) return;
        float left = dp(48), right = getWidth() - dp(28);
        float top = dp(36), bottom = getHeight() - dp(40);
        double minimum = 0, maximum = 100; // 没有记录时默认纵轴范围，已去掉 BMI 的 18～26。
        if (!entries.isEmpty()) {
            minimum = entries.get(0).bill;
            maximum = minimum;
            for (ElectricityHistoryRepository.Entry entry : entries) {
                minimum = Math.min(minimum, entry.bill);
                maximum = Math.max(maximum, entry.bill);
            }

            double padding = Math.max(0.5, (maximum - minimum) * 0.25);
            minimum = Math.max(0, Math.floor(minimum - padding)); // 本例电费不为负。
            maximum = Math.ceil(maximum + padding);
        }
        paint.setStrokeWidth(dp(1));
        paint.setTextSize(dp(12));
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4;
            paint.setColor(Color.rgb(220, 230, 235));
            // Canvas 实际绘制线条、文字或圆点。
            canvas.drawLine(left, y, right, y, paint);
            paint.setColor(Color.DKGRAY);
            paint.setTextAlign(Paint.Align.RIGHT);
            // Canvas 实际绘制线条、文字或圆点。
            canvas.drawText(
                    String.format(
                            Locale.getDefault(), "%.1f", minimum + (maximum - minimum) * i / 4),
                    left - dp(8),
                    y + dp(4),
                    paint);
        }
        Calendar calendar = Calendar.getInstance();
        calendar.set(
                Integer.parseInt(month.substring(0, 4)),
                Integer.parseInt(month.substring(5, 7)) - 1,
                1);
        int days = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        paint.setTextAlign(Paint.Align.CENTER);
        for (int day : new int[] {1, 8, 15, 22, days}) {
            float x = left + (day - 1f) / (days - 1) * (right - left);
            // Canvas 实际绘制线条、文字或圆点。
            canvas.drawText(Integer.toString(day), x, bottom + dp(24), paint);
        }
        if (entries.isEmpty()) return;
        Path line = new Path();
        for (int i = 0; i < entries.size(); i++) {
            ElectricityHistoryRepository.Entry entry = entries.get(i);
            float x =
                    left
                            + (Integer.parseInt(entry.day.substring(8)) - 1f)
                                    / (days - 1)
                                    * (right - left);
            float y =
                    bottom - (float) ((entry.bill - minimum) / (maximum - minimum)) * (bottom - top);
            if (i == 0) line.moveTo(x, y);
            else line.lineTo(x, y);
        }
        paint.setColor(Color.rgb(0, 126, 128));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        // Canvas 实际绘制线条、文字或圆点。
        canvas.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
        for (ElectricityHistoryRepository.Entry entry : entries) {
            float x =
                    left
                            + (Integer.parseInt(entry.day.substring(8)) - 1f)
                                    / (days - 1)
                                    * (right - left);
            float y =
                    bottom - (float) ((entry.bill - minimum) / (maximum - minimum)) * (bottom - top);
            // Canvas 实际绘制线条、文字或圆点。
            canvas.drawCircle(x, y, dp(5), paint);
            // Canvas 实际绘制线条、文字或圆点。
            canvas.drawText(
                    String.format(Locale.getDefault(), "%.2f", entry.bill), x, y - dp(12), paint);
        }
    }
}
