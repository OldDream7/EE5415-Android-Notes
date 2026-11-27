# 从 AS5 到停车费的逐文件对照

## 第一遍只追这一条线

`MainActivity 点击 → ParkingViewModel.calculate → ParkingCalculator.calculate → Repository.save → LiveData → MainActivity.showCalculation → Intent → ReportActivity`。

只改布局文字不会改变计算结果；只改公式不会让数据库字段和报告格式自动变化。下面所有改动都发生在新练习副本，原 AS5 没有被替换。

| 原 AS5 | 停车练习 | 具体改了什么 |
|---|---|---|
| MainActivity | MainActivity | 身高、体重、年龄、性别改为分钟和车型；绑定、读取、输入记忆和 Intent 同步更新 |
| BmiCalculator | ParkingCalculator | 新 Calculation 为 minutes/vehicleType/fee/error；允许 0，拒绝负数、小数、溢出整数及未知车型；调用收费公式 |
| BmiViewModel | ParkingViewModel | 保留先校验、后台保存、主线程发布；参数和结果类型换成停车数据 |
| ReportActivity | ReportActivity | 接收 MINUTES/int、VEHICLE_TYPE/String、FEE/double；按免费或收费显示，不再进行成人儿童 BMI 分类 |
| BmiHistoryRepository | ParkingHistoryRepository | 新库 parking_history.db、表 daily_fee；列为 day、fee、minutes、vehicle_type、saved_at |
| HistoryViewModel | HistoryViewModel | 后台月份查询模式沿用，查询对象换为 ParkingHistoryRepository.Entry |
| HistoryActivity | HistoryActivity | 同一记录列表交给图表和文字，单位改为费用 |
| BmiTrendView | ParkingTrendView | 纵轴从 bmi 改 fee，空数据范围改 0–10，不显示负费用坐标；横轴仍按日 |
| ReportAdviceViewModel | ReportAdviceViewModel | 保留加载、重试、旧请求过滤；网络参数改为分钟、车型、费用、语言 |
| DeepSeekClient | DeepSeekClient | JSON 内容及提示词改为虚构停车规则；不再发送 BMI/年龄/性别 |
| SupportActivity | SupportActivity | 保留语言、关于、历史菜单；练习中增加返回旧页面时刷新语言，并防止在历史页重复打开自身 |

后两项菜单行为是本次练习副本的独立完善，未回改原作业。

## 四个类名改了哪些引用

这里只将 BmiCalculator、BmiViewModel、BmiHistoryRepository、BmiTrendView 四个语义相关类改为 Parking 前缀。文件名、类声明、构造方法和全部类型引用一起改；历史 XML 的完整 View 标签也改为 `com.example.bmiassignment02.ParkingTrendView`。

MainActivity、ReportActivity、HistoryActivity 等通用类名保留。包名和 namespace 也保留。工程名、App 显示名、安装身份分别在 settings.gradle、Manifest/strings.xml、app/build.gradle 修改；主题资源名 Theme.BMI_Assignment02 不变。它只是样式 ID，不会决定实际业务或启动器名称。

## 数据契约对照

| 层 | 原 AS5 | 新练习 |
|---|---|---|
| 输入 | height/weight/age 字符串，gender | minutes 字符串，vehicleType |
| 成功结果 | height、weight、age、gender、bmi | minutes、vehicleType、fee |
| 错误 | error 为 0 或字符串资源 ID | 约定保持不变 |
| Intent | BMI、AGE、GENDER | FEE、MINUTES、VEHICLE_TYPE |
| 输入记忆文件 | bmi_inputs | parking_inputs |
| 输入记忆 key | height、weight、age、gender | minutes、vehicle_type |
| SQLite 列 | day、bmi、height、weight、age、gender、saved_at | day、fee、minutes、vehicle_type、saved_at |
| 查询 Entry | day、bmi | day、fee |
| AI 提示内容 | BMI 健康建议 | 虚构收费规则解释及停车规划提示 |

对照时先看这些字段，而不是先给所有名字做全局替换。把车型代号固定为 SMALL/LARGE，界面显示“小型车/大型车”或英文；翻译不会改变判断逻辑。

## XML 改了什么

| 位置 | 修改 |
|---|---|
| main 的竖屏和横屏布局 | 删掉体重、年龄输入；输入 ID 改 minutesEditText，车型控件改 vehicleRadioGroup/smallRadioButton/largeRadioButton；竖屏增加可滚动外层 |
| report 的两个方向布局 | 数值控件从 bmiTextView 改 feeTextView，初始文字与结果含义对应 |
| history 布局 | 自定义图表标签改 ParkingTrendView，其他布局结构保留 |
| report_advice | 结构保留：进度条、回复框、请求按钮；文案资源改变 |
| 默认与中文 strings/history_strings/advice_strings | 标题、单位、错误、规则和发送数据说明同步变化 |
| Manifest | label 改引用 app_name；三个 Activity 和网络权限保留 |
| 菜单和主题 | 菜单 ID、主题 ID 保留，显示文字通过资源改成停车主题 |

## 为什么仍要理解数据库规则

这个练习刻意沿用 AS5 的“同日覆盖”便于对照。实际题目如果要求保存每一笔收费，`day` 就不能再独占主键；写入方式、查询 Entry、历史文字和图表汇总都要一起调整。不要把这个示范误当作可以直接覆盖所有停车题的数据模型。

若题目只需计算，先完成核心流程；若要求历史或网络，再对照接入。不要为了套用 AS5 而保留题目不需要的 BMI 分类或网络请求。
