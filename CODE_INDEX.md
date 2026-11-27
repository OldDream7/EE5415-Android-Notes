# 无注释版代码索引

本索引属于 `no-comments` 分支。下面的代码链接和行号已按无注释版重新定位；源码保持无注释。

## Main / Report 快速入口

Java 负责页面交互与处理，XML 负责控件和布局。先选作业版本，再点对应文件。

| 版本 | Main Java | Report Java | Main XML | Report XML |
|---|---|---|---|---|
| AS2 | [MainActivity](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment02_Annotated/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment02_Annotated/app/src/main/res/layout/activity_report.xml) |
| AS3 MVVM | [MainActivity](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/layout/activity_report.xml) |
| AS3 MVP | [MainActivity](Assignment03_Revised/BMI-MVP/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment03_Revised/BMI-MVP/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment03_Revised/BMI-MVP/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVP/app/src/main/res/layout/activity_report.xml) |
| AS3 MVI | [MainActivity](Assignment03_Revised/BMI-MVI/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment03_Revised/BMI-MVI/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment03_Revised/BMI-MVI/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVI/app/src/main/res/layout/activity_report.xml) |
| AS4 | [MainActivity](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment04_Revised/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment04_Revised/app/src/main/res/layout/activity_report.xml) |
| AS5 | [MainActivity](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java) | [ReportActivity](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/ReportActivity.java) | [activity_main.xml](Assignment05_Revised/app/src/main/res/layout/activity_main.xml) | [activity_report.xml](Assignment05_Revised/app/src/main/res/layout/activity_report.xml) |

## 横屏布局

`layout` 是默认布局，`layout-land` 是横屏替代布局；更改控件 ID 时，两套布局和 Java 引用要一致。

| 版本 | 横屏 Main | 横屏 Report |
|---|---|---|
| AS3 MVVM | [activity_main.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/layout-land/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/layout-land/activity_report.xml) |
| AS3 MVP | [activity_main.xml](Assignment03_Revised/BMI-MVP/app/src/main/res/layout-land/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVP/app/src/main/res/layout-land/activity_report.xml) |
| AS3 MVI | [activity_main.xml](Assignment03_Revised/BMI-MVI/app/src/main/res/layout-land/activity_main.xml) | [activity_report.xml](Assignment03_Revised/BMI-MVI/app/src/main/res/layout-land/activity_report.xml) |
| AS4 | [activity_main.xml](Assignment04_Revised/app/src/main/res/layout-land/activity_main.xml) | [activity_report.xml](Assignment04_Revised/app/src/main/res/layout-land/activity_report.xml) |
| AS5 | [activity_main.xml](Assignment05_Revised/app/src/main/res/layout-land/activity_main.xml) | [activity_report.xml](Assignment05_Revised/app/src/main/res/layout-land/activity_report.xml) |

## AS5 历史趋势页

- [HistoryActivity：月份按钮与记录展示](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryActivity.java)
- [activity_history.xml：趋势页布局](Assignment05_Revised/app/src/main/res/layout/activity_history.xml)
- [BmiTrendView：折线与坐标绘制](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiTrendView.java)

## 按功能定位

- 公式、输入检查、分类标准：AS2 在 Activity 内；AS3–5 看 BmiCalculator。
- 双语和选项菜单：SupportActivity；上下文菜单：ReportActivity。
- LLM 请求与 JSON：DeepSeekClient；后台请求状态：ReportAdviceViewModel。
- 输入记忆：MainActivity 的 restoreInputPreferences / onPause。
- 每日覆盖保存、月份查询：BmiHistoryRepository；查询状态：HistoryViewModel。

下面 36 项功能定位保留具体方法、修改点与知识点：

