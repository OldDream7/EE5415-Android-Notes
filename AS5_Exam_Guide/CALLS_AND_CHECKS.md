# AS5 工具类调用与检查

## 方法名后面到底传什么

看一个方法先问四件事：传进去什么、返回什么、谁调用它、它在哪个线程运行。下面按你现有 AS5 的真实代码列出。

| 调用 | 传入 | 得到什么或发生什么 | 当前调用位置 |
|---|---|---|---|
| `BmiCalculator.calculate(h, w, a, g)` | 3 个输入字符串和性别代号 | Calculation，含结果或错误资源 ID | BmiViewModel.calculate，主线程 |
| `viewModel.calculate(...)` | 页面读到的输入 | 无直接返回值，安排计算、保存、发布 | MainActivity 按钮 |
| `viewModel.result().observe(this, ...)` | 生命周期拥有者、回调 | 收到 Calculation 时更新或跳转 | MainActivity.onCreate |
| `BmiHistoryRepository.get(context)` | Context | 使用应用 Context 的库帮助类单例 | 两个 AndroidViewModel 的构造方法 |
| `BmiHistoryRepository.today()` | 无 | 本地日期字符串 yyyy-MM-dd | BmiViewModel 保存前 |
| `repository.save(day, calculated)` | 日期、有效结果对象 | 成功写入；SQL 出错抛异常 | IO 后台任务 |
| `repository.month(month)` | yyyy-MM | 按日期升序的 List<Entry> | HistoryViewModel 后台任务 |
| `trendView.setData(month, rows)` | 月份、查询记录 | 保存绘图数据并请求重画 | HistoryActivity 观察回调 |
| `DeepSeekClient.fetchAdvice(...)` | BMI、年龄、性别、语言、key | 文本；请求或解析失败抛异常 | ReportAdviceViewModel 后台任务 |

`get(Context)` 是你写的静态工厂方法，不是 SQLite 系统规定的方法名；`save/month` 同样是自定义封装。考卷出现别的工具类时，先看它的声明和现有调用者，不要只凭名字猜参数。

## 最值得看懂的代码片段

以下截取的是当前 AS5 的写法，用来读懂调用关系。它们需要所在类的字段和 import，不是独立完整文件。

```java
viewModel = new ViewModelProvider(this).get(BmiViewModel.class);
```

由 ViewModelProvider 取得与这个页面关联的 ViewModel。BmiViewModel 继承 AndroidViewModel，所以构造方法能收到 Application；不要直接用没有参数的 `new BmiViewModel()` 替换。

```java
BmiHistoryRepository.IO.execute(() -> {
    repository.save(day, calculated);
    main.post(() -> {
        saving = false;
        result.setValue(calculated);
    });
});
```

后台保存结束后再回主线程发布结果。这个短片段省略了原方法中的 try/catch；实际修改时保留完整错误处理。`result` 是 MutableLiveData，不是控件；Activity 观察它再决定显示或跳转。不要在后台线程直接改 TextView，也不要从后台线程调用这里的 `setValue`。

```java
getSharedPreferences("bmi_inputs", MODE_PRIVATE)
        .edit()
        .putString("height", heightEditText.getText().toString())
        .apply();
```

对应恢复是同一个 preferences 文件名、同一个 key 和同一种类型：`getString("height", "")`。新主题用 `minutes` 时，读和写都要配对；不是改某一处就会自动同步。

## 改一项字段需要追到哪里

假设把身高输入改成停车时长，先不要急着全局替换。按顺序在实际工程中搜索：

```text
输入布局与控件 ID
→ MainActivity 字段、绑定、读输入
→ ViewModel.calculate 参数
→ Calculator.calculate 校验及 Calculation 字段和构造
→ Repository.save 的 SQL 字段
→ MainActivity.showCalculation 发送 Intent
→ ReportActivity 接收、格式化、分类和网络请求
→ SharedPreferences 读写
→ 历史 Entry、查询、文字和图表
```

不是每个新字段都必须出现在每一层：例如临时 UI 开关可能不用存数据库。但每一层都应该有明确决定，不能让旧年龄、身高含义残留在新业务中。

## 按现象定位

| 现象 | 先检查 |
|---|---|
| 只改 strings 的 app_name，顶部仍显示 BMI | Manifest 当前写死 android:label；HistoryActivity 另有 setTitle |
| 改了工程名但 package 仍是 bmiassignment02 | 这是不同名字，技术上正常；按题目决定是否改 package |
| MainActivity 报找不到 BmiViewModel | 类没有复制、package/import 不匹配或重命名未同步 |
| 改 namespace 后 R 报红 | Java 包与生成 R 的包是否对齐；也要先排查 XML 资源错误；不要导入 android.R |
| 点击按钮没有打开报告 | Calculator 是否返回 error、saveError 是否出现、IO 保存是否失败、结果观察者是否注册 |
| 报告数值为 0 或文字为 null | Intent key、传入类型、接收方法；默认值 0 会掩盖漏传 |
| 改了结果对象后大面积编译报错 | 逐个修调用者的字段、构造方法、LiveData 类型、数据库保存和报告显示 |
| 历史页找不到列 | 表结构是否仍是旧版；建表、保存、查询列名是否一致 |
| 数据库版本一改就崩 | 当前 onUpgrade 未实现迁移，不能仅加版本号 |
| 同一天记录总被覆盖 | 当前 day 是主键且使用 replaceOrThrow；题目若要多笔要重新设计唯一键 |
| 历史文字有数据但图没变 | 是否调用 setData、取值字段是否仍是旧 bmi、查询是否同月 |
| 进历史页才闪退 | 包或 BmiTrendView 类改名后，XML 完整类名是否同步 |
| 竖屏正常横屏崩 | layout-land 有没有同步 ID、类型、布局资源名 |
| 网络回复仍谈 BMI | 客户端提示词、请求数据和上层参数都要改，改 UI 不会改请求 |
| 网络401/403或其他错误 | 先看状态和请求配置；不要把 key 发到 GitHub；别把接口失败误判为架构问题 |

## 换题后最少自测一遍

- 每项必填单独留空、完全未选类型、非法格式、合法最小值和最大值。
- 公式每个分界的前一值、恰好等于分界、后一值；小数或时间的舍入方式。
- 同一组输入的计算值、报告值、数据库值、图表值和网络参数一致。
- 保存两次同日结果及跨日结果，确认是否按新题的覆盖或多笔规则保存。
- 重启后输入恢复，历史记录仍在；空月、一条记录、同值记录能显示。
- 中英文、横屏、返回、重复点击和网络失败后重试。

本次资料只新增说明，没有修改作业源代码、构建配置、APK 或 Canvas ZIP；旧 AS2 指南也保留。已知的小问题是否修复仍沿用你之前“不修改”的决定。
