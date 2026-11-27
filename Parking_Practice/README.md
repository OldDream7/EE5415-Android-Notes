# 停车费 MVVM 完整练习

这是 AS5 的独立换题示范，供考前在自己电脑练习。**它不是实际考题，也不是 Canvas 作业提交物。** 原 AS2–5、原提交 ZIP 和之前的 AS2 指南保持不变。

## 从这里读

- [逐文件修改对照](AS5_TO_PARKING.md)：AS5 哪个文件改成哪个，为什么不能只换标题。
- [代码与 XML 索引](CODE_INDEX.md)：按功能打开类、方法和布局。
- [XML 职责与修改时机](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/XML_GUIDE.md)：区分页面、横屏、文字、菜单和 Manifest。
- [练习任务](PRACTICE_TASKS.md)：先手算和追代码，再自己改一条规则。
- [验证记录](VERIFICATION.md)：说明哪些已经测试，哪些尚未做真实请求。

GitHub 的 main 分支是中文注释版，no-comments 分支提供同路径的无注释版；本地分别为 `D:/AndroidStudioProjects/11.25/Parking_Practice` 和 `Parking_Practice_No_Comments`。

## 明确的练习规则

- 输入停车时长，单位为整数分钟，允许 0；必须选择小型车或大型车。
- 前 30 分钟免费。先扣去 30 分钟，超出部分每开始 60 分钟计作 1 小时。
- 小型车 5 元每小时，大型车 8 元每小时，无每日封顶。
- SharedPreferences 记住上次分钟和车型。
- SQLite 每天只保留最后一次成功计算的费用；**不统计每日总支出**。历史页显示月趋势。
- AI 停车解释可选，点击后输入自己的 Key；计算、保存、历史不依赖 API。

| 分钟 | 小型车费用 | 大型车费用 |
|---|---|---|
| 0、30 | 0 | 0 |
| 31、90 | 5 | 8 |
| 91、150 | 10 | 16 |
| 151 | 15 | 24 |

## 打开和运行

Android Studio 打开本文件所在目录，即包含 settings.gradle 的这一层。使用已有的 SDK32、AGP7.3.1、Gradle7.4，Java 源码兼容级别 1.8；本机验证使用 JDK11。你提供的机房 AS2 步骤用 JDK17，见 [机房导入速查](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/AS5_Exam_Guide/SCHOOL_IMPORT.md)。不要照抄个人电脑 SDK 路径，SDK 路径由机房 Studio 配置。

工程名 `ParkingPractice`；Java 包和 namespace 仍是 `com.example.bmiassignment02`；applicationId 是 **`com.example.parkingpractice`**。这是有意演示：改工程名不要求连包名也改。练习 App 可与原 BMI 并存，不共用其输入和数据库。

独立练习 APK 存在本地 `D:/AndroidStudioProjects/11.25/Parking_Practice_APK/Parking-Practice.apk`，没有放进 GitHub 或任何作业 ZIP。考试中仍按课程规定网页查看 GitHub，不下载或克隆整个项目、不使用 AI。若考卷要求新建项目或指定包名，按实际要求操作。

## 网络范围

DeepSeek 请求发送分钟、车型、费用与语言，不发送年龄、性别或 BMI。Key 仅留在报告 ViewModel 内存，不写配置或 GitHub。官方模型与接口可查 [DeepSeek 文档](https://api-docs.deepseek.com/quick_start/pricing/)；换服务时要同时核对 URL、模型、JSON 与解析路径。此次未使用你的真实 Key，也未发送停车数据到外部服务。
