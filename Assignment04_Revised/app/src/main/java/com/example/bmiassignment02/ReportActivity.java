package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.graphics.Color;  // 【逐行】引入 Color 的类型定义，便于后面直接使用短类名。
import android.os.Bundle;  // 【逐行】引入 Bundle 的类型定义，便于后面直接使用短类名。
import android.text.InputType;  // 【逐行】引入 InputType 的类型定义，便于后面直接使用短类名。
import android.view.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。
import android.widget.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。
import android.widget.Button;  // 【逐行】引入 Button 的类型定义，便于后面直接使用短类名。
import android.widget.TextView;  // 【逐行】引入 TextView 的类型定义，便于后面直接使用短类名。

import androidx.appcompat.app.AlertDialog;  // 【逐行】引入 AlertDialog 的类型定义，便于后面直接使用短类名。
import androidx.lifecycle.ViewModelProvider;  // 【逐行】引入 ViewModelProvider 的类型定义，便于后面直接使用短类名。

import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

/**
 * 【代码关联】报告页使用 activity_report.xml，从 Intent 读取结果。 阅读路线：取值 → 成人/儿童分类 → setText → 警告样式 → 返回。
 * 考试修改分类阈值时，在 BmiCalculator 查找 getAdultCategory / getChildCategory。
 */
public class ReportActivity extends SupportActivity {  // 【逐行】定义 ReportActivity；负责结果展示、警告与报告页交互。

    // 【AS4 数据关联】仍从 MainActivity 的原始三个 Intent 键读取。
    private double bmi;  // 【逐行】声明 bmi：未按显示位数截断的 BMI；先保留字段/局部变量，稍后在对应位置赋值。
    private int age;  // 【逐行】声明 age：整数年龄；先保留字段/局部变量，稍后在对应位置赋值。
    private String gender;  // 【逐行】声明 gender：性别英文标识；先保留字段/局部变量，稍后在对应位置赋值。
    private boolean chinese;  // 【逐行】声明 chinese：当前是否使用中文；先保留字段/局部变量，稍后在对应位置赋值。
    private ReportAdviceViewModel adviceModel;  // 【逐行】声明 adviceModel：健康建议 ViewModel；先保留字段/局部变量，稍后在对应位置赋值。
    TextView bmiTextView;  // 【逐行】声明 bmiTextView：BMI 数值显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView infoTextView;  // 【逐行】声明 infoTextView：年龄与性别显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView categoryTextView;  // 【逐行】声明 categoryTextView：类别显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    TextView warningTextView;  // 【逐行】声明 warningTextView：警告显示控件；先保留字段/局部变量，稍后在对应位置赋值。
    Button backButton;  // 【逐行】声明 backButton：返回按钮；先保留字段/局部变量，稍后在对应位置赋值。
    // 【AS3 必要适配】竖屏为 ConstraintLayout，横屏为 LinearLayout。
    // 两者都继承 View；这里只设置背景，使用共同类型即可，变量名保持 AS2 的 reportRoot。
    android.view.View reportRoot;  // 【逐行】声明 reportRoot：报告页背景容器；先保留字段/局部变量，稍后在对应位置赋值。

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
        bmi = getIntent().getDoubleExtra("BMI", 0);  // 【逐行】将 getIntent().getDoubleExtra("BMI", 0) 的结果保存到未按显示位数截断的 BMI。
        age = getIntent().getIntExtra("AGE", 0);  // 【逐行】将 getIntent().getIntExtra("AGE", 0) 的结果保存到整数年龄。
        gender = getIntent().getStringExtra("GENDER");  // 【逐行】将 getIntent().getStringExtra("GENDER") 的结果保存到性别英文标识。

        // %.2f 仅控制显示两位小数，不会改变后面参与分类的原始数值。
        // 【考试修改点】增加显示字段：XML 新建 TextView → findViewById → setText。
        bmiTextView.setText(String.format(Locale.getDefault(), "BMI: %.2f", bmi));  // 【逐行】把文字或字符串资源显示到控件上。

