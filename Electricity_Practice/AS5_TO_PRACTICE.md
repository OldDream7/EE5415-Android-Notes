# AS5 到阶梯电费计算的修改对照

## 数据走哪条路线

`MainActivity → ElectricityViewModel.calculate → ElectricityCalculator.calculate → ElectricityHistoryRepository.save → LiveData → MainActivity.showCalculation → Intent → ReportActivity`。

历史另走 `HistoryActivity → HistoryViewModel → Repository.month → Entry → 文字与 ElectricityTrendView`。

| AS5 原文件 | 本题文件 | 必须同步改的部分 |
|---|---|---|
| MainActivity | MainActivity | 输入绑定、读取、ViewModel 参数、输入记忆、发送 Intent |
| BmiCalculator | ElectricityCalculator | 结果对象、解析、范围、精度、公式与错误对象 |
| BmiViewModel | ElectricityViewModel | 输入与结果类型；保留后台保存、主线程发布、重复点击保护 |
| ReportActivity | ReportActivity | 接收同名同类型 Intent、结果与输入摘要、类别/警告、网络摘要 |
| BmiHistoryRepository | ElectricityHistoryRepository | 新库、新表、ContentValues、查询列和 Entry 字段 |
| HistoryViewModel | HistoryViewModel | Repository 和记录类型；保留请求序号防止旧月份覆盖新月份 |
| HistoryActivity | HistoryActivity | 列表中的数值字段与单位，与图表使用同一份 rows |
| BmiTrendView | ElectricityTrendView | 纵轴从 BMI 改为 bill，横轴仍是日期 |
| ReportAdviceViewModel / DeepSeekClient | 同名 | 新题采用 summary 字符串传数据，复用请求状态、错误处理与传输 |
| SupportActivity | SupportActivity | 复用菜单，使用本题独立的语言 preferences 文件 |

这是从 AS5 演进的模式，具体实现复用了前一个停车练习中已经验证的页面、语言刷新和网络封装。没有把停车业务字段留作本题的数据含义。

## 先改数据契约

本题输入/结果：**usage、tariff，输出 bill**。Calculator 的 Calculation 必须明确保存这些字段；Main 发出的 Intent key 与 Report 接收的 key 和类型一致。数值使用 double Extra，类别代号使用 String Extra。

SQL 字段：`day 主键、bill、usage、tariff、saved_at`。建表、save 的 values、month 查询和 Entry 一起检查。新库名和 applicationId 独立，避免将原 BMI 表当作新表读取。

输入记忆 key 与控件一一对应，putString/getString 配对。输入界面显示翻译文字，内部类型应使用稳定代号，不能用翻译后的标签当业务判断值。

## XML 修改范围

| 文件 | 具体变化 |
|---|---|
| layout/activity_main.xml | 本题输入控件；按钮和规则说明；新增或删除控件要同步 Java |
| layout-land/activity_main.xml | 同一套 ID，横屏左右分栏；不改变 Java 的 R.layout 名称 |
| activity_report.xml 的两个方向版本 | resultTextView 显示总评或账单，infoTextView 显示输入摘要 |
| activity_history.xml | 自定义 View 标签改为 com.example.bmiassignment02.ElectricityTrendView |
| report_advice.xml | 沿用 AI 区域结构，业务文案在 strings 资源修改 |
| values 与 values-zh | 标题、提示、规则、单位、错误和关于说明；资源 key 与格式参数一致 |
| menu/options.xml、report_context.xml | 沿用关于/语言/历史与长按复制；动作仍在 Java |
| Manifest | 仍注册 Main、Report、History 与网络权限，App 名引用 app_name |

## 公式和边界

输入用电量 0 至 100000 度，最多两位小数。居民：前 200 度每度 0.50 元，接下来 200 度每度 0.80 元，超出 400 度部分每度 1.00 元，分档累加。商业：全部每度 1.20 元。只在最终金额按 HALF_UP 四舍五入到两位；不含税或固定费。

解析使用 BigDecimal 从字符串构造十进制数。`new BigDecimal("0.20")` 与 `new BigDecimal(0.20)` 不一样，后者可能带入 double 的二进制误差。本题先限制输入范围和小数位，最后使用 `setScale(2, RoundingMode.HALF_UP)`。业务结果确定后转为 double 用于显示和历史记录。

边界自测：未选类型、非法类型、空值、负数、超过 100000、超过两位小数；200 与 400 前后；小额金额恰好需要四舍五入。

## 网络与改名

Report 把本题输入和结果组成 summary，ViewModel 负责后台请求，客户端把 summary 放到 user 消息，把本题规则和语言放到 system 消息。改规则时同步这里的提示词；不能让实际算法与 AI 解释使用两份规则。

工程名、App 名、applicationId 分别修改，Java 基础包保持原名。Main、Report、History 不要求随主题重命名；四个业务类改为 Electricity 前缀后，构造方法、类型引用与 XML 自定义 View 标签同时更新。
