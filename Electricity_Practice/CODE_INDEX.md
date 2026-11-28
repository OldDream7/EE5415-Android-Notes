# 阶梯电费计算代码与 XML 索引

无注释版，行号与本分支对应。

| 功能 | 代码入口 |
|---|---|
| 输入绑定 | [MainActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L13) |
| 传值 | [MainActivity.java 的 showCalculation](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L38) |
| 恢复输入 | [MainActivity.java 的 restoreInputPreferences](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L46) |
| 保存输入 | [MainActivity.java 的 onPause](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L53) |
| 调度 | [ElectricityViewModel.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityViewModel.java#L28) |
| 校验与公式 | [ElectricityCalculator.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityCalculator.java#L18) |
| 报告 | [ReportActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L33) |
| 建表 | [ElectricityHistoryRepository.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityHistoryRepository.java#L28) |
| 保存 | [ElectricityHistoryRepository.java 的 save](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityHistoryRepository.java#L40) |
| 查询 | [ElectricityHistoryRepository.java 的 month](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityHistoryRepository.java#L50) |
| 月份 | [HistoryViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java#L47) |
| 历史显示 | [HistoryActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/HistoryActivity.java#L13) |
| 画图 | [ElectricityTrendView.java 的 onDraw](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ElectricityTrendView.java#L38) |
| 网络请求 | [DeepSeekClient.java 的 buildRequest](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L84) |
| 网络调度 | [ReportAdviceViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/ReportAdviceViewModel.java#L62) |
| 菜单 | [SupportActivity.java 的 onOptionsItemSelected](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/java/com/example/bmiassignment02/SupportActivity.java#L37) |

## 全部 XML

| 文件 | 打开 |
|---|---|
| app/src/main/AndroidManifest.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/AndroidManifest.xml) |
| app/src/main/res/drawable/ic_launcher_background.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/drawable/ic_launcher_background.xml) |
| app/src/main/res/drawable-v24/ic_launcher_foreground.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/drawable-v24/ic_launcher_foreground.xml) |
| app/src/main/res/layout/activity_history.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout/activity_history.xml) |
| app/src/main/res/layout/activity_main.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout/activity_main.xml) |
| app/src/main/res/layout/activity_report.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout/activity_report.xml) |
| app/src/main/res/layout/report_advice.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout/report_advice.xml) |
| app/src/main/res/layout-land/activity_main.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout-land/activity_main.xml) |
| app/src/main/res/layout-land/activity_report.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/layout-land/activity_report.xml) |
| app/src/main/res/menu/options.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/menu/options.xml) |
| app/src/main/res/menu/report_context.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/menu/report_context.xml) |
| app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml) |
| app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml) |
| app/src/main/res/values/advice_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values/advice_strings.xml) |
| app/src/main/res/values/colors.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values/colors.xml) |
| app/src/main/res/values/history_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values/history_strings.xml) |
| app/src/main/res/values/strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values/strings.xml) |
| app/src/main/res/values/themes.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values/themes.xml) |
| app/src/main/res/values-night/themes.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values-night/themes.xml) |
| app/src/main/res/values-zh/advice_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values-zh/advice_strings.xml) |
| app/src/main/res/values-zh/history_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values-zh/history_strings.xml) |
| app/src/main/res/values-zh/strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/values-zh/strings.xml) |
| app/src/main/res/xml/backup_rules.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/xml/backup_rules.xml) |
| app/src/main/res/xml/data_extraction_rules.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/app/src/main/res/xml/data_extraction_rules.xml) |
