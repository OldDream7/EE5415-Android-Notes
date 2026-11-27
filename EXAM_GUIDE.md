> 本文解释原功能演进；本目录另外添加逐行中文注释。验证和上传范围以 README.md 与 ANNOTATION_VERIFICATION.md 为准。

# EE5415 考试复习指南

这套资料从正式提交的 AS2 顺序演进。以下“考试修改点”表示代码的复用位置，不表示教授承诺考这些内容。考试现场可使用的资料和工具以当次规则为准。

## 1. 版本与学习顺序

| 版本 | 起点 | 新增内容 |
|---|---|---|
| Assignment02_Original | 原始提交 ZIP | 精确保留的参考基线 |
| Assignment02_Annotated | Original | 中文辅助注释，业务 token 和 XML 属性等价 |
| Assignment03_Revised | Annotated | 三种架构、语言、菜单、横屏 |
| Assignment04_Revised | AS3 的 BMI-MVVM | 真实 LLM 请求和报告建议区 |
| Assignment05_Revised | AS4 | 输入恢复、每日 SQLite 历史、月折线图 |

先读 Annotated 的 MainActivity 和 ReportActivity，再读 AS3 的 MVVM 分支。AS4、AS5 沿用这个 MVVM 分支，不需要同时在三个架构上增加相同功能。

全部阶段保留 `com.example.bmiassignment02` 包名和 applicationId。安装另一个阶段的 APK 会更新同一 App，因此不适合同时安装比较。按阶段安装可以检查已有设置和数据的连续性。应用显示名也沿用原来的 BMI_Assignment02，可按文件夹辨认版本。

## 2. 从教授示例定位代码

Java 文件位于每个工程的 `app/src/main/java/com/example/bmiassignment02/`。

| 原 AS2 的内容 | 后续版本位置 |
|---|---|
| 输入框绑定及按钮监听 | MainActivity，变量名及 id 保留 |
| 输入检查、BMI 计算 | AS3 起移到 BmiCalculator.calculate |
| 成人分类 | BmiCalculator.getAdultCategory，方法体来自 AS2 |
| 儿童年龄/性别表 | BmiCalculator.getChildCategory，原 switch 和阈值保留 |
| 结果显示及红色警告 | ReportActivity |
| 页面之间传值 | MainActivity 的 showCalculation 与 ReportActivity.onCreate |
| 语言及全局菜单 | AS3 新增 SupportActivity |

AS3 将分类迁移到 Model 是架构调整。寻找旧代码时，可以搜索原方法名和 `heightEditText`、`calculateButton`、`reportRoot` 等原变量名。

## 3. Activity、XML 和生命周期

Activity 是一个页面的 Java 控制类。`onCreate()` 在首次创建或方向变化重建页面时调用。

通常顺序为 `super.onCreate()`、`setContentView()`、`findViewById()`、设置监听器。必须先加载 XML，再按其中的 id 查找控件。

例如 XML 的 `android:id="@+id/heightEditText"` 对应 Java 的 `findViewById(R.id.heightEditText)`。改名必须两边一起改。字符串、布局、图片等资源编译后通过 `R` 引用，不能手工编辑生成的 R 类。

`onPause()` 表示页面即将失去前台状态。AS5 在此保存输入设置。`onDestroy()` 表示旧页面销毁，MVP 释放 Presenter 对页面的引用。ViewModel 跨方向变化保留，但整个应用进程被结束后内存内容会消失。SharedPreferences 和 SQLite 则写入磁盘。

## 4. 按钮读取输入与校验

在 MainActivity 查找 `calculateButton.setOnClickListener`。

```java
String heightStr = heightEditText.getText().toString().trim();
```

`getText()` 取可编辑文本，`toString()` 转成 String，`trim()` 去掉首尾空白。之后 `Double.parseDouble` 读取身高和体重，`Integer.parseInt` 读取整数年龄。

需要先检查空输入、性别是否选择，再尝试数值转换。转换错误由 try/catch 处理，错误通过 Toast 显示并提前 return。输入框的 `inputType` 只能改善键盘输入，不能替代业务校验。

AS2 的原逻辑保留在 Original/Annotated。AS3 增加了一项实际边界修复，拒绝 NaN、Infinity 和计算溢出的 BMI。使用 isNaN/isInfinite 保持 API 21 支持。

增加新的输入字段时按以下顺序操作。

1. 在竖屏及横屏 XML 增加同名 id 的控件。
2. 在 MainActivity 声明并 findViewById。
3. 在按钮监听器读取文本。
4. 在 BmiCalculator 增加字段、转换、检查和公式。
5. 如果报告需要该数据，成对增加 Intent 的 putExtra/get...Extra。
6. AS5 同时更新输入恢复、SQLite ContentValues 和表结构迁移。

## 5. BMI 规则与边界

```java
double heightInMeters = height / 100.0;
double bmi = weight / (heightInMeters * heightInMeters);
```

输入单位为厘米和公斤。改变输入单位时，要同步标签与换算。

