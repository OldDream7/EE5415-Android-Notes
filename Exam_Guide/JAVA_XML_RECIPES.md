# Java / XML 小模板

[返回入口](START_HERE.md) · [完整换题步骤](AS2_CHANGE_GUIDE.md)

这些是考前练习与查阅片段，不是完整 Android 项目，也不是实际试题答案。每段都注明粘贴位置和前提；不要把所有片段一次粘进同一个方法。它们不会自动修改你的作业工程。

## 先看替换表

以下停车练习使用新的语义名称；如果改你现有的 AS2，需要同步改 XML ID、Java 字段和绑定，或明确把现有控件映射到这些变量。

| 名称 | 类型 | 用途 |
|---|---|---|
| `minutesEditText` | EditText | 停车分钟数 |
| `vehicleRadioGroup` | RadioGroup | 车型分组 |
| `smallRadioButton` / `largeRadioButton` | RadioButton | 小型/大型车 |
| `calculateButton` | Button | 计算 |
| `feeTextView` / `detailsTextView` | TextView | 结果页费用与明细 |

Java 文件顶部需要的 import 按实际引用添加：`android.content.Intent`、`android.os.Bundle`、`android.widget.*`、`androidx.appcompat.app.AppCompatActivity`；结果格式化用 `java.util.Locale`。包名保留自己工程的实际 package。

## A. 读取、检查、计算：接在按钮监听器中

前提：输入布局定义上表中的 ID，并有一份车型单选组；已把 [PracticeParkingRules.java](PracticeParkingRules.java) 放入同包。字段声明放在 Activity 类里，绑定与监听放在 `onCreate` 的 `setContentView` 之后。

字段声明：

```java
EditText minutesEditText;
RadioGroup vehicleRadioGroup;
RadioButton smallRadioButton;
RadioButton largeRadioButton;
Button calculateButton;
```

绑定与监听。若原来已给按钮安装监听器，就替换原监听器，不要追加第二套业务。

```java
minutesEditText = findViewById(R.id.minutesEditText);
vehicleRadioGroup = findViewById(R.id.vehicleRadioGroup);
smallRadioButton = findViewById(R.id.smallRadioButton);
largeRadioButton = findViewById(R.id.largeRadioButton);
calculateButton = findViewById(R.id.calculateButton);

calculateButton.setOnClickListener(v -> {
    String minutesText = minutesEditText.getText().toString().trim();
    if (minutesText.isEmpty()) {
        Toast.makeText(this, "请输入分钟数", Toast.LENGTH_SHORT).show();
        return;
    }
    if (vehicleRadioGroup.getCheckedRadioButtonId() == -1) {
        Toast.makeText(this, "请选择车型", Toast.LENGTH_SHORT).show();
        return;
    }

    int minutes;
    try {
        minutes = Integer.parseInt(minutesText);
    } catch (NumberFormatException e) {
        Toast.makeText(this, "请输入范围内的整数", Toast.LENGTH_SHORT).show();
        return;
    }
    if (minutes < 0) {
        Toast.makeText(this, "分钟数不能为负数", Toast.LENGTH_SHORT).show();
        return;
    }

    boolean largeVehicle = largeRadioButton.isChecked();
    String vehicleType = largeVehicle ? "LARGE" : "SMALL";
    double fee = PracticeParkingRules.calculateFee(minutes, largeVehicle);

    Intent intent = new Intent(MainActivity.this, ReportActivity.class);
    intent.putExtra("MINUTES", minutes);
    intent.putExtra("VEHICLE_TYPE", vehicleType);
    intent.putExtra("FEE", fee);
    startActivity(intent);
});
```

本练习允许0；改成“必须正数”的题时，范围条件改为 `<= 0`。练习价格与免费时长写在规则类，不在页面各处重复。

如果题目输入是 double，解析后补有限数检查；下面两行在 double 变量赋值后使用：

```java
if (Double.isNaN(value) || Double.isInfinite(value)) {
    Toast.makeText(this, "请输入有限数字", Toast.LENGTH_SHORT).show();
    return;
}
```

这里的 `value` 是你已经解析好的 double 变量，需要替换成自己的名字。

## B. Intent 发送与接收：必须成对使用

上面的发送代码已经包含三个参数；以下放入 ReportActivity 的 `onCreate`，位于 `setContentView(R.layout.activity_report)` 后。结果 XML 需要三个 ID：`feeTextView`、`detailsTextView`、`backButton`。

```java
TextView feeTextView = findViewById(R.id.feeTextView);
TextView detailsTextView = findViewById(R.id.detailsTextView);
Button backButton = findViewById(R.id.backButton);

int minutes = getIntent().getIntExtra("MINUTES", 0);
String vehicleType = getIntent().getStringExtra("VEHICLE_TYPE");
double fee = getIntent().getDoubleExtra("FEE", 0.0);

String vehicleLabel = "LARGE".equals(vehicleType) ? "大型车" : "小型车";
feeTextView.setText(String.format(Locale.getDefault(), "费用：%.2f", fee));
detailsTextView.setText("停车分钟：" + minutes + "\n车型：" + vehicleLabel);
backButton.setOnClickListener(v -> finish());
```

这是 App 自己正常传值路径的最小片段。新增结果页时，Manifest 的 `<application>` 中需要登记下面一项；原来已有就不要重复加：

```xml
<activity android:name=".ReportActivity" android:exported="false" />
```

