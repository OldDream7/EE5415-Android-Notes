# AS5 MVVM 换题修改指南

你已经熟悉 AS2 的输入、计算和页面跳转。现在把 AS5 当作功能参考：它沿用了 AS3 的 MVVM，增加了网络请求、输入记忆、数据库和历史折线图。重点是知道每一步调用谁，以及新题的数据要在哪些地方同步修改。

**只改工程名字，不会要求你重命名全部 Java 文件、class 或 package。** 先看改名指南，再按题目修改数据和规则。这份新指南与原 AS2 指南并存，旧资料保持原样。停车费只是假设的练习主题，不代表实际考题。

## 按问题找入口

| 现在卡在哪里 | 打开这里 |
|---|---|
| 不清楚各 XML 的职责与修改时机 | [XML 文件职责](XML_GUIDE.md) |
| 机房怎么打开并运行原作业 | [机考项目导入速查](SCHOOL_IMPORT.md) |
| 工程名改了，哪些名字必须跟着改 | [项目改名和包名](PROJECT_RENAMING.md) |
| 想先知道 AS5 各个文件负责什么 | [AS5 文件与执行顺序](AS5_CHANGE_GUIDE.md#先认清两条执行路线) |
| 换题后不知道从哪里下手 | [从题目到数据契约](AS5_CHANGE_GUIDE.md#第一步列出新题的数据契约) |
| 输入改完了，但计算和报告不会改 | [按顺序改计算与传值](AS5_CHANGE_GUIDE.md#第二步先打通核心计算流程) |
| 要改记忆输入或保存记录 | [SharedPreferences 与 SQLite](AS5_CHANGE_GUIDE.md#第三步分别处理输入记忆和历史记录) |
| 想知道工具类的方法怎么调用 | [工具类调用速查](CALLS_AND_CHECKS.md) |
| 还是不理解最基本的读取和 Intent | [保留的 AS2 指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Exam_Guide/START_HERE.md) |
| 只想找到 Main 和 Report 的 XML | [完整源码索引](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/CODE_INDEX.md) |

## 今晚的阅读顺序

1. 花约 10 分钟看改名指南，分清显示名称、安装身份和 Java 包。
2. 顺着 MainActivity → BmiViewModel → BmiCalculator → Repository → MainActivity → ReportActivity 读一遍。
3. 理解 SharedPreferences 的存取配对、SQLite 的建表保存查询配套，以及网络请求的输入输出。
4. 练习改一项数据，追踪它从输入到报告、数据库和图表的去向；不要只改界面文字。
5. 留时间在机房已验证可用的环境中走一遍创建或打开、编写、运行和导出流程。

## 考试时怎样决定用哪些部分

以当次题目和教授规则为准。学长的经历提示架构及工具类值得复习，但不能据此确定明天要求三个架构都写，或一定需要全部 AS5 功能。若允许复用作业结构，优先沿用你熟悉的 MVVM 分工；若要求新建工程，就在新工程中按实际需要参考这些文件。

你提供的规则允许在浏览器查看 GitHub，禁止考试中下载或克隆整个项目，并禁止考试中使用 AI。教授也强调要掌握新建工程到构建测试的完整流程。因此这里提供文件定位和修改方法，不把“能打开旧工程”当作完整准备。

本地资料位于 `D:/AndroidStudioProjects/11.25/AS5_Exam_Guide`；对应 GitHub 的 `no-comments/AS5_Exam_Guide`。机房打开步骤见 [机考项目导入速查](SCHOOL_IMPORT.md)，记录你实测 AS2 可用的 JDK 17 和模拟器配置；这次不改 SDK、Gradle 或作业代码。

[停车费完整练习与 AS5 对照](https://github.com/OldDream7/EE5415-Android-Notes/blob/main/Parking_Practice/README.md)：包含可运行的 MVVM 工程、中文注释版与无注释版。