成人规则沿用原 AS2，低于 18.5 为过轻，18.5 至小于 23 为适中，23 至小于 25 为过重，25 起为肥胖。18 岁仍走儿童表，19 岁起走成人表。

儿童使用原 AS2 的男女 switch 年龄表，支持 6–18 岁。先 `Math.round(bmi * 10.0) / 10.0`，再依次比较四个上限。男女各 13 行，每行四个阈值。所有阶段保留这些数字。

显示两位小数和参与分类的数值是两个概念。不要把 TextView 中的文字取出来再做分类。`Normal Range` 等英文类别仍作为内部稳定键，展示时用 `categoryResource()` 映射中英文资源。

## 6. Intent 与页面返回

MainActivity 保留原 AS2 的三个传值键。

```java
intent.putExtra("BMI", result.bmi);
intent.putExtra("AGE", result.age);
intent.putExtra("GENDER", result.gender);
startActivity(intent);
```

ReportActivity 使用同名的 `getDoubleExtra`、`getIntExtra`、`getStringExtra` 读取。键名、类型和大小写必须一致。

报告的 `backButton` 执行 `finish()`，回到已经存在的 MainActivity。重复创建 MainActivity 会使返回栈堆叠。

新 Activity 必须在 Manifest 登记。启动入口使用 MAIN 和 LAUNCHER，应用主题、图标等也在清单配置。

## 7. 三种架构的最短查找路线

| 架构 | 数据流 | 查找位置 |
|---|---|---|
| MVP | MainActivity → Presenter → Calculator → View 回调 | BmiContract、BmiPresenter |
| MVVM | MainActivity → ViewModel → Calculator → LiveData → observe | BmiViewModel |
| MVI | MainActivity 发操作 → Store → Reducer → 新 State → observe | BmiIntent、BmiStore、BmiReducer、BmiState |

MVVM 用 `observe(this, ...)` 绑定页面生命周期。结果处理后调用 consume 清空一次性事件，防止旋转或返回时重复跳转。

本例 MVI 的状态围绕提交计算和结果消费设计，保留 AS2 直接读取输入框的方式。业务 BmiIntent 与 `android.content.Intent` 是两个不同的类。

## 8. 中英文、菜单与横屏

默认英文在 `res/values/strings.xml`，简体中文在 `res/values-zh/strings.xml`，两者必须用相同键名。

SupportActivity 在 `attachBaseContext()` 读取语言偏好并建立对应资源环境，再交给父类创建页面。切换语言会调用 recreate，让当前页面重新加载字符串。

选项菜单的流程是 `onCreateOptionsMenu()` 创建菜单、`onOptionsItemSelected()` 判断点击 id。资源在 `res/menu/options.xml`。

长按菜单的流程是注册 `registerForContextMenu(bmiTextView)`、`onCreateContextMenu()` 创建、`onContextItemSelected()` 执行复制。资源在 report_context.xml。

`layout-land` 是横屏替代布局，文件名和控件 id 必须与默认布局对应。默认竖屏保留原 AS2 的 ConstraintLayout 属性、字体、按钮和紫色主题。

reportRoot 在 AS2 中是 ConstraintLayout，在 AS3 起声明为 View，原因是横屏容器可为 LinearLayout。只调用 setBackgroundColor 时使用共有基类即可。把不同布局的控件强制转换为错误类型会发生 ClassCastException。

## 9. AS4 网络与 JSON

报告页追加建议区域，原 BMI、年龄、性别、分类和警告继续显示。内容较长时使用 ScrollView，允许保留原模板的字号和间距。

查找路线为 ReportActivity.setupAdvice → ReportAdviceViewModel.load → DeepSeekClient.fetchAdvice → buildRequest → request → parseAdvice。

- INTERNET 在 Manifest 声明。
- ExecutorService 在后台请求，Handler 切回主线程。
- LiveData 传递加载、结果或错误状态。
- POST JSON 包含 model 和 messages，system 提示词指定简体中文或英文，user 包含 BMI、年龄、性别。
- 响应取 choices[0].message.content。
- 设置连接/读取超时，并在 finally 断开连接。
- 切换语言会重新请求。通过请求编号忽略旧请求的迟到回复。

Key 由用户在报告页输入，仅存在于 ViewModel 内存。关闭报告或应用进程后需要重新输入。考试更换服务商时查 ENDPOINT、MODEL、认证 Header 和 JSON 解析路径。请求健康数据前应取得所需授权，真实测试状态以 PROGRESS 为准。

官方接口说明见 https://api-docs.deepseek.com/ 。模型名称可能变化，实际使用前以服务商文档为准。

## 10. AS5 SharedPreferences

MainActivity.restoreInputPreferences 从 `bmi_inputs` 文件读取上次输入，onPause 使用同名键保存。

| Key | Value | 控件 |
|---|---|---|
| height | 身高字符串 | heightEditText |
| weight | 体重字符串 | weightEditText |
| age | 年龄字符串 | ageEditText |
| gender | Male / Female / 空 | maleRadioButton / femaleRadioButton |

