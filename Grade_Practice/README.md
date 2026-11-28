# 课程成绩评定 MVVM 练习

这是基于 AS5 同一执行路线的独立练习，重点是 **多项数值输入、合法范围、加权平均、等级边界和低分警告**。原作业、停车练习和旧指南不变。这里的权重、分数线和等级均为虚构练习，不代表 EE5415 或 CityU 的实际评分政策。

## 先看哪里

- [从 AS5 到本题的逐文件修改对照](AS5_TO_PRACTICE.md)
- [Java 方法与全部 XML 索引](CODE_INDEX.md)
- [规则修改练习](PRACTICE_TASKS.md)
- [构建与测试范围](VERIFICATION.md)
- [三种题型怎么选](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/PRACTICE_INDEX.md)
- [XML 职责指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/XML_GUIDE.md)

## 练习规则

作业占 20%，期中占 30%，期末占 50%；每项 0 至 100，最多两位小数。总评先按 HALF_UP 四舍五入到两位，再按 80/70/60/50 的边界分成 A/B/C/D/F；低于 50 显示警告。

| 作业 | 期中 | 期末 | 总评 | 等级 |
|---|---|---|---|---|
| 80 | 70 | 90 | 82.00 | A |
| 0 | 0 | 99.99 | 50.00 | D |
| 0 | 0 | 99.98 | 49.99 | F |
| 100 | 100 | 100 | 100.00 | A |

## 运行与保存

Android Studio 打开本目录，即含 settings.gradle、gradlew.bat 和 app 的一层。本地中文注释版：`D:/AndroidStudioProjects/11.25/Grade_Practice`；无注释版：同位置的 `Grade_Practice_No_Comments`。GitHub main 为中文注释版，no-comments 为无注释版，同目录名便于切换对照。

沿用 AGP7.3.1、Gradle7.4、compileSdk/targetSdk32、minSdk21、Java 源码级别1.8；本机使用 Studio 内置 JDK11 构建。机房步骤见 [你实测的 AS2 导入记录](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/SCHOOL_IMPORT.md)，新练习尚未在学校验证。机器 SDK 路径不放进 GitHub。

Java 包和 namespace 保留 com.example.bmiassignment02；新 applicationId 为 `com.example.gradepractice`，与 BMI、停车练习及另一个新练习都不同，不会互相覆盖。

SharedPreferences 记住输入。SQLite 每天保留最后一次成功计算的结果，历史页显示该月的每日最后一次结果；**不是正式成绩档案，也不是月度电费账单或每天多笔记录的合计。** 不预置历史示例数据。

可选 AI 解释只在点击并输入自己的 Key 后请求；计算、保存、历史无需网络。Key 仅在报告会话内存，不写源码、GitHub 或数据库。这次测试不使用真实 Key，不发送外部请求。

本地 APK：`D:/AndroidStudioProjects/11.25/Practice_APKs/Grade-Practice.apk`。源码、APK 均为独立练习，未放入 Canvas 作业 ZIP。考试使用以实际题目和课程规则为准；GitHub 网页查阅不等于允许下载或克隆整个项目。
