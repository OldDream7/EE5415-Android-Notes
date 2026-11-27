# AS5 项目改名与包名修改

## 最先记住的答案

**改项目名字，不需要把 MainActivity、ReportActivity、BmiViewModel 和 package 全部一起改。** “项目名”可能指工程目录名、Gradle 工程名、手机显示名或安装身份；先判断题目指哪一种。

当前 AS5 的例子已经说明这些名字可以不同：目录是 `Assignment05_Revised`，Gradle 工程名仍是 `BMI_Assignment02`，Java 包仍是 `com.example.bmiassignment02`。程序依靠引用关系找到类和资源，工程目录不要求与 Java 类同名。

## 名字分别管什么

下表路径均相对于 [当前 AS5 工程](https://github.com/OldDream7/EE5415-Android-Notes/tree/no-comments/Assignment05_Revised)。

| 名称 | 当前实际配置 | 它负责什么 | 仅因改工程名要改吗 |
|---|---|---|---|
| 外层目录 | `Assignment05_Revised/` | Windows 上放工程的位置 | 按文件夹命名要求决定 |
| Gradle 工程名 | `settings.gradle` 中 `rootProject.name = "BMI_Assignment02"` | 构建工程的名称 | 想改工程名称时改这行 |
| 模块名 | `app`、`include ':app'` | 工程里的应用模块 | 不需要 |
| 手机显示的 App 名 | Manifest 的 `android:label="BMI_Assignment02"` | 启动器名称及未另设标题的 Activity 标签 | 想换 App 名时改 |
| 页面标题及提示文字 | `res/values/strings.xml` 与 `values-zh/strings.xml` 等 | 计算器标题、按钮、报告等 | 随新题内容修改 |
| 安装身份 | `app/build.gradle` 的 `applicationId` | Android 区分不同 App | 不需要；题目指定身份或要并存时才改 |
| 资源类命名空间 | `app/build.gradle` 的 `namespace` | 生成的 `R` 等类属于哪个包 | 不需要 |
| Java 包 | 每个 `.java` 第一行 `package com.example.bmiassignment02;` | 类的完整名称的一部分 | 不需要 |
| 类名 | 例如 `MainActivity`、`BmiViewModel` | 代码中引用这个类的名称 | 不需要；按语义或题目要求决定 |
| 布局资源名 | 例如 `activity_main.xml` | 对应 `R.layout.activity_main` | 不需要 |
| 主题资源名 | `Theme.BMI_Assignment02` | Manifest 引用的配色样式 | 不需要；名字不是 App 标题 |
| ZIP 或 APK 文件名 | 提交时的外部文件名 | 供教授识别提交物 | 按考卷要求命名，不会改包名 |

Android 将 `namespace` 与 `applicationId` 区分：前者用于生成资源类，后者用于识别安装的应用。它们通常相同，但不是必须一起改。[Android 官方说明](https://developer.android.com/build/configure-app-module#namespace)

## 情况一只换工程名和手机显示名

假设练习主题为停车收费，题目没有指定新的 package。建议先保留原类名和包名，让新功能跑通。下面只改名称，不代表完成换题。

### 只改 Gradle 工程名

打开 [settings.gradle](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/settings.gradle)，把原有那一行改成：

```groovy
rootProject.name = "ParkingCalculator"
```

**这一项只改 1 个文件。** 保留 `include ':app'`。若外层文件夹也要改名，先关闭对应工程，再在文件管理器中改目录名并重新打开含 `settings.gradle` 的目录；不要修改 Java 包目录。工程名的定义位置见 [Gradle 官方说明](https://docs.gradle.org/current/userguide/multi_project_builds.html#sec:project_descriptors)。

### 只改手机显示名

你的 AS5 在 [AndroidManifest.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/AndroidManifest.xml) 写死了名字，**只改 `app_name` 目前不会改变这个标签**。单语言练习可以直接改 Manifest 中这一个属性；若保留双语，建议改为引用资源：

```xml
android:label="@string/app_name"
```

这是替换现有 `<application>` 内的一项属性，不是增加第二个 `<application>`。

再分别修改已有资源：

```xml
<!-- app/src/main/res/values/strings.xml 内的已有条目 -->
<string name="app_name">Parking Calculator</string>
```

```xml
<!-- app/src/main/res/values-zh/strings.xml 内的已有条目 -->
<string name="app_name">停车费用计算器</string>
```

**双语显示名共改 3 个文件：Manifest 和两个 strings.xml。** 不要重复增加同名资源。报告页和历史页自己显示的标题、按钮、单位仍要按新题另外改。

因此，工程名加双语 App 名共涉及 **4 个配置或资源文件**；Java 文件名、class、package、namespace、applicationId 可以全部保留。外层目录是否改名另算。

## 情况二想让新 App 和原 BMI 同时安装

这时主要改 [app/build.gradle](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/build.gradle) 的 `applicationId`，例如：

```groovy
android {
    namespace 'com.example.bmiassignment02'
    defaultConfig {
        applicationId "com.example.parkingpractice"
    }
}
```

这是现有 `android` 块里两项配置的示意，不能把它当成完整 build.gradle 覆盖整个文件。这里保留 Java 包和 namespace，只改安装身份；现有 `.MainActivity` 等相对类名仍按 namespace 解析，历史图表的完整类名也仍对应原 Java 包。[相对 Activity 类名规则](https://developer.android.com/guide/topics/manifest/activity-element#nm)

当前工程还包含一个仪器测试：`app/src/androidTest/java/com/example/bmiassignment02/ExampleInstrumentedTest.java`。其中 `appContext.getPackageName()` 的断言仍期待旧 applicationId；若保留并运行它，应同步改期待值。**当前已知涉及 1 个构建文件，加 1 个相关测试文件。** 这不会要求重命名业务 Java 类。

改变 applicationId 会创建另一个应用身份，不会自动继承原 BMI 的 SharedPreferences 和 SQLite 数据。相同 applicationId 的包则可能更新覆盖原 App，且更新还受签名和版本等条件影响。

## 情况三题目明确要求新的 package

这才需要协调 Java 包、namespace 和引用。对你现在的 AS5，完整检查范围如下，不能只改一行 `package`：

| 位置 | 当前涉及范围 | 必须检查的内容 |
|---|---|---|
| `app/src/main/java/com/example/bmiassignment02/` | 11 个 Java 文件 | 包声明、目录位置及跨包 import |
| `app/src/test/java/...` 与 `app/src/androidTest/java/...` | 共 2 个 Java 文件 | 包声明、目录及测试中的安装身份断言 |
| `app/build.gradle` | 1 个文件 | namespace 改成新基础包；applicationId 是否也改按题目决定 |
| `res/layout/activity_history.xml` | 1 个布局 | 完整标签 `com.example.bmiassignment02.BmiTrendView` 改成实际新类路径 |
| `AndroidManifest.xml` | 3 个 Activity 声明 | `.MainActivity`、`.ReportActivity`、`.HistoryActivity` 是否仍能按新 namespace 找到实际类 |
| 全项目文本 | 搜索旧包名 | 检查遗漏的完整类名、import、`tools:context` 和其他字符串引用 |

这里统计的是当前 AS5 的候选修改范围，后续自行增加的文件也要搜索检查。Manifest 目前用的是相对 Activity 名；如果类和 namespace 一起移到新包，这三项名字本身通常不用改。

操作时选择正确工程，通过 Android Studio 的 **Refactor → Rename** 或移动重构处理 Java 包，预览引用修改；如果包路径被折叠，先展开到实际要改的那一级。重构后再检查 Gradle、Manifest、测试和 XML；不要假定工具自动覆盖所有字符串。

特别容易漏的是历史图：XML 完整标签仍指向旧包时，可能编译通过，却在进入历史页时出现 `InflateException` 或找不到类。只改 namespace 而代码包不动，也可能让无 import 的 `R` 引用报红。不要手工改生成的 R.java。

## 情况四想把 Bmi 类和布局也改名

这些是语义调整，与工程名没有自动绑定关系。`MainActivity`、`ReportActivity`、`HistoryActivity` 都是通用名字，可以继续用。若题目不强制命名，先把规则与数据改对，再考虑把 `BmiCalculator` 改成 `FeeCalculator` 等名字。

| 改的对象 | 要同步检查 |
|---|---|
| `BmiCalculator` → `FeeCalculator` | 文件名、类声明、类构造方法（若有）、`BmiCalculator.Calculation` 等全部类型引用 |
| `BmiViewModel` → `FeeViewModel` | 文件名、类声明、构造方法名、字段类型、`ViewModelProvider.get(...class)` |
| `ReportActivity` → `ResultActivity` | 文件名、class、Manifest 声明、`new Intent(..., ResultActivity.class)` 等引用 |
| `BmiTrendView` → `FeeTrendView` | 文件名、class、构造方法、HistoryActivity 强制转换、XML 的完整类名标签 |
| `activity_report.xml` → `activity_result.xml` | `setContentView(R.layout.activity_result)`；横屏版本也要改成相同资源名，其他 include 引用也要查 |
| XML 控件 ID | Java 的 `findViewById`、其他 XML 引用、横屏布局 ID |
| 主题资源名 | `values/themes.xml`、`values-night/themes.xml`、Manifest 中相应引用 |

公开顶层类如 `public class FeeViewModel` 要保存在 `FeeViewModel.java` 中，大小写也要一致。Activity 的文件名与布局文件名并不要求一致：`ReportActivity` 完全可以加载 `activity_result.xml`，只要 `setContentView` 指向它。

改名优先用符号重构并预览。不要全项目把所有 `BMI` 字符串替换成 `FEE`：其中可能混有类名、Intent key、资源名、SQL 列名、JSON 内容，它们各自有不同的配对关系。

## 在学校新建项目后参考旧代码

新工程如果叫 ParkingCalculator、包是 `com.example.parkingtest`，原 MainActivity 的代码放进去时，文件顶部应使用新工程实际包名。**只粘贴方法体时保留新文件已有 package；复制整个类文件时要检查 package。** 相关 ViewModel、Repository 等也应位于你选择的包下；复制自定义 View 后同步 XML 标签。

新建 Kotlin DSL 工程使用 `build.gradle.kts`，原作业使用 Groovy `build.gradle`。例如 namespace 在 Kotlin DSL 写 `namespace = "com.example.parkingtest"`，不能把整份旧 Groovy 配置直接覆盖新文件。学校实际成功配置按你自己验证的记录操作。

## 改完后做这些确认

1. 搜索旧包名，判断每处是有意保留还是漏改；不要凭“搜不到 BMI”判断功能完成。
2. 运行后确认启动器名称和新主题标题；打开结果页与历史页。
3. 若动过包或 View 类名，实际进入历史页验证 XML 能创建图表。
4. 若支持横屏，旋转后确认仍加载同名布局并找到全部控件。
5. 若改过数据含义，继续按 [AS5 换题步骤](AS5_CHANGE_GUIDE.md) 检查计算、Intent、存储和网络。改名本身不会把 BMI 自动变成停车费。
