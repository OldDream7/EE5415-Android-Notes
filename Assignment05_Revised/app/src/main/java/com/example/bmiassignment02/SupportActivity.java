package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。
import android.content.res.Configuration;  // 【逐行】引入 Configuration 的类型定义，便于后面直接使用短类名。
import android.view.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import androidx.appcompat.app.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import java.util.Locale;  // 【逐行】引入 Locale 的类型定义，便于后面直接使用短类名。

/** 【AS3 新增】两页共用的选项菜单与语言环境。原来的两个 Activity 继承本类。 */
public class SupportActivity extends AppCompatActivity {  // 【逐行】定义 SupportActivity；复用语言环境与选项菜单，输入页和报告页继承它。
    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void attachBaseContext(Context context) {  // 【逐行】定义 attachBaseContext：在载入界面资源前应用保存的语言设置。
        String language = context.getSharedPreferences("bmi_language", 0).getString("language", "");  // 【逐行】将 context.getSharedPreferences("bmi_language", 0).getString("language", "") 的结果保存到保存的语言代码。
        if (!language.isEmpty()) {  // 【逐行】条件判断 !language.isEmpty()；成立时执行本分支。
            Configuration config = new Configuration(context.getResources().getConfiguration());  // 【逐行】创建Configuration 并保存为语言环境配置副本；后续复用该对象。
            config.setLocale(Locale.forLanguageTag(language));  // 【逐行】把保存的 zh/en 代码转成 Locale，写入配置副本。
            context = context.createConfigurationContext(config);  // 【逐行】将 context.createConfigurationContext(config) 的结果保存到Android 组件环境 Context。
        }
        super.attachBaseContext(context);  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public boolean onCreateOptionsMenu(Menu menu) {  // 【逐行】定义 onCreateOptionsMenu：创建右上角选项菜单；返回 true 表示显示菜单。
        getMenuInflater().inflate(R.menu.options, menu);  // 【逐行】把 XML 菜单资源填入当前菜单。
        return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public boolean onOptionsItemSelected(MenuItem item) {  // 【逐行】定义 onOptionsItemSelected：根据菜单项 ID 处理点击；不处理的项交给父类。
        // 【AS5 新增】从任一原页面打开历史页，原有语言/关于菜单继续工作。
        if (item.getItemId() == R.id.menu_history) {  // 【逐行】条件判断 item.getItemId() == R.id.menu_history；成立时执行本分支。
            startActivity(new Intent(this, HistoryActivity.class));  // 【逐行】启动已在 Manifest 登记的目标 Activity。
            return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
        }
        if (item.getItemId() == R.id.menu_about) {  // 【逐行】条件判断 item.getItemId() == R.id.menu_about；成立时执行本分支。
            new AlertDialog.Builder(this)  // 【逐行】构造 AlertDialog.Builder 对象，接下来的多行继续提供构造参数。
                    .setTitle(R.string.about)  // 【逐行】设置页面或对话框标题。
                    .setMessage(R.string.about_message)  // 【逐行】设置对话框的说明文字。
                    .setPositiveButton(R.string.ok, null)  // 【逐行】配置确认按钮；稍后另绑监听器以防校验失败时关闭对话框。
                    .show();  // 【逐行】显示前面构造的对话框或提示。
            return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
        }
        if (item.getItemId() == R.id.menu_chinese || item.getItemId() == R.id.menu_english) {  // 【逐行】条件判断 item.getItemId() == R.id.menu_chinese || item.getItemId() == R.id.menu_english；成立时执行本分支。
            // 当前 Activity 重建后会读取新语言，默认 XML/values 的英语作为后备。
            getSharedPreferences("bmi_language", 0)  // 【逐行】按文件名取得本 App 的轻量键值存储。
                    .edit()  // 【逐行】开始构造本次 SharedPreferences 修改。
                    .putString("language", item.getItemId() == R.id.menu_chinese ? "zh" : "en")  // 【逐行】保存文本键值；读取时必须使用相同 key 和类型。
                    .apply();  // 【逐行】先更新内存，再异步持久化偏好设置。
            recreate();  // 【逐行】重建当前 Activity，使新语言资源生效。
            return true;  // 【逐行】返回 true 表示本次菜单事件已处理，或允许显示菜单（由回调类型决定）。
        }
        return super.onOptionsItemSelected(item);  // 【逐行】交给父类继续处理本类未处理的事件。
    }
}
