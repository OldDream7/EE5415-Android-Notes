# AS5 XML 文件职责与修改时机

先抓住这四类：**layout 排界面，values 放文字和样式，menu 列菜单，Manifest 声明页面与权限。** Java 决定点击后做什么、怎么算、怎么保存。原 AS5 和停车练习各有 24 个 XML；不需要把 24 个都当成要背的页面。

## 先看布局和 Manifest

下面链接默认指向无注释 AS5。需要看停车练习的对应文件时，打开 [停车练习 XML 索引](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/CODE_INDEX.md)。

| 文件 | 负责什么 | 谁使用它 | 什么时候改 |
|---|---|---|---|
| [AndroidManifest.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/AndroidManifest.xml) | App 标签、主题、权限、注册三个 Activity、启动入口 | Android 系统 | 新增或改名 Activity、改 App 名、添加网络权限时；排按钮不改这里 |
| [layout/activity_main.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout/activity_main.xml) | 输入页的控件、位置、大小和初始文字 | MainActivity 的 setContentView | 增删输入、改 ID、调整输入页布局时 |
| [layout/activity_report.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout/activity_report.xml) | 结果页的数值框、类别、警告、返回按钮和建议区位置 | ReportActivity | 改结果页结构时；结果数值仍由 Java setText 填入 |
| [layout/activity_history.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout/activity_history.xml) | 月份按钮、历史列表、图表的位置和高度 | HistoryActivity | 调整历史页结构或自定义 View 类名时 |
| [layout/report_advice.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout/report_advice.xml) | AI 标题、进度条、回复框、请求按钮组成的一块区域 | 结果布局的 include | 修改建议区结构时；它不是单独的 Activity，不注册进 Manifest |
| [layout-land/activity_main.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout-land/activity_main.xml) | 横屏输入页 | 系统按方向自动选择 | 主页面增删控件、改 ID 时同步检查 |
| [layout-land/activity_report.xml](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Assignment05_Revised/app/src/main/res/layout-land/activity_report.xml) | 横屏结果页 | 系统按方向自动选择 | 报告页增删控件、改 ID 时同步检查 |

**布局只有 6 个文件，但只有 3 个独立页面。** Main 和 Report 各有两份方向布局；History 一份；report_advice 是被包含的小区域。历史页没有单独的 layout-land，所以横屏继续使用默认布局，内容可滚动。

## Java 如何与 XML 配合

```java
setContentView(R.layout.activity_main);
minutesEditText = findViewById(R.id.minutesEditText);
minutesEditText.setText("91");
```

第一行选择布局，第二行按 ID 找控件，第三行填入运行时文字。这是停车练习中写法的简化示意；原 AS5 对应的是 heightEditText 等旧 ID。

```xml
<EditText
    android:id="@+id/minutesEditText"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/minutes_hint"
    android:inputType="number" />
```

- `@+id/minutesEditText` 定义控件 ID；Java 用 `R.id.minutesEditText` 取它。
- `@string/minutes_hint` 引用文字资源；文字内容去 strings.xml 改。
- `inputType="number"` 主要影响输入方式，不能取代 Java 中的合法范围检查。
- XML 中的 `android:text` 是初始值；Java 的 `setText` 可以覆盖它。改了 XML 但结果文字没变，应检查 Java 是否随后重新赋值。

