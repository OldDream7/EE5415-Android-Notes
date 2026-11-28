# 阶梯电费计算 MVVM 练习

这是基于 AS5 同一执行路线的独立练习，重点是 **类别选择、分段累计、精确十进制和金额舍入**。原作业、停车练习和旧指南不变。这些电价是虚构练习值，不代表任何地区或供电公司的实际收费。

## 先看哪里

- [从 AS5 到本题的逐文件修改对照](AS5_TO_PRACTICE.md)
- [Java 方法与全部 XML 索引](CODE_INDEX.md)
- [规则修改练习](PRACTICE_TASKS.md)
- [构建与测试范围](VERIFICATION.md)
- [三种题型怎么选](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/PRACTICE_INDEX.md)
- [XML 职责指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/XML_GUIDE.md)

## 练习规则

输入用电量 0 至 100000 度，最多两位小数。居民：前 200 度每度 0.50 元，接下来 200 度每度 0.80 元，超出 400 度部分每度 1.00 元，分档累加。商业：全部每度 1.20 元。只在最终金额按 HALF_UP 四舍五入到两位；不含税或固定费。

| 度数 | 居民电费 | 商业电费 |
|---|---|---|
| 0 | 0.00 | 0.00 |
| 200 | 100.00 | 240.00 |
| 200.01 | 100.01 | 240.01 |
| 400 | 260.00 | 480.00 |
| 450 | 310.00 | 540.00 |
| 0.01 | 0.01 | 0.01 |

## 运行与保存

Android Studio 打开本目录，即含 settings.gradle、gradlew.bat 和 app 的一层。本地中文注释版：`D:/AndroidStudioProjects/11.25/Electricity_Practice`；无注释版：同位置的 `Electricity_Practice_No_Comments`。GitHub main 为中文注释版，no-comments 为无注释版，同目录名便于切换对照。

沿用 AGP7.3.1、Gradle7.4、compileSdk/targetSdk32、minSdk21、Java 源码级别1.8；本机使用 Studio 内置 JDK11 构建。机房步骤见 [你实测的 AS2 导入记录](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/SCHOOL_IMPORT.md)，新练习尚未在学校验证。机器 SDK 路径不放进 GitHub。

Java 包和 namespace 保留 com.example.bmiassignment02；新 applicationId 为 `com.example.electricitypractice`，与 BMI、停车练习及另一个新练习都不同，不会互相覆盖。

SharedPreferences 记住输入。SQLite 每天保留最后一次成功计算的结果，历史页显示该月的每日最后一次结果；**不是正式成绩档案，也不是月度电费账单或每天多笔记录的合计。** 不预置历史示例数据。

可选 AI 解释只在点击并输入自己的 Key 后请求；计算、保存、历史无需网络。Key 仅在报告会话内存，不写源码、GitHub 或数据库。这次测试不使用真实 Key，不发送外部请求。

本地 APK：`D:/AndroidStudioProjects/11.25/Practice_APKs/Electricity-Practice.apk`。源码、APK 均为独立练习，未放入 Canvas 作业 ZIP。考试使用以实际题目和课程规则为准；GitHub 网页查阅不等于允许下载或克隆整个项目。
