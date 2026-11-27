package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.graphics.Color;  // 【逐行】引入 Color 的类型定义，便于后面直接使用短类名。
import android.os.Bundle;  // 【逐行】引入 Bundle 的类型定义，便于后面直接使用短类名。
import android.widget.Button;  // 【逐行】引入 Button 的类型定义，便于后面直接使用短类名。
import android.widget.TextView;  // 【逐行】引入 TextView 的类型定义，便于后面直接使用短类名。

import androidx.appcompat.app.AppCompatActivity;  // 【逐行】引入 AppCompatActivity 的类型定义，便于后面直接使用短类名。
import androidx.constraintlayout.widget.ConstraintLayout;  // 【逐行】引入 ConstraintLayout 的类型定义，便于后面直接使用短类名。

import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

/**
 * 【代码关联】报告页使用 activity_report.xml，从 Intent 读取结果。
 * 阅读路线：取值 → 成人/儿童分类 → setText → 警告样式 → 返回。
 * 考试修改分类阈值时，查找 getAdultCategory / getChildCategory。
 */
public class ReportActivity extends AppCompatActivity {  // 【逐行】定义 ReportActivity；负责结果展示、警告与报告页交互。

    TextView bmiTextView;  // 【逐行】声明 bmiTextView：BMI 数值显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView infoTextView;  // 【逐行】声明 infoTextView：年龄与性别显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView categoryTextView;  // 【逐行】声明 categoryTextView：类别显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView warningTextView;  // 【逐行】声明 warningTextView：警告显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    Button backButton;  // 【逐行】声明 backButton：返回按钮；先保留字段/局部变量，稍后在对应位置赋值。
    ConstraintLayout reportRoot;  // 【逐行】声明 reportRoot：报告页背景容器；先保留字段/局部变量，稍后在对应位置赋值。

    // 【执行逻辑】报告页创建时，先载入 XML，再绑定显示控件。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCreate(Bundle savedInstanceState) {  // 【逐行】定义 onCreate：Activity 创建或重建时绑定页面；若在数据库帮助类中则是首次建表回调。
        super.onCreate(savedInstanceState);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        setContentView(R.layout.activity_report);  // 【逐行】载入本 Activity 的布局，横屏时系统自动选 layout-land 同名资源。

        bmiTextView = findViewById(R.id.bmiTextView);  // 【逐行】把 XML 中的 bmiTextView 控件绑定给BMI 数值显示控件。
        infoTextView = findViewById(R.id.infoTextView);  // 【逐行】把 XML 中的 infoTextView 控件绑定给年龄与性别显示控件。
        categoryTextView = findViewById(R.id.categoryTextView);  // 【逐行】把 XML 中的 categoryTextView 控件绑定给类别显示控件。
        warningTextView = findViewById(R.id.warningTextView);  // 【逐行】把 XML 中的 warningTextView 控件绑定给警告显示控件。
        backButton = findViewById(R.id.backButton);  // 【逐行】把 XML 中的 backButton 控件绑定给返回按钮。
        reportRoot = findViewById(R.id.reportRoot);  // 【逐行】把 XML 中的 reportRoot 控件绑定给报告页背景容器。

        // 从启动本页的 Intent 读取三个参数；键必须与 MainActivity 保持一致。
        // 默认值 0 用于没有传值的情况，正常入口应提供全部参数。
        double bmi = getIntent().getDoubleExtra("BMI", 0);  // 【逐行】将 getIntent().getDoubleExtra("BMI", 0) 的结果保存到未按显示位数截断的 BMI。
        int age = getIntent().getIntExtra("AGE", 0);  // 【逐行】将 getIntent().getIntExtra("AGE", 0) 的结果保存到整数年龄。
        String gender = getIntent().getStringExtra("GENDER");  // 【逐行】将 getIntent().getStringExtra("GENDER") 的结果保存到性别英文标识。

