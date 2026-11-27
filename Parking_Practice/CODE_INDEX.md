# 停车练习代码与 XML 索引

当前为 无注释版；行号与本分支对应。

| 功能 | 位置 |
|---|---|
| 输入与控件 | [MainActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L21) |
| 报告跳转 | [MainActivity.java 的 showCalculation](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L60) |
| 输入记忆恢复 | [MainActivity.java 的 restoreInputPreferences](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L72) |
| 输入记忆保存 | [MainActivity.java 的 onPause](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/MainActivity.java#L81) |
| 调度与保存 | [ParkingViewModel.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingViewModel.java#L28) |
| 解析和校验 | [ParkingCalculator.java 的 calculate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingCalculator.java#L24) |
| 真正收费公式 | [ParkingCalculator.java 的 calculateFee](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingCalculator.java#L38) |
| 建表 | [ParkingHistoryRepository.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingHistoryRepository.java#L28) |
| 保存 | [ParkingHistoryRepository.java 的 save](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingHistoryRepository.java#L41) |
| 月查询 | [ParkingHistoryRepository.java 的 month](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingHistoryRepository.java#L51) |
| 结果显示 | [ReportActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ReportActivity.java#L33) |
| 历史显示 | [HistoryActivity.java 的 onCreate](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/HistoryActivity.java#L13) |
| 月份调度 | [HistoryViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/HistoryViewModel.java#L47) |
| 图表重画 | [ParkingTrendView.java 的 onDraw](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ParkingTrendView.java#L38) |
| 网络 JSON | [DeepSeekClient.java 的 buildRequest](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/DeepSeekClient.java#L86) |
| 网络状态 | [ReportAdviceViewModel.java 的 load](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/ReportAdviceViewModel.java#L62) |
| 菜单 | [SupportActivity.java 的 onOptionsItemSelected](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/java/com/example/bmiassignment02/SupportActivity.java#L37) |

## 全部 XML

| 文件 | 打开 |
|---|---|
| app/src/main/AndroidManifest.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/AndroidManifest.xml) |
| app/src/main/res/drawable/ic_launcher_background.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/drawable/ic_launcher_background.xml) |
| app/src/main/res/drawable-v24/ic_launcher_foreground.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/drawable-v24/ic_launcher_foreground.xml) |
| app/src/main/res/layout/activity_history.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout/activity_history.xml) |
| app/src/main/res/layout/activity_main.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout/activity_main.xml) |
| app/src/main/res/layout/activity_report.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout/activity_report.xml) |
| app/src/main/res/layout/report_advice.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout/report_advice.xml) |
| app/src/main/res/layout-land/activity_main.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout-land/activity_main.xml) |
| app/src/main/res/layout-land/activity_report.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/layout-land/activity_report.xml) |
| app/src/main/res/menu/options.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/menu/options.xml) |
| app/src/main/res/menu/report_context.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/menu/report_context.xml) |
| app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml) |
| app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml) |
| app/src/main/res/values/advice_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values/advice_strings.xml) |
| app/src/main/res/values/colors.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values/colors.xml) |
| app/src/main/res/values/history_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values/history_strings.xml) |
| app/src/main/res/values/strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values/strings.xml) |
| app/src/main/res/values/themes.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values/themes.xml) |
| app/src/main/res/values-night/themes.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values-night/themes.xml) |
| app/src/main/res/values-zh/advice_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values-zh/advice_strings.xml) |
| app/src/main/res/values-zh/history_strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values-zh/history_strings.xml) |
| app/src/main/res/values-zh/strings.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/values-zh/strings.xml) |
| app/src/main/res/xml/backup_rules.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/xml/backup_rules.xml) |
| app/src/main/res/xml/data_extraction_rules.xml | [查看](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/app/src/main/res/xml/data_extraction_rules.xml) |
