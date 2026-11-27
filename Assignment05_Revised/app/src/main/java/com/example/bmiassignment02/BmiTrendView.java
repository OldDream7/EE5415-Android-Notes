package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.Context;  // 【逐行】引入 Context 的类型定义，便于后面直接使用短类名。
import android.graphics.Canvas;  // 【逐行】引入 Canvas 的类型定义，便于后面直接使用短类名。
import android.graphics.Color;  // 【逐行】引入 Color 的类型定义，便于后面直接使用短类名。
import android.graphics.Paint;  // 【逐行】引入 Paint 的类型定义，便于后面直接使用短类名。
import android.graphics.Path;  // 【逐行】引入 Path 的类型定义，便于后面直接使用短类名。
import android.util.AttributeSet;  // 【逐行】引入 AttributeSet 的类型定义，便于后面直接使用短类名。
import android.view.View;  // 【逐行】引入 View 的类型定义，便于后面直接使用短类名。

import java.util.Calendar;  // 【逐行】引入 Calendar 的类型定义，便于后面直接使用短类名。
import java.util.Collections;  // 【逐行】引入 Collections 的类型定义，便于后面直接使用短类名。
import java.util.List;  // 【逐行】引入 List 的类型定义，便于后面直接使用短类名。
import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

/**
 * 【AS5 新增】Canvas 按日期与 BMI 换算坐标，原有页面排版不受影响。 自定义折线图。考试阅读顺序是坐标范围、坐标换算、连线、数据点。 横坐标按实际日期计算，所以相隔 1 天和相隔
 * 10 天的距离不同。 缺少记录的日期留空，不插入 BMI=0 的假点。
 */