        // %.2f 仅控制显示两位小数，不会改变后面参与分类的原始数值。
        // 【考试修改点】增加显示字段：XML 新建 TextView → findViewById → setText。
        bmiTextView.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                String.format(Locale.getDefault(),  // 【逐行】开始按当前语言环境格式化显示文字，下一行继续传模板和参数。
                        "BMI: %.2f", bmi)  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
        );

        infoTextView.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                "Age: " + age + "    Gender: " + gender  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
        );

        String category;  // 【逐行】声明 category：BMI 分类英文标识；先保留字段/局部变量，稍后在对应位置赋值。

        // 【核心知识点】原 AS2 约定 6–18 岁使用儿童表，19 岁起使用成人表。
        // 儿童 BMI 先四舍五入至一位小数，再比较对应性别和年龄的阈值。
        if (age > 18) {  // 【逐行】判断：19 岁及以上使用成人分类，其余有效年龄使用儿童表。

            category = getAdultCategory(bmi);  // 【逐行】将 getAdultCategory(bmi) 的结果保存到BMI 分类英文标识。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            /*
             * Child chart values are given to one decimal place,
             * so BMI is rounded to one decimal for comparison.
             */
            double roundedBmi =  // 【逐行】开始给供儿童表比较的一位小数 BMI赋值，具体表达式继续写在下面几行。
                    Math.round(bmi * 10.0) / 10.0;  // 【逐行】儿童表按一位小数比较：乘十、四舍五入、再除十。

            category =  // 【逐行】开始给BMI 分类英文标识赋值，具体表达式继续写在下面几行。
                    getChildCategory(age, gender, roundedBmi);  // 【逐行】把年龄、性别和一位小数 BMI 交给原儿童阈值表。
        }

        categoryTextView.setText(category);  // 【逐行】把文字或字符串资源显示到控件上。

        applyResultStyle(category);  // 【逐行】按分类恢复普通颜色或设置严重类别红色警告。

        // finish 关闭当前报告，返回之前的输入页，避免再创建一个 MainActivity。
        backButton.setOnClickListener(v -> finish());  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
    }

    /*
     * Adult BMI chart:
     * Underweight < 18.5
     * Normal 18.5 - 22.9
     * Overweight 23.0 - 24.9
     * Obese >= 25
     */
    // 【考试修改点】成人标准改这里，注意 < 和 <= 在边界上的区别。
    // 原 AS2 阈值为 18.5、23、25；不能用显示出来的字符串参与比较。
    private String getAdultCategory(double bmi) {  // 【逐行】定义 getAdultCategory：根据原 AS2 成人阈值返回分类英文标识。

        if (bmi < 18.5) {  // 【逐行】条件判断 bmi < 18.5；成立时执行本分支。
            return "Underweight";  // 【逐行】返回分类英文标识 "Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi < 23.0) {  // 【逐行】条件判断 bmi < 23.0；成立时执行本分支。
            return "Normal Range";  // 【逐行】返回分类英文标识 "Normal Range"；AS3 起在展示层映射为中文或英文。

        } else if (bmi < 25.0) {  // 【逐行】条件判断 bmi < 25.0；成立时执行本分支。
            return "Overweight";  // 【逐行】返回分类英文标识 "Overweight"；AS3 起在展示层映射为中文或英文。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。
            return "Obese";  // 【逐行】返回分类英文标识 "Obese"；AS3 起在展示层映射为中文或英文。
        }
    }

    // 【代码关联】先选男/女分支，再按整数年龄选行；每行有四个类别上限。
    // 【考试修改点】替换表格时要检查两个 switch，保留不支持年龄的处理。
    private String getChildCategory(  // 【逐行】定义 getChildCategory：按年龄、性别对应的原 AS2 表格返回儿童分类。
            int age,  // 【逐行】整数年龄参数，沿用原输入。
            String gender,  // 【逐行】性别英文标识，与原 AS2 页面传值约定一致。
            double bmi) {  // 【逐行】传入待分类的 BMI；儿童调用端已经按一位小数处理。

        double severeUnder;  // 【逐行】声明 severeUnder：严重过轻类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double under;  // 【逐行】声明 under：过轻类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double acceptable;  // 【逐行】声明 acceptable：正常儿童体重类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double overweight;  // 【逐行】声明 overweight：过重类别上限；先保留字段/局部变量，稍后在对应位置赋值。

        if (gender.equals("Male")) {  // 【逐行】条件判断 gender.equals("Male")；成立时执行本分支。

            switch (age) {  // 【逐行】根据 age 选择对应分支，后面各 case 给出具体处理。

                case 6:  // 【逐行】选择 6 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    under = 13.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    acceptable = 18.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 18.8；此数值继承原 AS2 表格。
                    overweight = 21.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 21.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 7:  // 【逐行】选择 7 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.0;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.0；此数值继承原 AS2 表格。
                    under = 13.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.3；此数值继承原 AS2 表格。
                    acceptable = 19.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 19.8；此数值继承原 AS2 表格。
                    overweight = 23.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 23.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 8:  // 【逐行】选择 8 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.2;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.2；此数值继承原 AS2 表格。
                    under = 13.6;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.6；此数值继承原 AS2 表格。
                    acceptable = 20.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 20.9；此数值继承原 AS2 表格。
                    overweight = 24.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 24.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 9:  // 【逐行】选择 9 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.5;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.5；此数值继承原 AS2 表格。
                    under = 13.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.8；此数值继承原 AS2 表格。
                    acceptable = 21.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.8；此数值继承原 AS2 表格。
                    overweight = 26.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 26.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 10:  // 【逐行】选择 10 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.8；此数值继承原 AS2 表格。
                    under = 14.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    acceptable = 22.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 22.7；此数值继承原 AS2 表格。
                    overweight = 27.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 27.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 11:  // 【逐行】选择 11 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    under = 14.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.5；此数值继承原 AS2 表格。
                    acceptable = 23.6;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 23.6；此数值继承原 AS2 表格。
                    overweight = 28.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 12:  // 【逐行】选择 12 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    under = 14.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    acceptable = 24.3;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.3；此数值继承原 AS2 表格。
                    overweight = 29.2;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.2；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 13:  // 【逐行】选择 13 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.7；此数值继承原 AS2 表格。
                    under = 15.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.1；此数值继承原 AS2 表格。
                    acceptable = 25.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.0；此数值继承原 AS2 表格。
                    overweight = 30.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 14:  // 【逐行】选择 14 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.0;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.0；此数值继承原 AS2 表格。
                    under = 15.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.4；此数值继承原 AS2 表格。
                    acceptable = 25.5;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.5；此数值继承原 AS2 表格。
                    overweight = 30.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 15:  // 【逐行】选择 15 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.3;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.3；此数值继承原 AS2 表格。
                    under = 15.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.8；此数值继承原 AS2 表格。
                    acceptable = 26.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 26.1；此数值继承原 AS2 表格。
                    overweight = 31.2;  // 【逐行】设置当前年龄和性别的过重类别上限为 31.2；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 16:  // 【逐行】选择 16 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.6;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.6；此数值继承原 AS2 表格。
                    under = 16.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    acceptable = 26.5;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 26.5；此数值继承原 AS2 表格。
                    overweight = 31.7;  // 【逐行】设置当前年龄和性别的过重类别上限为 31.7；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 17:  // 【逐行】选择 17 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.9;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.9；此数值继承原 AS2 表格。
                    under = 16.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.3；此数值继承原 AS2 表格。
                    acceptable = 27.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 27.0；此数值继承原 AS2 表格。
                    overweight = 32.1;  // 【逐行】设置当前年龄和性别的过重类别上限为 32.1；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 18:  // 【逐行】选择 18 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 16.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    under = 16.6;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.6；此数值继承原 AS2 表格。
                    acceptable = 27.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 27.4；此数值继承原 AS2 表格。
                    overweight = 32.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 32.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                    return "Unsupported Age";  // 【逐行】返回分类英文标识 "Unsupported Age"；AS3 起在展示层映射为中文或英文。
            }

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            switch (age) {  // 【逐行】根据 age 选择对应分支，后面各 case 给出具体处理。

                case 6:  // 【逐行】选择 6 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.6;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.6；此数值继承原 AS2 表格。
                    under = 12.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    acceptable = 18.3;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 18.3；此数值继承原 AS2 表格。
                    overweight = 20.5;  // 【逐行】设置当前年龄和性别的过重类别上限为 20.5；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 7:  // 【逐行】选择 7 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    under = 13.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    acceptable = 19.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 19.1；此数值继承原 AS2 表格。
                    overweight = 21.8;  // 【逐行】设置当前年龄和性别的过重类别上限为 21.8；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 8:  // 【逐行】选择 8 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    under = 13.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.4；此数值继承原 AS2 表格。
                    acceptable = 20.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 20.1；此数值继承原 AS2 表格。
                    overweight = 23.1;  // 【逐行】设置当前年龄和性别的过重类别上限为 23.1；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 9:  // 【逐行】选择 9 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.4；此数值继承原 AS2 表格。
                    under = 13.7;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.7；此数值继承原 AS2 表格。
                    acceptable = 21.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.0；此数值继承原 AS2 表格。
                    overweight = 24.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 24.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 10:  // 【逐行】选择 10 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.7；此数值继承原 AS2 表格。
                    under = 14.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    acceptable = 21.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.9；此数值继承原 AS2 表格。
                    overweight = 25.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 25.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 11:  // 【逐行】选择 11 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    under = 14.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    acceptable = 22.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 22.7；此数值继承原 AS2 表格。
                    overweight = 26.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 26.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 12:  // 【逐行】选择 12 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    under = 14.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    acceptable = 23.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 23.4；此数值继承原 AS2 表格。
                    overweight = 27.5;  // 【逐行】设置当前年龄和性别的过重类别上限为 27.5；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 13:  // 【逐行】选择 13 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    under = 15.2;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.2；此数值继承原 AS2 表格。
                    acceptable = 24.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.0；此数值继承原 AS2 表格。
                    overweight = 28.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 14:  // 【逐行】选择 14 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.1；此数值继承原 AS2 表格。
                    under = 15.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.5；此数值继承原 AS2 表格。
                    acceptable = 24.6;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.6；此数值继承原 AS2 表格。
                    overweight = 28.9;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.9；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 15:  // 【逐行】选择 15 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.4；此数值继承原 AS2 表格。
                    under = 15.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.8；此数值继承原 AS2 表格。
                    acceptable = 25.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.0；此数值继承原 AS2 表格。
                    overweight = 29.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 16:  // 【逐行】选择 16 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.7；此数值继承原 AS2 表格。
                    under = 16.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    acceptable = 25.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.4；此数值继承原 AS2 表格。
                    overweight = 29.7;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.7；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 17:  // 【逐行】选择 17 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.9;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.9；此数值继承原 AS2 表格。
                    under = 16.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.3；此数值继承原 AS2 表格。
                    acceptable = 25.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.7；此数值继承原 AS2 表格。
                    overweight = 30.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 18:  // 【逐行】选择 18 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 16.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    under = 16.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.5；此数值继承原 AS2 表格。
                    acceptable = 25.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.9；此数值继承原 AS2 表格。
                    overweight = 30.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                    return "Unsupported Age";  // 【逐行】返回分类英文标识 "Unsupported Age"；AS3 起在展示层映射为中文或英文。
            }
        }

        // 从低到高判断，命中一档就返回，超过最后上限即为严重过重。
        // 分类文字还会传入 applyResultStyle 控制颜色，修改类别名称要同步那里。
        if (bmi <= severeUnder) {  // 【逐行】条件判断 bmi <= severeUnder；成立时执行本分支。

            return "Severely Underweight";  // 【逐行】返回分类英文标识 "Severely Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= under) {  // 【逐行】条件判断 bmi <= under；成立时执行本分支。

            return "Underweight";  // 【逐行】返回分类英文标识 "Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= acceptable) {  // 【逐行】条件判断 bmi <= acceptable；成立时执行本分支。

            return "Acceptable Weight";  // 【逐行】返回分类英文标识 "Acceptable Weight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= overweight) {  // 【逐行】条件判断 bmi <= overweight；成立时执行本分支。

            return "Overweight";  // 【逐行】返回分类英文标识 "Overweight"；AS3 起在展示层映射为中文或英文。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            return "Severely Overweight";  // 【逐行】返回分类英文标识 "Severely Overweight"；AS3 起在展示层映射为中文或英文。
        }
    }

    // 【核心知识点】容器 setBackgroundColor 控制背景，TextView.setTextColor 控制文字。
    // 严重过轻和严重过重有红色警告，普通情况恢复原来的白底、绿色提示。
    private void applyResultStyle(String category) {  // 【逐行】定义 applyResultStyle：按类别恢复普通样式或显示严重类别红色警告。

        if (category.equals("Severely Underweight") ||  // 【逐行】条件判断 category.equals("Severely Underweight"；成立时执行本分支。
                category.equals("Severely Overweight")) {  // 【逐行】严重过重与严重过轻共用警告分支。

            /*
             * Warning-specific design required by the assignment.
             */
            reportRoot.setBackgroundColor(  // 【逐行】修改容器背景色；横竖屏根布局都能作为 View 使用。
                    Color.rgb(255, 235, 235)  // 【逐行】浅红色严重类别背景。
            );

            categoryTextView.setTextColor(  // 【逐行】修改文字颜色；不改变控件背景。
                    Color.rgb(180, 0, 0)  // 【逐行】深红色警告文字；RGB 各通道范围为 0–255。
            );

            warningTextView.setTextColor(  // 【逐行】修改文字颜色；不改变控件背景。
                    Color.rgb(180, 0, 0)  // 【逐行】深红色警告文字；RGB 各通道范围为 0–255。
            );

            warningTextView.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                    "⚠ WARNING\nThis BMI is in a severe weight category."  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
            );

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            reportRoot.setBackgroundColor(Color.WHITE);  // 【逐行】修改容器背景色；横竖屏根布局都能作为 View 使用。

            categoryTextView.setTextColor(Color.BLACK);  // 【逐行】修改文字颜色；不改变控件背景。

            warningTextView.setTextColor(  // 【逐行】修改文字颜色；不改变控件背景。
                    Color.rgb(40, 120, 40)  // 【逐行】普通完成提示的绿色文字。
            );

            warningTextView.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                    "BMI assessment completed."  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
            );
        }
    }
}
