package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.Intent;  // 【逐行】引入 Intent 的类型定义，便于后面直接使用短类名。
import android.os.Bundle;  // 【逐行】引入 Bundle 的类型定义，便于后面直接使用短类名。
import android.widget.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import androidx.lifecycle.ViewModelProvider;  // 【逐行】引入 ViewModelProvider 的类型定义，便于后面直接使用短类名。

/** 【AS3 架构改动】保留 AS2 控件和变量名。按钮读取输入后交给 ViewModel，结果仍用原 Intent 三个键传递。 */
public class MainActivity extends SupportActivity {  // 【逐行】定义 MainActivity；负责输入页显示、读取控件和响应按钮。
    // 【继承 AS2 / 核心知识点】EditText 是输入框；身高用厘米、体重用公斤，变量名与 PPT 对照。
    EditText heightEditText;  // 【逐行】声明 heightEditText：身高输入框；先保留字段/局部变量，稍后在对应位置赋值。
    EditText weightEditText;  // 【逐行】声明 weightEditText：体重输入框；先保留字段/局部变量，稍后在对应位置赋值。
    EditText ageEditText;  // 【逐行】声明 ageEditText：年龄输入框；先保留字段/局部变量，稍后在对应位置赋值。

    RadioGroup genderRadioGroup;  // 【逐行】声明 genderRadioGroup：性别单选组；先保留字段/局部变量，稍后在对应位置赋值。
    RadioButton maleRadioButton;  // 【逐行】声明 maleRadioButton：男性单选按钮；先保留字段/局部变量，稍后在对应位置赋值。
    RadioButton femaleRadioButton;  // 【逐行】声明 femaleRadioButton：女性单选按钮；先保留字段/局部变量，稍后在对应位置赋值。

    Button calculateButton;  // 【逐行】声明 calculateButton：计算按钮；先保留字段/局部变量，稍后在对应位置赋值。

    private BmiViewModel viewModel;  // 【逐行】声明 viewModel：输入页的 ViewModel；先保留字段/局部变量，稍后在对应位置赋值。

    // 【继承 AS2 / 执行逻辑】首次创建和旋转重建时执行，先父类、布局，再绑定控件。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCreate(Bundle savedInstanceState) {  // 【逐行】定义 onCreate：Activity 创建或重建时绑定页面；若在数据库帮助类中则是首次建表回调。
        super.onCreate(savedInstanceState);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        setContentView(R.layout.activity_main);  // 【逐行】载入本 Activity 的布局，横屏时系统自动选 layout-land 同名资源。
        // 【代码关联】R.id 对应 XML 的 @+id；setContentView 必须在 findViewById 之前。
        heightEditText = findViewById(R.id.heightEditText);  // 【逐行】把 XML 中的 heightEditText 控件绑定给身高输入框。
        weightEditText = findViewById(R.id.weightEditText);  // 【逐行】把 XML 中的 weightEditText 控件绑定给体重输入框。
        ageEditText = findViewById(R.id.ageEditText);  // 【逐行】把 XML 中的 ageEditText 控件绑定给年龄输入框。

        genderRadioGroup = findViewById(R.id.genderRadioGroup);  // 【逐行】把 XML 中的 genderRadioGroup 控件绑定给性别单选组。
        maleRadioButton = findViewById(R.id.maleRadioButton);  // 【逐行】把 XML 中的 maleRadioButton 控件绑定给男性单选按钮。
        femaleRadioButton = findViewById(R.id.femaleRadioButton);  // 【逐行】把 XML 中的 femaleRadioButton 控件绑定给女性单选按钮。

        calculateButton = findViewById(R.id.calculateButton);  // 【逐行】把 XML 中的 calculateButton 控件绑定给计算按钮。

