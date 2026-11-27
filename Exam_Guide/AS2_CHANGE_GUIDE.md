# 以 AS2 为起点的换题修改指南

[返回入口](START_HERE.md) · [小模板](JAVA_XML_RECIPES.md)

## 1. 先把题目写成数据和规则

花几分钟填下面这张表，再动代码。停车题只是演练；真正的字段、费率、边界和提交要求来自考卷。

| 要确定的事 | 停车练习的例子 | 你需要从考卷找什么 |
|---|---|---|
| 输入 | 分钟数、车型 | 字段、单位、是否必填 |
| 数据类型 | 分钟 int，车型 String | 整数还是小数、有没有文字 |
| 合法范围 | 分钟不小于 0 | 0 是否允许、上下限、选项是否必须选 |
| 处理规则 | 免费时长、按车型费率收费 | 分段、向上取整、折扣、上限 |
| 输出 | 分钟、车型、费用 | 一页还是两页、显示精度、提示条件 |
| 附加功能 | 按题目决定 | 存储、菜单、横屏、语言、架构 |

业务规则不清楚时，不要凭示例补充。价格不是 BMI，车型也不等于儿童/成人分类。只有题目需要时才保留相应分支。

## 2. 先找准工程与文件

| 文件 | 实际工作 | 最常改的地方 |
|---|---|---|
| `app/src/main/res/layout/activity_main.xml` | 输入页面 | 标签、hint、inputType、ID、控件数量 |
| `MainActivity.java` | 输入页交互 | 绑定、监听、读取、校验、调用规则、发送结果 |
| `app/src/main/res/layout/activity_report.xml` | 结果页面 | 结果控件、提示文字、按钮 |
| `ReportActivity.java` | 结果页交互 | 接收参数、显示结果、样式、返回 |
| `app/src/main/AndroidManifest.xml` | 页面登记 | 新增 Activity、启动入口、必要权限 |
| `app/build.gradle` 或 `.kts` | 模块构建 | SDK、依赖、源码语言级别 |

无注释版 AS2 实际入口：[AS2 控件绑定](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L26)、[AS2 结果显示](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L38)。

新主题名称、包名是否需要修改，以题目为准。`namespace`、Java package、`applicationId` 有不同作用；不要只改其中一处就期待另外两处自动跟着变。

## 3. 读取：输入框里的内容首先是字符串

参考：[AS2 读取输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L42)。

- Java 字段通过 `findViewById` 对应 XML ID。先 `setContentView`，再绑定。
- `getText().toString().trim()` 读取文本并去掉首尾空白。
- `Integer.parseInt` 用于整数；`Double.parseDouble` 用于小数。
- `inputType="number"` 是输入方式提示，仍要做校验；粘贴和极端数字可能超出范围。
- 同组单选按钮中，`getCheckedRadioButtonId() == -1` 表示没有选择。

改题时，变量名可以先保持，再逐步重命名；每次更名要同步声明、赋值和使用位置。若要改 ID，用 IDE 重构或逐项查找，避免遗漏另一套横屏布局。

## 4. 校验：每次失败都提示并 return

参考：[AS2 输入校验](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L46)。

推荐顺序：空值 → 未选择的选项 → 类型转换 → 业务范围 → 计算结果是否有限。

| 检查 | 作用 | 改题时注意 |
|---|---|---|
| 空字符串 | 避免解析空输入 | 新题哪些项必填？ |
| 没选单选项 | 避免默认当成第二个选项 | 题目有默认值时可另行处理 |
| try/catch | 非数字或整数溢出时不闪退 | 小数不能当成 int 解析 |
| 数值范围 | 拒绝不符合业务的输入 | “必须正数”不能机械搬到允许 0 的题 |
| 有限数 | 拒绝 NaN/Infinity 或计算溢出 | `Double.isNaN`、`Double.isInfinite` |

