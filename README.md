# EE5415 无注释源码

本分支 `no-comments` 提供 AS2–5 的完整源码，已移除 Java、XML、Gradle、配置和 Wrapper 脚本中的注释。字符串、网址、资源值与业务逻辑保持不变。Shell 的首行 shebang 是执行指令，保留；第三方工具版权说明另存 GRADLE_WRAPPER_NOTICE.txt。

[查看逐行中文注释版](https://github.com/OldDream7/EE5415-Android-Notes/tree/main)

**[打开无注释版代码索引](CODE_INDEX.md)**：Main / Report Java 与 XML、横屏、网络、存储和折线图入口。

**[考前换题指南：从 AS2 到新主题](Exam_Guide/START_HERE.md)**：按读取、校验、计算、传值、显示查步骤，附小模板与停车费练习。

**[AS5 MVVM 新指南](AS5_Exam_Guide/START_HERE.md)**：[项目改名与包名](AS5_Exam_Guide/PROJECT_RENAMING.md)、[机房导入实测步骤](AS5_Exam_Guide/SCHOOL_IMPORT.md)，以及计算、存储、图表和网络的修改路线。旧 AS2 指南继续保留。


**[停车费完整练习](Parking_Practice/README.md)**：沿用 AS5 MVVM，提供逐文件修改对照、代码索引、输入记忆、SQLite、折线图和可选网络解释。

**[XML 职责与修改时机](AS5_Exam_Guide/XML_GUIDE.md)**：24 个 XML 按页面、文字、菜单、主题和配置分组。


**[三种换题练习总入口](PRACTICE_INDEX.md)**：停车费、[课程成绩](Grade_Practice/README.md)、[阶梯电费](Electricity_Practice/README.md)，均有中文注释版/无注释版、逐文件对照和代码/XML 索引。

| 版本 | 工程 |
|---|---|
| AS2 | [原 AS2 流程](Assignment02_Annotated) |
| AS3 | [MVVM](Assignment03_Revised/BMI-MVVM) · [MVP](Assignment03_Revised/BMI-MVP) · [MVI](Assignment03_Revised/BMI-MVI) |
| AS4 | [MVVM + LLM](Assignment04_Revised) |
| AS5 | [MVVM + LLM + 存储](Assignment05_Revised) |

目录名沿用注释版以便逐文件对照。打开某个工程后，Java 在 `app/src/main/java/com/example/bmiassignment02/`，页面 XML 在 `app/src/main/res/layout/`，横屏 XML 在 `layout-land/`（AS3 起）。

每个文件页右上角可以复制文件内容。当前分支用于查看和选取代码；考试使用方式以课程规则为准。

各工程保持原 SDK/Gradle 配置，机器 SDK 路径由 Android Studio 生成。接口 Key 仍在运行时输入，源码不包含私人 Key。