        viewModel = new ViewModelProvider(this).get(BmiViewModel.class);  // 【逐行】取得归属于当前 Activity 的输入页的 ViewModel，旋转重建时复用同一实例。
        // 【AS3 / MVVM】观察结果，先消费一次性事件，避免旋转后重复跳转。
        viewModel  // 【逐行】把输入页的 ViewModel作为当前调用的参数，顺序要与方法声明一致。
                .saveError()  // 【逐行】继续对上一行对象调用 saveError；点号表示同一条调用链。
                .observe(  // 【逐行】按 Activity 生命周期观察 LiveData，新值会交给回调渲染。
                        this,  // 【逐行】将当前 Activity 作为生命周期观察者或 Context 传入，具体角色看外层方法。
                        failed -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                            if (Boolean.TRUE.equals(failed)) {  // 【逐行】条件判断 Boolean.TRUE.equals(failed)；成立时执行本分支。
                                viewModel.consumeError();  // 【逐行】清除已提示的写库错误，后续错误仍可再次通知。
                                Toast.makeText(this, R.string.history_error, Toast.LENGTH_LONG)  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                                        .show();  // 【逐行】显示前面构造的对话框或提示。
                            }
                        });
        restoreInputPreferences();  // 【逐行】AS5：控件绑定后读取上次输入，再交由原按钮使用。
        viewModel  // 【逐行】把输入页的 ViewModel作为当前调用的参数，顺序要与方法声明一致。
                .result()  // 【逐行】继续对上一行对象调用 result；点号表示同一条调用链。
                .observe(  // 【逐行】按 Activity 生命周期观察 LiveData，新值会交给回调渲染。
                        this,  // 【逐行】将当前 Activity 作为生命周期观察者或 Context 传入，具体角色看外层方法。
                        result -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                            if (result != null) {  // 【逐行】条件判断 result != null；成立时执行本分支。
                                viewModel.consume();  // 【逐行】先消费这次结果，再跳转，避免重建后重复处理。
                                showCalculation(result);  // 【逐行】统一处理结果：错误时提示，成功时打开原报告。
                            }
                        });
        // 【继承 AS2 / 考试修改点】lambda 在点击时执行；修改按钮行为从这里追踪。
        // 输入文本先 trim，检查与单位换算已迁移到 BmiCalculator，避免每个架构重复公式。
        calculateButton.setOnClickListener(  // 【逐行】注册点击回调，里面的代码在用户点击时才执行。
                v -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                    // 【代码关联】这四项输入与 AS2 一致，公式与检查移到 BmiCalculator。
                    String heightStr = heightEditText.getText().toString().trim();  // 【逐行】读取身高输入文本；toString 转成字符串，trim 去掉首尾空白。
                    String weightStr = weightEditText.getText().toString().trim();  // 【逐行】读取体重输入文本；toString 转成字符串，trim 去掉首尾空白。
                    String ageStr = ageEditText.getText().toString().trim();  // 【逐行】读取年龄输入文本；toString 转成字符串，trim 去掉首尾空白。
                    String gender =  // 【逐行】开始给性别英文标识赋值，具体表达式继续写在下面几行。
                            genderRadioGroup.getCheckedRadioButtonId() == -1  // 【逐行】单选组返回 -1 表示尚未选择性别。
                                    ? null  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                    : maleRadioButton.isChecked() ? "Male" : "Female";  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                    viewModel.calculate(heightStr, weightStr, ageStr, gender);  // 【逐行】MVVM：把原输入交给 ViewModel，界面不重复实现公式。
                });
    }

    public void showCalculation(BmiCalculator.Calculation result) {  // 【逐行】定义 showCalculation：消费计算结果：错误时提示，成功时按原 Intent 键打开报告。
        if (result.error != 0) {  // 【逐行】条件判断 result.error != 0；成立时执行本分支。
            Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show();  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
            return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
        }
        // 【保留 AS2】同样的 Activity、Intent 键名和数值类型，报告页读取方式保持连续。
        Intent intent = new Intent(MainActivity.this, ReportActivity.class);  // 【逐行】创建Intent 并保存为页面跳转 Intent 或当前业务操作（看本方法参数类型）；后续复用该对象。
        // 【继承 AS2 / 代码关联】键名大小写和类型须与报告读取一致；新增字段两端成对添加。
        // 显式 Intent 的目标 Activity 必须在 AndroidManifest.xml 登记。
        intent.putExtra("BMI", result.bmi);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。
        intent.putExtra("AGE", result.age);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。
        intent.putExtra("GENDER", result.gender);  // 【逐行】把数值写入 Intent；键名与报告读取端的大小写和类型必须一致。
        startActivity(intent);  // 【逐行】启动已在 Manifest 登记的目标 Activity。
    }

    // 【AS5 / SharedPreferences】key 是保存与读取双方的约定。MODE_PRIVATE 只允许本 App 读取。
    // 【代码关联】保留原 AS2 变量名，恢复数据后仍由原按钮读取和检查。
    private void restoreInputPreferences() {  // 【逐行】定义 restoreInputPreferences：从 bmi_inputs 恢复原控件的上次输入。
        android.content.SharedPreferences preferences =  // 【逐行】开始给输入键值存储对象赋值，具体表达式继续写在下面几行。
                getSharedPreferences("bmi_inputs", MODE_PRIVATE);  // 【逐行】按文件名取得本 App 的轻量键值存储。
        heightEditText.setText(preferences.getString("height", ""));  // 【逐行】把文字或字符串资源显示到控件上。
        weightEditText.setText(preferences.getString("weight", ""));  // 【逐行】把文字或字符串资源显示到控件上。
        ageEditText.setText(preferences.getString("age", ""));  // 【逐行】把文字或字符串资源显示到控件上。
        String gender = preferences.getString("gender", "");  // 【逐行】将 preferences.getString("gender", "") 的结果保存到性别英文标识。
        if (gender.equals("Male")) maleRadioButton.setChecked(true);  // 【逐行】条件判断 gender.equals("Male")) maleRadioButton.setChecked(true；成立时执行本分支。
        else if (gender.equals("Female")) femaleRadioButton.setChecked(true);  // 【逐行】恢复保存的性别单选状态。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onPause() {  // 【逐行】定义 onPause：页面离开前保存输入；apply 先改内存再异步写入磁盘。
        // apply 先更新内存再异步落盘。用户离开页面、打开报告或旋转时保存当前输入。
        getSharedPreferences("bmi_inputs", MODE_PRIVATE)  // 【逐行】按文件名取得本 App 的轻量键值存储。
                .edit()  // 【逐行】开始构造本次 SharedPreferences 修改。
                .putString("height", heightEditText.getText().toString())  // 【逐行】保存文本键值；读取时必须使用相同 key 和类型。
                .putString("weight", weightEditText.getText().toString())  // 【逐行】保存文本键值；读取时必须使用相同 key 和类型。
                .putString("age", ageEditText.getText().toString())  // 【逐行】保存文本键值；读取时必须使用相同 key 和类型。
                .putString(  // 【逐行】保存文本键值；读取时必须使用相同 key 和类型。
                        "gender",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        maleRadioButton.isChecked()  // 【逐行】读取男性按钮是否被选中，另一个分支采用女性标识。
                                ? "Male"  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                : femaleRadioButton.isChecked() ? "Female" : "")  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                .apply();  // 【逐行】先更新内存，再异步持久化偏好设置。
        super.onPause();  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
    }
}