提示后需要 `return`；只弹 Toast 然后继续计算，错误数据仍会进入报告。完整参考见 [模板 A](JAVA_XML_RECIPES.md#a-读取检查计算接在按钮监听器中)。

原 AS2 只检查正数，没有完整有限数检查；AS3–5 已补充。本指南说明更稳妥的写法，不代表原 AS2 文件已经被修改。

## 5. 计算：把新题规则逐条变成条件

参考：[AS2 公式](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L111)。

1. 先统一单位：例如分钟、小时、小数金额；读题确认。
2. 免费范围、起步价、分段规则按规定顺序判断。
3. “不足一小时按一小时”才使用向上取整。完整小时数与收费小时数不是同一概念。
4. 显示 `%.2f` 只改变文字，不改变参与计算的 double。
5. 除法需要小数时使用 `60.0` 之类的浮点数；`61 / 60` 的整数结果是 1。
6. 类别可能只是费率选择，不一定要增加一个“分类结果方法”。

如果还沿用 AS2 的 `getAdultCategory`、`getChildCategory` 或 `applyResultStyle`，检查新主题是否还需要它们。删除方法前先移除调用，移除字段前先移除引用。结果页要显示什么，应由新题决定。

## 6. 传值：两端按同一张表改

参考：[AS2 发送结果](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L123)、[AS2 接收结果](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L34)。

停车练习使用以下约定；新题请重新制定。

| key | Main 发送值类型 | Report 接收方式 | 含义 |
|---|---|---|---|
| `MINUTES` | int | `getIntExtra` | 停车分钟数 |
| `VEHICLE_TYPE` | String | `getStringExtra` | 车型标识 |
| `FEE` | double | `getDoubleExtra` | 总费用 |

key 大小写、值类型、发送和读取顺序要对照检查。若把费用作为 int 发送，再用 `getDoubleExtra` 读取，不能指望 Android 自动做所需转换。

`get...Extra` 的默认值只表示没拿到该键时怎么办，不证明业务结果真的为 0。调试时先检查 key 和类型，不要直接怀疑公式。

显式 Intent 的目标类必须存在，并登记到 Manifest。新增 ReportActivity 时要确认它确实使用结果布局，而不是又载入输入布局。

[模板 B：发送与接收](JAVA_XML_RECIPES.md#b-intent-发送与接收必须成对使用)。

## 7. 显示与提示：把新规则落实到结果页

参考：[AS2 结果显示](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L38)、[AS2 警告样式](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L316)。

- 结果是数值时先格式化为字符串；`textView.setText(5)` 会把 5 当资源编号，不是显示数字 5。
- 新题若要姓名、数量、费用明细，先保证 Intent 有这些数据，再更新对应 TextView。
- `finish()` 关闭结果页，通常会返回已有输入页；无需再新建一个 MainActivity。
- 提示颜色由明确条件决定；不要把“严重儿童 BMI”条件直接用于价格题。
- `setTextColor` 改文字；`setBackgroundColor` 改背景。
- 横竖屏根布局类型可能不同。只改背景时可以声明为 `View`，避免把 LinearLayout 强转成 ConstraintLayout。

关于本来的 BMI 作业：原题的特别警告针对儿童严重过轻/严重过重；成人 Obese 没有被原题这句话强制要求变色。新题的提示范围重新读题确定。

## 8. 只有题目要求时再切换架构路线

是否考指定架构尚未确认。现场以题目为准。

| 题目要求 | 从哪里读 |
|---|---|
| 按普通双页面完成流程 | AS2：MainActivity → ReportActivity |
| 明确要求 MVVM | AS3 MVVM：MainActivity → BmiViewModel → BmiCalculator |
| 明确要求 MVP | AS3 MVP：BmiContract / BmiPresenter / 页面回调 |
| 明确要求 MVI | AS3 MVI：BmiIntent / BmiReducer / BmiState / BmiStore |

MVVM 最小理解：View 读取输入和显示；ViewModel 协调计算并公开 LiveData；Model 保存规则。参考 [AS3 ViewModel](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiViewModel.java#L12)、[AS3 Model](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiCalculator.java#L21)。

按新主题修改 Model 的参数和结果对象；ViewModel 方法与调用者同步。页面观察结果，处理完成后消费一次性结果，避免旋转重建后重复跳转。

ViewModel 不是 SharedPreferences：旋转时通常保留同一实例，不等于 App 进程结束后还能恢复。需要下次启动记忆时看持久化部分。

## 9. 按现象查错误

| 现象 | 先检查 | 常见位置 |
|---|---|---|
| `R.id.xxx` 报红 | XML 是否定义该 ID，前面是否还有 XML 编译错误 | 布局、R 引用 |
| `R.layout.xxx` 报红 | 文件名是否正确、是否在 res/layout | setContentView |
| 点击立即闪退 | Logcat 第一段 `FATAL EXCEPTION` 和自己的类名/行号 | 空指针、数字转换、资源编号 |
| `NullPointerException` | setContentView 是否在绑定前，当前布局是否有该控件 | onCreate |
| `NumberFormatException` | 空值检查、整数/小数类型、数字过大 | parseInt / parseDouble |
| `Resources$NotFoundException` | 是否把 int 直接传给 setText | 结果显示 |
| 结果页一直是 0 | Intent key 和类型是否配对 | putExtra / get...Extra |
| 打不开结果页 | Activity 类与 Manifest 是否登记一致 | Manifest、显式 Intent |
| 旋转后崩溃 | layout-land 是否缺 ID，Java 控件类型是否兼容 | 横屏 XML、字段声明 |
| 页面打开两次 | 是否重复安装监听器，或 LiveData 事件没有消费 | 点击回调、结果观察 |
| 重启后输入不恢复 | 偏好文件名、key、类型与保存时机 | SharedPreferences |
| 同一天多条记录 | 数据库唯一键、日期格式、写入策略 | 建表 SQL、save |
| `SDK location not found` | 机房真实 SDK 路径是否已正确配置 | local.properties、SDK 设置 |
| 找不到 `android-32` | 该 SDK 根目录是否装有 Platform 32 | SDK Manager |
| Gradle/JVM 不兼容 | IDE 的 Gradle JDK 与 Wrapper 是否匹配 | Gradle 设置、Wrapper |
| 找不到依赖 | 仓库配置、网络、代理和缓存 | settings.gradle、下载日志 |

不要只看编辑器最后一条红线；优先看 Build Output 的第一个实质错误。资源编译失败时，很多 R 引用可能只是连带报红。

当前旧工程是 AGP7.3.1 / Gradle7.4，宜选兼容的 JDK11/17；不要把终端看到 JDK25 当作 Gradle7.4 可用的证明。改 compileSdk 到36也不能代替成套工具链适配。

## 10. 做一次完整练习

这里只是练习假设：停车分钟数为非负整数；先免费30分钟；其余不足一小时按一小时收，小型车每小时5，大型车每小时8；不设封顶。

练习顺序：改输入与结果字段 → 接入规则 → 传三项数据 → 显示费用 → 测边界 → 返回输入页 → 再算一次。规则类见 [PracticeParkingRules.java](PracticeParkingRules.java)。

| 分钟 | 小型车费用 | 大型车费用 | 覆盖的情况 |
|---|---:|---:|---|
| 0 | 0 | 0 | 合法零值 |
| 30 | 0 | 0 | 免费边界 |
| 31 | 5 | 8 | 超过免费时长一分钟 |
| 90 | 5 | 8 | 恰好一个收费小时 |
| 91 | 10 | 16 | 收费小时向上取整 |
| 150 | 10 | 16 | 恰好两个收费小时 |
| 空文本、abc、负数 | 显示错误 | 显示错误 | 不进入结果页 |
| 未选择车型 | 显示错误 | 显示错误 | 不擅自当作大型车 |

做不完时记录具体卡点：不知道改哪个文件、Java 写法不会、规则不清楚，还是构建配置错误。用卡点决定接下来复习什么。

## 11. 扩展功能从这里查

| 需求 | 先读的实际代码 | 改题时必须同步 |
|---|---|---|
| 记住上次输入 | [AS5 恢复输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L91)、[AS5 保存输入](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L103) | 偏好文件名、key、读取/写入类型 |
| 存记录、同日只留最新 | [AS5 建表](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L25)、[AS5 同日覆盖保存](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L43) | 列名、主键、ContentValues；已存在数据库还要考虑升级迁移 |
| 按日期范围查历史 | [AS5 月份查询](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L56)、[AS5 后台查询](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java#L46) | 查询条件、参数、排序 |
| 折线图 | [AS5 画折线](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiTrendView.java#L37) | 横纵轴对应的业务量、单位、日期范围 |
| 菜单、语言、横屏 | [完整代码索引](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/CODE_INDEX.md) | 菜单 ID、语言 key、两套布局 ID |
| API 调用 | [AS4 DeepSeekClient](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java) | 题目指定的端点、字段、响应格式、权限和线程 |

先完成实际要求的功能。这里列出的是现有作业可查阅的位置，不代表教授一定考到这些功能。

## 12. 完成前检查

- 输入、规则、结果文字已经对应新主题。
- 正常值、分界两侧、空值、未选择选项都检查过。
- 第二页参数正确，返回不会不断新开输入页。
- 明确要求的横屏、语言、存储或架构已经逐项检查。
- 使用最终源码运行，截图来自实际 App。
- 源码、APK、截图和压缩包命名按考卷检查；不要把 Assignment05 的名字自动用于考试。
- 保留最后约30分钟整理和提交，避免最后一刻只剩一个未测试工程。

参考：[Android Intent 官方说明](https://developer.android.com/guide/components/intents-filters)、[Activity 生命周期](https://developer.android.com/guide/components/activities/activity-lifecycle)、[SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences)。