不要把这项放到 `<manifest>` 的外面，也不要替换已经配置好的启动 Activity。

## C. 单页显示与清空

如果题目只要求当前页显示，不需要为了套用 AS2 强行加第二页。在同一监听器中，用当前布局的结果控件显示即可：

```java
TextView resultTextView = findViewById(R.id.resultTextView);
resultTextView.setText(String.format(Locale.getDefault(), "结果：%.2f", fee));
```

`fee` 必须在前面已经计算出来，`resultTextView` 必须存在于当前布局。清空按钮在控件绑定后注册；按题目决定是否恢复默认选择：

```java
clearButton.setOnClickListener(v -> {
    minutesEditText.setText("");
    vehicleRadioGroup.clearCheck();
    resultTextView.setText("");
});
```

这里的 `clearButton`、`resultTextView` 需要先声明并通过对应 ID 绑定。

## D. XML 布局：一个最小输入页

下面是一份完整布局示例，可在独立练习工程中作为 `activity_main.xml`。使用它时，Activity 要调用 `setContentView(R.layout.activity_main)`。它提供模板 A 的所有输入控件；没有引用额外库布局。

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="24dp">
        <EditText
            android:id="@+id/minutesEditText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="停车分钟数"
            android:inputType="number" />
        <RadioGroup
            android:id="@+id/vehicleRadioGroup"
            android:layout_width="match_parent"
            android:layout_height="wrap_content">
            <RadioButton
                android:id="@+id/smallRadioButton"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="小型车" />
            <RadioButton
                android:id="@+id/largeRadioButton"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="大型车" />
        </RadioGroup>
        <Button
            android:id="@+id/calculateButton"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="计算费用" />
    </LinearLayout>
</ScrollView>
```

双语题目应把文字移到同名 string 资源；横屏有独立布局时，两套文件都要包含 Java 查找的 ID。结果页可以用同样的纵向容器放两个 TextView 和一个 Button，ID 按模板 B 设置。

## E. SharedPreferences：记住上次输入

只在题目要求持久化时接入。下面的恢复片段放在 `onCreate` 绑定控件之后：

```java
android.content.SharedPreferences preferences =
        getSharedPreferences("parking_inputs", MODE_PRIVATE);
minutesEditText.setText(preferences.getString("minutes", ""));
String savedType = preferences.getString("vehicle_type", "");
if ("SMALL".equals(savedType)) smallRadioButton.setChecked(true);
else if ("LARGE".equals(savedType)) largeRadioButton.setChecked(true);
```

保存方法放在 Activity 类内、`onCreate` 外；如果已有 `onPause`，把保存内容合进去，不要重复定义同名方法。

```java
@Override
protected void onPause() {
    String type = smallRadioButton.isChecked() ? "SMALL"
            : largeRadioButton.isChecked() ? "LARGE" : "";
    getSharedPreferences("parking_inputs", MODE_PRIVATE)
            .edit()
            .putString("minutes", minutesEditText.getText().toString())
            .putString("vehicle_type", type)
            .apply();
    super.onPause();
}
```

偏好文件名、key 和类型必须对应。这里保存的是输入文本，所以读取用 getString；如果改用 putInt，就用 getInt 读取。`apply()` 立即更新内存并异步写入磁盘。

参考实际作业：[AS5 恢复输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L91)、[AS5 保存输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L103)。旋转保存输入与 Activity 自动恢复视图可能都参与，修改后检查一次旋转和一次关闭重开。

## F. SQLite：先决定主键再改列

SQL 和保存逻辑应放进已有 Repository／SQLiteOpenHelper，不能把下面 SQL 单独粘到 Activity 就期待历史页自动工作。

练习如果要求“同一天只保留最新费用”，可以把表设计为：

```sql
CREATE TABLE daily_fee (
    day TEXT PRIMARY KEY NOT NULL,
    minutes INTEGER NOT NULL,
    vehicle_type TEXT NOT NULL,
    fee REAL NOT NULL
)
```

对应改动清单：

1. 建表：改表名、列名与类型。参考 [AS5 建表](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L25)。
2. 写入：ContentValues 按新列 put；同日覆盖可沿用 replaceOrThrow。参考 [AS5 同日覆盖保存](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L43)。
3. 查询：查询日期和 fee，并保留日期排序。参考 [AS5 月份查询](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L56)。
4. Entry/State/界面/图表：同步新字段和单位。不要在画图时重新计算一份费用。
5. 若题目要求每次都保留记录，day 不能继续是唯一主键；可按需要设计自增 id，再保存日期/时间。
6. 修改已存在数据库的结构，要提高版本并实现迁移。当前 AS5 的 onUpgrade 会明确报出未定义迁移；不能只改 CREATE TABLE 就期待旧数据库自动变成新表。

数据库查询与写入参考 AS5 的后台队列；界面更新回到主线程。不需要在机房安装 SQLite 服务器。

## G. 一个检查方法：公式以边界为准

把练习规则类与业务规则对照，不要靠随便输入一个正常值判断全对。[练习规则类](PracticeParkingRules.java)使用 `Math.ceil((minutes - 30) / 60.0)` 计算收费小时；先处理免费范围，避免负费用。

分钟 0、30、31、90、91、150 分别覆盖零值、免费边界、开始收费和小时取整。切换车型再检查一次，确保改变的是实际计算规则，不只是结果文字。