横竖屏共用同一个 `R.layout.activity_main` 名字，不写成 `R.layout_land...`。同一份 Java 要找的控件，应在当前可能选中的两份布局中都存在，类型也要匹配。[Android 布局与资源说明](https://developer.android.com/develop/ui/views/layout/declaring-layout)

## 文字资源共 6 份

| 默认英文资源 | 中文对应位置 | 内容 | 什么时候改 |
|---|---|---|---|
| `res/values/strings.xml` | `values-zh/strings.xml` | 主页面、报告、错误提示、语言、关于 | 改主题、单位、输入含义、错误文字时 |
| `res/values/history_strings.xml` | `values-zh/history_strings.xml` | 历史标题、空数据提示、坐标说明 | 改历史指标、统计含义或单位时 |
| `res/values/advice_strings.xml` | `values-zh/advice_strings.xml` | 网络按钮、加载失败提示、Key 说明 | 改建议区文案、发送数据说明时 |

文件分成三份是为了按功能整理。Java 统一通过 `R.string.xxx` 引用，不写文件名；不是说每个字符串文件对应一个 Activity。

相同资源 key 在中英文目录里保持一致。`%1$d` 是第一个整数参数，`%1$.2f` 是第一个浮点参数、保留两位小数，`%2$s` 是第二个字符串参数。修改显示模板时同步核对 Java `getString(...)` 传入的参数数量、顺序与类型。

`app_name` 只有在 Manifest 的 label 引用它时才决定该标签。原 AS5 写死 `BMI_Assignment02`；停车练习改为 `@string/app_name`。这与页面内部的 `main_title/report_title` 是不同位置。

## 菜单共 2 份

| 文件 | 什么菜单 | 显示与动作的分工 |
|---|---|---|
| `res/menu/options.xml` | 右上角选项菜单 | XML 定义 item ID、标题和子菜单；SupportActivity 创建菜单并处理关于、语言、历史 |
| `res/menu/report_context.xml` | 长按结果的上下文菜单 | ReportActivity 先 registerForContextMenu，再加载菜单，并在 onContextItemSelected 处理复制 |

增添一个菜单项，需要同时考虑 **XML 加选项 + Java 按 item ID 处理**。当前“更换 API Key”还通过 ReportActivity 的 `menu.add(...)` 动态添加，所以不是每个菜单项都一定写在菜单 XML 中。

## 主题图标和备份配置

| 文件或目录 | 数量 | 用途 | 今晚的优先级 |
|---|---|---|---|
| `values/themes.xml`、`values-night/themes.xml` | 2 | 默认与夜间主题；Manifest 通过 @style 引用 | 低；换主题名称时两处及 Manifest 引用要配套 |
| `values/colors.xml` | 1 | 可复用颜色值；只有引用它的地方会受影响 | 低；Java 直接 setTextColor 的颜色要去 Java 改 |
| `drawable/ic_launcher_background.xml`、`drawable-v24/ic_launcher_foreground.xml` | 2 | 启动器图标的背景、前景图形 | 低；改 App 图标时再看 |
| `mipmap-anydpi-v26/ic_launcher.xml`、`ic_launcher_round.xml` | 2 | 自适应普通及圆形图标组合 | 低；不是页面布局 |
| `xml/backup_rules.xml`、`data_extraction_rules.xml` | 2 | 数据备份及迁移规则，Manifest 引用 | 低；不是 SQLite 建表，也不是网络配置 |

数量核对：Manifest 1 + 布局 6 + 字符串 6 + 菜单 2 + 主题 2 + 颜色 1 + 图标 4 + 备份 2 = **24 个 XML**。

## 三个常见误会

1. **图表在 XML 里，但折线不是 XML 算的。** XML 只声明 BmiTrendView 或 ParkingTrendView 这个控件及其尺寸；Java 的 setData/onDraw 决定数据和图形。
2. **res/xml 目录不是全部 XML 的总目录。** layout、values、menu 等目录中的文件也都是 XML，各有自己的资源用途。
3. **看起来颜色没变不一定是主题没改。** 原 AS5 ReportActivity 直接设置背景和文字颜色，代码可以覆盖布局或主题的默认值。

## 换题时的最小检查顺序

先改输入布局及对应 Java 绑定，再改文字与计算；改报告时检查两个方向的布局；接入历史和网络时只修改对应区域。新增页面去 Manifest 注册，新增菜单去 Java 接动作。其余图标、配色和备份按题目要求决定。