public final class BmiTrendView extends View {  // 【逐行】定义 BmiTrendView；继承 View，使用 Canvas 画真实日期间距的折线。
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);  // 【逐行】创建Paint 并保存为画笔；后续复用该对象。
    private List<BmiHistoryRepository.Entry> entries = Collections.emptyList();  // 【逐行】将 Collections.emptyList() 的结果保存到折线图使用的记录列表。
    private String month = "";  // 【逐行】将 "" 的结果保存到yyyy-MM 月份字符串。

    public BmiTrendView(Context context, AttributeSet attrs) {  // 【逐行】构造 BmiTrendView 对象；把调用者传入的数据保存到成员，供后面使用。
        super(context, attrs);  // 【逐行】调用父类构造方法，传入 Context、数据库名或其他基础参数。
    }

    public void setData(String month, List<BmiHistoryRepository.Entry> entries) {  // 【逐行】定义 setData：接收同一份查询结果并请求系统重绘图表。
        this.month = month;  // 【逐行】把yyyy-MM 月份字符串保存为yyyy-MM 月份字符串。
        this.entries = entries;  // 【逐行】把折线图使用的记录列表保存为折线图使用的记录列表。
        setContentDescription(getContext().getString(R.string.history_count, entries.size()));  // 【逐行】给图表提供无障碍描述。
        invalidate(); // 数据变了，通知系统重新调用 onDraw。  // 【逐行】请求重绘，系统随后调用 onDraw。
    }

    private float dp(float value) {  // 【逐行】定义 dp：按屏幕密度把 dp 数值换算为绘图像素。
        return value * getResources().getDisplayMetrics().density;  // 【逐行】返回表达式 value * getResources().getDisplayMetrics().density 的结果；调用者接收后继续后续流程。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onDraw(Canvas canvas) {  // 【逐行】定义 onDraw：根据当前月份与记录绘制坐标、折线和数据点。
        super.onDraw(canvas);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        if (month.isEmpty()) return;  // 【逐行】判断：月份还没初始化时不绘图。
        float left = dp(48), right = getWidth() - dp(28);  // 【逐行】计算/保存绘图区左边界；绘图坐标要使用当前视图尺寸与数据范围。
        float top = dp(36), bottom = getHeight() - dp(40);  // 【逐行】计算/保存绘图区上边界；绘图坐标要使用当前视图尺寸与数据范围。
        double minimum = 18, maximum = 26;  // 【逐行】计算/保存纵轴最小 BMI；绘图坐标要使用当前视图尺寸与数据范围。
        if (!entries.isEmpty()) {  // 【逐行】判断：没有记录时结束绘图或使用空状态。
            minimum = entries.get(0).bmi;  // 【逐行】计算/保存纵轴最小 BMI；绘图坐标要使用当前视图尺寸与数据范围。
            maximum = minimum;  // 【逐行】计算/保存纵轴最大 BMI；绘图坐标要使用当前视图尺寸与数据范围。
            for (BmiHistoryRepository.Entry entry : entries) {  // 【逐行】逐条遍历查询出的日期与 BMI，用于求范围或绘制点线。
                minimum = Math.min(minimum, entry.bmi);  // 【逐行】计算/保存纵轴最小 BMI；绘图坐标要使用当前视图尺寸与数据范围。
                maximum = Math.max(maximum, entry.bmi);  // 【逐行】计算/保存纵轴最大 BMI；绘图坐标要使用当前视图尺寸与数据范围。
            }
            // 所有 BMI 相同时也留出纵轴范围，避免除以零。
            double padding = Math.max(0.5, (maximum - minimum) * 0.25);  // 【逐行】将 Math.max(0.5, (maximum - minimum) * 0.25) 的结果保存到边距或轴范围留白（由所在方法决定）。
            minimum = Math.floor(minimum - padding);  // 【逐行】计算/保存纵轴最小 BMI；绘图坐标要使用当前视图尺寸与数据范围。
            maximum = Math.ceil(maximum + padding);  // 【逐行】计算/保存纵轴最大 BMI；绘图坐标要使用当前视图尺寸与数据范围。
        }
        paint.setStrokeWidth(dp(1));  // 【逐行】设置画笔线宽，dp 方法先换算为像素。
        paint.setTextSize(dp(12));  // 【逐行】设置图中文字的像素字号。
        paint.setStyle(Paint.Style.FILL);  // 【逐行】切换画笔填充或描边模式。
        for (int i = 0; i <= 4; i++) {  // 【逐行】按索引遍历，注意起点、结束条件和每次递增的位置。
            float y = bottom - (bottom - top) * i / 4;  // 【逐行】计算/保存图中纵坐标；绘图坐标要使用当前视图尺寸与数据范围。
            paint.setColor(Color.rgb(220, 230, 235));  // 【逐行】设置接下来绘制内容的颜色。
            canvas.drawLine(left, y, right, y, paint);  // 【逐行】画坐标网格线，参数依次是起点和终点坐标、画笔。
            paint.setColor(Color.DKGRAY);  // 【逐行】设置接下来绘制内容的颜色。
            paint.setTextAlign(Paint.Align.RIGHT);  // 【逐行】设置标签文字相对给定坐标的对齐方式。
            canvas.drawText(  // 【逐行】在给定基线坐标绘制文字标签。
                    String.format(  // 【逐行】开始格式化文字，后面继续提供 Locale、模板和参数。
                            Locale.getDefault(), "%.1f", minimum + (maximum - minimum) * i / 4),  // 【逐行】将纵轴第 i 个四等分刻度显示为一位小数，共绘制五条网格线。
                    left - dp(8),  // 【逐行】纵轴文字放在绘图区左侧 8dp，避免盖住网格。
                    y + dp(4),  // 【逐行】微调文字基线，使标签与网格线视觉对齐。
                    paint);  // 【逐行】把画笔作为当前调用的参数，顺序要与方法声明一致。
        }
        Calendar calendar = Calendar.getInstance();  // 【逐行】将 Calendar.getInstance() 的结果保存到用于取得当月天数的日历。
        calendar.set(  // 【逐行】按年、从零开始的月份、日号设置图表月份。
                Integer.parseInt(month.substring(0, 4)),  // 【逐行】取月份字符串前四位，转为年份整数。
                Integer.parseInt(month.substring(5, 7)) - 1,  // 【逐行】取月份并减一，因为 Calendar 用 0–11 表示月份。
                1);  // 【逐行】按当前位置传入布尔值、空引用或数值；参数含义按上方方法声明的顺序对应。
        int days = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);  // 【逐行】计算/保存当月天数；绘图坐标要使用当前视图尺寸与数据范围。
        paint.setTextAlign(Paint.Align.CENTER);  // 【逐行】设置标签文字相对给定坐标的对齐方式。
        for (int day : new int[] {1, 8, 15, 22, days}) {  // 【逐行】遍历横轴需要显示的日期刻度，不为缺失日期新增记录。
            float x = left + (day - 1f) / (days - 1) * (right - left);  // 【逐行】计算/保存图中横坐标；绘图坐标要使用当前视图尺寸与数据范围。
            canvas.drawText(Integer.toString(day), x, bottom + dp(24), paint);  // 【逐行】在给定基线坐标绘制文字标签。
        }
        if (entries.isEmpty()) return;  // 【逐行】判断：没有记录时结束绘图或使用空状态。
        Path line = new Path();  // 【逐行】创建Path 并保存为折线路径；后续复用该对象。
        for (int i = 0; i < entries.size(); i++) {  // 【逐行】按索引遍历，注意起点、结束条件和每次递增的位置。
            BmiHistoryRepository.Entry entry = entries.get(i);  // 【逐行】将 entries.get(i) 的结果保存到当前日期和 BMI 记录。
            float x =  // 【逐行】计算/保存图中横坐标；绘图坐标要使用当前视图尺寸与数据范围。
                    left  // 【逐行】把绘图区左边界作为当前调用的参数，顺序要与方法声明一致。
                            + (Integer.parseInt(entry.day.substring(8)) - 1f)  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                    / (days - 1)  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                    * (right - left);  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
            float y =  // 【逐行】计算/保存图中纵坐标；绘图坐标要使用当前视图尺寸与数据范围。
                    bottom - (float) ((entry.bmi - minimum) / (maximum - minimum)) * (bottom - top);  // 【逐行】按 BMI 在纵轴范围中的比例换算 y；数值越大，越往上画，所以从 bottom 减去高度。
            if (i == 0) line.moveTo(x, y);  // 【逐行】判断：第一个点只设起点，后续点才连接。
            else line.lineTo(x, y);  // 【逐行】把当前记录坐标连到上一个点。
        }
        paint.setColor(Color.rgb(0, 126, 128));  // 【逐行】设置接下来绘制内容的颜色。
        paint.setStyle(Paint.Style.STROKE);  // 【逐行】切换画笔填充或描边模式。
        paint.setStrokeWidth(dp(3));  // 【逐行】设置画笔线宽，dp 方法先换算为像素。
        canvas.drawPath(line, paint);  // 【逐行】使用当前画笔一次画出整条折线路径。
        paint.setStyle(Paint.Style.FILL);  // 【逐行】切换画笔填充或描边模式。
        for (BmiHistoryRepository.Entry entry : entries) {  // 【逐行】逐条遍历查询出的日期与 BMI，用于求范围或绘制点线。
            float x =  // 【逐行】计算/保存图中横坐标；绘图坐标要使用当前视图尺寸与数据范围。
                    left  // 【逐行】把绘图区左边界作为当前调用的参数，顺序要与方法声明一致。
                            + (Integer.parseInt(entry.day.substring(8)) - 1f)  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                    / (days - 1)  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                    * (right - left);  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
            float y =  // 【逐行】计算/保存图中纵坐标；绘图坐标要使用当前视图尺寸与数据范围。
                    bottom - (float) ((entry.bmi - minimum) / (maximum - minimum)) * (bottom - top);  // 【逐行】按 BMI 在纵轴范围中的比例换算 y；数值越大，越往上画，所以从 bottom 减去高度。
            canvas.drawCircle(x, y, dp(5), paint);  // 【逐行】绘制当前日期对应的数据点。
            canvas.drawText(  // 【逐行】在给定基线坐标绘制文字标签。
                    String.format(Locale.getDefault(), "%.2f", entry.bmi), x, y - dp(12), paint);  // 【逐行】将 BMI 标签显示为两位小数，画在数据点上方 12dp 的文字基线上。
        }
    }
}
