> 本文解释原功能演进；本目录另外添加逐行中文注释。验证和上传范围以 README.md 与 ANNOTATION_VERIFICATION.md 为准。

# 版本演进与实际修改记录

继承关系：原始提交 ZIP → Original → Annotated → AS3 三分支 → AS3 MVVM → AS4 → AS5。旧 AS3–5 只用于功能参考，没有作为新工程的复制起点。

## 必要修复与环境配置

- AS3 起补充 NaN/Infinity/数值溢出检查；AS2 Original/Annotated 保持原逻辑。没有更改 BMI 公式或原分类阈值。
- AS3 报告横屏容器为 LinearLayout，原 ConstraintLayout 字段导致旋转崩溃；将 reportRoot 声明为共同基类 View，变量名及功能不变，并回归全部三种架构。
- 本机 Annotated/Revised local.properties 指向 D:/AndroidData/Sdk；Original 原文件精确保留。各版 minSdk 21、compile/target 32 和原包名均保留。
- AS2 有效注释保留在对应代码；迁移检查与分类后将关联说明同步到 BmiCalculator，删除报告页已失效的孤立说明。

## AS2 Original → Annotated

只添加中文注释，不改业务、UI、变量或包名。local.properties 的 D 盘 SDK 路径是另列的本机配置调整。

新增文件：无。

修改文件：`app/build.gradle`、`app/src/main/AndroidManifest.xml`、`app/src/main/java/com/example/bmiassignment02/MainActivity.java`、`app/src/main/java/com/example/bmiassignment02/ReportActivity.java`、`app/src/main/res/layout/activity_main.xml`、`app/src/main/res/layout/activity_report.xml`、`build.gradle`、`gradle.properties`、`settings.gradle`。

删除文件：无。

## AS2 Annotated → AS3 MVP

原控件、竖屏几何、主题、Intent 键与分类标准保留；计算抽离 Model，新增语言、菜单、横屏和 MVP。

新增文件：`app/src/main/java/com/example/bmiassignment02/BmiCalculator.java`、`app/src/main/java/com/example/bmiassignment02/BmiContract.java`、`app/src/main/java/com/example/bmiassignment02/BmiPresenter.java`、`app/src/main/java/com/example/bmiassignment02/SupportActivity.java`、`app/src/main/res/layout-land/activity_main.xml`、`app/src/main/res/layout-land/activity_report.xml`、`app/src/main/res/menu/options.xml`、`app/src/main/res/menu/report_context.xml`、`app/src/main/res/values-zh/strings.xml`。

修改文件：`app/build.gradle`、`app/src/main/java/com/example/bmiassignment02/MainActivity.java`、`app/src/main/java/com/example/bmiassignment02/ReportActivity.java`、`app/src/main/res/layout/activity_main.xml`、`app/src/main/res/layout/activity_report.xml`、`app/src/main/res/values/strings.xml`。

删除文件：无。

## AS2 Annotated → AS3 MVVM

从同一带注释 AS2 派生，通过 ViewModel/LiveData 分离页面和逻辑。

新增文件：`app/src/main/java/com/example/bmiassignment02/BmiCalculator.java`、`app/src/main/java/com/example/bmiassignment02/BmiViewModel.java`、`app/src/main/java/com/example/bmiassignment02/SupportActivity.java`、`app/src/main/res/layout-land/activity_main.xml`、`app/src/main/res/layout-land/activity_report.xml`、`app/src/main/res/menu/options.xml`、`app/src/main/res/menu/report_context.xml`、`app/src/main/res/values-zh/strings.xml`。

修改文件：`app/build.gradle`、`app/src/main/java/com/example/bmiassignment02/MainActivity.java`、`app/src/main/java/com/example/bmiassignment02/ReportActivity.java`、`app/src/main/res/layout/activity_main.xml`、`app/src/main/res/layout/activity_report.xml`、`app/src/main/res/values/strings.xml`。

删除文件：无。

## AS2 Annotated → AS3 MVI

从同一带注释 AS2 派生，Intent/Reducer/State/Store 表达状态流。

新增文件：`app/src/main/java/com/example/bmiassignment02/BmiCalculator.java`、`app/src/main/java/com/example/bmiassignment02/BmiIntent.java`、`app/src/main/java/com/example/bmiassignment02/BmiReducer.java`、`app/src/main/java/com/example/bmiassignment02/BmiState.java`、`app/src/main/java/com/example/bmiassignment02/BmiStore.java`、`app/src/main/java/com/example/bmiassignment02/SupportActivity.java`、`app/src/main/res/layout-land/activity_main.xml`、`app/src/main/res/layout-land/activity_report.xml`、`app/src/main/res/menu/options.xml`、`app/src/main/res/menu/report_context.xml`、`app/src/main/res/values-zh/strings.xml`。

修改文件：`app/build.gradle`、`app/src/main/java/com/example/bmiassignment02/MainActivity.java`、`app/src/main/java/com/example/bmiassignment02/ReportActivity.java`、`app/src/main/res/layout/activity_main.xml`、`app/src/main/res/layout/activity_report.xml`、`app/src/main/res/values/strings.xml`。

删除文件：无。

## 已验证 AS3 MVVM → AS4

只选择 MVVM；报告新增可滚动建议区、会话内 Key 对话框、后台真实请求；原 BMI 结果与警告保留。

新增文件：`app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java`、`app/src/main/java/com/example/bmiassignment02/ReportAdviceViewModel.java`、`app/src/main/res/layout/report_advice.xml`、`app/src/main/res/values-zh/advice_strings.xml`、`app/src/main/res/values/advice_strings.xml`。

修改文件：`app/src/main/AndroidManifest.xml`、`app/src/main/java/com/example/bmiassignment02/ReportActivity.java`、`app/src/main/res/layout-land/activity_report.xml`、`app/src/main/res/layout/activity_report.xml`。

删除文件：无。

## 已验证 AS4 → AS5

保留 AS4 报告及网络功能；新增输入回填、每日 SQLite 保存、月折线图。原 AS2 没有账号系统，继续本机单用户范围。

新增文件：`app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java`、`app/src/main/java/com/example/bmiassignment02/BmiTrendView.java`、`app/src/main/java/com/example/bmiassignment02/HistoryActivity.java`、`app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java`、`app/src/main/res/layout/activity_history.xml`、`app/src/main/res/values-zh/history_strings.xml`、`app/src/main/res/values/history_strings.xml`。

修改文件：`app/src/main/AndroidManifest.xml`、`app/src/main/java/com/example/bmiassignment02/BmiViewModel.java`、`app/src/main/java/com/example/bmiassignment02/MainActivity.java`、`app/src/main/java/com/example/bmiassignment02/SupportActivity.java`、`app/src/main/res/menu/options.xml`。

删除文件：无。

## 核心方法的连续性

- MainActivity.onCreate 原绑定和输入变量保持；校验与公式移入 BmiCalculator.calculate，Intent 仍为 BMI/AGE/GENDER。
- getAdultCategory/getChildCategory 方法名及原方法体逻辑保留，显示语言由资源映射，不修改分类表。
- AS4 setupAdvice → ReportAdviceViewModel → DeepSeekClient；AS5 完整继承，未将联网改成固定文案。
- AS5 restoreInputPreferences/onPause 处理轻量键值；BmiViewModel.calculate 在后台先保存，再发布结果；BmiHistoryRepository.save/month 与 HistoryViewModel.load 驱动图表。
