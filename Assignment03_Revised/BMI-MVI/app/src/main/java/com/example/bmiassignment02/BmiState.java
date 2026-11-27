package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/** 【AS3 / MVI】不可变的计算状态快照，变化时构造新状态。 */
public final class BmiState {  // 【逐行】定义 BmiState；MVI 状态快照，封装当前是否有待展示结果。
    public final BmiCalculator.Calculation result;  // 【逐行】声明 result：本次计算结果；先保留字段/局部变量，稍后在对应位置赋值。

    public BmiState(BmiCalculator.Calculation result) {  // 【逐行】构造 BmiState 对象；把调用者传入的数据保存到成员，供后面使用。
        this.result = result;  // 【逐行】把本次计算结果保存为本次计算结果。
    }
}