| 功能名称 | 所属 Assignment | 文件路径 | 关键类或方法 | 代码用途 | 可以修改的位置 | 相关知识点 |
|---|---|---|---|---|---|---|
| 原始输入页及生命周期 | 2 | [Assignment02_Annotated/MainActivity.java](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L26) | onCreate | 创建页面、绑定控件 | setContentView 后再绑定 | Activity / XML / R.id |
| 原始按钮与输入读取 | 2 | [Assignment02_Annotated/MainActivity.java](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L40) | setOnClickListener | 读取、检查、计算、跳转 | 按钮执行的 lambda | 事件监听 / trim / parse |
| 原始页面传值 | 2 | [Assignment02_Annotated/MainActivity.java](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L126) | putExtra | BMI double、AGE int、GENDER String | 发送和接收同时改 | Intent extras |
| 原始成人分类 | 2 | [Assignment02_Annotated/ReportActivity.java](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L69) | getAdultCategory | 按 18.5/23/25 分类 | 边界与比较符号 | if / else |
| 原始儿童分类 | 2 | [Assignment02_Annotated/ReportActivity.java](Assignment02_Annotated/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L85) | getChildCategory | 按年龄/性别取原始阈值 | 两张 switch 表 | switch / rounding |
| 主页面排版 | 2 | [Assignment02_Annotated/activity_main.xml](Assignment02_Annotated/app/src/main/res/layout/activity_main.xml#L25) | activity_main.xml | 原始竖屏控件和约束 | 尺寸、约束和文字资源 | Android 资源 / 配置 |
| 报告排版 | 2 | [Assignment02_Annotated/activity_report.xml](Assignment02_Annotated/app/src/main/res/layout/activity_report.xml#L26) | activity_report.xml | 报告标题、类别、警告 | 约束与 textSize | Android 资源 / 配置 |
| 组件登记 | 2 | [Assignment02_Annotated/AndroidManifest.xml](Assignment02_Annotated/app/src/main/AndroidManifest.xml#L6) | AndroidManifest.xml | 登记应用及 Activity | 新增页面要登记 | Android 资源 / 配置 |
| 构建配置 | 2 | [Assignment02_Annotated/build.gradle](Assignment02_Annotated/app/build.gradle#L5) | build.gradle | SDK、包名、依赖 | 有必要时再改版本 | Android 资源 / 配置 |
| 抽离检查和公式 | 3 | [Assignment03_Revised/BMI-MVVM/BmiCalculator.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiCalculator.java#L21) | calculate | 统一所有架构的输入检查 | 检查顺序与错误资源 | Model / parse / finite |
| 迁移成人阈值 | 3 | [Assignment03_Revised/BMI-MVVM/BmiCalculator.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiCalculator.java#L55) | getAdultCategory | 原 AS2 方法体保持一致 | 分类标准变化时改这里 | 条件边界 |
| 迁移儿童阈值 | 3 | [Assignment03_Revised/BMI-MVVM/BmiCalculator.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiCalculator.java#L71) | getChildCategory | 原 AS2 全部儿童阈值 | 不要用成人表替代 | 年龄 / 性别 / switch |
| MVVM 计算 | 3 | [Assignment03_Revised/BMI-MVVM/BmiViewModel.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/BmiViewModel.java#L5) | calculate / result / consume | 发布结果并消费一次性跳转事件 | 新增业务和状态 | ViewModel / LiveData |
| 语言资源生效 | 3 | [Assignment03_Revised/BMI-MVVM/SupportActivity.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/SupportActivity.java#L13) | attachBaseContext | 创建指定语言 Context | Locale 与资源目录 | Configuration / SharedPreferences |
| 选项菜单 | 3 | [Assignment03_Revised/BMI-MVVM/SupportActivity.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/SupportActivity.java#L30) | onOptionsItemSelected | 语言切换及关于 | 菜单 ID 与分支对应 | Menu / recreate |
| 报告和警告 | 3 | [Assignment03_Revised/BMI-MVVM/ReportActivity.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L21) | onCreate / applyResultStyle | 读取 AS2 extras 并呈现分类颜色 | 展示文字资源和警告 | Intent / TextView / View |
| 上下文菜单 | 3 | [Assignment03_Revised/BMI-MVVM/ReportActivity.java](Assignment03_Revised/BMI-MVVM/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L111) | onCreateContextMenu | 长按 BMI 复制结果 | 菜单项与复制内容 | ContextMenu / Clipboard |
| 架构 MVP | 3 | [Assignment03_Revised/BMI-MVP/BmiPresenter.java](Assignment03_Revised/BMI-MVP/app/src/main/java/com/example/bmiassignment02/BmiPresenter.java#L3) | calculate / detach | Presenter 调用 Model 并回调 View | 按对应架构的数据流改 | 架构分工 |
| 架构 MVI | 3 | [Assignment03_Revised/BMI-MVI/BmiStore.java](Assignment03_Revised/BMI-MVI/app/src/main/java/com/example/bmiassignment02/BmiStore.java#L5) | dispatch | Intent 经 Reducer 得到 State | 按对应架构的数据流改 | 架构分工 |
| 架构 MVI | 3 | [Assignment03_Revised/BMI-MVI/BmiReducer.java](Assignment03_Revised/BMI-MVI/app/src/main/java/com/example/bmiassignment02/BmiReducer.java#L3) | reduce | 集中定义状态转换 | 按对应架构的数据流改 | 架构分工 |
| 横屏布局 | 3 | [Assignment03_Revised/BMI-MVVM/activity_main.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/layout-land/activity_main.xml#L14) | layout-land | 旋转后自动选择同 ID 的替代布局 | 只改位置，不漏 ID | 资源限定符 |
| 简体中文文案 | 3 | [Assignment03_Revised/BMI-MVVM/strings.xml](Assignment03_Revised/BMI-MVVM/app/src/main/res/values-zh/strings.xml#L3) | strings.xml | 中文和英文用同名资源 | 中英文同步添加 key | 国际化 |
| 请求和认证 | 4 | [Assignment04_Revised/DeepSeekClient.java](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L25) | fetchAdvice / request | HTTPS POST，Bearer Key | 端点、超时和状态码 | HTTPS / IO |
| 模型和提示词 | 4 | [Assignment04_Revised/DeepSeekClient.java](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L77) | buildRequest | 发送 BMI 年龄性别并指定 UI 语言 | 模型、messages、参数 | JSON / Locale |
| 回复解析 | 4 | [Assignment04_Revised/DeepSeekClient.java](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L107) | parseAdvice | 解析 choices[0].message.content | 按服务端协议调整 | JSONObject / JSONArray |
| 后台请求和旋转 | 4 | [Assignment04_Revised/ReportAdviceViewModel.java](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/ReportAdviceViewModel.java#L18) | ReportAdviceViewModel | 后台线程请求、主线程发布、请求编号防旧结果 | 请求状态与错误处理 | Executor / Handler / LiveData |
| API Key 输入和报告接入 | 4 | [Assignment04_Revised/ReportActivity.java](Assignment04_Revised/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L146) | setupAdvice | 报告显示真实返回文本和输入对话框 | UI 状态和按钮 | Dialog / session memory |
| 重启回填 | 5 | [Assignment05_Revised/MainActivity.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L91) | restoreInputPreferences | bmi_inputs 恢复 height/weight/age/gender | 保存读取键和类型配对 | SharedPreferences getString |
| 离开时保存 | 5 | [Assignment05_Revised/MainActivity.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L103) | onPause | 离开输入页时保存当前文本 | 不要漏 apply | 生命周期 / Editor |
| 计算后保存结果 | 5 | [Assignment05_Revised/BmiViewModel.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiViewModel.java#L31) | calculate | 有效结果后台写库后才打开报告 | 保存错误提示和提交顺序 | AndroidViewModel / IO |
| 建表 | 5 | [Assignment05_Revised/BmiHistoryRepository.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L25) | onCreate | daily_bmi 日期主键 | 改表同时写 onUpgrade 迁移 | SQLiteOpenHelper / SQL |
| 同日覆盖 | 5 | [Assignment05_Revised/BmiHistoryRepository.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L43) | save | replaceOrThrow 用主键替换同日结果 | 主键设计和 ContentValues | SQLite 唯一约束 |
| 月份查询 | 5 | [Assignment05_Revised/BmiHistoryRepository.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiHistoryRepository.java#L56) | month | LIKE 参数绑定并按 day ASC 排序 | 查询范围、列和排序 | Cursor / 参数绑定 |
| 历史查询状态 | 5 | [Assignment05_Revised/HistoryViewModel.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java#L46) | load / moveMonth | 后台查询月份和忽略迟到结果 | 月份及状态发布 | LiveData / Calendar |
| 图表与明细接收 | 5 | [Assignment05_Revised/HistoryActivity.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/HistoryActivity.java#L12) | onCreate | 观察查询结果同时更新图和明细 | 按钮监听与展示 | MVVM View |
| 折线绘制 | 5 | [Assignment05_Revised/BmiTrendView.java](Assignment05_Revised/app/src/main/java/com/example/bmiassignment02/BmiTrendView.java#L37) | onDraw / setData | 按实际日号位置绘制点和线 | 范围、颜色、标签大小 | Canvas / Paint |