        infoTextView.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                getString(  // 【逐行】根据当前语言加载字符串资源，并替换需要的格式参数。
                        R.string.info_value,  // 【逐行】传入字符串资源 R.string.info_value，文字内容在 values 与 values-zh 中对应。
                        age,  // 【逐行】把整数年龄作为当前调用的参数，顺序要与方法声明一致。
                        getString("Male".equals(gender) ? R.string.male : R.string.female)));  // 【逐行】根据当前语言加载字符串资源，并替换需要的格式参数。

        String category;  // 【逐行】声明 category：BMI 分类英文标识；先保留字段/局部变量，稍后在对应位置赋值。

        // 【核心知识点】原 AS2 约定 6–18 岁使用儿童表，19 岁起使用成人表。
        // 儿童 BMI 先四舍五入至一位小数，再比较对应性别和年龄的阈值。
        if (age > 18) {  // 【逐行】判断：19 岁及以上使用成人分类，其余有效年龄使用儿童表。

            category = BmiCalculator.getAdultCategory(bmi);  // 【逐行】将 BmiCalculator.getAdultCategory(bmi) 的结果保存到BMI 分类英文标识。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            /*
             * Child chart values are given to one decimal place,
             * so BMI is rounded to one decimal for comparison.
             */
            double roundedBmi = Math.round(bmi * 10.0) / 10.0;  // 【逐行】先乘 10、四舍五入再除以 10，按原儿童表的一位小数比较。

            category = BmiCalculator.getChildCategory(age, gender, roundedBmi);  // 【逐行】将 BmiCalculator.getChildCategory(age, gender, roundedBmi) 的结果保存到BMI 分类英文标识。
        }

        categoryTextView.setText(categoryResource(category));  // 【逐行】把文字或字符串资源显示到控件上。

        applyResultStyle(category);  // 【逐行】按分类恢复普通颜色或设置严重类别红色警告。

        // finish 关闭当前报告，返回之前的输入页，避免再创建一个 MainActivity。
        registerForContextMenu(bmiTextView);  // 【逐行】为 BMI 控件启用长按上下文菜单。
        backButton.setOnClickListener(v -> finish());  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
        setupAdvice();  // 【逐行】AS4：原报告显示完成后连接 AI 建议区域。
    }

    // 【AS3 代码关联】分类方法迁移至 BmiCalculator，保留原方法名与全部阈值。

    // 【核心知识点】容器 setBackgroundColor 控制背景，TextView.setTextColor 控制文字。
    // 严重过轻和严重过重有红色警告，普通情况恢复原来的白底、绿色提示。
    private void applyResultStyle(String category) {  // 【逐行】定义 applyResultStyle：按类别恢复普通样式或显示严重类别红色警告。

        if (category.equals("Severely Underweight") || category.equals("Severely Overweight")) {  // 【逐行】条件判断 category.equals("Severely Underweight") || category.equals("Severely Overweight")；成立时执行本分支。

            /*
             * Warning-specific design required by the assignment.
             */
            reportRoot.setBackgroundColor(Color.rgb(255, 235, 235));  // 【逐行】修改容器背景色；横竖屏根布局都能作为 View 使用。

            categoryTextView.setTextColor(Color.rgb(180, 0, 0));  // 【逐行】修改文字颜色；不改变控件背景。

            warningTextView.setTextColor(Color.rgb(180, 0, 0));  // 【逐行】修改文字颜色；不改变控件背景。

            warningTextView.setText(getString(R.string.warning_message));  // 【逐行】把文字或字符串资源显示到控件上。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            reportRoot.setBackgroundColor(Color.WHITE);  // 【逐行】修改容器背景色；横竖屏根布局都能作为 View 使用。

            categoryTextView.setTextColor(Color.BLACK);  // 【逐行】修改文字颜色；不改变控件背景。

            warningTextView.setTextColor(Color.rgb(40, 120, 40));  // 【逐行】修改文字颜色；不改变控件背景。

            warningTextView.setText(getString(R.string.complete_message));  // 【逐行】把文字或字符串资源显示到控件上。
        }
    }

    // 【AS3 新增】领域分类依旧使用 AS2 英文键，展示文字由资源转换为当前语言。
    private int categoryResource(String category) {  // 【逐行】定义 categoryResource：把分类英文标识转换为当前语言的字符串资源编号。
        switch (category) {  // 【逐行】根据 category 选择对应分支，后面各 case 给出具体处理。
            case "Underweight":  // 【逐行】匹配分类标识 "Underweight"，接下来返回该类别的当前语言资源。
                return R.string.underweight;  // 【逐行】返回字符串资源编号 underweight，由界面按当前语言取文字。
            case "Normal Range":  // 【逐行】匹配分类标识 "Normal Range"，接下来返回该类别的当前语言资源。
                return R.string.normal;  // 【逐行】返回字符串资源编号 normal，由界面按当前语言取文字。
            case "Overweight":  // 【逐行】匹配分类标识 "Overweight"，接下来返回该类别的当前语言资源。
                return R.string.overweight;  // 【逐行】返回字符串资源编号 overweight，由界面按当前语言取文字。
            case "Obese":  // 【逐行】匹配分类标识 "Obese"，接下来返回该类别的当前语言资源。
                return R.string.obese;  // 【逐行】返回字符串资源编号 obese，由界面按当前语言取文字。
            case "Severely Underweight":  // 【逐行】匹配分类标识 "Severely Underweight"，接下来返回该类别的当前语言资源。
                return R.string.severe_under;  // 【逐行】返回字符串资源编号 severe_under，由界面按当前语言取文字。
            case "Acceptable Weight":  // 【逐行】匹配分类标识 "Acceptable Weight"，接下来返回该类别的当前语言资源。
                return R.string.acceptable;  // 【逐行】返回字符串资源编号 acceptable，由界面按当前语言取文字。
            case "Severely Overweight":  // 【逐行】匹配分类标识 "Severely Overweight"，接下来返回该类别的当前语言资源。
                return R.string.severe_over;  // 【逐行】返回字符串资源编号 severe_over，由界面按当前语言取文字。
            default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                return R.string.unsupported;  // 【逐行】返回字符串资源编号 unsupported，由界面按当前语言取文字。
        }
    }
    // 【AS3 新增】长按 BMI 数字才创建上下文菜单。选项菜单由 SupportActivity 负责。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public void onCreateContextMenu(  // 【逐行】定义 onCreateContextMenu：长按已注册控件时创建上下文菜单。
            android.view.ContextMenu menu,  // 【逐行】系统传入的长按菜单，稍后填入 XML 项目。
            android.view.View view,  // 【逐行】触发长按菜单的 View。
            android.view.ContextMenu.ContextMenuInfo info) {  // 【逐行】系统传入的长按目标附加信息，本页主要处理 BMI 控件。
        super.onCreateContextMenu(menu, view, info);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        getMenuInflater().inflate(R.menu.report_context, menu);  // 【逐行】把 XML 菜单资源填入当前菜单。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public boolean onContextItemSelected(android.view.MenuItem item) {  // 【逐行】定义 onContextItemSelected：处理长按菜单的选项。
        if (item.getItemId() == R.id.context_copy) {  // 【逐行】条件判断 item.getItemId() == R.id.context_copy；成立时执行本分支。
            ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))  // 【逐行】取得系统剪贴板服务并转换为 ClipboardManager，随后写入复制内容。
                    .setPrimaryClip(  // 【逐行】把结果作为当前剪贴板内容。
                            android.content.ClipData.newPlainText(  // 【逐行】为系统剪贴板创建一条纯文本内容。
                                    getString(R.string.report_title),  // 【逐行】根据当前语言加载字符串资源，并替换需要的格式参数。
                                    bmiTextView.getText() + "\n" + categoryTextView.getText()));  // 【逐行】读取控件当前显示的文本。
            android.widget.Toast.makeText(this, R.string.copied, android.widget.Toast.LENGTH_SHORT)  // 【逐行】创建短暂提示 Toast，后面调用 show 才显示。
                    .show();  // 【逐行】显示前面构造的对话框或提示。
            return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
        }
        return super.onContextItemSelected(item);  // 【逐行】交给父类继续处理本类未处理的事件。
    }
    // 【AS4 新增】原来的 report 控件与回调保留。建议区域只追加到报告下方。
    // View 负责读取当前语言、接收点击和渲染状态。网络请求在 ViewModel 中发起。
    private void setupAdvice() {  // 【逐行】定义 setupAdvice：连接建议区域控件、按钮回调与可观察状态。
        chinese = "zh".equals(getResources().getConfiguration().locale.getLanguage());  // 【逐行】将 "zh".equals(getResources().getConfiguration().locale.getLanguage()) 的结果保存到当前是否使用中文。
        adviceModel = new ViewModelProvider(this).get(ReportAdviceViewModel.class);  // 【逐行】取得归属于当前 Activity 的健康建议 ViewModel，旋转重建时复用同一实例。
        TextView text = findViewById(R.id.advice_text);  // 【逐行】把 XML 中的 advice_text 控件绑定给建议文字控件或记录明细文本（由声明类型决定）。
        Button request = findViewById(R.id.advice_request);  // 【逐行】把 XML 中的 advice_request 控件绑定给请求建议按钮。
        ProgressBar progress = findViewById(R.id.advice_progress);  // 【逐行】把 XML 中的 advice_progress 控件绑定给请求进度条。
        request.setOnClickListener(  // 【逐行】注册点击回调，里面的代码在用户点击时才执行。
                v -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                    if (adviceModel.hasKey()) {  // 【逐行】条件判断 adviceModel.hasKey()；成立时执行本分支。
                        adviceModel.load(bmi, age, gender, chinese);  // 【逐行】将报告原三项数据和当前界面语言交给建议模型请求。
                    } else {  // 【逐行】前面的条件不成立时进入这个备选分支。
                        showKeyDialog();  // 【逐行】打开运行时 Key 输入框，不把 Key 写进源码。
                    }
                });
        adviceModel.onLanguageChanged(bmi, age, gender, chinese);  // 【逐行】让建议模型判断是否需要按新语言重新请求。
        // observe(this, ...) 与 Activity 生命周期绑定，销毁的页面不会收到更新。
        adviceModel  // 【逐行】把健康建议 ViewModel作为当前调用的参数，顺序要与方法声明一致。
                .state()  // 【逐行】继续对上一行对象调用 state；点号表示同一条调用链。
                .observe(  // 【逐行】按 Activity 生命周期观察 LiveData，新值会交给回调渲染。
                        this,  // 【逐行】将当前 Activity 作为生命周期观察者或 Context 传入，具体角色看外层方法。
                        state -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                            progress.setVisibility(state.loading ? View.VISIBLE : View.GONE);  // 【逐行】按加载状态显示或隐藏进度条，GONE 不占布局空间。
                            request.setEnabled(!state.loading);  // 【逐行】加载时禁用请求按钮，避免重复提交。
                            request.setText(  // 【逐行】把文字或字符串资源显示到控件上。
                                    state.advice == null  // 【逐行】判断是否还没有有效建议，以选择请求或刷新按钮文字。
                                            ? R.string.advice_request  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                                            : R.string.advice_refresh);  // 【逐行】继续上一行的运算或条件选择；与前后行合起来才是一条完整表达式。
                            if (state.advice == null) {  // 【逐行】条件判断 state.advice == null；成立时执行本分支。
                                text.setText(state.message);  // 【逐行】把文字或字符串资源显示到控件上。
                            } else {  // 【逐行】前面的条件不成立时进入这个备选分支。
                                text.setText(state.advice);  // 【逐行】把文字或字符串资源显示到控件上。
                            }
                        });
    }

    private void showKeyDialog() {  // 【逐行】定义 showKeyDialog：创建密码式输入框，检查 Key 后发起请求。
        EditText input = new EditText(this);  // 【逐行】创建EditText 并保存为输入流或密钥输入框（由声明类型决定）；后续复用该对象。
        input.setHint(R.string.advice_key);  // 【逐行】设置输入框为空时的提示。
        input.setSingleLine(true);  // 【逐行】限制密钥输入框为单行。
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);  // 【逐行】设置输入方式；密钥框按密码形式显示字符。
        input.setSaveEnabled(false);  // 【逐行】不让密钥输入框参与系统视图状态保存。
        if (android.os.Build.VERSION.SDK_INT >= 26) {  // 【逐行】判断：只在支持自动填充 API 的 Android 版本调用该接口。
            input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);  // 【逐行】不让该密钥输入框参与自动填充。
        }
        FrameLayout frame = new FrameLayout(this);  // 【逐行】创建FrameLayout 并保存为密钥对话框的布局容器；后续复用该对象。
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);  // 【逐行】将 Math.round(24 * getResources().getDisplayMetrics().density) 的结果保存到边距或轴范围留白（由所在方法决定）。
        frame.setPadding(padding, 0, padding, 0);  // 【逐行】设置左右上下内边距，参数单位是像素。
        frame.addView(input);  // 【逐行】把密钥输入框加入对话框的布局容器。
        AlertDialog dialog =  // 【逐行】开始给密钥输入对话框赋值，具体表达式继续写在下面几行。
                new AlertDialog.Builder(this)  // 【逐行】构造 AlertDialog.Builder 对象，接下来的多行继续提供构造参数。
                        .setTitle(R.string.advice_key)  // 【逐行】设置页面或对话框标题。
                        .setMessage(R.string.advice_key_description)  // 【逐行】设置对话框的说明文字。
                        .setView(frame)  // 【逐行】把自定义输入布局放入对话框。
                        .setNegativeButton(android.R.string.cancel, null)  // 【逐行】配置取消按钮及其回调。
                        .setPositiveButton(R.string.advice_request, null)  // 【逐行】配置确认按钮；稍后另绑监听器以防校验失败时关闭对话框。
                        .create();  // 【逐行】完成构造但尚未显示对话框。
        dialog.setOnShowListener(  // 【逐行】在对话框显示后设置确认按钮的实际监听逻辑。
                d ->  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)  // 【逐行】取得对话框中已经创建的确认按钮。
                                .setOnClickListener(  // 【逐行】注册点击回调，里面的代码在用户点击时才执行。
                                        v -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                                            String key = input.getText().toString().trim();  // 【逐行】读取本次使用的接口密钥；toString 转成字符串，trim 去掉首尾空白。
                                            if (key.isEmpty()  // 【逐行】条件判断 key.isEmpty(；成立时执行本分支。
                                                    || key.indexOf('\r') >= 0  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                                                    || key.indexOf('\n') >= 0) {  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                                                input.setError(  // 【逐行】在输入框上显示校验失败信息。
                                                        getString(R.string.advice_key_required));  // 【逐行】根据当前语言加载字符串资源，并替换需要的格式参数。
                                                return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
                                            }
                                            adviceModel.setApiKey(key);  // 【逐行】将通过校验的 Key 交给当前报告会话的 ViewModel。
                                            dialog.dismiss();  // 【逐行】关闭已完成输入的密钥对话框。
                                            adviceModel.load(bmi, age, gender, chinese);  // 【逐行】将报告原三项数据和当前界面语言交给建议模型请求。
                                        }));
        dialog.show();  // 【逐行】显示前面构造的对话框或提示。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public boolean onCreateOptionsMenu(Menu menu) {  // 【逐行】定义 onCreateOptionsMenu：创建右上角选项菜单；返回 true 表示显示菜单。
        super.onCreateOptionsMenu(menu);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
        menu.add(Menu.NONE, R.id.menu_advice_key, Menu.NONE, R.string.advice_change_key);  // 【逐行】向结果列表追加当前记录，或向菜单添加项目；看接收对象类型。
        return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public boolean onOptionsItemSelected(MenuItem item) {  // 【逐行】定义 onOptionsItemSelected：根据菜单项 ID 处理点击；不处理的项交给父类。
        if (item.getItemId() == R.id.menu_advice_key) {  // 【逐行】条件判断 item.getItemId() == R.id.menu_advice_key；成立时执行本分支。
            showKeyDialog();  // 【逐行】打开运行时 Key 输入框，不把 Key 写进源码。
            return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
        }
        return super.onOptionsItemSelected(item);  // 【逐行】交给父类继续处理本类未处理的事件。
    }
}
