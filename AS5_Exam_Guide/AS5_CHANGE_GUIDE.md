# AS5 按文件修改新主题

## 先认清两条执行路线

MVVM 可以先理解成：**Activity 管控件与显示，ViewModel 安排处理并发布结果，计算类与 Repository 负责具体业务和数据。** 你当前 AS5 的逻辑不是全部写在 MainActivity 里。

```text
用户点击计算
  MainActivity 读取文本
    → BmiViewModel.calculate
      → BmiCalculator.calculate 解析、校验、计算
      → 合法结果由 Repository 在后台保存
      → LiveData 发布结果
    → MainActivity 观察到结果，发送 Intent
      → ReportActivity 接收并显示
        → 用户请求建议时调用 ReportAdviceViewModel → DeepSeekClient

打开历史页
  HistoryActivity → HistoryViewModel → Repository.month 查询
    → LiveData 发布月份和记录
      → HistoryActivity 更新文字与 BmiTrendView 折线图
```

输入不合法时不保存，仍通过结果回调显示错误；保存失败时发布 `saveError`，当前设计不会进入报告。理解这一点，才能定位“点按钮后为什么没有下一页”。

| 事情 | 文件或方法 |
|---|---|
| 页面控件、按钮、读输入 | [MainActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L24) |
| 收到计算结果后跳转 | [MainActivity.java 的 showCalculation](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L77) |
| 安排校验、后台保存和结果发布 | [BmiViewModel.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiViewModel.java#L31) |
| 输入格式、合法范围、公式、结果对象 | [BmiCalculator.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiCalculator.java#L21)，同文件内部类 `Calculation` |
| 结果接收、分类、颜色、建议区显示 | [ReportActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L32)、`applyResultStyle`、`setupAdvice` |
| 保存和恢复上次输入 | [MainActivity.java 的 restoreInputPreferences](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L91) 与 `onPause` |
| SQLite 建表、保存、按月查询 | [BmiHistoryRepository.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L25)、`save`、`month` |
| 切换月份并异步读记录 | [HistoryViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java#L46) |
| 历史文字与图表接收数据 | [HistoryActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryActivity.java#L12) |
| 折线位置、坐标、点上的数字 | [BmiTrendView.java 的 onDraw](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiTrendView.java#L37) |
| 网络参数和 JSON | [DeepSeekClient.java 的 buildRequest](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L77)、`fetchAdvice`、`parseAdvice` |
| 请求状态、线程、重试、语言切换 | [ReportAdviceViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/ReportAdviceViewModel.java#L61) |
| 语言菜单、历史菜单、关于 | [SupportActivity.java 的 onOptionsItemSelected](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/SupportActivity.java#L30) |

## 第一步列出新题的数据契约

先用一张表确定新题有哪些输入和结果。下面是假设的停车练习，不是实际题目：

| 一项数据 | 输入与类型 | 业务对象 | 页面传值 | 是否要记忆或存储 |
|---|---|---|---|---|
| 停车分钟 | EditText → String → int | `minutes` | `MINUTES`，int | 由题目决定 |
| 车辆类型 | RadioGroup → 稳定代号 | `vehicleType`，String | `VEHICLE_TYPE`，String | 由题目决定 |
| 费用 | 公式计算 double | `fee` | `FEE`，double | 若要求历史则存 |
| 日期或时间 | 系统生成或题目输入 | 日期或时间字段 | 报告需要时传 | 决定记录如何区分 |

这张表同时约束 XML、MainActivity、结果对象、Intent、数据库和网络。改了输入的含义，就顺着这条链检查；不要继续拿 `age` 存分钟、拿 `bmi` 存费用而忘记后面仍按年龄和 BMI 使用。

数据契约中的“稳定代号”是指 `SMALL`、`LARGE` 这样的内部值。界面可以显示“小型车”或“Small vehicle”，内部判断不用依赖翻译后的文字。

## 第二步先打通核心计算流程

### 输入页面

1. 修改 `res/layout/activity_main.xml` 的输入与控件 ID；支持横屏时同步 `layout-land/activity_main.xml`。
2. 同步 MainActivity 的字段、`findViewById`、点击回调中的读取。
3. 同步 ViewModel 的 `calculate` 参数和计算类方法签名。不要把数据库或网络等待写进按钮回调。
4. 中英文的提示、错误、单位分别改 `values` 和 `values-zh` 下的资源；新增资源不能只在中文目录有。

### 结果对象和规则

当前 `Calculation` 中含 `height/weight/bmi/age/gender/error`，而且 **BMI 公式在这个对象的构造方法里**。只改 `BmiCalculator.calculate` 中的一条语句，不一定改到了真正的公式。

假设变为停车费，需要先把结果对象设计为题目需要的 `minutes/vehicleType/fee/error` 等，再同步构造方法、错误结果创建和所有读取字段的地方。`error == 0` 在现有项目表示成功，非零是错误字符串的资源 ID；保留这个约定会较容易沿用 Activity 的错误显示。

空值检查要对应新输入；数字转换继续捕获 `NumberFormatException`；是否必须正数、能否为 0、允许小数还是整数，都按题目决定。停车 0 分钟可能合法，不应直接保留 BMI 的全部“正数”条件。浮点结果还应检查是否有限，边界按新公式测试。

分类也要一起处理：当前 ReportActivity 按年龄调用 `getAdultCategory/getChildCategory`，再把返回的类别映射为资源和样式。新主题若不需要成人儿童分类，应替换这一整段依赖，而非只改标题。

### ViewModel 和页面传值

结果对象变了以后，`BmiViewModel` 的结果 LiveData 类型及 Repository 的保存参数必须能接住新对象。仍保留后台保存、主线程发布的顺序，MainActivity 继续通过观察结果导航。

当前 MainActivity 先 `viewModel.consume()`，再调用 `showCalculation(result)`，用于清掉这次已处理的导航结果；不要在不理解用途时删除，否则重建页面后可能再次收到旧结果并重复跳转。

Intent 两端逐项配对，例如：

| 第一页发送 | 第二页接收 |
|---|---|
| `putExtra("MINUTES", result.minutes)`，字段为 int | `getIntExtra("MINUTES", 0)` |
| `putExtra("VEHICLE_TYPE", result.vehicleType)`，字段为 String | `getStringExtra("VEHICLE_TYPE")` |
| `putExtra("FEE", result.fee)`，字段为 double | `getDoubleExtra("FEE", 0.0)` |

这些是新结果对象建立后的配对示意，不能直接粘贴到仍只有 BMI 字段的工程。key 大小写一致，数值类型一致；不能只改发送端。报告中控件 ID、格式字符串 `%d/%.2f/%s`、单位、颜色规则和上下文菜单复制的内容也要对应新数据。

## 第三步分别处理输入记忆和历史记录

### SharedPreferences 记忆输入

当前 MainActivity 在 `restoreInputPreferences` 读取 `bmi_inputs`，在 `onPause` 写入。换字段时同时更新：保存的 key、读取的 key、`put/get` 类型、默认值和对应控件。RadioButton 的恢复值也要换成新题的稳定代号。

记住输入和保存有效结果是两件事：当前 `onPause` 会记住输入文字，即使用户尚未成功计算；SQLite 只保存成功校验后的计算结果。不要将“输入已恢复”当成“历史已保存”的证据。

若改变旧 key 的数据类型，应有相应的数据处理方案；不能旧数据还是 String，却直接改成 `getInt`。全新练习应用可使用新 preferences 文件名来隔离新主题输入，但语言设置可按需求保留。

### SQLite 保存历史

当前库 `bmi_history.db`、表 `daily_bmi` 以 `day` 为主键，同一天的新结果替换旧结果。新题如果要求“一天多笔收费”，就不能原样沿用这个主键；应按题目采用独立记录 ID 或其他唯一键，并决定图表显示每笔还是按天汇总。

修改存储要作为一组处理：

1. `onCreate`：建表列名、数据类型、非空约束、主键。
2. `save`：ContentValues 的列名和结果对象字段。
3. `month`：查询的表、列、筛选条件、排序与游标读取类型。
4. `Entry`：查询结果对象，目前只有 `day/bmi`。
5. ViewModel、HistoryActivity 和 BmiTrendView：接收并展示新 Entry。

保留参数化查询，查询选择 `day LIKE ?` 时给参数 `month + "-%"`，不要拼接用户输入生成 SQL。保持可排序的日期格式 `yyyy-MM-dd`，查询月份为 `yyyy-MM`；可排序字符串与人看的日期格式是两回事。

**只改 CREATE TABLE，不会修改已经存在的数据库。** 当前 `onUpgrade` 直接抛异常，不能只把版本号从 1 加到 2 就期望自动迁移。保留旧数据时要写明确迁移；若是允许清空的新练习，可用新库名或在明确可丢弃数据时清除应用数据重新建库。这里是修改时的选择说明，本次没有替你清除任何数据。

### 历史页和折线图

当前图横轴使用日期中的日，纵轴使用 Entry.bmi。换成费用或其他指标时，至少同步：Entry 字段、HistoryActivity 的文字与单位、BmiTrendView 取值和空数据默认纵轴范围。数据含义改变后，即便类仍叫 BmiTrendView，画出来也必须是新题要求的指标。

`setData` 保存新记录并调用 `invalidate()`，之后系统才会重新执行 `onDraw`；不要在页面中直接调用 `onDraw`。测试空记录、只有一条、数值相同、跨月和月末；如果要求同一天多笔，原来按天定位的图也要重新考虑重叠和汇总。

## 第四步按题目处理网络功能

原 AS5 在报告页按需请求建议，方法参数是 BMI、年龄、性别、语言与 key。换主题要检查整个调用链：

`ReportActivity` → `ReportAdviceViewModel.load/onLanguageChanged` → `DeepSeekClient.fetchAdvice/request/buildRequest`。

新主题需要什么信息就传什么；修改 JSON 数据和 system 提示词，避免仍发送 BMI 健康问题。保持用户所选语言控制回复语言、加载状态、错误显示与重试。接口地址、模型、请求字段和返回结构应符合当次题目或接口文档，不能假定所有服务都接受现有 DeepSeek 格式。

当前 key 在运行时弹窗输入，仅保存在 ViewModel 内存；不用写进 Java、Gradle 或 GitHub。Manifest 的 INTERNET 权限、后台执行和主线程更新 UI 仍需保留。若新题不需要网络，是否移除其 UI 与调用按题目决定；不要只删客户端文件却留下调用者。

## 第五步检查菜单双语和横屏

| 功能 | 要同步看的地方 |
|---|---|
| 选项菜单 | `res/menu/options.xml` 与 `SupportActivity.onOptionsItemSelected` |
| 上下文菜单 | `report_context.xml`、ReportActivity 注册及处理方法 |
| 关于说明 | 双语 `about/about_message`，不能仍解释 BMI 公式 |
| 主页面与结果页 | portrait 和 `layout-land` 中同名资源与对应 ID |
| 历史页面 | `activity_history.xml`、历史字符串、日期和单位 |
| 网络区域 | `report_advice.xml` 及双语 `advice_strings.xml` |

改完按一次完整流程运行：合法输入 → 正确结果 → 返回 → 重新启动 → 输入恢复 → 历史查询 → 月份切换 → 横屏 → 语言切换；错误输入也要覆盖。构建成功只说明能生成 APK，不能代替规则和功能验证。

## 三小时的优先顺序

先读评分要求，优先打通输入、校验、计算和显示；再按评分点接入存储、图表、网络等功能。每完成一段就运行，不要先花半小时把所有 class 和包名改漂亮。约留最后半小时测试、截图、导出 APK 和检查提交内容。

[改名指南](PROJECT_RENAMING.md) · [工具调用与故障定位](CALLS_AND_CHECKS.md) · [旧 AS2 指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Exam_Guide/START_HERE.md)