使用字符串保存输入能原样恢复。计算时仍由原按钮进行合法性检查。apply 先更新内存再异步写盘。默认空字符串用于第一次启动时无记录的情况。改变键名时需要考虑旧数据如何兼容。

## 11. AS5 SQLite

BmiHistoryRepository 继承 SQLiteOpenHelper，数据库叫 bmi_history.db，表叫 daily_bmi。

| 字段 | 用途 |
|---|---|
| day TEXT PRIMARY KEY | yyyy-MM-dd 日期，同日唯一 |
| bmi REAL | 数值 BMI |
| height / weight REAL | 对应输入测量 |
| age INTEGER / gender TEXT | 原输入资料 |
| saved_at INTEGER | 保存时间戳 |

首次打开数据库时调用 onCreate 建表。正常计算得到有效结果后，在后台队列中调用 save。replaceOrThrow 按主键替换当天行。写入成功后才打开报告，失败则提示用户重试。

month 用 `day LIKE ?` 和 `month + "-%"` 查询选中月份，用 `day ASC` 排序。占位符绑定参数，Cursor 用 try-with-resources 自动关闭。

本 App 沿用 AS2 的本机单用户范围。若以后增加登录账号，需要把用户标识加入表和主键，并设计数据库升级迁移。

修改表结构时提高版本号并实现 onUpgrade。当前 onUpgrade 明确要求编写迁移，避免无依据删除历史记录。

## 12. 从 SQLite 到月折线图

HistoryActivity 接收月份按钮点击，HistoryViewModel 切换月份并调用 repository.month。查询结果通过 LiveData 同时传给 BmiTrendView.setData 和记录明细。

BmiTrendView 的横坐标按实际日号换算，缺少的日期留空。纵坐标按 BMI 范围加留白，所有值相同时也会留出范围，避免除以零。只有一条记录时画一个点，没有记录时显示空状态。

Canvas 绘图只负责展示，从数据库读出的数据不在绘图类中修改。考试改折线颜色、点大小、标签字号看 onDraw；改变筛选范围看 month；改日期选择看 HistoryViewModel.moveMonth。

## 13. 编译和运行

Android Studio Open 具体工程目录。AS3 要打开 BMI-MVP、BMI-MVVM 或 BMI-MVI 子目录，不能只打开 Assignment03_Revised 外层。

本机环境为 JDK 11、Gradle Wrapper 7.4、AGP 7.3.1、compileSdk/targetSdk 32、minSdk 21。保留 AS2 的版本配置。

本机命令如下，工程目录按版本替换。

```powershell
$env:JAVA_HOME='D:/Program Files/Android/Android Studio/jre'
./gradlew.bat '-Pandroid.injected.sdk.dir=D:/AndroidData/Sdk' assembleDebug
```

使用 SDK 参数是因为原 AS2 的 local.properties 指向旧 C 盘 SDK。Original 的源码和配置精确保留，构建输出通过外部初始化脚本隔离。Annotated 和 Revised 已将 local.properties 配为 D:/AndroidData/Sdk，方便本机直接打开；提交包排除这个机器路径文件，其他电脑打开时由 Android Studio 生成。

原提交/复习包的 APK 仍在原 ceshi 目录，本 GitHub 注释版只包含源码。用 Run 可以安装运行。Android Studio 双击 Shift 搜索类名，Ctrl 点击方法名跳转定义，Alt+1 打开工程面板。

## 14. 常见错误

| 现象 | 检查位置 |
|---|---|
| 找不到控件 / 空指针 | setContentView 是否正确，id 是否一致，横竖屏是否都包含控件 |
| 输入后闪退 | parseDouble/parseInt 的 try/catch，空值、正数及有限数检查 |
| 报告参数错误 | Intent 的键名和类型是否对应 |
| 切换语言部分文字不变 | 是否仍硬编码文字，两个 values 是否同名，当前页面是否重建 |
| 旋转崩溃 | 不同布局中的控件实际类型与 Java 声明是否兼容 |
| 网络卡住页面 | 是否在主线程联网，是否设置超时和错误状态 |
| 旧语言回复覆盖新语言 | 请求编号与迟到结果检查 |
| 重启输入丢失 | get/put 的文件名、键名和类型是否一致，是否调用 apply |
| 同日出现多行 | day 是否为主键，是否用同一日期格式 |
| 月份混杂 | 查询参数与日期格式，ORDER BY 顺序 |
| 折线数值异常 | 厘米到米换算、日期横坐标及 min/max 范围 |

## 15. 资料依据

原始提交 ZIP 仍保存在 D:/AndroidStudioProjects/ceshi/Assignment02_Original.zip；本 GitHub 源码版不重复附带原始压缩包。课程来源的 BMI Lab02 第 26、33–35、39 页介绍页面结构、布局和事件处理，Lab03 第 26–28 页介绍横屏替代布局。作业 3–5 的具体增量以本对话提供的原始 Canvas 截图为准。

EXAM_GUIDE、CODE_INDEX、CHANGELOG、PROGRESS 是个人复习资料。Canvas 包中的英文 README 用于说明本次连续重构及各阶段关系。
