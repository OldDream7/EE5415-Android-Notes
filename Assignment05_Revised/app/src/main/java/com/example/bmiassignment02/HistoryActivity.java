package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.os.Bundle;  // 【逐行】引入 Bundle 的类型定义，便于后面直接使用短类名。
import android.widget.TextView;  // 【逐行】引入 TextView 的类型定义，便于后面直接使用短类名。

import androidx.lifecycle.ViewModelProvider;  // 【逐行】引入 ViewModelProvider 的类型定义，便于后面直接使用短类名。

import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

/** 【AS5 新增 / View】接收月份按钮操作，观察状态，把同一份查询结果交给折线图与明细。 */
public class HistoryActivity extends SupportActivity {  // 【逐行】定义 HistoryActivity；观察历史查询状态，将记录交给图表和明细。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCreate(Bundle savedInstanceState) {  // 【逐行】定义 onCreate：Activity 创建或重建时绑定页面；若在数据库帮助类中则是首次建表回调。
        super.onCreate(savedInstanceState);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        setContentView(R.layout.activity_history);  // 【逐行】载入本 Activity 的布局，横屏时系统自动选 layout-land 同名资源。
        setTitle(R.string.history_title);  // 【逐行】设置页面或对话框标题。
        HistoryViewModel viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);  // 【逐行】取得归属于当前 Activity 的输入页的 ViewModel，旋转重建时复用同一实例。
        findViewById(R.id.month_previous).setOnClickListener(v -> viewModel.moveMonth(-1));  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
        findViewById(R.id.month_next).setOnClickListener(v -> viewModel.moveMonth(1));  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
        findViewById(R.id.history_back).setOnClickListener(v -> finish());  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
        viewModel  // 【逐行】把输入页的 ViewModel作为当前调用的参数，顺序要与方法声明一致。
                .state()  // 【逐行】继续对上一行对象调用 state；点号表示同一条调用链。
                .observe(  // 【逐行】按 Activity 生命周期观察 LiveData，新值会交给回调渲染。
                        this,  // 【逐行】将当前 Activity 作为生命周期观察者或 Context 传入，具体角色看外层方法。
                        state -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                            ((TextView) findViewById(R.id.history_month)).setText(state.month);  // 【逐行】用 XML 的控件 ID 找到对应对象；必须在 setContentView 后执行。
                            ((BmiTrendView) findViewById(R.id.history_chart))  // 【逐行】用 XML 的控件 ID 找到对应对象；必须在 setContentView 后执行。
                                    .setData(state.month, state.rows);  // 【逐行】继续对上一行对象调用 setData；点号表示同一条调用链。
                            TextView records = findViewById(R.id.history_records);  // 【逐行】把 XML 中的 history_records 控件绑定给历史明细文字控件。
                            if (state.loading) records.setText(R.string.history_loading);  // 【逐行】条件判断 state.loading) records.setText(R.string.history_loading；成立时执行本分支。
                            else if (state.error) records.setText(R.string.history_error);  // 【逐行】把文字或字符串资源显示到控件上。
                            else if (state.rows.isEmpty()) records.setText(R.string.history_empty);  // 【逐行】把文字或字符串资源显示到控件上。
                            else {  // 【逐行】前面的条件不成立时进入这个备选分支。
                                StringBuilder text =  // 【逐行】开始给建议文字控件或记录明细文本（由声明类型决定）赋值，具体表达式继续写在下面几行。
                                        new StringBuilder(  // 【逐行】构造 StringBuilder 对象，接下来的多行继续提供构造参数。
                                                getString(  // 【逐行】根据当前语言加载字符串资源，并替换需要的格式参数。
                                                        R.string.history_count, state.rows.size()));  // 【逐行】传入字符串资源 R.string.history_count, state.rows.size(，文字内容在 values 与 values-zh 中对应。
                                for (BmiHistoryRepository.Entry row : state.rows)  // 【逐行】按索引遍历，注意起点、结束条件和每次递增的位置。
                                    text.append(  // 【逐行】向历史明细文本追加一条日期/BMI 记录。
                                            String.format(  // 【逐行】开始格式化文字，后面继续提供 Locale、模板和参数。
                                                    Locale.getDefault(),  // 【逐行】使用当前语言的数字显示格式。
                                                    "\n%s     BMI %.2f",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                                                    row.day,  // 【逐行】当前记录的日期，作为明细模板日期参数。
                                                    row.bmi));  // 【逐行】传入当前记录 BMI，结束日期/BMI 明细的格式化和追加。
                                records.setText(text.toString());  // 【逐行】把文字或字符串资源显示到控件上。
                            }
                        });
    }
}
