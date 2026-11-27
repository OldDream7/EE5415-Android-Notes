package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/** 【AS3 / MVI】旧状态 + 操作 → 新状态。计算仍调用迁移自 AS2 的模型。 */
public final class BmiReducer {  // 【逐行】定义 BmiReducer；集中定义旧状态与操作如何得到新状态。
    public static BmiState reduce(BmiState old, BmiIntent intent) {  // 【逐行】定义 reduce：MVI 状态转换：提交时计算，消费时清空结果。
        if (intent.submit)  // 【逐行】条件判断 intent.submit；成立时执行本分支。
            return new BmiState(  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
                    BmiCalculator.calculate(  // 【逐行】调用统一模型，后面继续按顺序传入身高、体重、年龄、性别。
                            intent.heightStr, intent.weightStr, intent.ageStr, intent.gender));  // 【逐行】使用 MVI 操作携带的原输入计算，再封装为新的状态快照。
        return new BmiState(null);  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
    }
}
