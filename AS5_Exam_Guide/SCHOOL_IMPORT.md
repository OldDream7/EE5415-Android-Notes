# 机考项目导入速查

这套步骤来自你在机房对 **Assignment 02 的实际验证**。AS5 可参考相同导入方式，但尚不能据此认定其全部依赖、数据库页面和网络功能都已经在机房验证。前提是当次考试规则允许使用原有作业项目。

## 按实测步骤操作

1. **启动 Android Studio**

   `C:\Program Files\Android\Android Studio\bin\studio64.exe`

2. **配置模拟器**

   Pixel 2 / API 33。

3. **解压原始作业压缩包**

   使用考试规则允许取得的已提交作业包，例如你提供的规则允许从 Canvas 下载自己的已提交作业。GitHub 仍按网页查看方式使用，不在考试中下载或克隆整个项目。

4. **File → Open**

   选择完整项目根目录，即包含 `settings.gradle`、`gradlew.bat` 和 `app` 的那一层。AS3 要进入 BMI-MVP、BMI-MVVM 或 BMI-MVI 各自的工程目录；AS5 打开 Assignment05_Revised。

5. **Sync Android SDKs**

   如果提示路径不一致，点击 OK，使用机房的实际 SDK 路径。不要手动照抄个人电脑 D 盘的 SDK 路径。

6. **配置 Gradle JDK**

   File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → Download JDK。

   选择 **Version 17、Eclipse Temurin**；完成后确认 Gradle JDK 实际选中这个 JDK。若该 JDK 已经存在，可直接选择已有安装。下载需要网络和允许的安装位置。

7. **重新同步**

   双击 Shift，搜索 `Sync Project with Gradle Files`，执行并等待同步完成。

8. **点击绿色 Run 按钮**

   确认运行目标选择正确模拟器；先验证现有流程，再开始换题修改。

9. **根据考试题目修改代码**

   先列输入、规则、输出与评分功能，再按 [AS5 换题指南](AS5_CHANGE_GUIDE.md) 修改。如果题目要求新建项目，按题目创建工程后参考相应功能文件。

## 两个配置不要混为一谈

**模拟器 API 33** 是运行设备的系统版本；当前作业 **compileSdk 32** 是编译时需要的 SDK Platform。配置模拟器不等于已安装对应编译平台。如果同步提示缺少 `android-32`，检查 SDK Platforms 中的 API 32，按机房允许的方式解决；不要仅因为模拟器 API 33 就盲改 compileSdk。

当前本机项目仍是 AGP 7.3.1 / Gradle 7.4 / compileSdk 32。JDK 17 可以运行 Gradle 7.4；不能把终端检测到的 JDK 25 当作项目已经使用的 Gradle JDK。[Gradle 官方 Java 兼容性表](https://docs.gradle.org/current/userguide/compatibility.html#java_runtime)

若导入后仍报错，先读第一条具体错误，区分 SDK 路径或平台、Gradle JDK、依赖下载与源码错误。这份实测步骤没有包含的其他配置修改，不应靠猜测补入。

AS5 额外检查：Lifecycle/AppCompat 等依赖是否同步成功，历史页是否能打开并保存查询，网络是否可达；API key 在运行时输入，不应放进 GitHub。

[返回新指南首页](START_HERE.md) · [项目改名与包名](PROJECT_RENAMING.md)
