package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.Intent;  // 【逐行】引入 Intent 的类型定义，便于后面直接使用短类名。
import android.os.Bundle;  // 【逐行】引入 Bundle 的类型定义，便于后面直接使用短类名。
import android.widget.Button;  // 【逐行】引入 Button 的类型定义，便于后面直接使用短类名。
import android.widget.EditText;  // 【逐行】引入 EditText 的类型定义，便于后面直接使用短类名。
import android.widget.RadioButton;  // 【逐行】引入 RadioButton 的类型定义，便于后面直接使用短类名。
import android.widget.RadioGroup;  // 【逐行】引入 RadioGroup 的类型定义，便于后面直接使用短类名。
import android.widget.Toast;  // 【逐行】引入 Toast 的类型定义，便于后面直接使用短类名。

import androidx.appcompat.app.AppCompatActivity;  // 【逐行】引入 AppCompatActivity 的类型定义，便于后面直接使用短类名。

/**
 * 【代码关联】AS2 输入页，对应 activity_main.xml。
 * 阅读路线：onCreate 绑定控件 → 按钮监听器 → 检查输入 → 计算 → Intent 打开报告。
 * 本版仅添加注释，保留教授课堂示例的命名、布局与执行流程。
 */
public class MainActivity extends AppCompatActivity {  // 【逐行】定义 MainActivity；负责输入页显示、读取控件和响应按钮。

    // 【核心知识点】EditText 表示输入框；变量通过 findViewById 与 XML 控件关联。
    // 身高使用厘米、体重使用公斤。变量名保留，方便对照 PPT。
    EditText heightEditText;  // 【逐行】声明 heightEditText：身高输入框；先保留字段/局部变量，稍后在对应位置赋值。
    EditText weightEditText;  // 【逐行】声明 weightEditText：体重输入框；先保留字段/局部变量，稍后在对应位置赋值。
    EditText ageEditText;  // 【逐行】声明 ageEditText：年龄输入框；先保留字段/局部变量，稍后在对应位置赋值。

    RadioGroup genderRadioGroup;  // 【逐行】声明 genderRadioGroup：性别单选组；先保留字段/局部变量，稍后在对应位置赋值。
    RadioButton maleRadioButton;  // 【逐行】声明 maleRadioButton：男性单选按钮；先保留字段/局部变量，稍后在对应位置赋值。
    RadioButton femaleRadioButton;  // 【逐行】声明 femaleRadioButton：女性单选按钮；先保留字段/局部变量，稍后在对应位置赋值。

    Button calculateButton;  // 【逐行】声明 calculateButton：计算按钮；先保留字段/局部变量，稍后在对应位置赋值。

    // 【执行逻辑】页面首次创建或旋转重建时执行。先调用父类，再载入布局和查找控件。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCreate(Bundle savedInstanceState) {  // 【逐行】定义 onCreate：Activity 创建或重建时绑定页面；若在数据库帮助类中则是首次建表回调。
        super.onCreate(savedInstanceState);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        setContentView(R.layout.activity_main);  // 【逐行】载入本 Activity 的布局，横屏时系统自动选 layout-land 同名资源。

        // 【代码关联】R.id.heightEditText 对应 XML 中的 @+id/heightEditText。
        // 【常见错误】setContentView 必须在前；修改 XML id 后必须同步 Java 引用。
        heightEditText = findViewById(R.id.heightEditText);  // 【逐行】把 XML 中的 heightEditText 控件绑定给身高输入框。
        weightEditText = findViewById(R.id.weightEditText);  // 【逐行】把 XML 中的 weightEditText 控件绑定给体重输入框。
        ageEditText = findViewById(R.id.ageEditText);  // 【逐行】把 XML 中的 ageEditText 控件绑定给年龄输入框。

        genderRadioGroup = findViewById(R.id.genderRadioGroup);  // 【逐行】把 XML 中的 genderRadioGroup 控件绑定给性别单选组。
        maleRadioButton = findViewById(R.id.maleRadioButton);  // 【逐行】把 XML 中的 maleRadioButton 控件绑定给男性单选按钮。
        femaleRadioButton = findViewById(R.id.femaleRadioButton);  // 【逐行】把 XML 中的 femaleRadioButton 控件绑定给女性单选按钮。

        calculateButton = findViewById(R.id.calculateButton);  // 【逐行】把 XML 中的 calculateButton 控件绑定给计算按钮。

