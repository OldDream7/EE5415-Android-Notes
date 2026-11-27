package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/** 【AS3 / MVP】接口约定 View 只显示结果，Presenter 负责调用模型。 */
public interface BmiContract {  // 【逐行】定义 BmiContract；约定 MVP 的 View 回调，Presenter 不依赖具体 Activity。
    interface View {  // 【逐行】定义 View；定义 MVP 页面需要实现的计算结果回调。
        void showCalculation(BmiCalculator.Calculation result);  // 【逐行】MVP View 接口：Presenter 通过此约定把计算结果交还页面。
    }
}
