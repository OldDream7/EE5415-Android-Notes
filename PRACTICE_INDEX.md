# 三种 MVVM 换题练习索引

先按题目主要处理规则选一个最接近的参考，再核对全部评分点。这三套是考前练习，不是考题预测；若实际题目要求新建工程、特定架构或包名，按实际要求执行。

| 题目主要特征 | 对应练习 | 已演示的修改 |
|---|---|---|
| 时长、车型、免费区间、按开始小时收费 | [停车费](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Parking_Practice/README.md) | 整数输入、分类单价、向上取整 |
| 多个分数/数值、权重、等级、低于阈值警告 | [课程成绩](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Grade_Practice/README.md) | 多输入、范围检查、加权、舍入与等级 |
| 用量、类别、阶梯区间、金额 | [阶梯电费](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/Electricity_Practice/README.md) | 小数输入、分段累计、十进制金额 |

三套都含 MVVM、输入记忆、SQLite 每日最后一次结果、月份历史/折线图、中英文、横屏、菜单和可选网络解释。它们的表结构按练习设计，不能直接替代“每笔交易”“多个账户”“不同课程”之类的新需求。

## 看注释或复制对照

- main 分支是中文注释版；[no-comments 分支](https://github.com/OldDream7/EE5415-Android-Notes/tree/no-comments) 是无注释版，两边的练习目录名相同。
- 每套 README 先列规则，AS5_TO_PRACTICE.md（停车为 AS5_TO_PARKING.md）列逐文件修改，CODE_INDEX.md 定位 Java 方法和全部 XML。
- [AS5 修改指南](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/AS5_Exam_Guide/START_HERE.md)、[XML 职责](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/AS5_Exam_Guide/XML_GUIDE.md)、[项目改名](https://github.com/OldDream7/EE5415-Android-Notes/blob/no-comments/AS5_Exam_Guide/PROJECT_RENAMING.md) 继续保留。

选择后先列自己的输入、类型、公式、类别和记录唯一性，再依次同步控件、Calculation、ViewModel、Intent、Report、输入记忆、SQL 和网络摘要。不要只改标题或机械替换所有类名。

本地都放在 D:/AndroidStudioProjects/11.25。新练习 APK 位于 Practice_APKs，原停车 APK 仍在 Parking_Practice_APK。原作业及提交包不变。

考试使用以课程规则为准：GitHub 网页查看与下载/克隆整个工程不同，考试中不使用 AI。
