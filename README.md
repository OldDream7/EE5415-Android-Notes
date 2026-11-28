# EE5415：逐行中文注释复习代码

## 考前复习入口

**[三种换题练习总入口](PRACTICE_INDEX.md)**：停车费、[课程成绩](Grade_Practice/README.md)、[阶梯电费](Electricity_Practice/README.md)，均有中文注释版/无注释版、逐文件对照和代码/XML 索引。


**[停车费完整练习](Parking_Practice/README.md)**：沿用 AS5 MVVM，提供逐文件修改对照、代码索引、输入记忆、SQLite、折线图和可选网络解释。

**[XML 职责与修改时机](AS5_Exam_Guide/XML_GUIDE.md)**：24 个 XML 按页面、文字、菜单、主题和配置分组。


- **[AS5 MVVM 新指南](AS5_Exam_Guide/START_HERE.md)**：[项目改名与包名](AS5_Exam_Guide/PROJECT_RENAMING.md)、[机房导入实测步骤](AS5_Exam_Guide/SCHOOL_IMPORT.md)、计算、存储、图表与网络的换题路线。旧 AS2 指南继续保留。
- **[打开换题修改指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Exam_Guide/START_HERE.md)**：从 AS2 出发，按读取、校验、计算、传值、显示查步骤，附小模板与练习。
- [打开无注释源码](https://github.com/OldDream7/EE5415-Android-Notes/tree/no-comments) · [无注释版代码索引](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/CODE_INDEX.md)

当前默认分支 main 是中文注释版，也可直接打开新版 AS5 指南；旧 AS2 指南和无注释源码在 no-comments 分支，上面的链接可直接进入。

这份代码从自己的 AS2 提交版逐步演进，重点方便基础较弱的同学在 GitHub 网页里阅读。新增内容是注释与导航，不改变业务、UI、阈值、变量名或包名。原始工程及提交包仍保留在 D:/AndroidStudioProjects/ceshi；本目录是独立复习版。

## 先选版本

| 目录 | 内容 | 建议用途 |
|---|---|---|
| [AS2 注释版](Assignment02_Annotated) | 原输入、检查、公式、报告和警告 | 先理解原来的完整执行流程 |
| [AS3 MVVM](Assignment03_Revised/BMI-MVVM) | 统一模型、ViewModel/LiveData、双语、菜单、横屏 | 重点学习页面与逻辑如何分工 |
| [AS3 MVP](Assignment03_Revised/BMI-MVP) | Presenter 与 View 接口回调 | 对照另一种架构 |
| [AS3 MVI](Assignment03_Revised/BMI-MVI) | Intent → Reducer → State → Store | 对照状态驱动写法 |
| [AS4 MVVM](Assignment04_Revised) | 基于 AS3 MVVM 增加真实 LLM 请求 | 网络、JSON、异步和报告显示 |
| [AS5 MVVM](Assignment05_Revised) | 基于 AS4 增加输入记忆、SQLite 和月折线图 | 数据保存、查询与绘图 |

**继承关系：AS2 → AS3 MVVM → AS4 → AS5。** MVP 和 MVI 是 AS3 的两个独立分支。相同文件名在不同版本承担的工作可能不同，先确认所处目录。

## 怎么读

1. 先读 [代码快速索引](CODE_INDEX.md)，按功能定位。
2. 初学时按 MainActivity → ReportActivity → activity_main.xml / activity_report.xml 的顺序阅读 AS2。
3. 看 AS3 MVVM 时追踪：按钮 → BmiViewModel.calculate → BmiCalculator → LiveData 观察回调 → 原 Intent 打开报告。
4. 网络按 ReportActivity.setupAdvice → ReportAdviceViewModel.load → DeepSeekClient 的顺序读。
5. 存储按 MainActivity 的恢复/保存输入 → BmiViewModel 保存结果 → BmiHistoryRepository → HistoryViewModel → HistoryActivity → BmiTrendView 的顺序读。
6. 更详细的复习与修改方法看 [整体指南](EXAM_GUIDE.md)，版本来源看 [演进记录](CHANGELOG.md)。

在 GitHub 仓库页面按 `t` 可查找文件；打开文件后可用浏览器查找定位方法名。相同功能的具体源码链接见索引，行号已对应本次逐行注释版。

## 注释规则

- Java：绝大多数有效代码行旁都有 `【逐行】` 中文解释，包括参数、判断、赋值和调用；保留原来有价值的整体说明。不对空行和单独的括号重复堆文字。
- XML：开始标签内部不能放 XML 注释，故每个控件前用 `【逐项】` 集中解释其属性，属性值与布局原样保留。
- Gradle / properties：逐项解释 SDK、依赖、构建设置和 Wrapper 配置。
- Gradle Wrapper 的自动生成脚本和 JAR 原样保留，避免人为改动工具代码；它们不是本课程业务代码。
- 密钥、机器 SDK 路径、APK、构建中间文件和缓存不放入这份 GitHub 源码目录。接口 Key 仍在运行时输入。

## 上传到自己的 GitHub

本目录就是准备上传的仓库内容，首页是 README.md。上传时保留作业工程、独立练习工程与文档的相对位置；不需要上传同级的脚本、验证目录或 ZIP。本仓库按目录提供源码与中文注释，供网页查看。

图示考试规则允许 GitHub 网页查看，禁止在考试中下载或克隆整个项目，并禁止在考试中使用 AI 生成代码。请将这份资料用于考前理解与规则允许的网页查阅。

## 考前在自己电脑运行

Android Studio 打开具体工程（含 settings.gradle 的目录）；AS3 打开 BMI-MVVM/MVP/MVI 子目录。原环境为 JDK11、Gradle7.4、AGP7.3.1、SDK32、minSdk21。让 Studio 在自己电脑上生成 local.properties。作业 AS2–5 使用相同 applicationId，安装时互相替换；三个独立练习使用各自的新 applicationId，可并存。

本次只添加注释，未重新改变业务实现。等价检查和独立编译结果见 [验证记录](ANNOTATION_VERIFICATION.md)。本目录不附带重新生成的 APK；已有提交版本仍独立保留。