        // 【核心知识点】安装点击监听器。里面的代码到用户点击时才运行。
        // v -> { ... } 是 lambda；v 是本次点击的控件。
        // 【考试修改点】改变提交按钮的行为，优先从这里追踪。
        calculateButton.setOnClickListener(v -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。

            // 读取输入并去掉首尾空白。输入框内容是文本，不能直接用于除法。
            String heightStr = heightEditText.getText().toString().trim();  // 【逐行】读取身高输入文本；toString 转成字符串，trim 去掉首尾空白。
            String weightStr = weightEditText.getText().toString().trim();  // 【逐行】读取体重输入文本；toString 转成字符串，trim 去掉首尾空白。
            String ageStr = ageEditText.getText().toString().trim();  // 【逐行】读取年龄输入文本；toString 转成字符串，trim 去掉首尾空白。

            // 【执行逻辑】发现空输入就 Toast 提示并 return，不再继续计算或跳转。
            if (heightStr.isEmpty() ||  // 【逐行】判断：任一必填输入为空就返回错误。
                    weightStr.isEmpty() ||  // 【逐行】补充检查体重是否为空，与其他空输入条件按逻辑或连接。
                    ageStr.isEmpty()) {  // 【逐行】补充检查年龄是否为空；任一输入为空即进入提示分支。

                Toast.makeText(  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                        MainActivity.this,  // 【逐行】把输入页 Activity 作为 Context 传给 Toast。
                        "Please enter height, weight and age",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        Toast.LENGTH_SHORT  // 【逐行】选择较短的 Toast 展示时间。
                ).show();  // 【逐行】显示前面构造的对话框或提示。

                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
            }

            // 同一个 RadioGroup 只能选一个按钮。-1 表示用户尚未选择。
            if (genderRadioGroup.getCheckedRadioButtonId() == -1) {  // 【逐行】条件判断 genderRadioGroup.getCheckedRadioButtonId() == -1；成立时执行本分支。

                Toast.makeText(  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                        MainActivity.this,  // 【逐行】把输入页 Activity 作为 Context 传给 Toast。
                        "Please select gender",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        Toast.LENGTH_SHORT  // 【逐行】选择较短的 Toast 展示时间。
                ).show();  // 【逐行】显示前面构造的对话框或提示。

                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
            }

            double height;  // 【逐行】声明 height：身高（厘米）；先保留字段/局部变量，稍后在对应位置赋值。
            double weight;  // 【逐行】声明 weight：体重（公斤）；先保留字段/局部变量，稍后在对应位置赋值。
            int age;  // 【逐行】声明 age：整数年龄；先保留字段/局部变量，稍后在对应位置赋值。

            // 【常见错误】Integer.parseInt 不能接受小数年龄；非法数字会抛异常。
            // try/catch 把转换错误变成提示，防止 App 闪退。
            try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
                height = Double.parseDouble(heightStr);  // 【逐行】把输入文本解析为 double；非法文本会触发 NumberFormatException。
                weight = Double.parseDouble(weightStr);  // 【逐行】把输入文本解析为 double；非法文本会触发 NumberFormatException。
                age = Integer.parseInt(ageStr);  // 【逐行】把年龄或日期文本解析为整数；小数年龄不会被当成合法整数。
            } catch (NumberFormatException e) {  // 【逐行】捕获 NumberFormatException e；把失败转成调用层可显示的结果。

                Toast.makeText(  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                        MainActivity.this,  // 【逐行】把输入页 Activity 作为 Context 传给 Toast。
                        "Please enter valid numbers",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        Toast.LENGTH_SHORT  // 【逐行】选择较短的 Toast 展示时间。
                ).show();  // 【逐行】显示前面构造的对话框或提示。

                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
            }

            // 身高不能为零，三个数值都必须是正数。
            // 【已知边界】AS2 原实现未额外拒绝 NaN/Infinity，本注释版保留原逻辑。
            if (height <= 0 || weight <= 0 || age <= 0) {  // 【逐行】条件判断 height <= 0 || weight <= 0 || age <= 0；成立时执行本分支。

                Toast.makeText(  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                        MainActivity.this,  // 【逐行】把输入页 Activity 作为 Context 传给 Toast。
                        "Please enter positive values",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        Toast.LENGTH_SHORT  // 【逐行】选择较短的 Toast 展示时间。
                ).show();  // 【逐行】显示前面构造的对话框或提示。

                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
            }

            /*
             * The supplied child BMI chart covers ages 6 to 18.
             */
            if (age <= 18 && age < 6) {  // 【逐行】判断：6 岁以下没有原儿童表支持，不能继续分类。

                Toast.makeText(  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                        MainActivity.this,  // 【逐行】把输入页 Activity 作为 Context 传给 Toast。
                        "The child BMI chart supports ages 6 to 18",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        Toast.LENGTH_LONG  // 【逐行】选择较长的 Toast 展示时间。
                ).show();  // 【逐行】显示前面构造的对话框或提示。

                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
            }

            // 【核心知识点】BMI = 体重 kg / 身高 m 的平方；先把厘米换算成米。
            // 【考试修改点】更改单位时，输入框提示和这里的换算必须一起改。
            double heightInMeters = height / 100.0;  // 【逐行】把身高厘米除以 100，得到公式需要的米；100.0 保证浮点运算。
            double bmi =  // 【逐行】开始给未按显示位数截断的 BMI赋值，具体表达式继续写在下面几行。
                    weight / (heightInMeters * heightInMeters);  // 【逐行】公斤体重除以米制身高平方，得到保留 double 精度的 BMI。

            String gender;  // 【逐行】声明 gender：性别英文标识；先保留字段/局部变量，稍后在对应位置赋值。

            if (maleRadioButton.isChecked()) {  // 【逐行】条件判断 maleRadioButton.isChecked()；成立时执行本分支。
                gender = "Male";  // 【逐行】将 "Male" 的结果保存到性别英文标识。
            } else {  // 【逐行】前面的条件不成立时进入这个备选分支。
                gender = "Female";  // 【逐行】将 "Female" 的结果保存到性别英文标识。
            }

            // 显式 Intent 指定目标 ReportActivity；startActivity 才打开该页面。
            // 目标 Activity 必须在 AndroidManifest.xml 中登记。
            Intent intent =  // 【逐行】开始给页面跳转 Intent 或当前业务操作（看本方法参数类型）赋值，具体表达式继续写在下面几行。
                    new Intent(MainActivity.this, ReportActivity.class);  // 【逐行】构造 Intent 对象，接下来的多行继续提供构造参数。

            // 【代码关联】BMI、AGE、GENDER 是两个页面约定的键名，类型和大小写须一致。
            // 【考试修改点】增加传值字段时，两边 putExtra/get...Extra 要成对添加。
            intent.putExtra("BMI", bmi);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。
            intent.putExtra("AGE", age);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。
            intent.putExtra("GENDER", gender);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。

            startActivity(intent);  // 【逐行】启动已在 Manifest 登记的目标 Activity。
        });
    }
}
