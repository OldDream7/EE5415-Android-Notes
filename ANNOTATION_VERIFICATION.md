# 逐行注释版验证记录

## 范围

- 来源：D:/AndroidStudioProjects/ceshi 的已验证 AS2 注释版、AS3 三种架构、AS4、AS5。该目录是此前 11.25 成果目前所在的位置。
- 新成果：D:/AndroidStudioProjects/11.25/GitHub_Chinese_Annotated。
- 原始 AS2、ceshi 内源工程、原 APK 与 Canvas/个人复习 ZIP 均未改动。
- 本次改动为中文注释、GitHub 相对路径导航、上传排除设置。没有修改 UI、控制 ID、业务、数据表、API 参数或架构。

## 注释数量

- 3,432 行 Java 有效代码附加逐行解释。
- 3,416 个 XML 属性在对应标签前逐项解释，覆盖布局、菜单、语言、主题和 Manifest。
- 304 行 Gradle / properties 配置获得说明。
- 空行、单独的结束括号和自动生成的 Gradle Wrapper 工具脚本未机械添加注释；工具脚本及二进制保持原样。

## 等价与编译

- 51 个 Java 文件、18 个 Gradle 文件去除注释后 token 与来源一致。
- 112 个 XML 文件的节点、属性和有效文本与来源一致。
- 12 个 properties 文件去掉新增注释后原配置一致；其余 96 个工程文件内容一致。
- AS2 Annotated、AS3 MVP/MVVM/MVI、AS4、AS5 共六个独立工程全部 assembleDebug 成功。
- 构建使用原 JDK11/Gradle7.4/AGP7.3.1/SDK32，输出和缓存位于同级 _annotation_verification，不进入 GitHub 目录。
- 复核中修正了 Calendar.add 月份计算、ISO 日期生成、数据库 onCreate 与 Activity 生命周期的区别等说明；复核后再次比较全部 Java token，未改变代码。
- 本次为注释变更，没有重复设备业务回归；原功能运行验证请参考 ceshi 中原 PROGRESS.md。

## GitHub 交付

- README.md 提供六个工程入口和按功能阅读路线。
- CODE_INDEX.md 的 36 个源码定位采用仓库内相对路径与本次实际行号。
- EXAM_GUIDE.md 与 CHANGELOG.md 保留原功能解释；PROGRESS.md 记录本次工作。
- 不含运行时 Key、机器 SDK 路径文件、APK、缓存和构建产物。本源码版本通过用户授权的 GitHub 插件上传至 OldDream7/EE5415-Android-Notes。
