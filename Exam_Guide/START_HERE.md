# EE5415：换题时先看这里

这份资料按你已经系统学习过的 AS2 编写。主线是：**读题 → 读取 → 校验 → 计算 → 传值 → 显示 → 测试**。示例停车费只是练习假设，不是教授透露的题目；是否指定 MVVM/MVP/MVI 仍待确认。

## 现在要做什么？

| 你现在的问题 | 直接打开 |
|---|---|
| 收到新题，想知道先改哪里 | [换题修改指南](AS2_CHANGE_GUIDE.md#1-先把题目写成数据和规则) |
| 要复制一个功能片段 | [Java/XML 小模板](JAVA_XML_RECIPES.md) |
| 输入框、按钮分别在哪里 | [AS2 控件绑定](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L26)、[AS2 点击监听器](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L40) |
| 怎么改检查与公式 | [AS2 输入校验](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L46)、[AS2 公式](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L111) |
| 第二页怎样收到第一页面的数据 | [AS2 发送结果](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L123)、[AS2 接收结果](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L34) |
| 改结果文字、类别或警告 | [AS2 结果显示](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L38)、[AS2 分类方法](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L69)、[AS2 警告样式](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L316) |
| 题目要求记住上次输入 | [AS5 恢复输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L91)、[AS5 保存输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L103) |
| 题目要求保存多条记录 | [AS5 建表](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L25)、[AS5 同日覆盖保存](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L43)、[AS5 月份查询](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L56) |
| 题目明确要求 MVVM | [最小 MVVM 路线](AS2_CHANGE_GUIDE.md#8-只有题目要求时再切换架构路线) |
| 报红、闪退、值变成 0 | [故障定位表](AS2_CHANGE_GUIDE.md#9-按现象查错误) |
| 想验证自己能不能改题 | [停车练习规则与自测](AS2_CHANGE_GUIDE.md#10-做一次完整练习) |

## 第一遍只读这六条

1. 先按题目画出输入项、处理规则、结果项；不要从改标题开始猜程序。
2. 打开具体工程：含 `settings.gradle` 的目录；AS3 要进入 BMI-* 子目录。
3. 小步修改，每完成一段就检查。控件改名要同步 XML ID、Java 绑定和引用。
4. Intent 的 key 和类型要两端配对，先做传值，再做复杂显示。
5. 正常值、边界值、错误值都测试；显示正常不代表计算规则正确。
6. 留时间检查 APK、源码、截图和文件命名，以实际考卷要求为准。

## 三小时安排建议

| 时间 | 目标 |
|---|---|
| 0–15 分钟 | 读题，列评分要求，确认工程可运行 |
| 15–65 分钟 | 完成输入、校验、核心规则；先得到正确数值 |
| 65–115 分钟 | 完成页面传值、结果显示与指定扩展功能 |
| 115–150 分钟 | 测边界、错误输入、返回和旋转；修复实际问题 |
| 150–180 分钟 | 最后运行、截图、生成 APK、检查源码与命名并提交 |

按题目调整时间。这不是固定评分结构，也不是保证完成的时间预测。

## 机房第一步

- 用学校实际可用的 Gradle JDK；终端的 `java -version` 不等于 IDE 的 Gradle JDK。
- 当前旧工程为 AGP 7.3.1 / Gradle 7.4 / compileSdk 32。机房需要匹配的 JDK 和 SDK；“有 API36”不能代替确认 API32。
- 你已在机房验证过少量配置调整可用，但调整的具体值没有同步给这份资料。按你实际成功的方法操作，下面不猜测学校路径或 JDK。
- 新项目的 `.kts` 与旧项目的 `.gradle` 语法不同；参考片段要用对应语法，不能直接混贴。

## 使用范围

这次新增的是独立复习资料，没有修复或改动现有作业工程，也没有把示例塞进 Canvas 提交包。按照你提供的考试规则，GitHub 仅供网页浏览，不在考试中下载/克隆整个项目或调用 AI 生成代码。

[无注释版完整索引](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/CODE_INDEX.md) · [中文注释版](https://github.com/OldDream7/EE5415-Android-Notes/tree/main)
